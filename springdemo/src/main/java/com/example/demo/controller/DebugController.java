package com.example.demo.controller;

import com.example.demo.auth.entity.User;
import com.example.demo.auth.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试控制器，用于调试登录问题
 */
@RestController
public class DebugController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * 查看指定用户名的用户信息和密码匹配测试
     */
    @GetMapping("/api/debug/userinfo")
    public String getUserInfo(String username, String password) {
        if (username == null || username.isEmpty()) {
            return "请提供用户名参数: ?username=xxx&password=xxx";
        }
        
        // 查询用户信息
        User user = userService.findByUsername(username);
        if (user == null) {
            return "用户不存在: " + username;
        }
        
        StringBuilder result = new StringBuilder();
        result.append("用户信息:\n");
        result.append("ID: " + user.getId() + "\n");
        result.append("用户名: " + user.getUsername() + "\n");
        result.append("状态: " + (user.getStatus() == 1 ? "正常" : "锁定") + "\n");
        result.append("登录失败次数: " + user.getLoginAttempts() + "\n");
        result.append("密码(加密): " + user.getPassword() + "\n");
        
        // 如果提供了密码参数，测试密码匹配
        if (password != null && !password.isEmpty()) {
            boolean matches = passwordEncoder.matches(password, user.getPassword());
            result.append("密码匹配结果: " + (matches ? "成功" : "失败") + "\n");
        }
        
        return result.toString();
    }
    
    /**
     * 重置用户的登录失败次数和状态
     */
    @GetMapping("/api/debug/resetuser")
    public String resetUser(String username) {
        if (username == null || username.isEmpty()) {
            return "请提供用户名参数: ?username=xxx";
        }
        
        User user = userService.findByUsername(username);
        if (user == null) {
            return "用户不存在: " + username;
        }
        
        user.setStatus(1); // 设置为正常状态
        user.setLoginAttempts(0); // 重置登录失败次数
        boolean updated = userService.update(user);
        
        if (updated) {
            return "用户已重置: " + username + "\n状态: 正常\n登录失败次数: 0";
        } else {
            return "重置失败";
        }
    }
}