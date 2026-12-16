package com.onlineedu.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 营收趋势的一天：某一天支付成功的订单数和营收
 */
@Data
public class RevenueTrendVO {

    /** 日期，例如 2026-12-16 */
    private LocalDate date;

    /** 当天支付成功的订单数，没有就是 0 */
    private Long orderCount;

    /** 当天营收（当天已支付订单金额之和），没有就是 0 */
    private BigDecimal amount;
}