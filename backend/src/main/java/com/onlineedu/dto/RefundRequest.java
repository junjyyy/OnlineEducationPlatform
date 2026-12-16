package com.onlineedu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员退款请求体：必须填写退款原因
 */
@Data
public class RefundRequest {

    @NotBlank(message = "退款原因不能为空")
    @Size(max = 255, message = "退款原因最多 255 个字")
    private String refundReason;
}