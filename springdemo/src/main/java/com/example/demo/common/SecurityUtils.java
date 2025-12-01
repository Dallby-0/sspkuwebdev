package com.example.demo.common;

import com.example.demo.auth.entity.User;
import com.example.demo.auth.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

/**
 * 安全工具类，提供获取当前用户信息的通用方法
 */
@Component
public class SecurityUtils {
    
    private static final Logger logger = LoggerFactory.getLogger(SecurityUtils.class);
    
    private static UserService userService;
    
    @Autowired
    public void setUserService(UserService userService) {
        SecurityUtils.userService = userService;
    }
    
    /**
     * 获取当前登录用户的ID
     * @return 当前用户ID，如果用户未认证或不存在则返回null
     */
    public static Long getCurrentUserId() {
        try {
            // 从安全上下文中获取当前认证信息
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
                logger.warn("用户未认证");
                return null;
            }

            // 获取用户详细信息
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String username = userDetails.getUsername();

            // 通过UserService获取用户信息
            User user = userService.findByUsername(username);
            if (user == null) {
                logger.warn("用户不存在: {}", username);
                return null;
            }
            
            return user.getId();
        } catch (Exception e) {
            logger.error("获取当前用户ID失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 获取当前登录用户的用户名
     * @return 当前用户名，如果用户未认证则返回null
     */
    public static String getCurrentUsername() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
                return null;
            }
            
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            return userDetails.getUsername();
        } catch (Exception e) {
            logger.error("获取当前用户名失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 获取当前登录用户对象
     * @return 当前用户对象，如果用户未认证或不存在则返回null
     */
    public static User getCurrentUser() {
        try {
            String username = getCurrentUsername();
            if (username == null) {
                return null;
            }
            
            return userService.findByUsername(username);
        } catch (Exception e) {
            logger.error("获取当前用户对象失败: {}", e.getMessage(), e);
            return null;
        }
    }
}