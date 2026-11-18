package com.onlineedu.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlineedu.common.Result;
import com.onlineedu.common.UserContext;
import com.onlineedu.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * JWT 拦截器：所有需要登录的接口，在进入 Controller 之前先过这一关
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    public JwtInterceptor(JwtUtil jwtUtil, ObjectMapper objectMapper) {
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
    }

    /**
     * Controller 方法执行"之前"调用
     * @return true = 放行，继续进 Controller；false = 拦下，直接返回响应
     */
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // 浏览器跨域预检请求（OPTIONS）不带 token，直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // ① 从请求头取 token。前端约定格式：Authorization: Bearer eyJhbGci...
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            writeUnauthorized(response, "未登录，请先登录");
            return false;
        }

        // ② 去掉"Bearer "这 7 个字符，剩下的才是真正的 token
        String token = header.substring(7);

        try {
            // ③ 解析并校验（签名不对 / 已过期，这里都会抛异常）
            Claims claims = jwtUtil.parseToken(token);

            // ④ 把身份信息存进当前线程，后面的 Controller 就能直接拿到
            UserContext.setUserId(Long.valueOf(claims.getSubject()));
            UserContext.setRole(claims.get("role", String.class));
            return true;

        } catch (Exception e) {
            // token 被篡改、格式不对、已过期，统统到这里
            writeUnauthorized(response, "登录已过期，请重新登录");
            return false;
        }
    }

    /**
     * 请求处理"完成后"调用（无论成功还是失败）
     * 必须清理 ThreadLocal，防止线程池复用导致"上一个用户的身份"残留
     */
    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }

    /** 统一写出 401 响应 */
    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);          // HTTP 401
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(
                objectMapper.writeValueAsString(Result.error(401, message))
        );
    }
}