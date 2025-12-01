package com.example.demo.chat.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 聊天会话DTO
 */
@Data
public class ChatSessionDTO {
    private Long id;
    private String title;
    private String status;
    private String modelConfig;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer messageCount;  // 消息数量
}