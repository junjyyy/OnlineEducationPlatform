package com.onlineedu.service.impl;

import com.onlineedu.common.BusinessException;
import com.onlineedu.dto.MyCourseVO;
import com.onlineedu.mapper.OrderMapper;
import com.onlineedu.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudyServiceImpl implements StudyService {

    private final OrderMapper orderMapper;

    @Override
    public List<MyCourseVO> myCourses(Long userId) {
        // 防御性校验：正常情况拦截器已保证有值
        if (userId == null) {
            throw new BusinessException("请先登录");
        }
        return orderMapper.selectMyCourses(userId);
    }
}