package com.onlineedu.controller;

import com.onlineedu.annotation.RequireRole;
import com.onlineedu.common.Result;
import com.onlineedu.common.UserContext;
import com.onlineedu.dto.CourseCreateRequest;
import com.onlineedu.dto.CourseUpdateRequest;
import com.onlineedu.dto.PageResult;
import com.onlineedu.dto.TeacherApplyRequest;
import com.onlineedu.entity.Course;
import com.onlineedu.entity.TeacherApply;
import com.onlineedu.service.CourseService;
import com.onlineedu.service.TeacherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;
    private final CourseService courseService;

    /**
     * 提交教师身份申请
     * 只要求登录，不限制角色（学生也能用）
     */
    @PostMapping("/apply")
    public Result<Void> apply(@RequestBody @Valid TeacherApplyRequest request) {
        teacherService.apply(UserContext.getUserId(), request);
        return Result.success();
    }

    /**
     * 查询我的教师申请状态
     */
    @GetMapping("/my-apply")
    public Result<TeacherApply> myApply() {
        return Result.success(teacherService.myApply(UserContext.getUserId()));
    }

    @RequireRole("TEACHER")
    @GetMapping("/my-courses")
    public Result<PageResult<Course>> myCourses(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Integer status) {

        long safeCurrent = Math.max(current, 1);
        long safeSize = Math.min(Math.max(size, 1), 50);

        Long teacherId = UserContext.getUserId();   // ★ 从登录态拿，不从前端拿
        return Result.success(
                courseService.pageMyCourses(safeCurrent, safeSize, teacherId, status));
    }

    @RequireRole("TEACHER")
    @PostMapping("/course")
    public Result<Course> createCourse(@RequestBody @Valid CourseCreateRequest request) {
        return Result.success(courseService.createCourse(UserContext.getUserId(), request));
    }

    @RequireRole("TEACHER")
    @PutMapping("/course/{id}")
    public Result<Course> updateCourse(@PathVariable Long id,
                                       @RequestBody @Valid CourseUpdateRequest request) {
        return Result.success(
                courseService.updateCourse(UserContext.getUserId(), id, request));
    }

    @RequireRole("TEACHER")
    @PutMapping("/course/{id}/off-shelf")
    public Result<Course> offShelfCourse(@PathVariable Long id) {
        return Result.success(
                courseService.offShelfCourse(UserContext.getUserId(), id));
    }

    @RequireRole("TEACHER")
    @DeleteMapping("/course/{id}")
    public Result<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(UserContext.getUserId(), id);
        return Result.success();
    }
}