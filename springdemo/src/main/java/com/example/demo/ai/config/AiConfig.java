package com.example.demo.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * AI服务配置类，用于管理AI模型的配置参数
 */
@Configuration
@ConfigurationProperties(prefix = "ai")
@Data
public class AiConfig {

    /**
     * 腾讯混元大模型配置
     */
    private Hunyuan hunyuan = new Hunyuan();

    /**
     * 是否启用AI服务
     */
    private boolean enabled = true;

    /**
     * 默认模型
     */
    private String defaultModel = "hunyuan-pro";

    /**
     * 腾讯混元大模型配置类
     */
    @Data
    public static class Hunyuan {
        /**
         * API密钥
         */
        private String apiKey = "sk-rhwxPVSftD5i92db6QyUnFeZlbt9uoVOBOWVpKSwvqBX3s4H";

        /**
         * API密钥ID
         */
        private String secretId;

        /**
         * API密钥Key
         */
        private String secretKey;

        /**
         * API端点
         */
        private String endpoint = "hunyuan.tencentcloudapi.com";

        /**
         * API版本
         */
        private String version = "2023-09-01";

        /**
         * 区域
         */
        private String region = "ap-beijing";

        /**
         * 默认模型
         */
        private String defaultModel = "hunyuan-turbos-latest";

        /**
         * 温度参数
         */
        private Float temperature = 0.7f;

        /**
         * 最大生成tokens
         */
        private Integer maxTokens = 2048;

        /**
         * 超时时间（毫秒）
         */
        private Integer timeout = 30000;
    }
}
