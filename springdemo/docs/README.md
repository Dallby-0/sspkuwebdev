# Spring Boot 演示项目文档

## 项目概述

这是一个基于Spring Boot的后端演示项目，集成了用户认证、权限管理和AI聊天功能。项目采用分层架构设计，包括控制层、服务层、数据访问层等，实现了完整的业务流程和数据处理能力。

## 主要功能模块

### 1. 用户认证与授权
- JWT令牌认证机制
- 基于角色的权限控制
- 用户登录记录管理

### 2. AI聊天功能
- 聊天会话管理
- 消息收发功能
- 虚拟AI响应服务

### 3. 应用管理
- 系统菜单配置
- 用户角色管理

## 技术栈

- **后端框架**: Spring Boot 3.x
- **ORM框架**: MyBatis
- **数据库**: MySQL
- **认证技术**: JWT (JSON Web Token)
- **构建工具**: Maven

## 项目结构

```
src/
├── main/
│   ├── java/com/example/demo/
│   │   ├── auth/          # 认证相关模块
│   │   ├── app/           # 应用管理模块
│   │   ├── chat/          # AI聊天模块
│   │   ├── common/        # 公共工具类
│   │   └── DemoApplication.java  # 应用主入口
│   └── resources/
│       ├── mapper/        # MyBatis映射文件
│       └── application.yml # 应用配置
└── test/                  # 测试代码
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+

### 数据库初始化

1. 创建数据库
```sql
CREATE DATABASE demo_db;
CREATE USER 'demo_user'@'%' IDENTIFIED BY 'demo_pass_123';
GRANT ALL PRIVILEGES ON demo_db.* TO 'demo_user'@'%';
FLUSH PRIVILEGES;
```

2. 执行初始化脚本
```bash
mysql -u demo_user -p demo_db < database/init/01-schema.sql
mysql -u demo_user -p demo_db < database/init/02-data.sql
mysql -u demo_user -p demo_db < database/init/chat_tables.sql
```

### 运行项目

```bash
mvn spring-boot:run
```

服务将在 http://localhost:8080 启动。

## 文档导航

- [系统架构](architecture.md) - 详细的系统架构设计
- [API接口文档](api.md) - RESTful API接口说明
- [数据库设计](database.md) - 数据库表结构设计

## 开发说明

### 添加新功能

1. 在对应的模块包下创建新的实体类、Mapper接口和XML文件
2. 实现Service层业务逻辑
3. 创建Controller处理HTTP请求
4. 确保在@MapperScan中包含新的Mapper包路径
5. 确保在type-aliases-package中包含新的实体类包路径

### 注意事项

- 所有实体类建议使用Lombok简化代码
- 数据库操作通过MyBatis实现，避免直接SQL拼接
- API设计遵循RESTful规范
- 异常处理统一使用全局异常处理器

## 许可证

本项目仅供演示和学习使用。