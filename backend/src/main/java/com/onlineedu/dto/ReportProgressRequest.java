package com.onlineedu.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 上报学习进度
 */
@Data
public class ReportProgressRequest {

    @NotNull(message = "课时编号不能为空")
    private Long videoId;

    /** 这次播放结束时的位置（秒） */
    @NotNull(message = "播放位置不能为空")
    @Min(value = 0, message = "播放位置不能为负数")
    private Integer lastPosition;

    /** 累计观看秒数（前端自己累加后上报） */
    @NotNull(message = "观看时长不能为空")
    @Min(value = 0, message = "观看时长不能为负数")
    private Integer watchedSeconds;
}