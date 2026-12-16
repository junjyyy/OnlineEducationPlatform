package com.onlineedu.service;

import com.onlineedu.dto.AdminOrderVO;
import com.onlineedu.dto.PageResult;
import com.onlineedu.entity.Order;

public interface OrderService {

    /**
     * 创建订单（最简版：只校验课程是否可买，不做重复购买校验）
     *
     * @param userId   当前登录用户（从 token 里来，不由前端传）
     * @param courseId 课程编号
     */
    Order create(Long userId, Long courseId);

    /**
     * 模拟支付
     *
     * @param userId  当前登录用户（从 token 来）
     * @param orderId 订单 id
     * @return 支付后的订单
     */
    Order pay(Long userId, Long orderId);

    /** 管理员：分页查询订单，可按状态、关键词筛选 */
    PageResult<AdminOrderVO> pageAdminOrders(long current, long size, Integer status, String keyword);

    /** 管理员：查单个订单详情 */
    AdminOrderVO getAdminOrderDetail(Long id);

    /** 管理员：对已支付订单退款，记录原因和时间，返回更新后的订单详情 */
    AdminOrderVO refundOrder(Long orderId, String refundReason);
}