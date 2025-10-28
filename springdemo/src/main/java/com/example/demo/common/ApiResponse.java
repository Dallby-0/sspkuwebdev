package com.example.demo.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private int code;
    private String message;
    private T data;
    private long timestamp;

    public ApiResponse(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = Instant.now().toEpochMilli();
    }

    // 原有方法保持不变，确保兼容性
    public static <T> ApiResponse<T> ok(T data) { 
        return new ApiResponse<>(0, "OK", data); 
    }
    
    public static <T> ApiResponse<T> ok() { 
        return new ApiResponse<>(0, "OK", null); 
    }
    
    public static <T> ApiResponse<T> fail(int code, String message) { 
        return new ApiResponse<>(code, message, null); 
    }
    
    // 添加新的便捷方法
    
    /**
     * 成功响应（HTTP标准状态码200）
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(200, "success", data);
    }
    
    /**
     * 成功响应（不带数据）
     */
    public static ApiResponse<String> success() {
        return new ApiResponse<>(200, "success", null);
    }
    
    /**
     * 错误响应
     */
    public static ApiResponse<String> error(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }
    
    /**
     * 错误响应（默认错误码）
     */
    public static ApiResponse<String> error(String message) {
        return new ApiResponse<>(400, message, null);
    }
}