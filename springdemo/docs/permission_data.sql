-- t_permission表数据插入指令
-- 包含首页、应用列表、个人中心、系统管理等权限

-- 1. 首页权限
INSERT INTO `t_permission` (`name`, `code`, `type`, `path`, `component`, `icon`, `parent_id`, `module`, `sort`) 
VALUES ('首页', 'HOME', 1, '/dashboard', 'dashboard/index', 'Home', 0, '核心功能', 1);

-- 2. 应用列表权限
INSERT INTO `t_permission` (`name`, `code`, `type`, `path`, `component`, `icon`, `parent_id`, `module`, `sort`) 
VALUES ('应用列表', 'APP_LIST', 1, '/app', 'app/AppList', 'Appstore', 0, '应用管理', 2);

-- 3. 个人中心权限
INSERT INTO `t_permission` (`name`, `code`, `type`, `path`, `component`, `icon`, `parent_id`, `module`, `sort`) 
VALUES ('个人中心', 'PROFILE', 1, '/profile', 'profile/index', 'User', 0, '用户设置', 3);

-- 4. 系统管理权限（作为父权限）
INSERT INTO `t_permission` (`name`, `code`, `type`, `path`, `component`, `icon`, `parent_id`, `module`, `sort`) 
VALUES ('系统管理', 'SYSTEM_MANAGE', 1, '/system', 'Layout', 'Setting', 0, '系统管理', 10);

-- 5. 系统管理子权限 - 用户管理
INSERT INTO `t_permission` (`name`, `code`, `type`, `path`, `component`, `icon`, `parent_id`, `module`, `sort`) 
VALUES ('用户管理', 'USER_MANAGE', 1, '/system/user', 'system/User', 'User', (SELECT id FROM t_permission WHERE code='SYSTEM_MANAGE'), '系统管理', 11);

-- 6. 系统管理子权限 - 角色管理
INSERT INTO `t_permission` (`name`, `code`, `type`, `path`, `component`, `icon`, `parent_id`, `module`, `sort`) 
VALUES ('角色管理', 'ROLE_MANAGE', 1, '/system/role', 'system/Role', 'Team', (SELECT id FROM t_permission WHERE code='SYSTEM_MANAGE'), '系统管理', 12);

-- 7. 系统管理子权限 - 权限管理
INSERT INTO `t_permission` (`name`, `code`, `type`, `path`, `component`, `icon`, `parent_id`, `module`, `sort`) 
VALUES ('权限管理', 'PERMISSION_MANAGE', 1, '/system/permission', 'system/Permission', 'Lock', (SELECT id FROM t_permission WHERE code='SYSTEM_MANAGE'), '系统管理', 13);

-- 8. 系统管理子权限 - 日志管理
INSERT INTO `t_permission` (`name`, `code`, `type`, `path`, `component`, `icon`, `parent_id`, `module`, `sort`) 
VALUES ('日志管理', 'LOG_MANAGE', 1, '/system/log', 'system/Log', 'FileText', (SELECT id FROM t_permission WHERE code='SYSTEM_MANAGE'), '系统管理', 14);