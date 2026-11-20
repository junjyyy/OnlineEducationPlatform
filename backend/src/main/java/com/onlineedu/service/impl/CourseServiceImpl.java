package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlineedu.dto.PageResult;
import com.onlineedu.entity.Course;
import com.onlineedu.mapper.CourseMapper;
import com.onlineedu.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseMapper courseMapper;

    @Override
    public List<Course> listPublished(Long categoryId, String keyword) {
        return courseMapper.selectList(buildWrapper(categoryId, keyword));
    }

    @Override
    public PageResult<Course> pagePublished(long current, long size, Long categoryId, String keyword) {
        Page<Course> page = new Page<>(current, size);
        courseMapper.selectPage(page, buildWrapper(categoryId, keyword));
        return PageResult.of(page);
    }

    /**
     * 构造查询条件：所有"查课程"的地方共用，改一处即可全局生效
     */
    private LambdaQueryWrapper<Course> buildWrapper(Long categoryId, String keyword) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Course::getStatus, 1);     // 只要已上架的

        // 分类：传了才筛
        wrapper.eq(categoryId != null, Course::getCategoryId, categoryId);

        // 关键词：标题 或 简介 命中都算，整组加括号
        wrapper.and(StringUtils.hasText(keyword),
                w -> w.like(Course::getTitle, keyword)
                        .or()
                        .like(Course::getDescription, keyword));

        wrapper.orderByDesc(Course::getIsHot)
                .orderByDesc(Course::getCreateTime)
                .orderByDesc(Course::getId);   // ★ 兜底排序，见下面解释

        return wrapper;
    }
}