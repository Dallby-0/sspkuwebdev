package com.example.demo.ai.service;

import com.example.demo.ai.dto.AiChatRequest;
import com.example.demo.ai.dto.AiChatResponse;
import com.example.demo.ai.dto.Message;

import java.util.List;

/**
 * AI服务接口，定义AI模型调用的基本方法
 */
public interface AiService {

    /**
     * 调用AI模型进行对话
     * @param request 对话请求
     * @return 对话响应
     */
    AiChatResponse chat(AiChatRequest request);

    /**
     * 获取AI服务状态
     * @return 服务状态
     */
    boolean isHealthy();
    
    /**
     * 生成会话标题
     * @param firstMessage 第一条消息
     * @return 生成的标题
     */
    String generateSessionTitle(String firstMessage);
    
    /**
     * 生成AI回复
     * @param userMessage 用户消息
     * @return AI回复
     */
    String generateResponse(String userMessage);
    
    /**
     * 生成AI回复（支持多轮对话）
     * @param messages 对话历史消息列表
     * @return AI回复
     */
    String generateResponse(List<Message> messages);
}
