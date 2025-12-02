package com.example.demo.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * AI请求数据传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIRequestDTO {
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 系统提示消息
     */
    private String systemMessage;
    
    /**
     * 对话消息列表
     */
    private List<Message> messages;
    
    /**
     * 模型名称
     */
    private String model;
    
    /**
     * 温度参数
     */
    private Double temperature;
    
    /**
     * top_p参数
     */
    private Double topP;
    
    /**
     * 最大响应token数
     */
    private Integer maxTokens;
}