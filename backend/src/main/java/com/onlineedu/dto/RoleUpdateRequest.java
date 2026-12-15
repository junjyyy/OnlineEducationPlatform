package com.onlineedu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 管理员修改用户角色的请求体
 * 注意：只允许 STUDENT / TEACHER，不能把用户改成 ADMIN
 */
@Data
public class RoleUpdateRequest {

    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "^(STUDENT|TEACHER)$",
            message = "角色只能是 STUDENT 或 TEACHER")
    private String role;
}