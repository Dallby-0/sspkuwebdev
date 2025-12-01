package com.example.demo.chat.mapper;

import com.example.demo.chat.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 聊天消息Mapper接口
 */
@Mapper
public interface ChatMessageMapper {
    // 插入消息
    int insert(ChatMessage message);
    
    // 更新消息
    int update(ChatMessage message);
    
    // 根据ID查询消息
    ChatMessage findById(Long id);
    
    // 根据会话ID查询消息列表
    List<ChatMessage> findBySessionId(Long sessionId);
    
    // 根据会话ID查询最新消息
    ChatMessage findLatestBySessionId(Long sessionId);
    
    // 查询会话中的消息数量
    int countBySessionId(Long sessionId);
}