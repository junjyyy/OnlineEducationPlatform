package com.onlineedu.service;

/**
 * 令牌管理：负责"退出登录时把令牌拉黑"
 */
public interface TokenService {

    /** 退出登录：把令牌加入黑名单，直到它自然过期为止 */
    void logout(String token);

    /** 判断令牌是否已被拉黑 */
    boolean isBlacklisted(String token);
}