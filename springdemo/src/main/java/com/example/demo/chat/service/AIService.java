package com.example.demo.chat.service;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * AI服务类（虚拟实现，使用测试数据）
 */
@Service
public class AIService {

    // 测试响应数据
    private static final List<String> TEST_RESPONSES = Arrays.asList(
        "您好！我是您的AI助手。请问有什么可以帮助您的吗？",
        "这是一个很好的问题。根据您的需求，我认为可以从以下几个方面考虑...",
        "感谢您的提问！让我为您详细解答这个问题。",
        "我理解您的需求了。这里有一些建议供您参考...",
        "关于这个话题，我可以提供以下信息和见解。",
        "很高兴为您服务！针对您的问题，我的回答是..."
    );

    private final Random random = new Random();

    /**
     * 模拟调用AI API生成回复
     * @param userMessage 用户消息内容
     * @return AI生成的回复内容
     */
    public String generateResponse(String userMessage) {
        // 模拟API调用延迟
        try {
            Thread.sleep(500 + random.nextInt(1000));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // 从测试响应中随机选择一个
        String response = TEST_RESPONSES.get(random.nextInt(TEST_RESPONSES.size()));
        
        // 添加一些与用户问题相关的内容，使其看起来更自然
        if (userMessage.length() > 10) {
            response += "\n\n" + "您提到：" + userMessage.substring(0, Math.min(30, userMessage.length())) + "...";
        }
        
        return response;
    }

    /**
     * 生成会话标题（基于用户的第一条消息）
     * @param firstMessage 用户的第一条消息
     * @return 生成的会话标题
     */
    public String generateSessionTitle(String firstMessage) {
        if (firstMessage.length() <= 20) {
            return firstMessage;
        }
        return firstMessage.substring(0, 20) + "...";
    }
}