package com.example.demo.auth.service.impl;

import com.example.demo.auth.entity.Role;
import com.example.demo.auth.entity.RolePermission;
import com.example.demo.auth.mapper.RoleMapper;
import com.example.demo.auth.mapper.RolePermissionMapper;
import com.example.demo.auth.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoleServiceImpl implements RoleService {
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Autowired
    private RolePermissionMapper rolePermissionMapper;
    
    @Override
    public List<Role> findAll() {
        return roleMapper.findAll();
    }
    
    @Override
    public Role findById(Long id) {
        return roleMapper.findById(id);
    }
    
    @Override
    public Role findByName(String name) {
        return roleMapper.findByName(name);
    }
    
    @Override
    public boolean create(Role role) {
        role.setCreateTime(java.time.LocalDateTime.now());
        role.setUpdateTime(java.time.LocalDateTime.now());
        return roleMapper.insert(role) > 0;
    }
    
    @Override
    public boolean update(Role role) {
        role.setUpdateTime(java.time.LocalDateTime.now());
        return roleMapper.update(role) > 0;
    }
    
    @Override
    public boolean delete(Long id) {
        // 先删除角色的权限关联
        Set<Long> permissionIds = getRolePermissionIds(id);
        if (!permissionIds.isEmpty()) {
            for (Long permissionId : permissionIds) {
                rolePermissionMapper.delete(new RolePermission(id, permissionId));
            }
        }
        
        // 再删除角色
        return roleMapper.deleteById(id) > 0;
    }
    
    @Override
    public Set<Long> getRolePermissionIds(Long roleId) {
        List<Long> permissionIds = rolePermissionMapper.findPermissionIdsByRoleId(roleId);
        return new HashSet<>(permissionIds);
    }
    
    @Override
    public boolean assignPermissions(Long roleId, List<Long> permissionIds) {
        // 先删除原有权限关联
        List<RolePermission> existingRelations = rolePermissionMapper.findPermissionIdsByRoleId(roleId)
                .stream()
                .map(permissionId -> new RolePermission(roleId, permissionId))
                .collect(Collectors.toList());
        
        for (RolePermission relation : existingRelations) {
            rolePermissionMapper.delete(relation);
        }
        
        // 批量添加新的权限关联
        if (permissionIds != null && !permissionIds.isEmpty()) {
            List<RolePermission> newRelations = permissionIds.stream()
                    .map(permissionId -> new RolePermission(roleId, permissionId))
                    .collect(Collectors.toList());
            
            return rolePermissionMapper.batchInsert(newRelations) > 0;
        }
        
        return true;
    }
}