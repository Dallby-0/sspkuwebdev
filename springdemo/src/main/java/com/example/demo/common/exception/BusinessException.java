package com.example.demo.common.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    
    private final int code;
    
    /**
     * 构造函数
     * @param code 错误码
     * @param message 错误信息
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
    
    /**
     * 构造函数，使用默认错误码
     * @param message 错误信息
     */
    public BusinessException(String message) {
        super(message);
        this.code = 400;
    }
    
    /**
     * 快速创建业务异常的静态方法
     */
    public static BusinessException of(String message) {
        return new BusinessException(message);
    }
    
    /**
     * 快速创建带错误码的业务异常的静态方法
     */
    public static BusinessException of(int code, String message) {
        return new BusinessException(code, message);
    }
}