package com.example.demo.chat.service;

import com.example.demo.ai.dto.Message;
import com.example.demo.chat.dto.ChatMessageDTO;
import com.example.demo.chat.dto.ChatRequestDTO;
import com.example.demo.chat.entity.ChatMessage;
import com.example.demo.chat.entity.ChatSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 聊天服务，协调会话、消息和AI交互
 */
@Slf4j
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
        
        // 获取历史消息，构建对话上下文
        List<Message> conversationHistory = buildConversationHistory(session.getId(), request.getContent());
        
        // 调用AI生成回复（支持多轮对话）
        String aiResponseContent = aiService.generateResponse(conversationHistory);
        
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
     * 构建对话历史上下文
     * @param sessionId 会话ID
     * @param currentUserMessage 当前用户消息
     * @return 格式化的对话历史消息列表
     */
    private List<Message> buildConversationHistory(Long sessionId, String currentUserMessage) {
        // 获取历史消息
        List<ChatMessageDTO> historyMessages = messageService.getMessagesBySessionId(sessionId);
        
        // 转换为AI服务需要的Message格式
        List<Message> messages = new ArrayList<>();
        
        // 添加历史消息，最多40条（符合要求）
        int maxHistorySize = 40 - 1; // 留一个位置给当前用户消息
        int startIndex = Math.max(0, historyMessages.size() - maxHistorySize);
        
        for (int i = startIndex; i < historyMessages.size(); i++) {
            ChatMessageDTO dto = historyMessages.get(i);
            Message message = new Message();
            message.setRole(dto.getRole());
            message.setContent(dto.getContent());
            messages.add(message);
        }
        
        // 添加当前用户消息
        Message currentMessage = new Message();
        currentMessage.setRole("user");
        currentMessage.setContent(currentUserMessage);
        messages.add(currentMessage);
        
        log.info("[ChatService] 构建对话历史，总消息数: {}", messages.size());
        return messages;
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