package com.example.demo.auth.controller;

import com.example.demo.auth.entity.User;
import com.example.demo.auth.service.UserService;
import com.example.demo.common.ApiResponse;
import com.example.demo.common.JwtUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 用户信息控制器，用于获取当前登录用户的信息
 */
@RestController
@RequestMapping("/api/user")
public class UserInfoController {
    private static final Logger logger = LoggerFactory.getLogger(UserInfoController.class);

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserService userService;

    /**
     * 根据token获取当前登录用户的信息
     * 该接口需要在请求头中包含有效的JWT token
     *
     * @return 用户信息响应
     */
    @GetMapping("/info")
    public ApiResponse getUserInfo() {
        try {
            // 从SecurityContext中获取已认证的用户信息
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                logger.warn("用户未认证");
                return ApiResponse.fail(401, "用户未认证");
            }

            // 获取用户详情
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String username = userDetails.getUsername();

            logger.info("获取用户信息: {}", username);

            // 根据用户名查询用户信息
            User user = userService.findByUsername(username);
            if (user == null) {
                logger.warn("用户不存在: {}", username);
                return ApiResponse.fail(404, "用户不存在");
            }

            // 获取用户权限
            Set<String> permissions = userService.getUserPermissions(user.getId());

            // 构建用户信息响应（不包含密码等敏感信息）
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("nickname", user.getNickname());
            userInfo.put("email", user.getEmail());
            userInfo.put("avatar", user.getAvatar());
            userInfo.put("status", user.getStatus());
            userInfo.put("lastLoginTime", user.getLastLoginTime());
            userInfo.put("permissions", permissions);

            logger.info("获取用户信息成功: {}", username);
            return ApiResponse.success(userInfo);
        } catch (Exception e) {
            logger.error("获取用户信息失败: {}", e.getMessage(), e);
            return ApiResponse.fail(500, "获取用户信息失败");
        }
    }
}