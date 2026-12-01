package com.onlineedu.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 个人资料返回对象
 * 特意不直接返回 User 实体：① 手机号要脱敏 ② 以后实体加字段不会意外泄露
 */
@Data
public class UserProfileVO {

    private Long id;

    /** 脱敏后的手机号，例如 138****0001 */
    private String phone;

    private String nickname;

    private String avatar;

    private String role;

    private LocalDateTime createTime;
}