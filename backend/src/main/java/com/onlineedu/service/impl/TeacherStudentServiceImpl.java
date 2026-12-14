package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlineedu.common.BusinessException;
import com.onlineedu.dto.ClassStudentVO;
import com.onlineedu.dto.GradeRequest;
import com.onlineedu.entity.Course;
import com.onlineedu.entity.CourseGrade;
import com.onlineedu.mapper.CourseGradeMapper;
import com.onlineedu.mapper.CourseMapper;
import com.onlineedu.mapper.OrderMapper;
import com.onlineedu.service.PurchaseService;
import com.onlineedu.service.TeacherStudentService;
import com.onlineedu.util.PhoneUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherStudentServiceImpl implements TeacherStudentService {

    private final CourseMapper courseMapper;
    private final OrderMapper orderMapper;
    private final CourseGradeMapper courseGradeMapper;
    private final PurchaseService purchaseService;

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

    @Override
    public CourseGrade gradeStudent(Long teacherId, Long courseId,
                                    Long studentId, GradeRequest request) {
        // ① 只能给自己的课打分
        requireOwnedCourse(teacherId, courseId);

        // ② 被评分的必须真的是这门课的学生（已支付订单）
        if (studentId == null || !purchaseService.hasPurchased(studentId, courseId)) {
            throw new BusinessException("该学生没有购买这门课程");
        }

        // ③ 评语：空白视为没写；长度已由 @Size 校验
        String comment = StringUtils.hasText(request.getComment())
                ? request.getComment().trim()
                : null;

        // ④ 一条 SQL 完成“没有就插入、有就覆盖”
        LocalDateTime now = LocalDateTime.now();
        courseGradeMapper.upsertGrade(courseId, studentId,
                request.getScore(), comment, now);

        // ⑤ 返回落库后的结果（带数据库生成的 id 和时间）
        return courseGradeMapper.selectOne(
                new LambdaQueryWrapper<CourseGrade>()
                        .eq(CourseGrade::getCourseId, courseId)
                        .eq(CourseGrade::getStudentId, studentId));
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