package com.example.demo.app.controller;

import com.example.demo.app.entity.Role;
import com.example.demo.app.service.RoleService;
import com.example.demo.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roles")
public class RoleController {
    
    @Autowired
    private RoleService roleService;
    
    @GetMapping
    public ApiResponse getAllRoles() {
        return ApiResponse.success(roleService.findAll());
    }
    
    @GetMapping("/{id}")
    public ApiResponse getRoleById(@PathVariable Long id) {
        Role role = roleService.findById(id);
        if (role != null) {
            return ApiResponse.success(role);
        } else {
            return ApiResponse.error(404, "角色不存在");
        }
    }
    
    @PostMapping
    public ApiResponse createRole(@RequestBody Role role) {
        boolean result = roleService.create(role);
        if (result) {
            return ApiResponse.success("创建成功");
        } else {
            return ApiResponse.error(500, "创建失败");
        }
    }
    
    @PutMapping("/{id}")
    public ApiResponse updateRole(@PathVariable Long id, @RequestBody Role role) {
        role.setId(id);
        boolean result = roleService.update(role);
        if (result) {
            return ApiResponse.success("更新成功");
        } else {
            return ApiResponse.error(500, "更新失败");
        }
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse deleteRole(@PathVariable Long id) {
        boolean result = roleService.delete(id);
        if (result) {
            return ApiResponse.success("删除成功");
        } else {
            return ApiResponse.error(500, "删除失败");
        }
    }
}