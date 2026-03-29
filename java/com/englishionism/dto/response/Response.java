package com.englishionism.dto.response;

/**
 * 通用响应DTO
 */
public class Response<T> {
    private Integer code;    // 状态码：200成功，其他失败
    private String message;  // 响应消息
    private T data;          // 响应数据
    private Long timestamp;  // 时间戳

    public Response() {
        this.timestamp = System.currentTimeMillis();
    }

    // 手动添加getter和setter方法
    public Integer getCode() {
        return code;
    }
    
    public void setCode(Integer code) {
        this.code = code;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public T getData() {
        return data;
    }
    
    public void setData(T data) {
        this.data = data;
    }
    
    public Long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * 成功响应
     */
    public static <T> Response<T> success(T data) {
        Response<T> response = new Response<>();
        response.setCode(200);
        response.setMessage("success");
        response.setData(data);
        return response;
    }

    /**
     * 失败响应
     */
    public static <T> Response<T> fail(Integer code, String message) {
        Response<T> response = new Response<>();
        response.setCode(code);
        response.setMessage(message);
        return response;
    }
}