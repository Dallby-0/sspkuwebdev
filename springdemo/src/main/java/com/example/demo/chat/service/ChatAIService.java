package com.example.demo.chat.service;

import com.example.demo.ai.dto.Message;
import com.example.demo.ai.service.AiService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * AI服务类（使用真实AI调用）
 */
@Service("chatAIService")
public class ChatAIService {

    private final AiService aiService;

    public ChatAIService(@Qualifier("coreAIService") AiService aiService) {
        this.aiService = aiService;
    }

    /**
     * 调用AI API生成回复
     * @param userMessage 用户消息内容
     * @return AI生成的回复内容
     */
    public String generateResponse(String userMessage) {
        return aiService.generateResponse(userMessage);
    }

    /**
     * 调用AI API生成回复（支持多轮对话）
     * @param messages 对话历史消息列表
     * @return AI生成的回复内容
     */
    public String generateResponse(List<Message> messages) {
        return aiService.generateResponse(messages);
    }

    /**
     * 生成会话标题（基于用户的第一条消息）
     * @param firstMessage 用户的第一条消息
     * @return 生成的会话标题
     */
    public String generateSessionTitle(String firstMessage) {
        return aiService.generateSessionTitle(firstMessage);
    }
}