package com.onlineedu.controller;

import com.onlineedu.annotation.RequireRole;
import com.onlineedu.common.Result;
import com.onlineedu.entity.User;
import com.onlineedu.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户控制器（管理员端"用户管理"相关接口）
 * 整个类都要求 ADMIN 角色
 */
@RequireRole("ADMIN")
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 查询所有用户
     * 访问：GET http://localhost:8080/api/user/list
     */
    @GetMapping("/list")
    public Result<List<User>> list() {
        return Result.success(userService.listAll());
    }
}