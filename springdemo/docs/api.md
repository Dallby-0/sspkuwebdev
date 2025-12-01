# API接口文档

## 基础信息

- **Base URL**: http://localhost:8080
- **认证方式**: JWT Token (Bearer Token)
- **Content-Type**: application/json

## 认证相关接口

### 用户登录

**POST /api/auth/login**

**请求体**:
```json
{
  "username": "admin",
  "password": "123456"
}
```

**成功响应** (200 OK):
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": 1,
      "username": "admin",
      "nickname": "管理员",
      "roles": ["ADMIN"]
    }
  }
}
```

### 用户登出

**POST /api/auth/logout**

**请求头**:
```
Authorization: Bearer {token}
```

**成功响应** (200 OK):
```json
{
  "code": 200,
  "message": "登出成功",
  "data": null
}
```

## AI聊天相关接口

### 发送聊天消息

**POST /api/chat/send**

**请求头**:
```
Authorization: Bearer {token}
```

**请求体**:
```json
{
  "sessionId": "1234567890",  // 可选，不传则创建新会话
  "content": "你好，请介绍一下自己",
  "modelConfig": {           // 可选，AI模型配置
    "temperature": 0.7,
    "maxTokens": 1000
  }
}
```

**成功响应** (200 OK):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "sessionId": "1234567890",
    "sessionTitle": "关于AI的介绍",
    "messages": [
      {
        "id": "msg_1",
        "sessionId": "1234567890",
        "role": "user",
        "content": "你好，请介绍一下自己",
        "createTime": "2025-11-30T21:45:30.123+08:00"
      },
      {
        "id": "msg_2",
        "sessionId": "1234567890",
        "role": "assistant",
        "content": "你好！我是一个AI助手，很高兴能够帮助你...",
        "createTime": "2025-11-30T21:45:31.456+08:00"
      }
    ]
  }
}
```

### 获取会话列表

**GET /api/chat/sessions**

**请求头**:
```
Authorization: Bearer {token}
```

**查询参数**:
- `page`: 页码 (默认1)
- `size`: 每页数量 (默认10)
- `status`: 状态筛选 (active/inactive，可选)

**成功响应** (200 OK):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 5,
    "pages": 1,
    "current": 1,
    "records": [
      {
        "id": "1234567890",
        "title": "关于AI的介绍",
        "status": "active",
        "messageCount": 4,
        "lastMessageTime": "2025-11-30T21:45:31.456+08:00",
        "createTime": "2025-11-30T21:40:00.000+08:00",
        "updateTime": "2025-11-30T21:45:31.456+08:00"
      },
      // 更多会话...
    ]
  }
}
```

### 获取会话消息

**GET /api/chat/sessions/{sessionId}/messages**

**请求头**:
```
Authorization: Bearer {token}
```

**查询参数**:
- `page`: 页码 (默认1)
- `size`: 每页数量 (默认50)
- `order`: 排序方式 (asc/desc，默认desc)

**成功响应** (200 OK):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 10,
    "pages": 1,
    "current": 1,
    "records": [
      {
        "id": "msg_10",
        "sessionId": "1234567890",
        "role": "assistant",
        "content": "这是最新的回复...",
        "createTime": "2025-11-30T21:45:31.456+08:00"
      },
      // 更多消息...
    ]
  }
}
```

### 更新会话标题

**PUT /api/chat/sessions/{sessionId}/title**

**请求头**:
```
Authorization: Bearer {token}
```

**请求体**:
```json
{
  "title": "更新后的会话标题"
}
```

**成功响应** (200 OK):
```json
{
  "code": 200,
  "message": "更新成功",
  "data": {
    "id": "1234567890",
    "title": "更新后的会话标题",
    "status": "active",
    "updateTime": "2025-11-30T21:50:00.000+08:00"
  }
}
```

### 删除会话

**DELETE /api/chat/sessions/{sessionId}**

**请求头**:
```
Authorization: Bearer {token}
```

**成功响应** (200 OK):
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

## 应用管理接口

### 获取用户信息

**GET /api/app/user/info**

**请求头**:
```
Authorization: Bearer {token}
```

**成功响应** (200 OK):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "admin",
    "nickname": "管理员",
    "roles": ["ADMIN"],
    "permissions": ["user:add", "user:edit", "user:delete"]
  }
}
```

### 获取菜单列表

**GET /api/app/menus**

**请求头**:
```
Authorization: Bearer {token}
```

**成功响应** (200 OK):
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "首页",
      "path": "/home",
      "icon": "home",
      "children": []
    },
    {
      "id": 2,
      "name": "聊天中心",
      "path": "/chat",
      "icon": "chat",
      "children": [
        {
          "id": 21,
          "name": "会话列表",
          "path": "/chat/sessions",
          "icon": "list"
        }
      ]
    }
  ]
}
```

## 错误响应格式

所有API错误响应遵循统一格式：

```json
{
  "code": 错误码,
  "message": "错误描述",
  "data": null
}
```

### 常见错误码

- **400 Bad Request**: 请求参数错误
- **401 Unauthorized**: 未授权，请重新登录
- **403 Forbidden**: 没有权限访问该资源
- **404 Not Found**: 请求的资源不存在
- **500 Internal Server Error**: 服务器内部错误

## API使用说明

1. 所有需要认证的接口必须在请求头中携带有效的JWT Token
2. 日期时间格式采用ISO 8601标准
3. 分页接口返回统一的分页结构
4. 文件上传接口使用multipart/form-data格式

## 版本控制

API采用URI版本控制，例如：
- `/api/v1/chat/send` - v1版本API
- `/api/v2/chat/send` - v2版本API