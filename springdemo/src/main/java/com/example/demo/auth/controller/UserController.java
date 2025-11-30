package com.example.demo.auth.controller;

import com.example.demo.auth.entity.User;
import com.example.demo.auth.service.UserService;
import com.example.demo.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @RequestMapping("/api/users")
    public ApiResponse getAllUsers() {
        List<User> users = userService.findAll();
        return ApiResponse.success(users);
    }
    
    @RequestMapping("/api/users/{id}")
    public ApiResponse getUserById(@PathVariable Long id) {
        User user = userService.findById(id);
        if (user == null) {
            return ApiResponse.fail(404, "用户不存在");
        }
        return ApiResponse.success(user);
    }
    
    @RequestMapping(value = "/api/users", method = RequestMethod.POST)
    public ApiResponse createUser(@RequestBody User user) {
        boolean result = userService.create(user);
        if (result) {
            return ApiResponse.success("创建成功");
        }
        return ApiResponse.fail(500, "创建失败");
    }
    
    @RequestMapping(value = "/api/users/{id}", method = RequestMethod.PUT)
    public ApiResponse updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        boolean result = userService.update(user);
        if (result) {
            return ApiResponse.success("更新成功");
        }
        return ApiResponse.fail(500, "更新失败");
    }
    
    @PreAuthorize("hasAuthority('SYSTEM_MANAGE')")
    @RequestMapping(value = "/api/users/{id}", method = RequestMethod.DELETE)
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
    @RequestMapping(value = "/api/users/{id}/lock", method = RequestMethod.PUT)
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
    @RequestMapping(value = "/api/users/{id}/unlock", method = RequestMethod.PUT)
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
    
    /**
     * 通过用户名删除用户（需要系统管理权限）
     */
    @PreAuthorize("hasAuthority('SYSTEM_MANAGE')")
    @RequestMapping(value = "/api/admin/delete-user", method = RequestMethod.POST)
    public ApiResponse deleteUserByUsername(@RequestBody DeleteUserRequest request) {
        // 根据用户名查询用户
        User user = userService.findByUsername(request.getUsername());
        if (user == null) {
            return ApiResponse.fail(404, "用户不存在");
        }
        
        // 执行删除操作
        boolean result = userService.delete(user.getId());
        if (result) {
            return ApiResponse.success("删除成功");
        }
        return ApiResponse.fail(500, "删除失败");
    }
    
    /**
     * 删除用户请求参数类
     */
    public static class DeleteUserRequest {
        private String username;
        
        public String getUsername() {
            return username;
        }
        
        public void setUsername(String username) {
            this.username = username;
        }
    }
}