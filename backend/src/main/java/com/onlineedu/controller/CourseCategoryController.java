package com.onlineedu.controller;

import com.onlineedu.common.BusinessException;
import com.onlineedu.entity.CourseCategory;
import com.onlineedu.service.CourseCategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.onlineedu.common.Result;

import java.util.List;

/**
 * 课程分类控制器 —— 相当于"服务员"，负责接待请求、把结果端出去
 * <p>
 * 访问地址：http://localhost:8080/api/category/list
 */
@RestController
@RequestMapping("/api/category")   // 这个类里所有接口的公共前缀
public class CourseCategoryController {

    private final CourseCategoryService courseCategoryService;

    public CourseCategoryController(CourseCategoryService courseCategoryService) {
        this.courseCategoryService = courseCategoryService;
    }

    /**
     * 查询所有课程分类
     * 访问：GET http://localhost:8080/api/category/list
     */
    @GetMapping("/list")
    public Result<List<CourseCategory>> list() {
        return Result.success(courseCategoryService.listAll());
    }

}
