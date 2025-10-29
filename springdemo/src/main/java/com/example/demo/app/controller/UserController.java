package com.example.demo.app.controller;

import com.example.demo.app.entity.User;
import com.example.demo.common.ApiResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @GetMapping
    public ApiResponse getAllUsers() {
        // TODO: 实现获取所有用户的逻辑
        return ApiResponse.success("获取成功");
    }
    
    @GetMapping("/{id}")
    public ApiResponse getUserById(@PathVariable Long id) {
        // TODO: 实现根据ID获取用户的逻辑
        return ApiResponse.success("获取成功");
    }
    
    @PostMapping
    public ApiResponse createUser(@RequestBody User user) {
        // TODO: 实现创建用户的逻辑
        return ApiResponse.success("创建成功");
    }
    
    @PutMapping("/{id}")
    public ApiResponse updateUser(@PathVariable Long id, @RequestBody User user) {
        // TODO: 实现更新用户的逻辑
        return ApiResponse.success("更新成功");
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse deleteUser(@PathVariable Long id) {
        // TODO: 实现删除用户的逻辑
        return ApiResponse.success("删除成功");
    }
}