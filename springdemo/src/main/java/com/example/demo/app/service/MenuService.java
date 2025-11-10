package com.example.demo.app.service;

import com.example.demo.app.vo.MenuDTO;
import java.util.List;

/**
 * 菜单服务接口，提供菜单相关操作
 */
public interface MenuService {
    /**
     * 根据用户ID获取可访问的菜单列表
     *
     * @param userId 用户ID
     * @return 菜单DTO列表
     */
    List<MenuDTO> getUserMenus(Long userId);
}