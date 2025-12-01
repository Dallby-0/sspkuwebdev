package com.example.demo.chat.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 聊天会话实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatSession {
    private Long id;             // 会话ID
    private Long userId;         // 用户ID
    private String title;        // 会话标题
    private String status;       // 会话状态
    private String modelConfig;  // 使用的AI模型配置
    private LocalDateTime createdAt; // 创建时间
    private LocalDateTime updatedAt; // 更新时间
    private Integer isDeleted;   // 是否已删除
}