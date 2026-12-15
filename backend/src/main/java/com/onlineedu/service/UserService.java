package com.onlineedu.service;

import com.onlineedu.dto.LoginRequest;
import com.onlineedu.dto.LoginResponse;
import com.onlineedu.dto.RegisterRequest;
import com.onlineedu.entity.User;

import java.util.List;

/**
 * 用户业务接口
 */
public interface UserService {

    /** 查询所有用户（管理员端"用户管理"功能用） */
    List<User> listAll();

    /**
     * 用户注册：校验验证码 → 查手机号是否已注册 → 加密密码 → 写入 user 表
     * @param request 前端提交的注册参数（手机号、验证码、密码、昵称）
     */
    void register(RegisterRequest request);

    /**
     * 用户登录：查手机号 → 验密码 → 查状态 → 签发 token
     * @return 登录结果（含 token）
     */
    LoginResponse login(LoginRequest request);

    /**
     * 修改账号状态（管理员专用）
     * @param operatorId 当前登录的管理员的 id（从 token 取，不从前端参数取）
     * @param userId     要操作的目标用户 id
     * @param enabled    true 启用 / false 禁用
     */
    void changeStatus(Long operatorId, Long userId, boolean enabled);

    /**
     * 修改用户角色（管理员专用，只允许 STUDENT / TEACHER）
     * @param operatorId 当前登录的管理员 id（从 token 取，不从前端参数取）
     * @param userId     要修改的目标用户 id
     * @param role       新角色：STUDENT 或 TEACHER
     */
    void changeRole(Long operatorId, Long userId, String role);
}