package com.example.demo.app.vo;

import lombok.Data;
import java.util.List;

/**
 * 菜单DTO，用于前端显示左侧菜单
 */
@Data
public class MenuDTO {
    private Long id;
    private String name;
    private String code;
    private String path;
    private String component;
    private String icon;
    private Long parentId;
    private String module;
    private Integer sort;
    private List<MenuDTO> children;
}