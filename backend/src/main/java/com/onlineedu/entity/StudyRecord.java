package com.onlineedu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学习记录：一个人 + 一个课时 唯一一条
 */
@Data
@TableName("study_record")
public class StudyRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long courseId;
    private Long videoId;

    /** 累计观看秒数（只增不减） */
    private Integer watchedSeconds;

    /** 上次播放位置（秒），断点续播用 */
    private Integer lastPosition;

    /** 进度百分比 0-100（只增不减） */
    private Integer progress;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}