package com.example.demo.auth.mapper;

import com.example.demo.auth.entity.LoginRecord;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface LoginRecordMapper {
    // 查询所有登录记录
    List<LoginRecord> findAll();
    
    // 根据用户ID查询登录记录
    List<LoginRecord> findByUserId(Long userId);
    
    // 创建登录记录
    int insert(LoginRecord loginRecord);
    
    // 查询最近N条登录记录
    List<LoginRecord> findRecentByUserId(Long userId, int limit);
}