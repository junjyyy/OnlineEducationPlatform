package com.onlineedu.dto;

import com.onlineedu.entity.Course;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 课程详情视图对象（VO）
 * 在 Course 全部字段的基础上，多带 3 个"来自别的表"的字段
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CourseDetailVO extends Course {

    /** 老师昵称（来自 user 表 nickname） */
    private String teacherName;

    /** 老师头像（来自 user 表 avatar） */
    private String teacherAvatar;

    /** 分类名称（来自 course_category 表 name） */
    private String categoryName;

    /** 是否已下架（true 表示用户买过但课程已下架，前端该显示灰条提示） */
    private boolean offShelf = false;
}