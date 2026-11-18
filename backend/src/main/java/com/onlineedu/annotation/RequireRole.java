package com.onlineedu.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 角色权限注解
 * <p>
 * 贴在哪里：类上（整个 Controller 都适用）或方法上（只对这个接口适用）
 * 例：@RequireRole("ADMIN")              只允许管理员
 *     @RequireRole({"TEACHER", "ADMIN"}) 教师和管理员都行
 * <p>
 * 不贴这个注解 = 只要求登录，不限制角色
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {

    /** 允许访问的角色，可以写多个 */
    String[] value();
}