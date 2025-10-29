package com.example.demo.app.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemConfig {
    private Long id;
    private String key;
    private String value;
    private String description;
    private LocalDateTime updateTime;
}