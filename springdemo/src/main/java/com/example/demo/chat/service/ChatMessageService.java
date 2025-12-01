package com.example.demo.chat.service;

import com.example.demo.chat.dto.ChatMessageDTO;
import com.example.demo.chat.entity.ChatMessage;
import java.util.List;

/**
 * 聊天消息服务接口
 */
public interface ChatMessageService {
    // 保存用户消息
    ChatMessage saveUserMessage(ChatMessage message);
    
    // 保存AI回复
    ChatMessage saveAssistantMessage(ChatMessage message);
    
    // 根据会话ID获取所有消息
    List<ChatMessageDTO> getMessagesBySessionId(Long sessionId);
    
    // 获取会话的最新消息
    ChatMessage getLatestMessage(Long sessionId);
}