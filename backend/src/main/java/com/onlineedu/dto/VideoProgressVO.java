package com.onlineedu.dto;

import lombok.Data;

/**
 * 单个课时的学习进度（课时信息 + 我的进度）
 */
@Data
public class VideoProgressVO {

    private Long videoId;
    private String title;

    /** 视频总时长（秒） */
    private Integer duration;

    /** 上次播到第几秒（断点续播用） */
    private Integer lastPosition;

    private Integer watchedSeconds;

    /** 进度百分比 0-100 */
    private Integer progress;

    /** 是否学完（progress 达到 90% 就算） */
    private Boolean finished;
}