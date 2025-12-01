package com.example.demo.chat.service;

import com.example.demo.chat.dto.ChatSessionDTO;
import com.example.demo.chat.entity.ChatSession;
import java.util.List;

/**
 * 聊天会话服务接口
 */
public interface ChatSessionService {
    // 创建新会话
    ChatSession createSession(Long userId, String title, String modelConfig);
    
    // 更新会话
    void updateSession(ChatSession session);
    
    // 删除会话
    void deleteSession(Long sessionId);
    
    // 根据ID获取会话
    ChatSession getSessionById(Long sessionId);
    
    // 获取用户的所有会话
    List<ChatSessionDTO> getUserSessions(Long userId);
    
    // 更新会话标题
    void updateSessionTitle(Long sessionId, String title);
}