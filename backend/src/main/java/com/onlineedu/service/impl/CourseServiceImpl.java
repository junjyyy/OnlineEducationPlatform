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
        // 3. 关键词：标题 或 简介 命中都算，且必须整组用括号包住
        //    不加 and(...) 括号的话，OR 会击穿前面的 status=1 条件（下架课程会漏出来）
        wrapper.and(StringUtils.hasText(keyword),
                w -> w.like(Course::getTitle, keyword)
                        .or()
                        .like(Course::getDescription, keyword));

        wrapper.orderByDesc(Course::getIsHot) // 热门排前面
                .orderByDesc(Course::getCreateTime);//创建时间

        return courseMapper.selectList(wrapper);
    }
}