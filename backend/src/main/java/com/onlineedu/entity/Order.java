package com.onlineedu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程订单实体类：对应数据库表 orders
 */
@Data
@TableName("orders")
public class Order {

    /** 待支付 */
    public static final int STATUS_UNPAID = 0;
    /** 已支付 */
    public static final int STATUS_PAID = 1;
    /** 已取消 */
    public static final int STATUS_CANCELLED = 2;
    /** 已退款 */
    public static final int STATUS_REFUNDED = 3;

    /** 订单编号（主键，数据库自增，只在内部使用） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号（对外展示，唯一） */
    private String orderNo;

    /** 购买用户编号 */
    private Long userId;

    /** 购买的课程编号 */
    private Long courseId;

    /** 成交金额（下单时的价格快照） */
    private BigDecimal amount;

    /** 状态：0待支付 1已支付 2已取消 3已退款 */
    private Integer status;

    /** 支付方式：ALIPAY / MOCK */
    private String payType;

    /** 第三方支付交易号 */
    private String tradeNo;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 退款原因（管理员退款时填写） */
    private String refundReason;

    /** 退款时间 */
    private LocalDateTime refundTime;

    /** 下单时间 */
    private LocalDateTime createTime;

    /** 修改时间 */
    private LocalDateTime updateTime;
}