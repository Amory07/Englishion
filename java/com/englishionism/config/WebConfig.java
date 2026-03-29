package com.englishionism.config;

import com.englishionism.interceptor.AdminLoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private AdminLoginInterceptor adminLoginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册管理员登录拦截器，拦截所有以/admin开头的请求
        registry.addInterceptor(adminLoginInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/login"); // 排除登录页面
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源访问路径，确保能正确处理上下文路径
        registry.addResourceHandler("/resources/**")
                .addResourceLocations("/resources/");
        // 添加对根路径静态资源的支持
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/");
    }
}