package com.example.demo.auth.mapper;

import com.example.demo.auth.entity.Team;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface TeamMapper {
    // 查询所有团队
    List<Team> findAll();
    
    // 根据ID查询团队
    Team findById(Long id);
    
    // 根据名称查询团队
    Team findByName(String name);
    
    // 创建团队
    int insert(Team team);
    
    // 更新团队
    int update(Team team);
    
    // 删除团队
    int deleteById(Long id);
}