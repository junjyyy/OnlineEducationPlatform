package com.onlineedu.service.impl;

import com.onlineedu.common.BusinessException;
import com.onlineedu.entity.Course;
import com.onlineedu.entity.Order;
import com.onlineedu.mapper.CourseMapper;
import com.onlineedu.mapper.OrderMapper;
import com.onlineedu.service.OrderService;
import com.onlineedu.util.OrderNoUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final CourseMapper courseMapper;

    @Override
    public Order create(Long userId, Long courseId) {
        // ① 校验课程能不能买
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        if (course.getStatus() == null || course.getStatus() != 1) {
            throw new BusinessException("课程已下架，无法购买");
        }

        // ② 组装订单：金额取下单时的价格快照
        LocalDateTime now = LocalDateTime.now();
        Order order = new Order();
        order.setOrderNo(OrderNoUtil.generate(userId));
        order.setUserId(userId);
        order.setCourseId(course.getId());
        order.setAmount(course.getPrice());          // ← 价格快照
        order.setStatus(Order.STATUS_UNPAID);        // ← 刚下单一律"待支付"
        order.setCreateTime(now);
        order.setUpdateTime(now);

        // ③ 入库
        orderMapper.insert(order);
        log.info("用户 {} 下单成功，订单号 {}，课程 {}，金额 {}",
                userId, order.getOrderNo(), course.getId(), order.getAmount());

        return order;
    }
}