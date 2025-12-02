package com.example.demo.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * AI响应数据传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIResponseDTO {
    
    /**
     * 是否成功
     */
    private boolean success;
    
    /**
     * 响应内容
     */
    private String content;
    
    /**
     * 错误消息
     */
    private String errorMessage;
    
    /**
     * 响应时间
     */
    private LocalDateTime responseTime;
}