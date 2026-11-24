package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlineedu.common.BusinessException;
import com.onlineedu.dto.MyCourseVO;
import com.onlineedu.entity.CourseMaterial;
import com.onlineedu.entity.CourseVideo;
import com.onlineedu.entity.Order;
import com.onlineedu.mapper.CourseMaterialMapper;
import com.onlineedu.mapper.CourseVideoMapper;
import com.onlineedu.mapper.OrderMapper;
import com.onlineedu.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudyServiceImpl implements StudyService {

    private final OrderMapper orderMapper;
    private final CourseMaterialMapper courseMaterialMapper;
    private final CourseVideoMapper courseVideoMapper;

    @Override
    public List<MyCourseVO> myCourses(Long userId) {
        // 防御性校验：正常情况拦截器已保证有值
        if (userId == null) {
            throw new BusinessException("请先登录");
        }
        return orderMapper.selectMyCourses(userId);
    }

    @Override
    public List<CourseVideo> listVideos(Long userId, Long courseId){
        checkPurchased(userId, courseId);
        return courseVideoMapper.selectList(
                new LambdaQueryWrapper<CourseVideo>()
                        .eq(CourseVideo::getCourseId, courseId)
                        .orderByAsc(CourseVideo::getSort)
                        .orderByAsc(CourseVideo::getId)
        );
    }

    @Override
    public List<CourseMaterial> listMaterials(Long userId, Long courseId) {
        checkPurchased(userId, courseId);
        return courseMaterialMapper.selectList(
                new LambdaQueryWrapper<CourseMaterial>()
                        .eq(CourseMaterial::getCourseId, courseId)
                        .orderByAsc(CourseMaterial::getId)
        );
    }

    /**
     * 守卫断言：用户没买这门课就抛异常，否则静默放行。
     * 所有"看课程内容"的接口都必须先调它。
     */
    private void checkPurchased(Long userId, Long courseId) {
        if (userId == null) {
            throw new BusinessException("请先登录");
        }
        if (courseId == null || courseId <= 0) {
            throw new BusinessException("课程不存在");
        }

        Long count = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getUserId, userId)
                        .eq(Order::getCourseId, courseId)
                        .eq(Order::getStatus, Order.STATUS_PAID)
        );

        if (count == null || count == 0) {
            throw new BusinessException("您还没有购买这门课程");
        }
    }
}