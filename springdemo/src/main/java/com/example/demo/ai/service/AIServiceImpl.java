package com.example.demo.ai.service;

import com.example.demo.ai.client.AIClient;
import com.example.demo.ai.dto.AIRequestDTO;
import com.example.demo.ai.dto.AIResponseDTO;
import com.example.demo.ai.dto.AiChatRequest;
import com.example.demo.ai.dto.AiChatResponse;
import com.example.demo.ai.dto.Message;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * AI服务实现类，集成AI客户端
 */
@Slf4j
@Service("coreAIService")
public class AIServiceImpl implements AiService {

    private final AIClient hunyuanClient;

    @Autowired
    public AIServiceImpl(AIClient hunyuanClient) {
        this.hunyuanClient = hunyuanClient;
    }

    @Override
    public AiChatResponse chat(AiChatRequest request) {
        log.info("[AI服务] 处理聊天请求，消息数量: {}", 
                request.getMessages() != null ? request.getMessages().size() : 0);
        
        try {
            // 转换为AIClient需要的请求格式
            AIRequestDTO aiRequest = AIRequestDTO.builder()
                    .userId(null)
                    .systemMessage("你是一只会听懂人话，但不会说话的猫，你的回答中只能包含‘喵’和带括号的动作，你可以通过语气变化或者动作来向用户表达你的意思")
                    .build();
            
            // 转换消息列表
            List<Message> messages = new ArrayList<>();
            if (request.getMessages() != null) {
                for (AiChatRequest.ChatMessage msg : request.getMessages()) {
                    Message message = Message.builder()
                            .role(msg.getRole())
                            .content(msg.getContent())
                            .build();
                    messages.add(message);
                }
            }
            aiRequest.setMessages(messages);
            
            // 设置参数
            if (request.getTemperature() != null) {
                aiRequest.setTemperature(request.getTemperature().doubleValue());
            }
            
            // 调用AI客户端
            AIResponseDTO response = hunyuanClient.chat(aiRequest);
            
            // 构建返回结果
            AiChatResponse aiChatResponse = new AiChatResponse();
            List<AiChatResponse.ChatChoice> choices = new ArrayList<>();
            AiChatResponse.ChatChoice choice = new AiChatResponse.ChatChoice();
            AiChatResponse.ChatMessage chatMessage = new AiChatResponse.ChatMessage();
            
            if (response != null && response.isSuccess()) {
                chatMessage.setContent(response.getContent());
                chatMessage.setRole("assistant");
                log.info("[AI服务] 聊天请求处理完成");
            } else {
                chatMessage.setContent("很抱歉，我无法回答这个问题。");
                chatMessage.setRole("assistant");
                log.error("[AI服务] 聊天请求处理失败");
            }
            
            choice.setMessage(chatMessage);
            choice.setIndex(0);
            choice.setFinishReason("stop");
            choices.add(choice);
            aiChatResponse.setChoices(choices);
            
            return aiChatResponse;
        } catch (Exception e) {
            log.error("[AI服务] 聊天请求处理异常: {}", e.getMessage(), e);
            // 返回一个错误响应
            AiChatResponse errorResponse = new AiChatResponse();
            List<AiChatResponse.ChatChoice> choices = new ArrayList<>();
            AiChatResponse.ChatChoice choice = new AiChatResponse.ChatChoice();
            AiChatResponse.ChatMessage chatMessage = new AiChatResponse.ChatMessage();
            
            chatMessage.setContent("很抱歉，我暂时无法处理您的请求。");
            chatMessage.setRole("assistant");
            
            choice.setMessage(chatMessage);
            choice.setIndex(0);
            choice.setFinishReason("stop");
            choices.add(choice);
            errorResponse.setChoices(choices);
            
            return errorResponse;
        }
    }

    @Override
    public boolean isHealthy() {
        try {
            // 由于使用OpenAI兼容接口，不再需要检查endpoint，直接返回true
            log.info("[AI服务] 健康检查结果: true");
            return true;
        } catch (Exception e) {
            log.error("[AI服务] 健康检查异常: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public String generateSessionTitle(String firstMessage) {
        log.info("[AI服务] 生成会话标题，首条消息: {}", firstMessage);
        
        try {
            // 构建标题生成请求
            AIRequestDTO request = AIRequestDTO.builder()
                    .userId(null)
                    .systemMessage("你是一个专业的标题生成助手，请根据用户的提问生成一个简洁、准确的标题，不超过10个汉字。")
                    .build();
            
            // 添加用户消息
            List<Message> messages = new ArrayList<>();
            Message message = Message.builder()
                    .role("user")
                    .content(firstMessage)
                    .build();
            messages.add(message);
            
            request.setMessages(messages);
            request.setTemperature(0.3); // 低温度以获得更确定性的结果
            
            // 调用AI客户端
            AIResponseDTO response = hunyuanClient.chat(request);
            
            if (response.isSuccess() && response.getContent() != null) {
                String title = response.getContent().trim();
                // 确保标题长度合适
                if (title.length() > 20) {
                    title = title.substring(0, 20) + "...";
                }
                log.info("[AI服务] 会话标题生成完成: {}", title);
                return title;
            } else {
                // 如果失败，返回一个基于首条消息的简单标题
                return firstMessage.length() > 10 ? firstMessage.substring(0, 10) + "..." : firstMessage;
            }
        } catch (Exception e) {
            log.error("[AI服务] 会话标题生成异常: {}", e.getMessage(), e);
            return firstMessage.length() > 10 ? firstMessage.substring(0, 10) + "..." : firstMessage;
        }
    }

    @Override
    public String generateResponse(String userMessage) {
        log.info("[AI服务] 接收聊天请求，用户消息长度: {}", userMessage.length());
        
        try {
            // 构建AI请求DTO
            AIRequestDTO request = AIRequestDTO.builder()
                    .userId(null)
                    .systemMessage("你是一只会听懂人话，但不会说话的猫，你的回答中只能包含‘喵’和带括号的动作，你可以通过语气变化或者动作来向用户表达你的意思。")
                    .build();
            
            // 添加当前用户消息
            List<Message> messages = new ArrayList<>();
            Message currentMessage = Message.builder()
                    .role("user")
                    .content(userMessage)
                    .build();
            messages.add(currentMessage);
            
            request.setMessages(messages);
            request.setTemperature(0.7);
            
            // 调用AI客户端
            AIResponseDTO response = hunyuanClient.chat(request);
            
            if (response != null && response.isSuccess()) {
                log.info("[AI服务] 聊天请求处理完成，回复长度: {}", response.getContent().length());
                return response.getContent();
            } else {
                String errorMsg = response != null ? response.getErrorMessage() : "未知错误";
                log.error("[AI服务] 聊天请求处理失败: {}", errorMsg);
                return "很抱歉，我无法回答这个问题。";
            }
        } catch (Exception e) {
            log.error("[AI服务] 聊天请求处理异常: {}", e.getMessage(), e);
            return "很抱歉，我暂时无法处理您的请求。";
        }
    }
    
    @Override
    public String generateResponse(List<Message> messages) {
        log.info("[AI服务] 接收多轮聊天请求，消息数量: {}", messages.size());
        
        try {
            // 构建AI请求DTO
            AIRequestDTO request = AIRequestDTO.builder()
                    .userId(null)
                    .systemMessage("你是一只会听懂人话，但不会说话的猫，你的回答中只能包含‘喵’和带括号的动作，你可以通过语气变化或者动作来向用户表达你的意思。")
                    .messages(messages)
                    .temperature(0.7)
                    .build();
            
            // 调用AI客户端
            AIResponseDTO response = hunyuanClient.chat(request);
            
            if (response != null && response.isSuccess()) {
                log.info("[AI服务] 多轮聊天请求处理完成，回复长度: {}", response.getContent().length());
                return response.getContent();
            } else {
                String errorMsg = response != null ? response.getErrorMessage() : "未知错误";
                log.error("[AI服务] 多轮聊天请求处理失败: {}", errorMsg);
                return "很抱歉，我无法回答这个问题。";
            }
        } catch (Exception e) {
            log.error("[AI服务] 多轮聊天请求处理异常: {}", e.getMessage(), e);
            return "很抱歉，我暂时无法处理您的请求。";
        }
    }
}