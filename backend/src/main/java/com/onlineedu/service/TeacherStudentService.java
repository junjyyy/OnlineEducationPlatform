package com.onlineedu.service;

import com.onlineedu.dto.ClassStudentVO;

import java.util.List;

/**
 * 教师端：班级学生学习情况
 * 单独一个 Service，和 TeacherVideoService / TeacherMaterialService 平行
 */
public interface TeacherStudentService {

    /** 某门课的班级学生名单（含学习进度与成绩） */
    List<ClassStudentVO> listClassStudents(Long teacherId, Long courseId);
}