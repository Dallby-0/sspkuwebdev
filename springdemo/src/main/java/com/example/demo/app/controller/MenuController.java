package com.example.demo.app.controller;

import com.example.demo.auth.entity.User;
import com.example.demo.app.service.MenuService;
import com.example.demo.auth.service.UserService;
import com.example.demo.app.vo.MenuDTO;
import com.example.demo.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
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
    
    @Autowired
    private UserService userService;

    /**
     * 获取当前登录用户的菜单列表
     * @return 用户可访问的菜单列表
     */
    @GetMapping("/current")
    public ApiResponse getCurrentUserMenus() {
        try {
            // 从安全上下文中获取当前认证信息
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
                return ApiResponse.fail(401, "用户未认证");
            }

            // 获取用户详细信息
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String username = userDetails.getUsername();

            // 通过UserService获取用户信息
            User user = userService.findByUsername(username);
            if (user == null) {
                return ApiResponse.fail(404, "用户不存在");
            }
            
            Long userId = user.getId();

            // 调用菜单服务获取用户菜单
            List<MenuDTO> menus = menuService.getUserMenus(userId);

            return ApiResponse.success(menus);
        } catch (Exception e) {
            return ApiResponse.fail(500, "获取菜单失败：" + e.getMessage());
        }
    }
}