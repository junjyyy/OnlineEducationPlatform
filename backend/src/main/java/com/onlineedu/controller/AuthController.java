package com.onlineedu.controller;

import com.onlineedu.common.Result;
import com.onlineedu.dto.LoginRequest;
import com.onlineedu.dto.LoginResponse;
import com.onlineedu.dto.RegisterRequest;
import com.onlineedu.dto.SendCodeRequest;
import com.onlineedu.service.SmsService;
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

    public AuthController(SmsService smsService,UserService userService) {
        this.smsService = smsService;
        this.userService = userService;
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
}