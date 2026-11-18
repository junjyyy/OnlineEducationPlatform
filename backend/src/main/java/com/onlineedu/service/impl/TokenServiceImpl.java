package com.onlineedu.service.impl;

import com.onlineedu.service.TokenService;
import com.onlineedu.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 令牌黑名单实现（存在 Redis 里）
 * <p>
 * key 格式：jwt:blacklist:{完整token}
 * value：随便写个 "1"，只需要"这个 key 存在"这个事实
 * 过期时间：= 令牌剩余有效期，两者同时消失
 */
@Slf4j
@Service
public class TokenServiceImpl implements TokenService {

    /** Redis key 前缀（和短信的 sms:code: 一样，用前缀把不同类型的 key 分开） */
    private static final String BLACKLIST_PREFIX = "jwt:blacklist:";

    private final StringRedisTemplate redisTemplate;
    private final JwtUtil jwtUtil;

    public TokenServiceImpl(StringRedisTemplate redisTemplate, JwtUtil jwtUtil) {
        this.redisTemplate = redisTemplate;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void logout(String token) {
        try {
            long remaining = jwtUtil.getRemainingMillis(token);

            // 令牌本来就过期了，那它会自动被拒，不用进黑名单
            if (remaining <= 0) {
                return;
            }

            // 写入黑名单，过期时间与令牌剩余有效期对齐
            redisTemplate.opsForValue()
                    .set(BLACKLIST_PREFIX + token, "1", remaining, TimeUnit.MILLISECONDS);

            log.info("令牌已加入黑名单，{} 毫秒后自动清除", remaining);

        } catch (Exception e) {
            // 令牌格式不对 / 签名不对：本来就用不了，忽略即可
            // 退出登录失败不该让用户看到报错，所以这里不抛也异常
            log.warn("退出登录时令牌解析失败：{}", e.getMessage());
        }
    }

    @Override
    public boolean isBlacklisted(String token) {
        // hasKey 返回 Boolean（可能为 null），用 Boolean.TRUE.equals 避免空指针
        return Boolean.TRUE.equals(redisTemplate.hasKey(BLACKLIST_PREFIX + token));
    }
}