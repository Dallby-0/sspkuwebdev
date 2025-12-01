package com.example.demo.app.controller;

import com.example.demo.app.service.MenuService;
import com.example.demo.app.vo.MenuDTO;
import com.example.demo.common.ApiResponse;
import com.example.demo.common.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 菜单控制器，提供菜单相关接口
 */
@RestController
@RequestMapping("/api/menus")
public class MenuController {

    @Autowired
    private MenuService menuService;

    /**
     * 获取当前登录用户的菜单列表
     * @return 用户可访问的菜单列表
     */
    @GetMapping("/current")
    public ApiResponse getCurrentUserMenus() {
        try {
            // 使用SecurityUtils获取当前用户ID
            Long userId = SecurityUtils.getCurrentUserId();
            if (userId == null) {
                return ApiResponse.fail(401, "用户未认证或不存在");
            }

            // 调用菜单服务获取用户菜单
            List<MenuDTO> menus = menuService.getUserMenus(userId);

            return ApiResponse.success(menus);
        } catch (Exception e) {
            return ApiResponse.fail(500, "获取菜单失败：" + e.getMessage());
        }
    }
}