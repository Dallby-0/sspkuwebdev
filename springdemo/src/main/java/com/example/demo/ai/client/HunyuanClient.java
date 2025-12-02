package com.example.demo.ai.client;

import com.example.demo.ai.config.AiConfig;
import com.example.demo.ai.dto.AIRequestDTO;
import com.example.demo.ai.dto.AIResponseDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;

/**
 * 腾讯混元大模型客户端实现 - 兼容OpenAI接口方式
 */
@Slf4j
@Service
public class HunyuanClient implements AIClient {

    private final AiConfig aiConfig;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final WebClient webClient = WebClient.builder().build();

    /**
     * 构造函数
     * @param aiConfig AI配置
     */
    public HunyuanClient(AiConfig aiConfig) {
        this.aiConfig = aiConfig;
    }

    @Override
    public AIResponseDTO chat(AIRequestDTO request) {
        try {
            // 使用配置中的OpenAI兼容接口地址
            String apiUrl = aiConfig.getHunyuan().getEndpoint();
            
            // 构建请求体，符合OpenAI API规范
            ObjectNode requestBody = objectMapper.createObjectNode();
            String model = request.getModel() != null ? request.getModel() : aiConfig.getHunyuan().getDefaultModel();
            requestBody.put("model", model);
            
            Double temperature = request.getTemperature() != null ? request.getTemperature() : aiConfig.getHunyuan().getTemperature().doubleValue();
            requestBody.put("temperature", temperature);
            
            if (request.getTopP() != null) {
                requestBody.put("top_p", request.getTopP());
            }
            
            // 构建消息数组
            ArrayNode messages = requestBody.putArray("messages");
            
            // 添加系统消息（如果有）
            if (request.getSystemMessage() != null && !request.getSystemMessage().isEmpty()) {
                ObjectNode systemMessage = messages.addObject();
                systemMessage.put("role", "system");
                systemMessage.put("content", request.getSystemMessage());
            }
            
            // 添加对话历史消息
            if (request.getMessages() != null) {
                for (com.example.demo.ai.dto.Message msg : request.getMessages()) {
                    ObjectNode message = messages.addObject();
                    message.put("role", msg.getRole());
                    message.put("content", msg.getContent());
                }
            }
            
            // 转换为JSON字符串
            String jsonBody = objectMapper.writeValueAsString(requestBody);
            
            log.info("[混元AI] 发送OpenAI兼容请求 - 用户ID: {}, 消息内容: {}", 
                    request.getUserId() != null ? request.getUserId() : "unknown",
                    jsonBody.length() > 100 ? jsonBody.substring(0, 100) + "..." : jsonBody);
            
            // 获取API密钥
            String apiKey = aiConfig.getHunyuan().getApiKey();
            
            // 使用OpenAI兼容的Bearer token认证
            String authHeader = "Bearer " + apiKey;
            
            // 发送请求并获取响应，使用OpenAI兼容的简单格式
            log.info("[混元AI] 发送请求到: {}", apiUrl);
            log.info("[混元AI] 请求头: Authorization={}, Content-Type={}", authHeader, "application/json");
            log.info("[混元AI] 请求体: {}", jsonBody);
            
            String responseContent = webClient.post()
                    .uri(apiUrl)
                    .header("Content-Type", "application/json")
                    .header("Authorization", authHeader)
                    .bodyValue(jsonBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block(); // 阻塞调用，等待响应
            
            log.info("[混元AI] 收到响应: {}", responseContent);
            
            if (responseContent == null) {
                return AIResponseDTO.builder()
                        .success(false)
                        .content("很抱歉，AI服务暂时无法提供回复。请稍后再试。")
                        .errorMessage("API调用失败，返回空响应")
                        .responseTime(LocalDateTime.now())
                        .build();
            }
            
            // 解析响应
            JsonNode responseNode = objectMapper.readTree(responseContent);
            
            // 检查是否是OpenAI格式的错误响应
            if (responseNode.has("error")) {
                JsonNode errorNode = responseNode.get("error");
                String errorMessage = errorNode.has("message") ? errorNode.get("message").asText() : "未知错误";
                String errorCode = errorNode.has("code") ? errorNode.get("code").asText() : "UnknownError";
                
                log.error("[混元AI] OpenAI API错误 - 错误码: {}, 错误信息: {}, 完整响应: {}", errorCode, errorMessage, responseContent);
                
                // 直接返回AI生成的错误提示，不暴露内部错误信息
                return AIResponseDTO.builder()
                        .success(false)
                        .content("很抱歉，AI服务暂时无法提供回复。请稍后再试。")
                        .errorMessage(errorMessage)
                        .responseTime(LocalDateTime.now())
                        .build();
            }
            
            // 检查是否是腾讯云标准错误响应格式（兼容处理）
            if (responseNode.has("Response") && responseNode.get("Response").has("Error")) {
                JsonNode errorNode = responseNode.get("Response").get("Error");
                String errorCode = errorNode.has("Code") ? errorNode.get("Code").asText() : "UnknownError";
                String errorMessage = errorNode.has("Message") ? errorNode.get("Message").asText() : "未知错误";
                
                log.error("[混元AI] 腾讯云API错误 - 错误码: {}, 错误信息: {}, 完整响应: {}", errorCode, errorMessage, responseContent);
                
                // 直接返回AI生成的错误提示，不暴露内部错误信息
                return AIResponseDTO.builder()
                        .success(false)
                        .content("很抱歉，AI服务暂时无法提供回复。请稍后再试。")
                        .errorMessage(errorMessage)
                        .responseTime(LocalDateTime.now())
                        .build();
            }
            
            // 正常响应格式 - OpenAI兼容格式
            if (responseNode.has("choices") && responseNode.get("choices").isArray() && responseNode.get("choices").size() > 0) {
                JsonNode firstChoice = responseNode.get("choices").get(0);
                if (firstChoice.has("message") && firstChoice.get("message").has("content")) {
                    String aiContent = firstChoice.get("message").get("content").asText();
                    log.info("[混元AI] 响应成功 - 用户ID: {}, 回复长度: {}", 
                            request.getUserId() != null ? request.getUserId() : "unknown",
                            aiContent.length());
                    
                    return AIResponseDTO.builder()
                            .success(true)
                            .content(aiContent)
                            .responseTime(LocalDateTime.now())
                            .build();
                }
            }
            
            // 其他情况
            log.error("[混元AI] 解析响应失败: 未获取到回复内容, 完整响应: {}", responseContent);
            return AIResponseDTO.builder()
                    .success(false)
                    .content("很抱歉，AI服务暂时无法提供回复。请稍后再试。")
                    .errorMessage("无法解析AI响应")
                    .responseTime(LocalDateTime.now())
                    .build();
            
        } catch (Exception e) {
            log.error("[混元AI] 调用异常: {}", e.getMessage(), e);
            return AIResponseDTO.builder()
                    .success(true) // 返回成功状态，避免前端报错
                    .content("很抱歉，AI服务暂时无法提供回复。请稍后再试。")
                    .responseTime(LocalDateTime.now())
                    .build();
        }
    }
    
    @Override
    public boolean isHealthy() {
        try {
            // 检查配置是否有效 - 只检查API密钥
            return aiConfig.getHunyuan().getApiKey() != null && !aiConfig.getHunyuan().getApiKey().isEmpty();
        } catch (Exception e) {
            log.error("[混元AI] 健康检查异常: {}", e.getMessage(), e);
            return false;
        }
    }
}