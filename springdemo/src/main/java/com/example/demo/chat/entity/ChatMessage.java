package com.example.demo.chat.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 聊天消息实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
    private Long id;             // 消息ID
    private Long sessionId;      // 会话ID
    private Long userId;         // 用户ID
    private String role;         // 角色：user 或 assistant
    private String content;      // 消息内容
    private String messageType;  // 消息类型：text, image 等
    private String status;       // 消息状态：pending, completed, failed
    private String tokenUsage;   // 令牌使用情况（JSON格式）
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
    private Integer isDeleted;   // 是否已删除
}