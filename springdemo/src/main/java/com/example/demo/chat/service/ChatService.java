package com.example.demo.chat.service;

import com.example.demo.chat.dto.ChatRequestDTO;
import com.example.demo.chat.dto.ChatMessageDTO;
import com.example.demo.chat.entity.ChatMessage;
import com.example.demo.chat.entity.ChatSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 聊天服务，协调会话、消息和AI交互
 */
@Service
public class ChatService {

    @Autowired
    private ChatSessionService sessionService;

    @Autowired
    private ChatMessageService messageService;

    @Autowired
    private ChatAIService aiService;

    /**
     * 处理聊天请求
     * @param request 聊天请求DTO
     * @param userId 用户ID
     * @return AI回复消息
     */
    public ChatMessageDTO processChat(ChatRequestDTO request, Long userId) {
        // 获取或创建会话
        ChatSession session = getOrCreateSession(request, userId);
        
        // 保存用户消息
        ChatMessage userMessage = new ChatMessage();
        userMessage.setSessionId(session.getId());
        userMessage.setUserId(userId);
        userMessage.setContent(request.getContent());
        messageService.saveUserMessage(userMessage);
        
        // 调用AI生成回复
        String aiResponseContent = aiService.generateResponse(request.getContent());
        
        // 保存AI回复
        ChatMessage assistantMessage = new ChatMessage();
        assistantMessage.setSessionId(session.getId());
        assistantMessage.setUserId(userId);
        assistantMessage.setContent(aiResponseContent);
        messageService.saveAssistantMessage(assistantMessage);
        
        // 更新会话的最后更新时间
        sessionService.updateSession(session);
        
        // 转换为DTO返回
        ChatMessageDTO dto = new ChatMessageDTO();
        dto.setId(assistantMessage.getId());
        dto.setSessionId(assistantMessage.getSessionId());
        dto.setRole(assistantMessage.getRole());
        dto.setContent(assistantMessage.getContent());
        dto.setMessageType(assistantMessage.getMessageType());
        dto.setStatus(assistantMessage.getStatus());
        dto.setCreatedAt(assistantMessage.getCreatedAt());
        
        return dto;
    }

    /**
     * 获取或创建会话
     */
    private ChatSession getOrCreateSession(ChatRequestDTO request, Long userId) {
        if (request.getSessionId() != null) {
            // 使用现有会话
            ChatSession session = sessionService.getSessionById(request.getSessionId());
            if (session != null && session.getUserId().equals(userId)) {
                return session;
            }
        }
        
        // 创建新会话
        String title = aiService.generateSessionTitle(request.getContent());
        return sessionService.createSession(userId, title, request.getModelConfig());
    }
}