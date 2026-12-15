package com.onlineedu.dto;

import com.onlineedu.entity.Course;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理员查看课程列表用的视图对象
 * 在 Course 全部字段（含新加的 auditRemark/auditTime）基础上，
 * 多带两个来自别的表的字段
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AdminCourseVO extends Course {

    /** 授课老师昵称 */
    private String teacherName;

    /** 课程分类名称 */
    private String categoryName;
}