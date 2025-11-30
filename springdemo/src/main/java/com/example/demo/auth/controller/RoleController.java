package com.example.demo.auth.controller;

import com.example.demo.auth.entity.Role;
import com.example.demo.auth.service.RoleService;
import com.example.demo.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @GetMapping
    public ApiResponse getAllRoles() {
        List<Role> roles = roleService.findAll();
        return ApiResponse.success(roles);
    }

    @GetMapping("/{id}")
    public ApiResponse getRoleById(@PathVariable Long id) {
        Role role = roleService.findById(id);
        if (role == null) {
            return ApiResponse.fail(404, "角色不存在");
        }
        return ApiResponse.success(role);
    }

    @PostMapping
    public ApiResponse createRole(@RequestBody Role role) {
        boolean result = roleService.create(role);
        if (result) {
            return ApiResponse.success("创建成功");
        }
        return ApiResponse.fail(500, "创建失败");
    }

    @PutMapping("/{id}")
    public ApiResponse updateRole(@PathVariable Long id, @RequestBody Role role) {
        role.setId(id);
        boolean result = roleService.update(role);
        if (result) {
            return ApiResponse.success("更新成功");
        }
        return ApiResponse.fail(500, "更新失败");
    }

    @DeleteMapping("/{id}")
    public ApiResponse deleteRole(@PathVariable Long id) {
        boolean result = roleService.delete(id);
        if (result) {
            return ApiResponse.success("删除成功");
        }
        return ApiResponse.fail(500, "删除失败");
    }

    /**
     * 为角色分配权限
     */
    @PostMapping("/{id}/permissions")
    public ApiResponse assignPermissions(@PathVariable Long id, @RequestBody List<Long> permissionIds) {
        boolean result = roleService.assignPermissions(id, permissionIds);
        if (result) {
            return ApiResponse.success("权限分配成功");
        }
        return ApiResponse.fail(500, "权限分配失败");
    }
}