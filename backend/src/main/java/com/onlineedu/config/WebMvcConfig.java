package com.onlineedu.config;

import com.onlineedu.interceptor.JwtInterceptor;
import com.onlineedu.interceptor.OptionalAuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置：注册拦截器，指定"哪些接口要检查登录"
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;
    private final OptionalAuthInterceptor optionalAuthInterceptor;
    private final FileConfig fileConfig;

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

        //  可选认证（游客可看、登录更佳）
        registry.addInterceptor(optionalAuthInterceptor)
                .addPathPatterns("/api/course/**");
    }

    /**
     * 静态资源映射：让 http://localhost:8080/uploads/xxx.jpg 能找到磁盘上的文件
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(fileConfig.getAccessPrefix() + "**")
                .addResourceLocations("file:" + fileConfig.getUploadDir());
    }
}