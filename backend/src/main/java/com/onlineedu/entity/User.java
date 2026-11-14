package com.onlineedu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;

/**
 * 用户实体类：对应数据库表 user
 * 学生、教师、管理员三种角色都存在这张表里，靠 role 字段区分
 */
@Data
@TableName("user")
public class User {

    /** 用户编号（主键，数据库自增） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 手机号（登录账号） */
    private String phone;

    @JsonIgnore
    /** 密码（加密后存储） */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 头像图片地址 */
    private String avatar;

    /** 角色：STUDENT 学生 / TEACHER 教师 / ADMIN 管理员 */
    private String role;

    /** 账号状态：1 正常 / 0 禁用 */
    private Integer status;

    /** 注册时间 */
    private LocalDateTime createTime;

    /** 修改时间 */
    private LocalDateTime updateTime;
}