package com.englishionism.controller;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request) {
        // 获取错误状态码
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        
        if (status != null) {
            Integer statusCode = Integer.valueOf(status.toString());
            
            // 根据不同的状态码返回不同的错误页面
            if (statusCode == 404) {
                return "error/404";
            } else if (statusCode == 500) {
                // 记录错误信息用于调试
                Exception exception = (Exception) request.getAttribute(RequestDispatcher.ERROR_EXCEPTION);
                if (exception != null) {
                    System.err.println("500错误: " + exception.getMessage());
                    exception.printStackTrace();
                }
                return "error/500";
            }
        }
        return "error/error";
    }
}