package com.onlineedu.config;

import com.onlineedu.interceptor.JwtInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置：注册拦截器，指定"哪些接口要检查登录"
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;

    public WebMvcConfig(JwtInterceptor jwtInterceptor) {
        this.jwtInterceptor = jwtInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                // 拦截：所有 /api 开头的接口
                .addPathPatterns("/api/**")
                // 放行：这些接口本来就不需要登录
                .excludePathPatterns(
                        "/api/auth/**",   // 发验证码、注册、登录
                        "/api/category/**", // 分类，游客可看
                        "/api/course/**",
                        "/api/banner/**", // 课程列表/详情，游客可看
                        "/hello"
                );
    }
}