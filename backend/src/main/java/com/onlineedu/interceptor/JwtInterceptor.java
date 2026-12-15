package com.onlineedu.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlineedu.annotation.RequireRole;
import com.onlineedu.common.Result;
import com.onlineedu.common.UserContext;
import com.onlineedu.entity.User;
import com.onlineedu.mapper.UserMapper;
import com.onlineedu.service.TokenService;
import com.onlineedu.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Arrays;

/**
 * JWT 拦截器：三件事
 * 1. 验 token（签名 / 黑名单）并确认账号还在、没被禁用 → 不通过 401
 * 2. 看接口上的 @RequireRole（有没有权限）→ 不通过 403
 * 3. 通过后把用户 id 和【数据库里的最新角色】放进 UserContext
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;
    private final TokenService tokenService;
    private final UserMapper userMapper;

    public JwtInterceptor(JwtUtil jwtUtil, ObjectMapper objectMapper,
                          TokenService tokenService, UserMapper userMapper) {
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
        this.tokenService = tokenService;
        this.userMapper = userMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // 跨域预检请求不带 token，直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // ① 静态资源等不是 HandlerMethod，直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        HandlerMethod handlerMethod = (HandlerMethod) handler;

        // ② ---------- 第一关：验 token ----------
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            writeError(response, 401, "未登录，请先登录");
            return false;
        }
        String token = header.substring(7);

        Claims claims;
        try {
            claims = jwtUtil.parseToken(token);
        } catch (Exception e) {
            writeError(response, 401, "登录已过期，请重新登录");
            return false;
        }

        // 签名是真的，但可能已经退出登录
        if (tokenService.isBlacklisted(token)) {
            writeError(response, 401, "登录已失效，请重新登录");
            return false;
        }

        // ★ 新增：每次请求回数据库确认账号还在、没被禁用
        Long userId = Long.valueOf(claims.getSubject());
        User user = userMapper.selectById(userId);
        if (user == null) {
            writeError(response, 401, "登录已失效，请重新登录");
            return false;
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            writeError(response, 401, "账号已被禁用，请联系管理员");
            return false;
        }

        // ★ 角色以数据库为准，不信任 token 里签发时的旧角色
        String currentRole = user.getRole();

        // ③ ---------- 第二关：验角色 ----------
        // 先找方法上的注解，没有就再找类上的（方法优先）
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }

        if (requireRole != null) {
            boolean allowed = Arrays.asList(requireRole.value()).contains(currentRole);
            if (!allowed) {
                writeError(response, 403, "无权限访问");
                return false;
            }
        }

        // ④ 全部检查通过，才把身份放进本次请求的上下文
        UserContext.setUserId(userId);
        UserContext.setRole(currentRole);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }

    /** 统一写出错误响应（401 未登录 / 403 无权限共用） */
    private void writeError(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(
                objectMapper.writeValueAsString(Result.error(code, message))
        );
    }
}