package com.example.demo.auth.mapper;

import com.example.demo.auth.entity.RolePermission;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface RolePermissionMapper {
    // 根据角色ID查询权限ID列表
    List<Long> findPermissionIdsByRoleId(Long roleId);
    
    // 根据权限ID查询角色ID列表
    List<Long> findRoleIdsByPermissionId(Long permissionId);
    
    // 为角色分配权限
    int insert(RolePermission rolePermission);
    
    // 取消角色权限
    int delete(RolePermission rolePermission);
    
    // 批量为角色分配权限
    int batchInsert(List<RolePermission> rolePermissions);
}