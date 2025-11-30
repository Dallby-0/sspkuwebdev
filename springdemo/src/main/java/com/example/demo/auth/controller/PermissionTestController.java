package com.example.demo.auth.controller;

import com.example.demo.common.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试权限处理的控制器
 */
@RestController
@RequestMapping("/api/test")
public class PermissionTestController {

    /**
     * 需要SYSTEM_MANAGE权限的测试接口
     */
    @PreAuthorize("hasAuthority('SYSTEM_MANAGE')")
    @GetMapping("/require-system-manage")
    public ApiResponse requireSystemManagePermission() {
        return ApiResponse.success("您拥有SYSTEM_MANAGE权限");
    }

    /**
     * 模拟抛出AuthorizationDeniedException异常
     */
    @GetMapping("/simulate-authorization-denied")
    public ApiResponse simulateAuthorizationDenied() {
        throw new org.springframework.security.authorization.AuthorizationDeniedException("Access Denied", () -> false);
    }
}