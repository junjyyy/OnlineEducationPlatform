package com.onlineedu.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 老师新增/修改课时的请求体
 * 注意：故意不含 id、courseId —— courseId 在 URL 里，id 由数据库生成
 */
@Data
public class CourseVideoRequest {

    @NotBlank(message = "课时名称不能为空")
    @Size(max = 100, message = "课时名称最多 100 个字")
    private String title;

    @NotBlank(message = "请填写视频地址")
    @Size(max = 500, message = "视频地址太长")
    private String videoUrl;

    @NotNull(message = "请填写视频时长")
    @Min(value = 1, message = "视频时长至少 1 秒")
    @Max(value = 86400, message = "视频时长不能超过 24 小时")
    private Integer duration;

    /** 排序号，不填则自动排到最后 */
    private Integer sort;
}