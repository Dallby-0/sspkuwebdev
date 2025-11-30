package com.example.demo.auth.mapper;

import com.example.demo.auth.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface RoleMapper {
    // 查询所有角色
    List<Role> findAll();
    
    // 根据ID查询角色
    Role findById(Long id);
    
    // 根据名称查询角色
    Role findByName(String name);
    
    // 创建角色
    int insert(Role role);
    
    // 更新角色
    int update(Role role);
    
    // 删除角色
    int deleteById(Long id);
}