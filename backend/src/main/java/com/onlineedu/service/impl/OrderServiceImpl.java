package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlineedu.common.BusinessException;
import com.onlineedu.entity.Course;
import com.onlineedu.entity.Order;
import com.onlineedu.mapper.CourseMapper;
import com.onlineedu.mapper.OrderMapper;
import com.onlineedu.service.OrderService;
import com.onlineedu.util.OrderNoUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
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
        // ⓪ 防御性校验：正常情况拦截器已保证 userId 有值，这里兜个底
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        // ① 课程必须存在且已上架
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        if (course.getStatus() == null || course.getStatus() != 1) {
            throw new BusinessException("课程已下架，无法购买");
        }

        // ② 查已有订单（唯一索引保证最多只有一条）
        Order existing = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(Order::getCourseId, courseId));

        LocalDateTime now = LocalDateTime.now();

        if (existing != null) {
            // 情况一：已支付 → 不能再买
            if (existing.getStatus() == Order.STATUS_PAID) {
                throw new BusinessException("您已购买过该课程，请到「我的课程」中查看");
            }

            // 情况二：有待支付订单 → 直接把这条还给前端，让它去付款
            //         （不新建订单，避免用户连点产生多条待支付单）
            if (existing.getStatus() == Order.STATUS_UNPAID) {
                log.info("用户 {} 重复下单，返回已有待支付订单 {}", userId, existing.getOrderNo());
                return existing;
            }

            // 情况三：已取消 / 已退款 → 复用这一行，重新开单
            //         （订单号要重新生成，因为旧单号已经作废）
            existing.setOrderNo(OrderNoUtil.generate(userId));
            existing.setAmount(course.getPrice());        // 重新快照当前价格
            existing.setStatus(Order.STATUS_UNPAID);
            existing.setPayType(null);
            existing.setTradeNo(null);
            existing.setPayTime(null);
            existing.setUpdateTime(now);
            orderMapper.updateById(existing);
            log.info("用户 {} 重新下单，复用订单行 id={}，新订单号 {}",
                    userId, existing.getId(), existing.getOrderNo());
            return existing;
        }

        // ③ 全新订单
        Order order = new Order();
        order.setOrderNo(OrderNoUtil.generate(userId));
        order.setUserId(userId);
        order.setCourseId(course.getId());
        order.setAmount(course.getPrice());          // ← 价格快照
        order.setStatus(Order.STATUS_UNPAID);        // ← 刚下单一律"待支付"
        order.setCreateTime(now);
        order.setUpdateTime(now);

        try {
            orderMapper.insert(order);
        } catch (DuplicateKeyException e) {
            // 并发场景：另一个请求在"查询"和"插入"之间抢先插入了
            // 唯一索引在这里救了我们，多出来的数据被数据库拒绝了
            log.warn("并发重复下单被唯一索引拦截，用户 {} 课程 {}", userId, courseId);
            throw new BusinessException("下单请求过多，请稍后重试");
        }

        log.info("用户 {} 下单成功，订单号 {}，课程 {}，金额 {}",
                userId, order.getOrderNo(), course.getId(), order.getAmount());

        return order;
    }
}