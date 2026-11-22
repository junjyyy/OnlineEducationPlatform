package com.onlineedu.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 下单请求参数
 */
@Data
public class CreateOrderRequest {

    /** 要购买的课程编号 */
    @NotNull(message = "课程编号不能为空")
    private Long courseId;
}