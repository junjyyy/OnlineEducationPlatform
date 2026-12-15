package com.onlineedu.interceptor;

import com.onlineedu.common.UserContext;
import com.onlineedu.entity.User;
import com.onlineedu.mapper.UserMapper;
import com.onlineedu.service.TokenService;
import com.onlineedu.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 可选认证拦截器：解析到有效 token 就写入 UserContext，解析不到也放行。
 * 用在「游客可看，但登录用户能看到更多」的接口上（如课程详情）。
 */
@Component
@RequiredArgsConstructor
public class OptionalAuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final TokenService tokenService;
    private final UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String header = request.getHeader("Authorization");

        // 没带 token → 当游客，直接放行（和 JwtInterceptor 的区别就在这）
        if (header == null || !header.startsWith("Bearer ")) {
            return true;
        }

        String token = header.substring(7);
        try {
            Claims claims = jwtUtil.parseToken(token);
            // 已注销的 token 也不能算登录，但同样不拦，只当游客
            if (tokenService.isBlacklisted(token)) {
                return true;
            }

            // ★ 和 JwtInterceptor 一样：账号不存在 / 已被禁用 → 当游客
            Long userId = Long.valueOf(claims.getSubject());
            User user = userMapper.selectById(userId);
            if (user == null || user.getStatus() == null || user.getStatus() != 1) {
                return true;
            }

            // ★ 角色也以数据库为准
            UserContext.setUserId(user.getId());
            UserContext.setRole(user.getRole());
        } catch (Exception e) {
            // token 过期/伪造 → 当游客处理，不报错
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        // 和 JwtInterceptor 一样，必须清理，否则 Tomcat 复用线程会串用户
        UserContext.clear();
    }
}