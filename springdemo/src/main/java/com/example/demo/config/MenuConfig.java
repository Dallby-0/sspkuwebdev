package com.example.demo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 菜单配置类，用于存储不同用户可显示的菜单配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "menu")
public class MenuConfig {
    // 存储不同用户类型可访问的菜单列表
    // key: 用户类型标识，如 "admin", "user", "guest"
    // value: 该用户类型可访问的菜单ID列表
    private Map<String, List<Long>> accessibleMenus = new HashMap<>();
}