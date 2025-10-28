package com.example.demo.app.mapper;

import com.example.demo.app.entity.UserRole;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface UserRoleMapper {
    // 根据用户ID查询角色ID列表
    Listu003cLongu003e findRoleIdsByUserId(Long userId);
    
    // 根据角色ID查询用户ID列表
    Listu003cLongu003e findUserIdsByRoleId(Long roleId);
    
    // 为用户分配角色
    int insert(UserRole userRole);
    
    // 取消用户角色
    int delete(UserRole userRole);
    
    // 批量为用户分配角色
    int batchInsert(Listu003cUserRoleu003e userRoles);
}