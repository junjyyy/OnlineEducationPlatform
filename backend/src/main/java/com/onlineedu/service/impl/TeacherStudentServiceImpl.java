package com.onlineedu.service.impl;

import com.onlineedu.common.BusinessException;
import com.onlineedu.dto.ClassStudentVO;
import com.onlineedu.entity.Course;
import com.onlineedu.mapper.CourseMapper;
import com.onlineedu.mapper.OrderMapper;
import com.onlineedu.service.TeacherStudentService;
import com.onlineedu.util.PhoneUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherStudentServiceImpl implements TeacherStudentService {

    private final CourseMapper courseMapper;
    private final OrderMapper orderMapper;

    @Override
    public List<ClassStudentVO> listClassStudents(Long teacherId, Long courseId) {
        // ① 只能看自己课的学生（水平越权防线）
        requireOwnedCourse(teacherId, courseId);

        // ② 一次聚合查询拿全部数据
        List<ClassStudentVO> students = orderMapper.selectClassStudents(courseId);

        // ③ ★ 返回给前端之前统一脱敏：13800000001 → 138****0001
        for (ClassStudentVO student : students) {
            student.setPhone(PhoneUtil.mask(student.getPhone()));
        }
        return students;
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
}