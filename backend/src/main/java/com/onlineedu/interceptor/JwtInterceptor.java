package com.onlineedu.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlineedu.annotation.RequireRole;
import com.onlineedu.common.Result;
import com.onlineedu.common.UserContext;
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
 * JWT 拦截器：两件事
 * 1. 验 token（有没有登录）→ 不通过 401
 * 2. 看接口上的 @RequireRole（有没有权限）→ 不通过 403
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;
    private final TokenService tokenService;

    public JwtInterceptor(JwtUtil jwtUtil, ObjectMapper objectMapper,TokenService tokenService) {
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
        this.tokenService = tokenService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // 跨域预检请求不带 token，直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // ① handler 必须是"处理接口方法的对象"才继续。
        //    访问静态资源（图片、js）时 handler 不是 HandlerMethod，直接放行。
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
        try {
            Claims claims = jwtUtil.parseToken(token);

            // ：签名是真的，但可能已经"退出登录"了
            if (tokenService.isBlacklisted(token)) {
                writeError(response, 401, "登录已失效，请重新登录");
                return false;
            }

            UserContext.setUserId(Long.valueOf(claims.getSubject()));
            UserContext.setRole(claims.get("role", String.class));
        } catch (Exception e) {
            writeError(response, 401, "登录已过期，请重新登录");
            return false;
        }

        // ③ ---------- 第二关：验角色 ----------
        // 先找方法上的注解，没有就再找类上的（就近原则：方法优先）
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }

        // 压根没贴注解 → 只要求登录，不限制角色，放行
        if (requireRole == null) {
            return true;
        }

        // 比对：当前用户角色在允许列表里吗？
        String currentRole = UserContext.getRole();
        boolean allowed = Arrays.asList(requireRole.value()).contains(currentRole);
        if (!allowed) {
            writeError(response, 403, "无权限访问");
            return false;
        }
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