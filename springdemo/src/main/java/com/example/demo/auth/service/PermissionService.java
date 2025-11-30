package com.example.demo.auth.service;

import com.example.demo.auth.entity.Permission;
import java.util.List;
import java.util.Set;

public interface PermissionService {
    // 获取所有权限
    List<Permission> findAll();
    
    // 根据ID获取权限
    Permission findById(Long id);
    
    // 根据角色ID获取权限列表
    List<Permission> findByRoleId(Long roleId);
    
    // 创建权限
    boolean create(Permission permission);
    
    // 更新权限
    boolean update(Permission permission);
    
    // 删除权限
    boolean delete(Long id);
    
    // 获取用户的权限集合
    Set<String> getUserPermissions(Long userId);
}