package com.example.demo.app.controller;

import com.example.demo.app.entity.User;
import com.example.demo.app.service.UserService;
import com.example.demo.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping
    public ApiResponse getAllUsers() {
        return ApiResponse.success(userService.findAll());
    }
    
    @GetMapping("/{id}")
    public ApiResponse getUserById(@PathVariable Long id) {
        User user = userService.findById(id);
        if (user != null) {
            return ApiResponse.success(user);
        } else {
            return ApiResponse.error(404, "用户不存在");
        }
    }
    
    @PostMapping
    public ApiResponse createUser(@RequestBody User user) {
        boolean result = userService.create(user);
        if (result) {
            return ApiResponse.success("创建成功");
        } else {
            return ApiResponse.error(500, "创建失败");
        }
    }
    
    @PutMapping("/{id}")
    public ApiResponse updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        boolean result = userService.update(user);
        if (result) {
            return ApiResponse.success("更新成功");
        } else {
            return ApiResponse.error(500, "更新失败");
        }
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse deleteUser(@PathVariable Long id) {
        boolean result = userService.delete(id);
        if (result) {
            return ApiResponse.success("删除成功");
        } else {
            return ApiResponse.error(500, "删除失败");
        }
    }
}