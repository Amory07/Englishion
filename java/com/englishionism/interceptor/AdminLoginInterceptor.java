package com.englishionism.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * 管理员登录拦截器
 * 用于拦截管理员后台访问，确保只有登录后的管理员才能访问后台页面
 */
@Component
public class AdminLoginInterceptor implements HandlerInterceptor {

    /**
     * 请求处理前进行拦截
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        // 获取当前请求的URI
        String uri = request.getRequestURI();
        
        // 考虑应用上下文路径的完整URI判断
        // 如果是登录页面或登录处理请求，则放行
        if (uri.contains("/admin/login") || uri.contains("/admin/logout")) {
            return true;
        }
        
        // 获取session
        HttpSession session = request.getSession(false);
        
        // 判断session中是否有管理员信息
        if (session != null && session.getAttribute("user") != null) {
            // 已登录，放行
            return true;
        }
        
        // 未登录，重定向到登录页面，使用request.getContextPath()获取应用上下文路径
        response.sendRedirect(request.getContextPath() + "/admin/login");
        return false;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler, ModelAndView modelAndView) throws Exception {
        // 请求处理后进行拦截（视图渲染前）
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) throws Exception {
        // 请求完成后进行拦截（视图渲染后）
    }
}