package com.onlineedu.dto;

import com.onlineedu.entity.Course;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 我的课程 VO：课程本身的信息 + 我这一单的信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MyCourseVO extends Course {

    /** 实付金额（来自 orders.amount，可能和 course.price 不同） */
    private BigDecimal paidAmount;

    /** 购买时间（来自 orders.pay_time） */
    private LocalDateTime payTime;
}