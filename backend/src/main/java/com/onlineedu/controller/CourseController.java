package com.onlineedu.controller;

import com.onlineedu.common.Result;
import com.onlineedu.dto.CourseDetailVO;
import com.onlineedu.dto.PageResult;
import com.onlineedu.entity.Course;
import com.onlineedu.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/course")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    /** 课程列表（游客可看） */
    @GetMapping("/list")
    public Result<List<Course>> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        return Result.success(courseService.listPublished(categoryId, keyword));
    }

    /** 课程列表（分页，用于课程列表页，游客可看） */
    @GetMapping("/page")
    public Result<PageResult<Course>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {

        // 兜底校验：页码最小 1，每页条数限制在 1~50
        long safeCurrent = Math.max(current, 1);
        long safeSize = Math.min(Math.max(size, 1), 50);

        return Result.success(
                courseService.pagePublished(safeCurrent, safeSize, categoryId, keyword));
    }

    /** 课程详情（游客可看） */
    @GetMapping("/detail/{id}")
    public Result<CourseDetailVO> detail(@PathVariable Long id) {
        return Result.success(courseService.detail(id));
    }
}