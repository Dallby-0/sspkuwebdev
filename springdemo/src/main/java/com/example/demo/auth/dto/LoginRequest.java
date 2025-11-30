package com.example.demo.auth.dto;

import lombok.Data;

/**
 * 登录请求参数类
 */
@Data
public class LoginRequest {
    private String username;
    private String password;
}