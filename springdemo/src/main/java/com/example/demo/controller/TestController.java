package com.example.demo.controller;

import com.example.demo.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class TestController {
    
    /**
     * 测试接口 - 基础响应
     */
    @GetMapping("/ping")
    public ApiResponse<String> ping() {
        return ApiResponse.success("pong");
    }
    
    /**
     * 测试接口 - 带数据响应
     */
    @GetMapping("/info")
    public ApiResponse<Map<String, Object>> getInfo() {
        Map<String, Object> data = new HashMap<>();
        data.put("application", "Spring Boot Demo");
        data.put("version", "1.0.0");
        data.put("status", "running");
        data.put("timestamp", System.currentTimeMillis());
        
        return ApiResponse.success(data);
    }
    
    /**
     * 测试接口 - 模拟错误
     */
    @GetMapping("/error")
    public ApiResponse<String> testError() {
        return ApiResponse.error(400, "这是一个测试错误响应");
    }
}