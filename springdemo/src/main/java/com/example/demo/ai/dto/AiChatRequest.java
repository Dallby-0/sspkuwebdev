package com.example.demo.ai.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * AI对话请求DTO
 */
@Data
public class AiChatRequest {

    /**
     * 模型名称
     */
    private String model;

    /**
     * 对话历史
     */
    private List<ChatMessage> messages = new ArrayList<>();

    /**
     * 温度参数，控制生成的随机性
     */
    private Float temperature;

    /**
     * 最大生成 tokens
     */
    private Integer maxTokens;

    /**
     * 对话消息类
     */
    @Data
    public static class ChatMessage {
        /**
         * 角色：user, assistant, system
         */
        private String role;

        /**
         * 消息内容
         */
        private String content;
    }
}
