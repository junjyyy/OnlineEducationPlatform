package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlineedu.common.BusinessException;
import com.onlineedu.dto.CourseDetailVO;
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

    @Override
    public CourseDetailVO detail(Long id) {
        // id 可能是负数或 null，先挡掉
        if (id == null || id <= 0) {
            throw new BusinessException("课程不存在");
        }

        CourseDetailVO vo = courseMapper.selectDetailById(id);

        // 查不到两种情况：id 不存在，或课程已下架（SQL 里的 status = 1 挡住了）
        if (vo == null) {
            throw new BusinessException("课程不存在或已下架");
        }

        return vo;
    }

    @Override
    public List<Course> listHot(int limit) {
        // 用分页插件"只取第 1 页、每页 limit 条"，等价于 LIMIT limit
        Page<Course> page = new Page<>(1, limit);

        courseMapper.selectPage(page, new LambdaQueryWrapper<Course>()
                .eq(Course::getStatus, 1)        // 只要已上架的
                .eq(Course::getIsHot, 1)         // 只要标了热门的
                .orderByDesc(Course::getCreateTime)
                .orderByDesc(Course::getId));    // 兜底唯一键，防止同时间课程顺序抖动

        return page.getRecords();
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