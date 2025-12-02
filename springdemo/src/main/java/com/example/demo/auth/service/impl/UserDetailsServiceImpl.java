package com.example.demo.auth.service.impl;

import com.example.demo.auth.entity.CustomUserDetails;
import com.example.demo.auth.entity.User;
import com.example.demo.auth.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Set;

/**
 * 实现Spring Security的UserDetailsService接口，用于用户认证
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserService userService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 根据用户名查询用户
        User user = userService.findByUsername(username);
        
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        
        // 获取用户权限
        Set<String> permissions = userService.getUserPermissions(user.getId());
        
        // 转换权限为Spring Security需要的GrantedAuthority
        Set<SimpleGrantedAuthority> authorities = Collections.emptySet();
        if (permissions != null && !permissions.isEmpty()) {
            authorities = permissions.stream()
                    .map(SimpleGrantedAuthority::new)
                    .collect(java.util.stream.Collectors.toSet());
        }
        
        // 创建并返回自定义的UserDetails对象
        return new CustomUserDetails(user, authorities);
    }
}