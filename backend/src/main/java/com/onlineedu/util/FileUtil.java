package com.onlineedu.util;

import com.onlineedu.common.BusinessException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 文件上传工具：负责"校验 + 存盘 + 返回访问路径 + 删除"
 * <p>
 * 三类文件各有一套规则（扩展名白名单 + 大小上限），共用同一套存盘逻辑
 */
public final class FileUtil {

    private FileUtil() {
    }

    /** 图片白名单。用 LinkedHashSet 是为了报错信息里的顺序固定（Set.of 是无序的，每次提示都不一样） */
    public static final Set<String> IMAGE_EXT = Collections.unmodifiableSet(
            new LinkedHashSet<>(List.of("jpg", "jpeg", "png", "gif", "webp")));

    /** 视频白名单：只放浏览器能直接播的格式 */
    public static final Set<String> VIDEO_EXT = Collections.unmodifiableSet(
            new LinkedHashSet<>(List.of("mp4", "webm", "ogg")));

    /** 课件白名单：文档、压缩包、纯文本。★ 绝对不能放 exe/jsp/sh/bat */
    public static final Set<String> MATERIAL_EXT = Collections.unmodifiableSet(
            new LinkedHashSet<>(List.of("pdf", "zip", "rar", "7z",
                    "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "md")));

    public static final long IMAGE_MAX = 2L * 1024 * 1024;         // 2MB
    public static final long VIDEO_MAX = 200L * 1024 * 1024;       // 200MB
    public static final long MATERIAL_MAX = 50L * 1024 * 1024;     // 50MB

    /** 保存头像等图片 */
    public static String saveImage(MultipartFile file, String subDir,
                                   String uploadDir, String accessPrefix) {
        return save(file, subDir, uploadDir, accessPrefix, IMAGE_EXT, IMAGE_MAX, "图片");
    }

    /** 保存课时视频 */
    public static String saveVideo(MultipartFile file, String subDir,
                                   String uploadDir, String accessPrefix) {
        return save(file, subDir, uploadDir, accessPrefix, VIDEO_EXT, VIDEO_MAX, "视频");
    }

    /** 保存课程课件 */
    public static String saveMaterial(MultipartFile file, String subDir,
                                      String uploadDir, String accessPrefix) {
        return save(file, subDir, uploadDir, accessPrefix, MATERIAL_EXT, MATERIAL_MAX, "课件");
    }

    /**
     * 通用存盘内核：校验 → 改名 → 落盘 → 返回访问路径
     *
     * @param kind 用于报错的中文名，如"图片"/"视频"/"课件"
     */
    public static String save(MultipartFile file, String subDir, String uploadDir,
                              String accessPrefix, Set<String> allowedExt,
                              long maxSize, String kind) {

        // ① 空文件检查
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的" + kind);
        }

        // ② 大小检查（业务层，比框架层更精确）
        if (file.getSize() > maxSize) {
            throw new BusinessException(kind + "不能超过 " + (maxSize / 1024 / 1024) + "MB");
        }

        // ③ 扩展名检查（★ 不能信 getContentType，它可以被伪造）
        String ext = getExtension(file.getOriginalFilename());
        if (!allowedExt.contains(ext)) {
            throw new BusinessException("不支持 " + (ext.isEmpty() ? "无扩展名" : "." + ext)
                    + " 格式，" + kind + "只支持 " + String.join("、", allowedExt));
        }

        // ④ 生成不重复的新文件名：UUID + 原扩展名（原始文件名一律不使用）
        String newName = UUID.randomUUID().toString().replace("-", "") + "." + ext;

        try {
            // ⑤ 确保目录存在（第一次上传时 uploads/video 还不存在）
            Path dir = Paths.get(uploadDir, subDir);
            Files.createDirectories(dir);

            // ⑥ 落盘（用流拷贝，比 Files.copy(file.getBytes()) 省内存）
            Path target = dir.resolve(newName);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }

            // ⑦ 返回相对访问路径
            return accessPrefix + subDir + "/" + newName;

        } catch (IOException e) {
            throw new BusinessException(kind + "保存失败，请稍后重试");
        }
    }

    /**
     * 根据访问路径删掉磁盘上的文件（删课件时用）
     *
     * @return 真的删掉了返回 true；路径非法或文件不存在返回 false
     */
    public static boolean deleteByUrl(String url, String uploadDir, String accessPrefix) {
        if (url == null || uploadDir == null || accessPrefix == null) {
            return false;
        }
        // 只处理我们自己发出去的路径，别的一概不动
        if (!url.startsWith(accessPrefix)) {
            return false;
        }
        String relative = url.substring(accessPrefix.length());
        if (relative.isEmpty() || relative.contains("..")) {
            return false;                 // ★ 防路径穿越
        }

        // ★ 再算一遍"绝对路径必须还在 uploadDir 里面"，双保险
        Path root = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path target = root.resolve(relative).normalize();
        if (!target.startsWith(root)) {
            return false;
        }

        try {
            return Files.deleteIfExists(target);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * 从上传文件里取一个"能直接存进数据库"的显示名
     * ① 去掉客户端可能带上的路径（老浏览器会传 C:\xxx\第1章.pdf）
     * ② 按数据库字段长度截断，但保留扩展名
     */
    public static String displayName(String originalFilename, int maxLen) {
        if (originalFilename == null) {
            return "未命名文件";
        }
        // ① 统一分隔符后取最后一段
        String name = originalFilename.replace('\\', '/');
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        name = name.trim();
        if (name.isEmpty()) {
            return "未命名文件";
        }
        // ② 超长截断（数据库是 varchar(100)，超了会直接报错）
        if (name.length() > maxLen) {
            String ext = getExtension(name);
            int keep = maxLen - (ext.isEmpty() ? 0 : ext.length() + 1);
            if (keep < 1) {
                keep = 1;
            }
            name = name.substring(0, keep) + (ext.isEmpty() ? "" : "." + ext);
        }
        return name;
    }

    /** 取小写扩展名，没有扩展名返回空串 */
    private static String getExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase();
    }
}