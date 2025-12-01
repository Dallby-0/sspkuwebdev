-- 插入测试用户数据（密码: admin123）
INSERT INTO t_user (username, password, nickname, email, status) VALUES
                                                                     ('admin', '$2a$10$J6W6HfU5wq6fR6v0JfYb.eR3bY9G6M5G5U5V5U5W5A5S5D5F5', '管理员', 'admin@example.com', 1),
                                                                     ('user1', '$2a$10$J6W6HfU5wq6fR6v0JfYb.eR3bY9G6M5G5U5V5U5W5A5S5D5F5', '普通用户1', 'user1@example.com', 1),
                                                                     ('user2', '$2a$10$J6W6HfU5wq6fR6v0JfYb.eR3bY9G6M5G5U5V5U5W5A5S5D5F5', '普通用户2', 'user2@example.com', 1);

-- 插入角色数据
INSERT INTO t_role (name, code, description) VALUES
                                                 ('超级管理员', 'ADMIN', '系统管理员，拥有所有权限'),
                                                 ('普通用户', 'USER', '普通用户，拥有基本权限'),
                                                 ('开发人员', 'DEVELOPER', '开发人员，拥有开发相关权限'),
                                                 ('测试人员', 'TESTER', '测试人员，拥有测试相关权限'),
                                                 ('运维人员', 'OPERATOR', '运维人员，拥有运维相关权限');

-- 分配用户角色
INSERT INTO t_user_role (user_id, role_id) VALUES
                                               (1, 1), -- admin拥有超级管理员角色
                                               (2, 2), -- user1拥有普通用户角色
                                               (3, 2); -- user2拥有普通用户角色

-- 插入基础权限数据
INSERT INTO t_permission (name, code, type, path, component, icon, parent_id, module, sort) VALUES
                                                                                                ('系统管理', 'SYSTEM_MANAGE', 1, '/system', 'Layout', 'Setting', 0, '系统', 1),
                                                                                                ('用户管理', 'USER_MANAGE', 1, '/system/user', 'system/User', 'User', 1, '系统', 2),
                                                                                                ('角色管理', 'ROLE_MANAGE', 1, '/system/role', 'system/Role', 'Role', 1, '系统', 3),
                                                                                                ('权限管理', 'PERMISSION_MANAGE', 1, '/system/permission', 'system/Permission', 'Permission', 1, '系统', 4),
                                                                                                ('团队管理', 'TEAM_MANAGE', 1, '/team', 'Layout', 'Team', 0, '团队', 5),
                                                                                                ('我的团队', 'MY_TEAM', 1, '/team/my', 'team/MyTeam', 'UserGroup', 5, '团队', 6),
                                                                                                ('应用管理', 'APP_MANAGE', 1, '/app', 'Layout', 'App', 0, '应用', 7),
                                                                                                ('应用列表', 'APP_LIST', 1, '/app/list', 'app/AppList', 'List', 7, '应用', 8),
                                                                                                ('应用详情', 'APP_DETAIL', 1, '/app/detail', 'app/AppDetail', 'Detail', 7, '应用', 9),
                                                                                                ('登录日志', 'LOGIN_LOG', 1, '/system/log/login', 'system/LoginLog', 'FileText', 1, '系统', 10),
                                                                                                ('查看用户', 'VIEW_USER', 2, '', '', '', 2, '系统', 11),
                                                                                                ('新增用户', 'ADD_USER', 2, '', '', '', 2, '系统', 12),
                                                                                                ('编辑用户', 'EDIT_USER', 2, '', '', '', 2, '系统', 13),
                                                                                                ('删除用户', 'DELETE_USER', 2, '', '', '', 2, '系统', 14);

-- 分配角色权限（超级管理员拥有所有权限）
INSERT INTO t_role_permission (role_id, permission_id) VALUES
                                                           (1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14);

-- 普通用户拥有部分权限
INSERT INTO t_role_permission (role_id, permission_id) VALUES
                                                           (2, 6), (2, 8), (2, 9);
-- t_permission表数据插入指令（以下内容不一定有用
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