package com.onlineedu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员驳回课程的请求体
 * 驳回必须填写原因（通过接口不需要请求体）
 */
@Data
public class CourseAuditRequest {

    @NotBlank(message = "驳回时必须填写原因")
    @Size(max = 255, message = "审核备注最多 255 个字")
    private String auditRemark;
}