package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlineedu.common.BusinessException;
import com.onlineedu.entity.Order;
import com.onlineedu.mapper.OrderMapper;
import com.onlineedu.service.PurchaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PurchaseServiceImpl implements PurchaseService {

    private final OrderMapper orderMapper;

    @Override
    public boolean hasPurchased(Long userId, Long courseId) {
        if (userId == null || courseId == null || courseId <= 0) {
            return false;   // 查不了就是没买，别抛异常（这是"判断"不是"断言"）
        }

        Long count = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getUserId, userId)
                        .eq(Order::getCourseId, courseId)
                        .eq(Order::getStatus, Order.STATUS_PAID)
        );
        return count != null && count > 0;
    }

    @Override
    public void checkPurchased(Long userId, Long courseId) {
        if (userId == null) {
            throw new BusinessException("请先登录");
        }
        if (courseId == null || courseId <= 0) {
            throw new BusinessException("课程不存在");
        }
        if (!hasPurchased(userId, courseId)) {
            throw new BusinessException("您还没有购买这门课程");
        }
    }
}
