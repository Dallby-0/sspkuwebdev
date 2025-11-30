package com.example.demo.auth.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Permission {
    private Long id;
    private String name;
    private String code;
    private Integer type;
    private String path;
    private String component;
    private String icon;
    private Long parentId;
    private String module;
    private Integer sort;
}