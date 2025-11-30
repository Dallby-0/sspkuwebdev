package com.example.demo.auth.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * 登录响应结果类
 */
@Data
public class LoginResponse {
    private String token;
    private String tokenType = "Bearer";
    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String avatar;
    private Integer status;
    private LocalDateTime lastLoginTime;
    private Set<String> permissions;
}