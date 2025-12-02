package com.example.demo.common;

import com.example.demo.auth.entity.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 安全工具类，提供安全相关的工具方法
 */
public class SecurityUtils {
    
    /**
     * 获取当前登录用户的ID
     * @return 当前用户ID，如果未登录则返回null
     */
    public static Long getCurrentUserId() {
        // 从SecurityContext中获取当前认证对象
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        // 检查认证对象是否存在且为CustomUserDetails类型
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails) {
            // 转换为CustomUserDetails并返回userId
            CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
            return customUserDetails.getUserId();
        }
        
        // 如果未登录或类型不匹配，返回null
        return null;
    }
}