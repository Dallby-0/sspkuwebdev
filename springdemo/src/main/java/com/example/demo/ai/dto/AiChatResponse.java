package com.example.demo.ai.dto;

import lombok.Data;

import java.util.List;

/**
 * AI对话响应DTO
 */
@Data
public class AiChatResponse {

    /**
     * 响应ID
     */
    private String id;

    /**
     * 模型名称
     */
    private String model;

    /**
     * 对话响应内容列表
     */
    private List<ChatChoice> choices;

    /**
     * 使用的tokens信息
     */
    private Usage usage;

    /**
     * 系统提示词
     */
    private String systemPrompt;

    /**
     * 对话选择类
     */
    @Data
    public static class ChatChoice {
        /**
         * 选择索引
         */
        private Integer index;

        /**
         * 消息内容
         */
        private ChatMessage message;

        /**
         * 结束原因
         */
        private String finishReason;
    }

    /**
     * 消息类
     */
    @Data
    public static class ChatMessage {
        /**
         * 角色
         */
        private String role;

        /**
         * 内容
         */
        private String content;
    }

    /**
     * 用量信息类
     */
    @Data
    public static class Usage {
        /**
         * 输入tokens
         */
        private Integer promptTokens;

        /**
         * 输出tokens
         */
        private Integer completionTokens;

        /**
         * 总tokens
         */
        private Integer totalTokens;
    }
}
