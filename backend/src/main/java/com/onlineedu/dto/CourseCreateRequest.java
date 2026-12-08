package com.onlineedu.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 老师创建课程的请求体
 * 注意：故意不含 teacherId / status / isHot —— 这三个字段由后端强制决定
 */
@Data
public class CourseCreateRequest {

    /** 分类 id，必填 */
    @NotNull(message = "请选择课程分类")
    private Long categoryId;

    /** 标题，必填 */
    @NotBlank(message = "课程标题不能为空")
    @Size(max = 100, message = "课程标题最多 100 个字")
    private String title;

    /** 封面地址，可不填 */
    private String cover;

    /** 价格，必填，不能为负 */
    @NotNull(message = "请填写课程价格")
    @DecimalMin(value = "0.00", message = "价格不能为负数")
    private BigDecimal price;

    /** 课程介绍，可不填 */
    private String description;
}