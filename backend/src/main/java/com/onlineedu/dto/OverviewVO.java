package com.onlineedu.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 管理端"统计概览"返回对象（顶部 KPI 卡片）
 */
@Data
public class OverviewVO {

    /** 总用户数 */
    private Long userCount;

    /** 学生数 */
    private Long studentCount;

    /** 教师数 */
    private Long teacherCount;

    /** 课程总数 */
    private Long courseCount;

    /** 已上架课程数 */
    private Long publishedCourseCount;

    /** 待审核课程数 */
    private Long pendingCourseCount;

    /** 已下架 / 被驳回课程数 */
    private Long offlineCourseCount;

    /** 已支付且未退款的订单数 */
    private Long paidOrderCount;

    /** 总营收 = 已支付未退款订单金额之和 */
    private BigDecimal totalRevenue;

    /** 学习记录总数 */
    private Long studyRecordCount;

    /** 已学完（progress >= 90）的记录数 */
    private Long finishedRecordCount;
}