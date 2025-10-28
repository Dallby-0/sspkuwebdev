package com.example.demo.app.controller;

import com.example.demo.app.entity.Permission;
import com.example.demo.app.service.PermissionService;
import com.example.demo.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/permissions")
public class PermissionController {
    
    @Autowired
    private PermissionService permissionService;
    
    @GetMapping
    public ApiResponse getAllPermissions() {
        return ApiResponse.success(permissionService.findAll());
    }
    
    @GetMapping("/{id}")
    public ApiResponse getPermissionById(@PathVariable Long id) {
        Permission permission = permissionService.findById(id);
        if (permission != null) {
            return ApiResponse.success(permission);
        } else {
            return ApiResponse.error(404, "权限不存在");
        }
    }
    
    @PostMapping
    public ApiResponse createPermission(@RequestBody Permission permission) {
        boolean result = permissionService.create(permission);
        if (result) {
            return ApiResponse.success("创建成功");
        } else {
            return ApiResponse.error(500, "创建失败");
        }
    }
    
    @PutMapping("/{id}")
    public ApiResponse updatePermission(@PathVariable Long id, @RequestBody Permission permission) {
        permission.setId(id);
        boolean result = permissionService.update(permission);
        if (result) {
            return ApiResponse.success("更新成功");
        } else {
            return ApiResponse.error(500, "更新失败");
        }
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse deletePermission(@PathVariable Long id) {
        boolean result = permissionService.delete(id);
        if (result) {
            return ApiResponse.success("删除成功");
        } else {
            return ApiResponse.error(500, "删除失败");
        }
    }
}