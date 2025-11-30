package com.example.demo.auth.service;

import com.example.demo.auth.entity.Role;
import java.util.List;
import java.util.Set;

public interface RoleService {
    // 获取所有角色
    List<Role> findAll();
    
    // 根据ID获取角色
    Role findById(Long id);
    
    // 根据名称获取角色
    Role findByName(String name);
    
    // 创建角色
    boolean create(Role role);
    
    // 更新角色
    boolean update(Role role);
    
    // 删除角色
    boolean delete(Long id);
    
    // 获取角色的权限ID集合
    Set<Long> getRolePermissionIds(Long roleId);
    
    // 为角色分配权限
    boolean assignPermissions(Long roleId, List<Long> permissionIds);
}