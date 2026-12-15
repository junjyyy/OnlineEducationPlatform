package com.onlineedu.controller;

import com.onlineedu.annotation.RequireRole;
import com.onlineedu.common.Result;
import com.onlineedu.common.UserContext;
import com.onlineedu.dto.RoleUpdateRequest;
import com.onlineedu.entity.User;
import com.onlineedu.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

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

    /** 禁用账号：PUT /api/user/{id}/disable */
    @PutMapping("/{id}/disable")
    public Result<Void> disable(@PathVariable Long id) {
        // 操作人 id 从 token 解析出来，不让前端传
        userService.changeStatus(UserContext.getUserId(), id, false);
        return Result.success();
    }

    /** 启用账号：PUT /api/user/{id}/enable */
    @PutMapping("/{id}/enable")
    public Result<Void> enable(@PathVariable Long id) {
        userService.changeStatus(UserContext.getUserId(), id, true);
        return Result.success();
    }

    /** 修改用户角色：PUT /api/user/{id}/role，请求体 {"role":"TEACHER"} */
    @PutMapping("/{id}/role")
    public Result<Void> changeRole(@PathVariable Long id,
                                   @RequestBody @Valid RoleUpdateRequest request) {
        userService.changeRole(UserContext.getUserId(), id, request.getRole());
        return Result.success();
    }
}