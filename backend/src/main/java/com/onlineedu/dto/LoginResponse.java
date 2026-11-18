package com.onlineedu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录成功后返回给前端的数据
 */
@Data
@AllArgsConstructor
public class LoginResponse {

    /** JWT 令牌，前端要保存起来，后续每个请求都带上 */
    private String token;

    /** 用户 id */
    private Long userId;

    /** 昵称 */
    private String nickname;

    /** 角色：前端据此显示学生端/教师端/管理员端界面 */
    private String role;

    /** 头像 */
    private String avatar;
}