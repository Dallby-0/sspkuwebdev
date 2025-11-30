package com.example.demo.auth.service.impl;

import com.example.demo.auth.entity.User;
import com.example.demo.auth.mapper.UserMapper;
import com.example.demo.app.mapper.UserRoleMapper;
import com.example.demo.auth.mapper.RolePermissionMapper;
import com.example.demo.auth.mapper.PermissionMapper;
import com.example.demo.auth.service.UserService;
import com.example.demo.auth.entity.Permission;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private UserRoleMapper userRoleMapper;
    
    @Autowired
    private RolePermissionMapper rolePermissionMapper;
    
    @Autowired
    private PermissionMapper permissionMapper;
    
    @Override
    public List<User> findAll() {
        return userMapper.findAll();
    }
    
    @Override
    public User findById(Long id) {
        return userMapper.findById(id);
    }
    
    @Override
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }
    
    @Override
    public boolean create(User user) {
        user.setCreateTime(java.time.LocalDateTime.now());
        user.setUpdateTime(java.time.LocalDateTime.now());
        return userMapper.insert(user) > 0;
    }
    
    @Override
    public boolean update(User user) {
        user.setUpdateTime(java.time.LocalDateTime.now());
        return userMapper.update(user) > 0;
    }
    
    @Override
    public boolean delete(Long id) {
        return userMapper.deleteById(id) > 0;
    }
    
    @Override
    public Set<Long> getUserRoleIds(Long userId) {
        List<Long> roleIds = userRoleMapper.findRoleIdsByUserId(userId);
        return new HashSet<>(roleIds);
    }
    
    @Override
    public Set<String> getUserPermissions(Long userId) {
        Set<String> permissions = new HashSet<>();
        
        // 获取用户的角色ID集合
        Set<Long> roleIds = getUserRoleIds(userId);
        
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