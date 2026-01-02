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
INSERT INTO `t_permission` (`id`, `name`, `code`, `type`, `path`, `component`, `icon`, `parent_id`, `module`, `sort`) VALUES
(1, '首页', 'HOME', 1, '/dashboard', 'dashboard/index', 'Home', 0, '核心功能', 1),
(2, '应用列表', 'APP_LIST', 1, '/app', 'app/AppList', 'Appstore', 0, '应用管理', 2),
(3, '个人中心', 'PROFILE', 1, '/profile', 'profile/index', 'User', 0, '用户设置', 3),
(4, '系统管理', 'SYSTEM_MANAGE', 1, '/system', 'Layout', 'Setting', 0, '系统管理', 10);

-- 分配角色权限（超级管理员拥有所有权限）
INSERT INTO t_role_permission (role_id, permission_id) VALUES
                                                           (1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16);

-- 普通用户拥有部分权限
INSERT INTO t_role_permission (role_id, permission_id) VALUES
                                                           (2, 6), (2, 8), (2, 9), (2, 15);