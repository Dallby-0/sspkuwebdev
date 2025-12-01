package com.example.demo.chat.dto;

import lombok.Data;

/**
 * 聊天请求DTO
 */
@Data
public class ChatRequestDTO {
    private Long sessionId;      // 会话ID，如果为null则创建新会话
    private String content;      // 消息内容
    private String modelConfig;  // AI模型配置（可选）
}