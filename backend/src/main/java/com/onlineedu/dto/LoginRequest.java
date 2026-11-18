package com.onlineedu.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求参数
 */
@Data
public class LoginRequest {

    /** 手机号（登录账号） */
    @NotBlank(message = "手机号不能为空")
    private String phone;

    /** 密码（明文提交，由后端与库里的密文比对） */
    @NotBlank(message = "密码不能为空")
    private String password;
}