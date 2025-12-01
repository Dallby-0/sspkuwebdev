import axios from 'axios'
import mockAuth from '../mock/auth.js'

const USE_MOCK = (import.meta.env.VITE_USE_MOCK ?? 'true') !== 'false'
const BASE_API = import.meta.env.VITE_BASE_API || '/api'

const http = axios.create({
  baseURL: BASE_API,
  timeout: 15000,
  withCredentials: false,
  headers: {
    'Accept': 'application/json',
    'Content-Type': 'application/json'
  }
})

// 请求拦截：注入 Token 并添加调试信息
http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  
  // 添加调试信息
  console.log('=== HTTP Request Debug Info ===')
  console.log('URL:', config.url)
  console.log('Method:', config.method)
  console.log('Headers:', JSON.stringify(config.headers, null, 2))
  if (config.method === 'post' || config.method === 'put' || config.method === 'patch') {
    console.log('Body:', JSON.stringify(config.data, null, 2))
  }
  console.log('==============================')
  
  return config
})

// 模拟API处理
if (USE_MOCK) {
  // 拦截请求并返回模拟数据
  http.interceptors.request.use((config) => {
    // 处理注册请求
    if (config.url === '/auth/register' && config.method === 'post') {
      const { username, password } = config.data
      // 简单的注册验证
      if (username && password && username.length >= 3 && password.length >= 6) {
        return Promise.resolve({
          data: {
            code: 200,
            message: 'success',
            data: {
              id: Math.floor(Math.random() * 1000),
              username: username,
              nickname: username,
              email: username + '@example.com',
              status: 1
            },
            timestamp: Date.now()
          },
          status: 200,
          statusText: 'OK',
          headers: {},
          config: config
        })
      } else {
        return Promise.resolve({
          data: {
            code: 400,
            message: '用户名或密码格式不正确',
            data: null,
            timestamp: Date.now()
          },
          status: 200,
          statusText: 'OK',
          headers: {},
          config: config
        })
      }
    }
    // 处理登录请求
    if (config.url === '/auth/login' && config.method === 'post') {
      const { username, password } = config.data
      const mockResponse = mockAuth.login(username, password)
      return Promise.resolve({
        data: mockResponse,
        status: 200,
        statusText: 'OK',
        headers: {},
        config: config
      })
    }
    // 处理获取用户信息请求
    if (config.url === '/user/info' && config.method === 'get') {
      const mockResponse = {
        "code": 200,
        "message": "success",
        "data": {
          "lastLoginTime": "2025-11-10T20:26:29",
          "permissions": [],
          "nickname": "管理员",
          "id": 1,
          "avatar": null,
          "email": "admin@example.com",
          "username": "admin",
          "status": 1
        },
        "timestamp": Date.now()
      }
      return Promise.resolve({
        data: mockResponse,
        status: 200,
        statusText: 'OK',
        headers: {},
        config: config
      })
    }
    // 处理删除用户请求（调试用）
    if (config.url === '/admin/delete-user' && config.method === 'post') {
      const { username } = config.data
      // 简单的模拟删除逻辑
      if (username && username.trim()) {
        return Promise.resolve({
          data: {
            code: 200,
            message: '删除用户成功',
            data: {
              username: username,
              deleted: true
            },
            timestamp: Date.now()
          },
          status: 200,
          statusText: 'OK',
          headers: {},
          config: config
        })
      } else {
        return Promise.resolve({
          data: {
            code: 400,
            message: '用户名不能为空',
            data: null,
            timestamp: Date.now()
          },
          status: 200,
          statusText: 'OK',
          headers: {},
          config: config
        })
      }
    }
    
    // 处理获取菜单请求
    if (config.url === '/menus/current' && config.method === 'get') {
      const mockResponse = {
        "code": 200,
        "message": "success",
        "data": [
          {
            "id": 1,
            "name": "首页",
            "code": "HOME",
            "path": "/home",
            "component": "home/index",
            "icon": "HomeFilled",
            "parentId": 0,
            "module": "核心功能",
            "sort": 1,
            "children": []
          },
          {
            "id": 2,
            "name": "应用列表",
            "code": "APP_LIST",
            "path": "/app",
            "component": "app/AppList",
            "icon": "Document",
            "parentId": 0,
            "module": "应用管理",
            "sort": 2,
            "children": []
          },
          {
            "id": 3,
            "name": "个人中心",
            "code": "PROFILE",
            "path": "/profile",
            "component": "profile/index",
            "icon": "User",
            "parentId": 0,
            "module": "用户设置",
            "sort": 3,
            "children": []
          }
        ],
        "timestamp": Date.now()
      }
      return Promise.resolve({
        data: mockResponse,
        status: 200,
        statusText: 'OK',
        headers: {},
        config: config
      })
    }
    return config
  })
}

// 响应拦截：统一处理后端的 {code,message,data,timestamp} 并添加调试信息
http.interceptors.response.use(
  (response) => {
    // 添加响应调试信息
    console.log('=== HTTP Response Debug Info ===')
    console.log('URL:', response.config.url)
    console.log('Status:', response.status)
    console.log('Headers:', JSON.stringify(response.headers, null, 2))
    console.log('Data:', JSON.stringify(response.data, null, 2))
    console.log('===============================')
    
    // 二进制下载等直接放行
    const rt = response.request?.responseType
    const ct = response.headers?.['content-type'] || ''
    if (rt === 'blob' || rt === 'arraybuffer' || ct.includes('octet-stream')) {
      return response
    }

    const payload = response.data
    // 按后端统一结构解包
    if (payload && typeof payload === 'object' && 'code' in payload && 'data' in payload) {
      if (payload.code === 200 || payload.code === 0) return payload.data
      const err = new Error(payload.message || '业务失败')
      err.code = payload.code
      err.response = response
      throw err
    }
    // 非统一结构（极少数兼容场景）
    return payload
  },
  (error) => {
    // 添加错误调试信息
    console.log('=== HTTP Error Debug Info ===')
    if (error.response) {
      console.log('URL:', error.config.url)
      console.log('Status:', error.response.status)
      console.log('Error Data:', JSON.stringify(error.response.data, null, 2))
    } else if (error.request) {
      console.log('URL:', error.config?.url)
      console.log('Error:', 'Network error - no response received')
    } else {
      console.log('Error:', error.message)
    }
    console.log('=============================')
    
    if (error.response) {
      const p = error.response.data
      const msg = p?.message || `HTTP ${error.response.status}`
      const err = new Error(msg)
      err.code = p?.code ?? error.response.status
      err.response = error.response
      throw err
    } else if (error.request) {
      throw new Error('网络不可用或服务器无响应')
    } else {
      throw new Error(error.message || '请求发生错误')
    }
  }
)

export { http, USE_MOCK }
