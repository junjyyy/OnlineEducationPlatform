package com.onlineedu.util;

import com.onlineedu.common.BusinessException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

/**
 * 文件上传工具：负责"校验 + 存盘 + 返回访问路径"
 */
public final class FileUtil {

    private FileUtil() {
    }

    /** 允许的图片扩展名 */
    private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp");

    /** 最大 2MB */
    private static final long MAX_SIZE = 2 * 1024 * 1024;

    /**
     * 保存图片
     *
     * @param file        上传的文件
     * @param subDir      子目录，如 "avatar"
     * @param uploadDir   磁盘根目录，如 D:/.../uploads/
     * @param accessPrefix 访问前缀，如 /uploads/
     * @return 可直接给前端的相对路径，如 /uploads/avatar/abc.jpg
     */
    public static String saveImage(MultipartFile file, String subDir,
                                   String uploadDir, String accessPrefix) {

        // ① 空文件检查
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的图片");
        }

        // ② 大小检查
        if (file.getSize() > MAX_SIZE) {
            throw new BusinessException("图片不能超过 2MB");
        }

        // ③ 扩展名检查（★ 不能信 getContentType，它可以被伪造）
        String original = file.getOriginalFilename();
        String ext = getExtension(original);
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BusinessException("只支持 jpg、jpeg、png、gif、webp 格式的图片");
        }

        // ④ 生成不重复的新文件名：UUID + 原扩展名
        String newName = UUID.randomUUID().toString().replace("-", "") + "." + ext;

        try {
            // ⑤ 确保目录存在（第一次上传时 uploads/avatar 还不存在）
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
            throw new BusinessException("图片保存失败，请稍后重试");
        }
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