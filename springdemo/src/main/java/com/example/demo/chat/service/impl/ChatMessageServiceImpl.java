package com.example.demo.chat.service.impl;

import com.example.demo.chat.dto.ChatMessageDTO;
import com.example.demo.chat.entity.ChatMessage;
import com.example.demo.chat.mapper.ChatMessageMapper;
import com.example.demo.chat.service.ChatMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 聊天消息服务实现类
 */
@Service
public class ChatMessageServiceImpl implements ChatMessageService {

    @Autowired
    private ChatMessageMapper messageMapper;

    @Override
    public ChatMessage saveUserMessage(ChatMessage message) {
        message.setRole("user");
        message.setStatus("completed");
        message.setMessageType("text");
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());
        message.setIsDeleted(0);
        
        messageMapper.insert(message);
        return message;
    }

    @Override
    public ChatMessage saveAssistantMessage(ChatMessage message) {
        message.setRole("assistant");
        message.setStatus("completed");
        message.setMessageType("text");
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());
        message.setIsDeleted(0);
        
        messageMapper.insert(message);
        return message;
    }

    @Override
    public List<ChatMessageDTO> getMessagesBySessionId(Long sessionId) {
        List<ChatMessage> messages = messageMapper.findBySessionId(sessionId);
        return messages.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    public ChatMessage getLatestMessage(Long sessionId) {
        return messageMapper.findLatestBySessionId(sessionId);
    }

    // 转换实体类到DTO
    private ChatMessageDTO convertToDTO(ChatMessage message) {
        ChatMessageDTO dto = new ChatMessageDTO();
        dto.setId(message.getId());
        dto.setSessionId(message.getSessionId());
        dto.setRole(message.getRole());
        dto.setContent(message.getContent());
        dto.setMessageType(message.getMessageType());
        dto.setStatus(message.getStatus());
        dto.setCreatedAt(message.getCreatedAt());
        return dto;
    }
}