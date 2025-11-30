package com.example.demo.auth.service;

import com.example.demo.auth.entity.User;
import java.util.List;
import java.util.Set;

public interface UserService {
    // 获取所有用户
    List<User> findAll();
    
    // 根据ID获取用户
    User findById(Long id);
    
    // 根据用户名获取用户
    User findByUsername(String username);
    
    // 创建用户
    boolean create(User user);
    
    // 更新用户
    boolean update(User user);
    
    // 删除用户
    boolean delete(Long id);
    
    // 获取用户的角色ID集合
    Set<Long> getUserRoleIds(Long userId);
    
    // 获取用户的权限集合
    Set<String> getUserPermissions(Long userId);
}