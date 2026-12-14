package com.onlineedu.service;

import com.onlineedu.entity.CourseMaterial;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 教师端课件管理（上传、列表、删除）
 * 单独一个 Service：课件和课时是两种业务对象，混在一起以后会越来越乱
 */
public interface TeacherMaterialService {

    /** 查某门课的全部课件（老师管理视角，不限制课程状态） */
    List<CourseMaterial> listMaterials(Long teacherId, Long courseId);

    /** 上传一个课件并立即落库（文件 + 记录一步完成） */
    CourseMaterial uploadMaterial(Long teacherId, Long courseId,
                                  MultipartFile file, String name);

    /** 删除课件：连数据库记录 + 磁盘文件一起删 */
    void deleteMaterial(Long teacherId, Long materialId);
}