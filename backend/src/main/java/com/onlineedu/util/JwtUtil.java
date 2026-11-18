package com.onlineedu.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类：负责"签发令牌"和"解析令牌"
 * <p>
 * 令牌里放三样东西：用户 id（subject）、角色（role）、过期时间（expiration）
 */
@Component
public class JwtUtil {

    /** 签名密钥：服务器私有，前端拿不到，所以伪造的令牌签名一定对不上 */
    private final SecretKey key;

    /** 有效期（毫秒） */
    private final long expireMillis;

    public JwtUtil(@Value("${jwt.secret}") String secret,
                   @Value("${jwt.expire-hours}") long expireHours) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireMillis = expireHours * 60 * 60 * 1000;
    }

    /**
     * 签发令牌
     * @param userId 用户 id
     * @param role   角色（STUDENT / TEACHER / ADMIN）
     */
    public String generateToken(Long userId, String role) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(userId))       // 载荷：用户 id
                .claim("role", role)                   // 载荷：角色
                .issuedAt(now)                         // 签发时间
                .expiration(new Date(now.getTime() + expireMillis))  // 过期时间
                .signWith(key)                         // 用密钥签名
                .compact();                            // 拼成字符串
    }

    /**
     * 解析令牌：验签名 + 验过期
     * 令牌无效/过期/被篡改时，这里会抛异常（JwtException 的各种子类）
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)                       // 用同一个密钥验签
                .build()
                .parseSignedClaims(token)              // 会同时检查过期时间
                .getPayload();
    }

    /**
     * 令牌还剩多少毫秒有效期（已过期返回 0）
     * 退出登录时用它来给 Redis 黑名单设置"同步过期时间"
     */
    public long getRemainingMillis(String token) {
        Claims claims = parseToken(token);
        long remaining = claims.getExpiration().getTime() - System.currentTimeMillis();
        return Math.max(remaining, 0);
    }
}