package com.onlineedu.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 老师修改课程的请求体
 * 同样故意不含 teacherId / status / isHot
 * 所有字段都可传可不传：传了才改，不传就不动
 */
@Data
public class CourseUpdateRequest {

    private Long categoryId;

    @Size(max = 100, message = "课程标题最多 100 个字")
    private String title;

    private String cover;

    @DecimalMin(value = "0.00", message = "价格不能为负数")
    private BigDecimal price;

    private String description;
}