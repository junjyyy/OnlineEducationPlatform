package com.onlineedu.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 教师录入/修改成绩的请求体
 * 注意：没有 teacherId —— 打分的人由 token 决定；courseId、studentId 在 URL 里
 */
@Data
public class GradeRequest {

    @NotNull(message = "成绩不能为空")
    @DecimalMin(value = "0.0", message = "成绩不能低于 0 分")
    @DecimalMax(value = "100.0", message = "成绩不能超过 100 分")
    private BigDecimal score;

    @Size(max = 255, message = "评语最多 255 个字")
    private String comment;
}