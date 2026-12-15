package com.onlineedu.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员新增/修改分类的请求体
 * 名字、排序号都必须填
 */
@Data
public class CategoryRequest {

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称最多 50 个字")
    private String name;

    @NotNull(message = "排序号不能为空")
    @Min(value = 0, message = "排序号不能小于 0")
    @Max(value = 9999, message = "排序号不能超过 9999")
    private Integer sort;
}