package com.onlineedu.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 班级学生：买了这门课的学生 + 他的学习情况 + 成绩
 * 注意：这不是"课程"的 VO，而是"某个学生在这门课里的画像"
 */
@Data
public class ClassStudentVO {

    /** 学生编号 */
    private Long studentId;

    private String nickname;

    private String phone;

    private String avatar;

    /** 什么时候买的（订单支付时间） */
    private LocalDateTime payTime;

    /** 这门课一共有几个课时 */
    private Integer totalVideos;

    /** 已经看过的课时数（有一条学习记录就算看过） */
    private Integer studiedCount;

    /** 学完的课时数（进度 >= 90%） */
    private Integer finishedCount;

    /** 平均进度 = 所有课时进度之和 / 课时总数，0-100 */
    private Integer avgProgress;

    /** 累计观看秒数 */
    private Integer watchedSeconds;

    /** 最后一次学习时间，没学过就是 null */
    private LocalDateTime lastStudyTime;

    /** 成绩，没录入就是 null */
    private BigDecimal score;

    /** 评语 */
    private String comment;

    /** 成绩最后修改时间 */
    private LocalDateTime gradeTime;
}