# sspkuwebdev

## 项目功能

本项目是一个集成AI对话功能的Web应用，主要包含以下功能：

- **AI对话功能**：与AI模型进行智能对话，支持上下文理解
- **应用管理**：查看和管理各类应用卡片
- **用户认证**：包含登录、注册和权限管理
- **聊天会话**：支持多会话管理和历史记录查看

## 部署使用方式

### 1. 环境准备

- Docker 20.10+
- Docker Compose 1.29+

### 2. 配置API密钥

1. 编辑后端配置文件：
   ```
   springdemo/src/main/resources/application.yml
   ```

2. 在 `ai.hunyuan.api-key` 字段填入有效的API密钥：
   ```yaml
   ai:
     hunyuan:
       api-key: sk-your-api-key-here
   ```

### 3. Docker容器化部署

1. 在项目根目录执行以下命令启动所有服务：
   ```
   docker-compose up -d
   ```

2. 访问应用：
   - 打开浏览器访问 `http://localhost:80`
   - 默认账号密码可在后端数据库初始化脚本中查看

### 4. 对话功能使用

1. 登录应用后，进入应用列表页面
2. 在应用列表中找到需要使用的应用卡片
3. **点击应用卡片**进入对话界面
4. 在对话界面即可与AI进行交互

## 注意事项

- 确保AI API密钥正确配置，否则对话功能无法使用
- 对话功能只能通过点击应用卡片进入，无法直接访问
- 首次启动时，后端会自动初始化数据库表和基础数据

## 技术栈

- 后端：Java Spring Boot + MyBatis + MySQL
- 前端：Vue 3 + Vite + Tailwind CSS
- AI服务：基于腾讯混元大模型
- 容器化：Docker + Docker Compose