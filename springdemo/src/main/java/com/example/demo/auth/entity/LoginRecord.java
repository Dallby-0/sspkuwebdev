package com.example.demo.auth.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRecord {
    private Long id;
    private Long userId;
    private LocalDateTime loginTime;
    private String loginIp;
    private String userAgent;
    private Integer status;
    private String message;
}