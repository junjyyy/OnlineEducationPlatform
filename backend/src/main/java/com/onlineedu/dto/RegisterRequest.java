package com.onlineedu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 注册请求参数
 * <p>
 * 专门用来接收前端提交的注册数据。
 * 注意：这里只包含"允许前端填写"的字段，
 * role（角色）、status（状态）等由后端代码决定，前端无权指定。
 */
@Data
public class RegisterRequest {

    /** 手机号 */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /** 短信验证码 */
    @NotBlank(message = "验证码不能为空")
    private String code;

    /** 密码 */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在 6~20 位之间")
    private String password;

    /** 昵称（可选，不填由后端生成默认昵称） */
    private String nickname;
}