package com.onlineedu.service;

import com.onlineedu.entity.Order;

public interface OrderService {

    /**
     * 创建订单（最简版：只校验课程是否可买，不做重复购买校验）
     *
     * @param userId   当前登录用户（从 token 里来，不由前端传）
     * @param courseId 课程编号
     */
    Order create(Long userId, Long courseId);
}