SET FOREIGN_KEY_CHECKS = 0;
-- 创建用户表
DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    email VARCHAR(100),
    status INT DEFAULT 1 COMMENT '1:正常, 2:禁用',
    login_attempts INT DEFAULT 0 COMMENT '登录失败次数',
    last_login_time DATETIME COMMENT '最后登录时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建角色表
DROP TABLE IF EXISTS t_role;
CREATE TABLE t_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建权限表
DROP TABLE IF EXISTS t_permission;
CREATE TABLE t_permission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    code VARCHAR(50) NOT NULL,
    type INT DEFAULT 1 COMMENT '1:菜单, 2:按钮',
    path VARCHAR(255),
    component VARCHAR(255),
    icon VARCHAR(50),
    parent_id BIGINT DEFAULT 0,
    module VARCHAR(50),
    sort INT DEFAULT 0
);

-- 创建用户角色关联表
DROP TABLE IF EXISTS t_user_role;
CREATE TABLE t_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES t_role(id) ON DELETE CASCADE
);

-- 创建角色权限关联表
DROP TABLE IF EXISTS t_role_permission;
CREATE TABLE t_role_permission (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES t_role(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES t_permission(id) ON DELETE CASCADE
);

-- 创建团队表（确保包含id字段）
DROP TABLE IF EXISTS t_team;
CREATE TABLE t_team (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    leader_id BIGINT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (leader_id) REFERENCES t_user(id)
);

-- 创建团队成员关联表
DROP TABLE IF EXISTS t_team_member;
CREATE TABLE t_team_member (
    team_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role_type INT DEFAULT 2 COMMENT '1:领导者, 2:成员',
    join_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (team_id, user_id),
    FOREIGN KEY (team_id) REFERENCES t_team(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE
);

-- 创建登录记录表
DROP TABLE IF EXISTS t_login_record;
CREATE TABLE t_login_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    login_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    login_ip VARCHAR(50),
    user_agent VARCHAR(255),
    status INT DEFAULT 1 COMMENT '1:成功, 2:失败',
    message VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE
);

-- 创建应用表
DROP TABLE IF EXISTS t_app;
CREATE TABLE t_app (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    full_description TEXT,
    avatar VARCHAR(255),
    category VARCHAR(50),
    price DECIMAL(10,2) DEFAULT 0.00,
    rating DECIMAL(3,2) DEFAULT 0.00,
    downloads INT DEFAULT 0,
    reviews INT DEFAULT 0,
    author VARCHAR(100),
    published_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 插入测试用户数据（密码: admin123）
INSERT INTO t_user (username, password, nickname, email, status) VALUES
('admin', '$2a$10$fny4cPx5pbYWRRfUhk5dPuE.1iZF8lEsizL2ucrVqI9In5IxHcaIW', '管理员', 'admin@example.com', 1),
('user1', '$2a$10$fny4cPx5pbYWRRfUhk5dPuE.1iZF8lEsizL2ucrVqI9In5IxHcaIW', '普通用户1', 'user1@example.com', 1),
('user2', '$2a$10$fny4cPx5pbYWRRfUhk5dPuE.1iZF8lEsizL2ucrVqI9In5IxHcaIW', '普通用户2', 'user2@example.com', 1);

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

SET FOREIGN_KEY_CHECKS = 1;