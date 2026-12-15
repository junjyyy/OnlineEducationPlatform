package com.onlineedu.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员审核教师申请的请求体
 * 通过时 auditRemark 可不填；驳回时必须填原因（在 Service 里校验）
 */
@Data
public class TeacherAuditRequest {

    @Size(max = 255, message = "审核备注最多 255 个字")
    private String auditRemark;
}