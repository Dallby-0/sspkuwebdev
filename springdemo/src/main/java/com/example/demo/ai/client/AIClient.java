package com.example.demo.ai.client;

import com.example.demo.ai.dto.AIRequestDTO;
import com.example.demo.ai.dto.AIResponseDTO;

/**
 * AI客户端接口，定义AI模型交互的标准方法
 */
public interface AIClient {

    /**
     * 发送AI聊天请求
     * @param request AI请求数据
     * @return AI响应数据
     */
    AIResponseDTO chat(AIRequestDTO request);
    
    /**
     * 检查AI服务健康状态
     * @return 健康状态
     */
    boolean isHealthy();
}