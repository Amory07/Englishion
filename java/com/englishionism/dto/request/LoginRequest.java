package com.englishionism.dto.request;

/**
 * 用户登录请求DTO
 */
public class LoginRequest {
    private String username;    // 用户名
    private String password;    // 密码
    private Boolean rememberMe; // 记住我
    
    // 手动添加getter和setter方法
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public Boolean getRememberMe() {
        return rememberMe;
    }
    
    public void setRememberMe(Boolean rememberMe) {
        this.rememberMe = rememberMe;
    }
}