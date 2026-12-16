package com.onlineedu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlineedu.common.BusinessException;
import com.onlineedu.dto.AdminOrderVO;
import com.onlineedu.dto.PageResult;
import com.onlineedu.entity.Course;
import com.onlineedu.entity.Order;
import com.onlineedu.mapper.CourseMapper;
import com.onlineedu.mapper.OrderMapper;
import com.onlineedu.service.OrderService;
import com.onlineedu.util.OrderNoUtil;
import com.onlineedu.util.PhoneUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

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
            existing.setUpdateTime(now);

            // ★ 用 UpdateWrapper 显式 set(null)：updateById 会跳过 null 字段，
            //   上一轮的支付信息、退款原因/时间就会残留到新订单上
            orderMapper.update(null,
                    new LambdaUpdateWrapper<Order>()
                            .eq(Order::getId, existing.getId())
                            .set(Order::getOrderNo, existing.getOrderNo())
                            .set(Order::getAmount, existing.getAmount())
                            .set(Order::getStatus, Order.STATUS_UNPAID)
                            .set(Order::getPayType, null)
                            .set(Order::getTradeNo, null)
                            .set(Order::getPayTime, null)
                            .set(Order::getRefundReason, null)
                            .set(Order::getRefundTime, null)
                            .set(Order::getUpdateTime, now));
            log.info("用户 {} 重新下单，复用订单行 id={}，新订单号 {}",
                    userId, existing.getId(), existing.getOrderNo());
            // 重新查一次，返回干净的新订单（内存里的 existing 还是旧支付信息）
            return orderMapper.selectById(existing.getId());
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

    @Override
    public Order pay(Long userId, Long orderId) {
        // ① 防御性校验
        if (userId == null) {
            throw new BusinessException("请先登录");
        }
        if (orderId == null || orderId <= 0) {
            throw new BusinessException("订单不存在");
        }

        // ② 订单必须存在
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // ③ 订单必须属于当前用户（防水平越权）
        //    提示语故意与"不存在"一致，避免泄露订单是否存在
        if (!order.getUserId().equals(userId)) {
            log.warn("越权支付尝试：用户 {} 试图支付订单 {}（实际属于用户 {}）",
                    userId, orderId, order.getUserId());
            throw new BusinessException("订单不存在");
        }

        // ④ 只有"待支付"才能付
        if (order.getStatus() == Order.STATUS_PAID) {
            throw new BusinessException("该订单已支付，无需重复支付");
        }
        if (order.getStatus() != Order.STATUS_UNPAID) {
            throw new BusinessException("订单状态异常，无法支付");
        }

        // ⑤ 条件更新：WHERE 里带上 status = 0
        //    即使两个请求同时到达，数据库只会让其中一个更新成功
        LocalDateTime now = LocalDateTime.now();
        Order patch = new Order();
        patch.setStatus(Order.STATUS_PAID);
        patch.setPayType("MOCK");
        // 模拟的第三方交易号：MOCK + 毫秒时间戳
        patch.setTradeNo("MOCK" + System.currentTimeMillis());
        patch.setPayTime(now);
        patch.setUpdateTime(now);

        int rows = orderMapper.update(patch, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, orderId)
                .eq(Order::getStatus, Order.STATUS_UNPAID));

        if (rows == 0) {
            // 走到这里说明：第②步查到是待支付，但更新时已经不是了
            // 唯一可能：另一个请求在这一瞬间抢先支付了
            log.warn("并发支付被拦截：订单 {} 状态已被其他请求修改", orderId);
            throw new BusinessException("订单状态已变化，请刷新后重试");
        }

        // ⑥ 重新查一次，返回最新数据（patch 对象里只有改动过的字段，不能直接返回）
        Order paid = orderMapper.selectById(orderId);
        log.info("用户 {} 支付成功，订单号 {}，金额 {}，方式 MOCK",
                userId, paid.getOrderNo(), paid.getAmount());
        return paid;
    }

    @Override
    public PageResult<AdminOrderVO> pageAdminOrders(long current, long size,
                                                    Integer status, String keyword) {
        long safeCurrent = Math.max(current, 1);
        long safeSize = Math.min(Math.max(size, 1), 50);
        // 空串/全空格视为"没搜"；有内容就 trim 后传给 SQL
        String kw = StringUtils.hasText(keyword) ? keyword.trim() : null;

        Page<AdminOrderVO> page = new Page<>(safeCurrent, safeSize);
        orderMapper.selectAdminOrderPage(page, status, kw);

        // 学员手机号脱敏：管理端也只显示 138****0001
        for (AdminOrderVO vo : page.getRecords()) {
            vo.setStudentPhone(PhoneUtil.mask(vo.getStudentPhone()));
        }
        return PageResult.of(page);
    }

    @Override
    public AdminOrderVO getAdminOrderDetail(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("订单不存在");
        }
        AdminOrderVO vo = orderMapper.selectAdminOrderById(id);
        if (vo == null) {
            throw new BusinessException("订单不存在");
        }
        vo.setStudentPhone(PhoneUtil.mask(vo.getStudentPhone()));
        return vo;
    }

    @Override
    public AdminOrderVO refundOrder(Long orderId, String refundReason) {
        // ① 参数兜底校验
        if (orderId == null || orderId <= 0) {
            throw new BusinessException("订单不存在");
        }
        if (!StringUtils.hasText(refundReason)) {
            throw new BusinessException("退款原因不能为空");
        }
        String reason = refundReason.trim();
        if (reason.length() > 255) {
            throw new BusinessException("退款原因最多 255 个字");
        }

        // ② 订单必须存在
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // ③ 状态校验：只有“已支付”能退款
        if (order.getStatus() == Order.STATUS_REFUNDED) {
            throw new BusinessException("该订单已退款，请勿重复操作");
        }
        if (order.getStatus() != Order.STATUS_PAID) {
            throw new BusinessException("只有已支付的订单才能退款");
        }

        // ④ 条件更新：WHERE 里带 status=1，并发下只有一个管理员能退成功
        //    不改 amount / trade_no / pay_time：它们是支付历史，必须保留
        LocalDateTime now = LocalDateTime.now();
        int rows = orderMapper.update(null,
                new LambdaUpdateWrapper<Order>()
                        .eq(Order::getId, orderId)
                        .eq(Order::getStatus, Order.STATUS_PAID)
                        .set(Order::getStatus, Order.STATUS_REFUNDED)
                        .set(Order::getRefundReason, reason)
                        .set(Order::getRefundTime, now)
                        .set(Order::getUpdateTime, now));
        if (rows == 0) {
            // 查到是已支付、更新时却不是了：另一个请求抢先改了状态
            log.warn("退款并发冲突：订单 {}", orderId);
            throw new BusinessException("订单状态已变化，请刷新后重试");
        }

        log.info("管理员退款成功：订单 {}，金额 {}，原因 {}", orderId, order.getAmount(), reason);
        // ⑤ 复用详情查询返回（手机号已脱敏、带学员/课程/老师信息）
        return getAdminOrderDetail(orderId);
    }
}