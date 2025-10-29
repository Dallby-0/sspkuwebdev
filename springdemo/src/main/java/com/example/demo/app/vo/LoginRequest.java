package com.example.demo.app.vo;

import lombok.Data;

/**
 * 登录请求参数类
 */
@Data
public class LoginRequest {
    private String username;
    private String password;
}