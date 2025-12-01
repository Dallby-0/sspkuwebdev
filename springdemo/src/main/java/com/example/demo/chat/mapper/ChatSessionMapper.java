package com.example.demo.chat.mapper;

import com.example.demo.chat.entity.ChatSession;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 聊天会话Mapper接口
 */
@Mapper
public interface ChatSessionMapper {
    // 创建新会话
    int insert(ChatSession session);
    
    // 更新会话
    int update(ChatSession session);
    
    // 删除会话（软删除）
    int deleteById(Long id);
    
    // 根据ID查询会话
    ChatSession findById(Long id);
    
    // 根据用户ID查询会话列表
    List<ChatSession> findByUserId(Long userId);
    
    // 查询用户的所有活跃会话
    List<ChatSession> findActiveByUserId(Long userId);
}