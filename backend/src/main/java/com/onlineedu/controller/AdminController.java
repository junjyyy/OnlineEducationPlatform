package com.onlineedu.controller;

import com.onlineedu.annotation.RequireRole;
import com.onlineedu.common.Result;
import com.onlineedu.dto.*;
import com.onlineedu.entity.Course;
import com.onlineedu.service.CourseService;
import com.onlineedu.service.TeacherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员端接口：类上贴 @RequireRole("ADMIN")，整个类只有管理员能访问
 */
@RequireRole("ADMIN")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final TeacherService teacherService;
    private final CourseService courseService;

    /** 教师申请列表（分页，可按状态筛选） */
    @GetMapping("/teacher-applies")
    public Result<PageResult<TeacherApplyVO>> teacherApplies(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Integer status) {
        return Result.success(teacherService.pageApplies(current, size, status));
    }

    /** 审核通过：请求体可以为空 {}，也可以带 auditRemark */
    @PutMapping("/teacher-applies/{id}/approve")
    public Result<Void> approve(@PathVariable Long id,
                                @RequestBody(required = false) @Valid TeacherAuditRequest request) {
        teacherService.approve(id, request == null ? null : request.getAuditRemark());
        return Result.success();
    }

    /** 审核驳回：请求体 {"auditRemark":"驳回原因"} */
    @PutMapping("/teacher-applies/{id}/reject")
    public Result<Void> reject(@PathVariable Long id,
                               @RequestBody @Valid TeacherAuditRequest request) {
        teacherService.reject(id, request.getAuditRemark());
        return Result.success();
    }

    /** 管理员查看全部课程（分页，可按状态/标题关键词筛选） */
    @GetMapping("/courses")
    public Result<PageResult<AdminCourseVO>> courses(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.success(courseService.pageAdminCourses(current, size, status, keyword));
    }

    /** 审核通过课程：只有待审核(0)的课能通过，通过后变为已上架(1) */
    @PutMapping("/courses/{id}/approve")
    public Result<Course> approveCourse(@PathVariable Long id) {
        return Result.success(courseService.approveCourse(id));
    }

    /** 审核驳回课程：必须填写原因，驳回后状态为 2、原因写入 auditRemark */
    @PutMapping("/courses/{id}/reject")
    public Result<Course> rejectCourse(@PathVariable Long id,
                                       @RequestBody @Valid CourseAuditRequest request) {
        return Result.success(courseService.rejectCourse(id, request.getAuditRemark()));
    }
}