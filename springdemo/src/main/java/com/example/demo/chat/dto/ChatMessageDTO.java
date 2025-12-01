package com.example.demo.chat.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 聊天消息DTO
 */
@Data
public class ChatMessageDTO {
    private Long id;
    private Long sessionId;
    private String role;         // user 或 assistant
    private String content;
    private String messageType;
    private String status;
    private LocalDateTime createdAt;
}