package com.onlineedu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程成绩：一个学生在一门课里只有一条（数据库 uk_course_student 唯一索引保证）
 */
@Data
@TableName("course_grade")
public class CourseGrade {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long courseId;

    private Long studentId;

    /** 百分制分数 0-100，保留 1 位小数 */
    private BigDecimal score;

    /** 教师评语 */
    private String comment;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}