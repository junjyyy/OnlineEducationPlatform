package com.onlineedu.dto;

import com.onlineedu.entity.Order;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理员查看订单列表/详情用的视图对象
 * 在 Order 全部字段的基础上，多带学员、课程、老师相关信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AdminOrderVO extends Order {

    /** 学员昵称 */
    private String studentName;

    /** 学员手机号（Service 返回前脱敏） */
    private String studentPhone;

    /** 课程标题 */
    private String courseTitle;

    /** 授课老师昵称 */
    private String teacherName;

    /** 课程当前状态：0待审核 1已上架 2已下架（历史订单里的课程以后可能被下架） */
    private Integer courseStatus;
}