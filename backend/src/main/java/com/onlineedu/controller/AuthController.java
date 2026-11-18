package com.onlineedu.controller;

import com.onlineedu.common.Result;
import com.onlineedu.dto.LoginRequest;
import com.onlineedu.dto.LoginResponse;
import com.onlineedu.dto.RegisterRequest;
import com.onlineedu.dto.SendCodeRequest;
import com.onlineedu.service.SmsService;
import com.onlineedu.service.TokenService;
import com.onlineedu.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器：负责"用户认证模块"的接口（验证码、注册、登录）
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final SmsService smsService;
    private final UserService userService;
    private final TokenService tokenService;

    public AuthController(SmsService smsService,UserService userService,TokenService tokenService) {
        this.smsService = smsService;
        this.userService = userService;
        this.tokenService = tokenService;
    }

    /**
     * 发送短信验证码
     * 访问：POST http://localhost:8080/api/auth/send-code
     * 请求体（JSON）：{ "phone": "13900001111" }
     */
    @PostMapping("/send-code")
    public Result<Void> sendCode(@RequestBody @Valid SendCodeRequest request) {
        smsService.sendCode(request.getPhone());
        return Result.success();
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Valid RegisterRequest request) {
        userService.register(request);
        return Result.success();
    }

    /**
     * 用户登录
     * 访问：POST http://localhost:8080/api/auth/login
     * 请求体：{ "phone": "13800000001", "password": "123456" }
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        return Result.success(userService.login(request));
    }

    /**
     * 退出登录
     * 访问：POST http://localhost:8080/api/auth/logout
     * 请求头：Authorization: Bearer 你的token
     */
    @PostMapping("/logout")
    public Result<Void> logout(
            @RequestHeader(value = "Authorization", required = false) String header) {
        if (header != null && header.startsWith("Bearer ")) {
            tokenService.logout(header.substring(7));
        }
        // 就算没带 token 也返回成功：反正你没登录，也就没什么可退的
        return Result.success();
    }
}