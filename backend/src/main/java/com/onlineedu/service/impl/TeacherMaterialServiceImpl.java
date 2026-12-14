package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlineedu.common.BusinessException;
import com.onlineedu.config.FileConfig;
import com.onlineedu.entity.Course;
import com.onlineedu.entity.CourseMaterial;
import com.onlineedu.mapper.CourseMapper;
import com.onlineedu.mapper.CourseMaterialMapper;
import com.onlineedu.service.TeacherMaterialService;
import com.onlineedu.util.FileUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeacherMaterialServiceImpl implements TeacherMaterialService {

    private final CourseMapper courseMapper;
    private final CourseMaterialMapper courseMaterialMapper;
    private final FileConfig fileConfig;

    @Override
    public List<CourseMaterial> listMaterials(Long teacherId, Long courseId) {
        requireOwnedCourse(teacherId, courseId);
        return courseMaterialMapper.selectList(
                new LambdaQueryWrapper<CourseMaterial>()
                        .eq(CourseMaterial::getCourseId, courseId)
                        .orderByAsc(CourseMaterial::getId));
    }

    @Override
    @Transactional
    public CourseMaterial uploadMaterial(Long teacherId, Long courseId,
                                         MultipartFile file, String name) {
        // ① 归属校验：只能往自己的课里放课件
        Course course = requireOwnedCourse(teacherId, courseId);

        // ② 先落盘（校验扩展名/大小都在里面；失败会抛异常，库还没动）
        String url = FileUtil.saveMaterial(file, "material",
                fileConfig.getUploadDir(), fileConfig.getAccessPrefix());

        // ③ 再写库
        CourseMaterial material = new CourseMaterial();
        material.setCourseId(courseId);
        // 没填名字就用原始文件名；无论哪种都截到 100 字以内（数据库限制）
        String finalName = StringUtils.hasText(name)
                ? name.trim()
                : FileUtil.displayName(file.getOriginalFilename(), 100);
        material.setName(finalName.length() > 100 ? finalName.substring(0, 100) : finalName);
        material.setFileUrl(url);
        material.setFileSize(file.getSize());       // ★ 用服务器的真实大小，不信前端
        material.setDownloadCount(0);

        LocalDateTime now = LocalDateTime.now();
        material.setCreateTime(now);
        material.setUpdateTime(now);

        try {
            courseMaterialMapper.insert(material);
        } catch (RuntimeException e) {
            // ★ 补偿：库没写成功，把刚落盘的文件删掉，别留孤儿
            FileUtil.deleteByUrl(url, fileConfig.getUploadDir(), fileConfig.getAccessPrefix());
            throw e;
        }

        // ④ 已上架的课动了内容 → 退回待审核（和改课程、改课时同一套规则）
        pushBackToAuditIfPublished(course);

        return courseMaterialMapper.selectById(material.getId());
    }

    @Override
    @Transactional
    public void deleteMaterial(Long teacherId, Long materialId) {
        // ① 归属校验（顺着 material → course → teacherId）
        CourseMaterial material = requireOwnedMaterial(teacherId, materialId);
        Course course = courseMapper.selectById(material.getCourseId());

        // ② 先删库（这一步能回滚）
        courseMaterialMapper.deleteById(materialId);

        // ③ 再删磁盘（这一步不能回滚，所以放最后）
        boolean deleted = FileUtil.deleteByUrl(material.getFileUrl(),
                fileConfig.getUploadDir(), fileConfig.getAccessPrefix());
        if (!deleted) {
            // 删不掉不是错误：可能是老数据的 /materials/... 路径，或文件已被人手动删了
            log.warn("课件记录已删除，但磁盘文件未删除：id={}, url={}", materialId, material.getFileUrl());
        }

        pushBackToAuditIfPublished(course);
    }

    /** 课程必须存在且属于这个老师 */
    private Course requireOwnedCourse(Long teacherId, Long courseId) {
        if (courseId == null || courseId <= 0) {
            throw new BusinessException("课程不存在");
        }
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        if (!course.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权操作该课程");
        }
        return course;
    }

    /** 课件必须存在，且它所属的课程属于这个老师 */
    private CourseMaterial requireOwnedMaterial(Long teacherId, Long materialId) {
        if (materialId == null || materialId <= 0) {
            throw new BusinessException("资料不存在");
        }
        CourseMaterial material = courseMaterialMapper.selectById(materialId);
        if (material == null) {
            throw new BusinessException("资料不存在");
        }
        Course course = courseMapper.selectById(material.getCourseId());
        if (course == null || !course.getTeacherId().equals(teacherId)) {
            throw new BusinessException("无权操作该资料");
        }
        return material;
    }

    /** 已上架（status=1）的课，内容一改就退回待审核（status=0） */
    private void pushBackToAuditIfPublished(Course course) {
        if (course != null && course.getStatus() != null && course.getStatus() == 1) {
            Course patch = new Course();
            patch.setId(course.getId());
            patch.setStatus(0);
            patch.setUpdateTime(LocalDateTime.now());
            courseMapper.updateById(patch);
        }
    }
}