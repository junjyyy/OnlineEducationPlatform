package com.onlineedu.controller;

import com.onlineedu.common.Result;
import com.onlineedu.entity.Course;
import com.onlineedu.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
}