package com.example.demo.app.controller;

import com.example.demo.app.entity.User;
import com.example.demo.app.service.UserService;
import com.example.demo.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping
    public ApiResponse getAllUsers() {
        List<User> users = userService.findAll();
        return ApiResponse.success(users);
    }
    
    @GetMapping("/{id}")
    public ApiResponse getUserById(@PathVariable Long id) {
        User user = userService.findById(id);
        if (user == null) {
            return ApiResponse.fail(404, "用户不存在");
        }
        return ApiResponse.success(user);
    }
    
    @PostMapping
    public ApiResponse createUser(@RequestBody User user) {
        boolean result = userService.create(user);
        if (result) {
            return ApiResponse.success("创建成功");
        }
        return ApiResponse.fail(500, "创建失败");
    }
    
    @PutMapping("/{id}")
    public ApiResponse updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        boolean result = userService.update(user);
        if (result) {
            return ApiResponse.success("更新成功");
        }
        return ApiResponse.fail(500, "更新失败");
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse deleteUser(@PathVariable Long id) {
        boolean result = userService.delete(id);
        if (result) {
            return ApiResponse.success("删除成功");
        }
        return ApiResponse.fail(500, "删除失败");
    }
    
    /**
     * 锁定用户
     */
    @PutMapping("/{id}/lock")
    public ApiResponse lockUser(@PathVariable Long id) {
        User user = userService.findById(id);
        if (user == null) {
            return ApiResponse.fail(404, "用户不存在");
        }
        
        user.setStatus(0); // 设置用户状态为锁定
        boolean result = userService.update(user);
        
        if (result) {
            return ApiResponse.success("用户已锁定");
        }
        return ApiResponse.fail(500, "锁定失败");
    }
    
    /**
     * 解锁用户
     */
    @PutMapping("/{id}/unlock")
    public ApiResponse unlockUser(@PathVariable Long id) {
        User user = userService.findById(id);
        if (user == null) {
            return ApiResponse.fail(404, "用户不存在");
        }
        
        user.setStatus(1); // 设置用户状态为正常
        user.setLoginAttempts(0); // 重置登录失败次数
        boolean result = userService.update(user);
        
        if (result) {
            return ApiResponse.success("用户已解锁");
        }
        return ApiResponse.fail(500, "解锁失败");
    }
}