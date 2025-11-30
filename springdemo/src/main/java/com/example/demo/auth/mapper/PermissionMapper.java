package com.example.demo.auth.mapper;

import com.example.demo.auth.entity.Permission;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface PermissionMapper {
    // 查询所有权限
    List<Permission> findAll();
    
    // 根据ID查询权限
    Permission findById(Long id);
    
    // 根据角色ID查询权限
    List<Permission> findByRoleId(Long roleId);
    
    // 创建权限
    int insert(Permission permission);
    
    // 更新权限
    int update(Permission permission);
    
    // 删除权限
    int deleteById(Long id);
}