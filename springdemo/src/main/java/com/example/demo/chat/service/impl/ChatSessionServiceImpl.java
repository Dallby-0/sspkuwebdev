package com.example.demo.chat.service.impl;

import com.example.demo.chat.dto.ChatSessionDTO;
import com.example.demo.chat.entity.ChatSession;
import com.example.demo.chat.mapper.ChatSessionMapper;
import com.example.demo.chat.mapper.ChatMessageMapper;
import com.example.demo.chat.service.ChatSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 聊天会话服务实现类
 */
@Service
public class ChatSessionServiceImpl implements ChatSessionService {

    @Autowired
    private ChatSessionMapper sessionMapper;

    @Autowired
    private ChatMessageMapper messageMapper;

    @Override
    public ChatSession createSession(Long userId, String title, String modelConfig) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setTitle(title);
        session.setStatus("active");
        session.setModelConfig(modelConfig != null ? modelConfig : "default");
        session.setCreatedAt(LocalDateTime.now());
        session.setUpdatedAt(LocalDateTime.now());
        session.setIsDeleted(0);
        
        sessionMapper.insert(session);
        return session;
    }

    @Override
    public void updateSession(ChatSession session) {
        session.setUpdatedAt(LocalDateTime.now());
        sessionMapper.update(session);
    }

    @Override
    public void deleteSession(Long sessionId) {
        sessionMapper.deleteById(sessionId);
    }

    @Override
    public ChatSession getSessionById(Long sessionId) {
        return sessionMapper.findById(sessionId);
    }

    @Override
    public List<ChatSessionDTO> getUserSessions(Long userId) {
        List<ChatSession> sessions = sessionMapper.findByUserId(userId);
        return sessions.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    public void updateSessionTitle(Long sessionId, String title) {
        ChatSession session = getSessionById(sessionId);
        if (session != null) {
            session.setTitle(title);
            updateSession(session);
        }
    }

    // 转换实体类到DTO
    private ChatSessionDTO convertToDTO(ChatSession session) {
        ChatSessionDTO dto = new ChatSessionDTO();
        dto.setId(session.getId());
        dto.setTitle(session.getTitle());
        dto.setStatus(session.getStatus());
        dto.setModelConfig(session.getModelConfig());
        dto.setCreatedAt(session.getCreatedAt());
        dto.setUpdatedAt(session.getUpdatedAt());
        dto.setMessageCount(messageMapper.countBySessionId(session.getId()));
        return dto;
    }
}