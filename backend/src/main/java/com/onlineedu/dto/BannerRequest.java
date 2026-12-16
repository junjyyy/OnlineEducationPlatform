package com.onlineedu.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员新增/修改 Banner 的请求体
 * 注意：不含 status —— 启用/停用走单独的接口
 */
@Data
public class BannerRequest {

    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题最多 100 个字")
    private String title;

    @NotBlank(message = "请上传或填写图片地址")
    @Size(max = 500, message = "图片地址太长")
    private String imageUrl;

    @Size(max = 500, message = "跳转地址太长")
    private String linkUrl;

    @NotNull(message = "排序号不能为空")
    @Min(value = 0, message = "排序号不能小于 0")
    @Max(value = 9999, message = "排序号不能超过 9999")
    private Integer sort;
}