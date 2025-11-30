package com.example.demo.auth.dto;

import lombok.Data;

/**
 * 注册请求参数类
 */
@Data
public class RegisterRequest {
    private String username;
    private String password;
}