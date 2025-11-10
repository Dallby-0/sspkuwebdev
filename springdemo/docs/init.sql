-- 用户表
DROP TABLE IF EXISTS `t_user`;
CREATE TABLE `t_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `email` varchar(100) NOT NULL COMMENT '邮箱',
  `password` varchar(255) NOT NULL COMMENT '密码',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `status` tinyint DEFAULT 1 COMMENT '状态(0:禁用,1:启用)',
  `login_attempts` int DEFAULT 0 COMMENT '登录失败次数',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 角色表
DROP TABLE IF EXISTS `t_role`;
CREATE TABLE `t_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `name` varchar(50) NOT NULL COMMENT '角色名称',
  `code` varchar(50) NOT NULL COMMENT '角色编码',
  `description` varchar(255) DEFAULT NULL COMMENT '描述',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `is_default` tinyint DEFAULT 0 COMMENT '是否默认角色(0:否,1:是)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 权限表
DROP TABLE IF EXISTS `t_permission`;
CREATE TABLE `t_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `name` varchar(50) NOT NULL COMMENT '权限名称',
  `code` varchar(50) NOT NULL COMMENT '权限编码',
  `type` tinyint DEFAULT 1 COMMENT '权限类型(1:菜单,2:按钮)',
  `path` varchar(100) DEFAULT NULL COMMENT '路径',
  `component` varchar(100) DEFAULT NULL COMMENT '组件',
  `icon` varchar(50) DEFAULT NULL COMMENT '图标',
  `parent_id` bigint DEFAULT 0 COMMENT '父权限ID',
  `module` varchar(50) DEFAULT NULL COMMENT '权限模块',
  `sort` int DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户-角色关联表
DROP TABLE IF EXISTS `t_user_role`;
CREATE TABLE `t_user_role` (
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`,`role_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 角色-权限关联表
DROP TABLE IF EXISTS `t_role_permission`;
CREATE TABLE `t_role_permission` (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  PRIMARY KEY (`role_id`,`permission_id`),
  KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 团队表（已修正缺少id字段的问题）
DROP TABLE IF EXISTS `t_team`;
CREATE TABLE `t_team` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '团队ID',
  `name` varchar(100) NOT NULL COMMENT '团队名称',
  `description` varchar(255) DEFAULT NULL COMMENT '团队描述',
  `leader_id` bigint NOT NULL COMMENT '团队负责人ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 团队-成员关联表
DROP TABLE IF EXISTS `t_team_member`;
CREATE TABLE `t_team_member` (
  `team_id` bigint NOT NULL COMMENT '团队ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_type` tinyint DEFAULT 1 COMMENT '团队内角色(1:普通成员,2:团队管理员)',
  `join_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
  PRIMARY KEY (`team_id`,`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 系统配置表
DROP TABLE IF EXISTS `t_system_config`;
CREATE TABLE `t_system_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `key` varchar(50) NOT NULL COMMENT '配置键',
  `value` varchar(500) DEFAULT NULL COMMENT '配置值',
  `description` varchar(255) DEFAULT NULL COMMENT '描述',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_key` (`key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 登录记录表
DROP TABLE IF EXISTS `t_login_record`;
CREATE TABLE `t_login_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `login_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
  `login_ip` varchar(50) DEFAULT NULL COMMENT '登录IP',
  `user_agent` varchar(255) DEFAULT NULL COMMENT '用户代理',
  `status` tinyint DEFAULT 1 COMMENT '状态(0:失败,1:成功)',
  `message` varchar(255) DEFAULT NULL COMMENT '消息',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入预设角色数据
INSERT INTO `t_role` (`name`, `code`, `description`, `is_default`) VALUES
('超级管理员', 'SUPER_ADMIN', '系统最高权限', 0),
('系统管理员', 'SYSTEM_ADMIN', '系统管理权限', 0),
('团队负责人', 'TEAM_LEADER', '团队创建和管理', 0),
('团队管理员', 'TEAM_ADMIN', '团队协助管理', 0),
('普通用户', 'REGULAR_USER', '基础使用权限', 1);

-- 插入测试用户数据
-- 密码: password
INSERT INTO `t_user` (`username`, `email`, `password`, `nickname`, `status`)
VALUES ('testuser', 'testuser@example.com', '$2a$10$h9eJ3YgU3nqIeK5Kd3K2Oe7QZ8W9T1Y2U3I4O5P6A7S8D9F0G7H', '测试用户', 1);

-- 将测试用户关联到普通用户角色
INSERT INTO `t_user_role` (`user_id`, `role_id`)
SELECT u.id, r.id FROM `t_user` u, `t_role` r
WHERE u.username = 'testuser' AND r.code = 'REGULAR_USER';

-- 插入示例数据
INSERT INTO t_app(name, description, full_description, avatar, category, price, rating, downloads, reviews, author, published_at)
VALUES
('智能客服助手', '基于大语言模型的智能客服系统，支持多轮对话和知识库检索',
 '这是一个功能强大的智能客服系统，能够理解用户意图，提供准确回答。支持多轮对话、知识库检索、情感分析等功能。',
 'https://via.placeholder.com/80x80', 'customer-service', 0.00, 4.8, 1200, 156, 'AI团队', '2024-01-15'),
('内容创作大师', 'AI驱动的内容生成和优化工具，支持多种文体创作',
 '专业的内容创作工具，利用AI技术帮助用户快速生成高质量内容。支持文章、广告文案、社交媒体内容等多种文体的创作和优化。',
 'https://via.placeholder.com/80x80', 'content-creation', 0.00, 4.9, 980, 123, '创作工坊', '2024-01-10');
