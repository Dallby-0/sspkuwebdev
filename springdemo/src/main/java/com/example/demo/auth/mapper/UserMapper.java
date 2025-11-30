package com.example.demo.auth.mapper;

import com.example.demo.auth.entity.User;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface UserMapper {
    // 查询所有用户
    List<User> findAll();
    
    // 根据ID查询用户
    User findById(Long id);
    
    // 根据用户名查询用户
    User findByUsername(String username);
    
    // 创建用户
    int insert(User user);
    
    // 更新用户
    int update(User user);
    
    // 删除用户
    int deleteById(Long id);
}