package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Course::getStatus, 1);     // 只要已上架的

        // 2. 分类：传了才筛
        wrapper.eq(categoryId != null, Course::getCategoryId, categoryId);

        // 3. 关键词：传了非空字符串才搜，模糊匹配标题
        wrapper.like(StringUtils.hasText(keyword), Course::getTitle, keyword);

        wrapper.orderByDesc(Course::getIsHot) // 热门排前面
                .orderByDesc(Course::getCreateTime);//创建时间

        return courseMapper.selectList(wrapper);
    }
}