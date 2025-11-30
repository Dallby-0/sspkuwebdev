package com.example.demo.auth.service.impl;

import com.example.demo.auth.entity.Permission;
import com.example.demo.auth.mapper.PermissionMapper;
import com.example.demo.app.mapper.UserRoleMapper;
import com.example.demo.auth.mapper.RolePermissionMapper;
import com.example.demo.auth.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class PermissionServiceImpl implements PermissionService {
    
    @Autowired
    private PermissionMapper permissionMapper;
    
    @Autowired
    private UserRoleMapper userRoleMapper;
    
    @Autowired
    private RolePermissionMapper rolePermissionMapper;
    
    @Override
    public List<Permission> findAll() {
        return permissionMapper.findAll();
    }
    
    @Override
    public Permission findById(Long id) {
        return permissionMapper.findById(id);
    }
    
    @Override
    public List<Permission> findByRoleId(Long roleId) {
        return permissionMapper.findByRoleId(roleId);
    }
    
    @Override
    public boolean create(Permission permission) {
        return permissionMapper.insert(permission) > 0;
    }
    
    @Override
    public boolean update(Permission permission) {
        return permissionMapper.update(permission) > 0;
    }
    
    @Override
    public boolean delete(Long id) {
        // 先删除权限的角色关联
        // TODO: 实现删除角色权限关联的逻辑
        
        // 再删除权限
        return permissionMapper.deleteById(id) > 0;
    }
    
    @Override
    public Set<String> getUserPermissions(Long userId) {
        Set<String> permissions = new HashSet<>();
        
        // 获取用户的角色ID集合
        List<Long> roleIds = userRoleMapper.findRoleIdsByUserId(userId);
        
        // 遍历角色ID，获取每个角色的权限
        for (Long roleId : roleIds) {
            List<Long> permissionIds = rolePermissionMapper.findPermissionIdsByRoleId(roleId);
            
            // 根据权限ID获取权限信息并添加到集合中
            for (Long permissionId : permissionIds) {
                Permission permission = permissionMapper.findById(permissionId);
                if (permission != null) {
                    permissions.add(permission.getCode());
                }
            }
        }
        
        return permissions;
    }
}