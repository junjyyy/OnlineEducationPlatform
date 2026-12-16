package com.onlineedu.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 学习数据统计
 */
@Data
public class LearningStatsVO {

    /** 学习记录总数（一个学生学一个课时算一条） */
    private Long studyRecordCount;

    /** 已学完的记录数（progress >= 90） */
    private Long finishedRecordCount;

    /** 学习人数（有学习记录的学生去重后的人数） */
    private Long learningStudentCount;

    /** 累计观看秒数 */
    private Long totalWatchedSeconds;

    /** 平均学习进度（0-100，保留 1 位小数） */
    private BigDecimal avgProgress;
}