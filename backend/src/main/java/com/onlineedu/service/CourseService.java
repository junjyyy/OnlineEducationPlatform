package com.onlineedu.service;

import com.onlineedu.entity.Course;

import java.util.List;

public interface CourseService {

    /**
     * 查询已上架课程，可按分类筛选、按标题模糊搜索
     *
     * @param categoryId 分类 id，null 表示不筛选
     * @param keyword    搜索关键词，null 或空串表示不搜索
     */
    List<Course> listPublished(Long categoryId, String keyword);
}