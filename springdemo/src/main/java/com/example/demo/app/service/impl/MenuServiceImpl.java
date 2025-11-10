package com.example.demo.app.service.impl;

import com.example.demo.app.entity.Permission;
import com.example.demo.app.mapper.PermissionMapper;
import com.example.demo.app.mapper.UserRoleMapper;
import com.example.demo.app.service.MenuService;
import com.example.demo.app.service.UserService;
import com.example.demo.app.vo.MenuDTO;
import com.example.demo.config.MenuConfig;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 菜单服务实现类
 */
@Service
public class MenuServiceImpl implements MenuService {

    @Autowired
    private PermissionMapper permissionMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private MenuConfig menuConfig;

    @Override
    public List<MenuDTO> getUserMenus(Long userId) {
        // 1. 获取用户类型
        String userType = getUserType(userId);

        // 2. 根据用户类型获取可访问的菜单ID列表
        List<Long> accessibleMenuIds = getAccessibleMenuIds(userType);

        // 3. 获取所有菜单
        List<Permission> allPermissions = permissionMapper.findAll();

        // 4. 过滤出用户可访问的菜单
        List<Permission> userPermissions = filterAccessiblePermissions(allPermissions, accessibleMenuIds);

        // 5. 将权限转换为菜单DTO
        List<MenuDTO> menuDTOs = convertToMenuDTOs(userPermissions);

        // 6. 构建菜单树
        return buildMenuTree(menuDTOs);
    }

    /**
     * 获取用户类型
     * @param userId 用户ID
     * @return 用户类型字符串
     */
    private String getUserType(Long userId) {
        // 根据用户角色判断用户类型
        Set<Long> roleIds = userService.getUserRoleIds(userId);
        if (roleIds.contains(1L)) { // 角色ID为1的是超级管理员
            return "super-admin";
        } else if (roleIds.contains(2L)) { // 角色ID为2的是系统管理员
            return "system-admin";
        } else if (roleIds.contains(3L)) { // 角色ID为3的是团队负责人
            return "team-leader";
        } else if (roleIds.contains(4L)) { // 角色ID为4的是团队管理员
            return "team-admin";
        } else {
            // 默认返回普通用户类型
            return "user";
        }
    }

    /**
     * 根据用户类型获取可访问的菜单ID列表
     * @param userType 用户类型
     * @return 菜单ID列表
     */
    private List<Long> getAccessibleMenuIds(String userType) {
        // 从配置中获取该用户类型可访问的菜单ID列表
        List<Long> menuIds = menuConfig.getAccessibleMenus().get(userType);
        if (menuIds == null) {
            // 如果配置中没有该用户类型，则返回空列表
            return Collections.emptyList();
        }
        return menuIds;
    }

    /**
     * 过滤出用户可访问的权限
     * @param allPermissions 所有权限
     * @param accessibleMenuIds 可访问的菜单ID列表
     * @return 用户可访问的权限列表
     */
    private List<Permission> filterAccessiblePermissions(List<Permission> allPermissions, List<Long> accessibleMenuIds) {
        if (accessibleMenuIds.isEmpty()) {
            // 如果可访问的菜单ID列表为空，说明没有任何限制，返回所有菜单
            return allPermissions;
        }
        return allPermissions.stream()
                .filter(permission -> accessibleMenuIds.contains(permission.getId()))
                .collect(Collectors.toList());
    }

    /**
     * 将权限列表转换为菜单DTO列表
     * @param permissions 权限列表
     * @return 菜单DTO列表
     */
    private List<MenuDTO> convertToMenuDTOs(List<Permission> permissions) {
        return permissions.stream()
                .filter(permission -> permission.getType() == 1) // 只处理菜单类型的权限（type=1）
                .map(this::convertToMenuDTO)
                .collect(Collectors.toList());
    }

    /**
     * 将单个权限转换为菜单DTO
     * @param permission 权限
     * @return 菜单DTO
     */
    private MenuDTO convertToMenuDTO(Permission permission) {
        MenuDTO menuDTO = new MenuDTO();
        BeanUtils.copyProperties(permission, menuDTO);
        menuDTO.setChildren(new ArrayList<>());
        return menuDTO;
    }

    /**
     * 构建菜单树
     * @param menuDTOs 菜单DTO列表
     * @return 菜单树（只包含根节点）
     */
    private List<MenuDTO> buildMenuTree(List<MenuDTO> menuDTOs) {
        // 创建一个映射，用于快速查找菜单
        Map<Long, MenuDTO> menuMap = new HashMap<>();
        for (MenuDTO menuDTO : menuDTOs) {
            menuMap.put(menuDTO.getId(), menuDTO);
        }

        // 构建菜单树
        List<MenuDTO> rootMenus = new ArrayList<>();
        for (MenuDTO menuDTO : menuDTOs) {
            if (menuDTO.getParentId() == null || menuDTO.getParentId() == 0) {
                // 根节点菜单
                rootMenus.add(menuDTO);
            } else {
                // 子节点菜单，添加到父菜单的children列表中
                MenuDTO parentMenu = menuMap.get(menuDTO.getParentId());
                if (parentMenu != null) {
                    parentMenu.getChildren().add(menuDTO);
                }
            }
        }

        // 对子菜单进行排序
        for (MenuDTO menuDTO : menuDTOs) {
            menuDTO.getChildren().sort(Comparator.comparingInt(MenuDTO::getSort));
        }

        // 对根菜单进行排序
        rootMenus.sort(Comparator.comparingInt(MenuDTO::getSort));

        return rootMenus;
    }
}