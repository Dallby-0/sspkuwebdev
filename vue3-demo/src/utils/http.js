import axios from 'axios'
import mockAuth from '../mock/auth.js'
import mockMenus from '../mock/menus.js'
import { ElMessage } from 'element-plus'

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

// 请求拦截：注入 Token
http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// 模拟API处理
if (USE_MOCK) {
  // 拦截请求并返回模拟数据
  http.interceptors.request.use((config) => {
    console.log('===== 模拟API请求拦截 =====')
    console.log('请求URL:', config.url)
    console.log('请求方法:', config.method)
    console.log('请求头:', config.headers)
    console.log('请求数据:', config.data)
    
    // 处理登录请求
    if (config.url === '/auth/login' && config.method === 'post') {
      const { username, password } = config.data
      console.log('处理登录请求:', { username, password })
      const mockResponse = mockAuth.login(username, password)
      console.log('登录模拟响应:', mockResponse)
      return Promise.resolve({
        data: mockResponse,
        status: 200,
        statusText: 'OK',
        headers: {},
        config: config
      })
    }
    
    // 处理获取菜单请求
    if (config.url === '/menus/current' && config.method === 'get') {
        console.log('处理菜单请求')
        // 检查是否有token
        const token = config.headers.Authorization
        console.log('Authorization头:', token)
        
        if (!token || !token.startsWith('Bearer ')) {
          console.log('Token无效或缺失，返回401')
          const mockResponse = mockMenus.handleTokenError()
          return Promise.resolve({
            data: mockResponse,
            status: 401,
            statusText: 'Unauthorized',
            headers: {},
            config: config
          })
        }
        
        // 模拟有效token的响应 - 直接返回数组形式的菜单数据
        console.log('Token有效，直接返回菜单数组')
        // 创建直接的菜单数组响应
        const directMenuArray = [
          {
            "id": 1,
            "name": "首页",
            "code": "dashboard",
            "path": "/dashboard",
            "component": "dashboard/index",
            "icon": "home",
            "parentId": 0,
            "module": "系统",
            "sort": 1,
            "children": []
          },
          {
            "id": 2,
            "name": "用户管理",
            "code": "user_manage",
            "path": "/users",
            "component": "user/index",
            "icon": "user",
            "parentId": 0,
            "module": "系统",
            "sort": 2,
            "children": []
          },
          {
            "id": 3,
            "name": "角色管理",
            "code": "role_manage",
            "path": "/roles",
            "component": "role/index",
            "icon": "role",
            "parentId": 0,
            "module": "系统",
            "sort": 3,
            "children": []
          },
          {
            "id": 5,
            "name": "内容管理",
            "code": "content_manage",
            "path": "/content",
            "component": "content/index",
            "icon": "content",
            "parentId": 0,
            "module": "内容",
            "sort": 4,
            "children": []
          },
          {
            "id": 7,
            "name": "统计分析",
            "code": "statistics",
            "path": "/statistics",
            "component": "statistics/index",
            "icon": "chart",
            "parentId": 0,
            "module": "数据",
            "sort": 5,
            "children": []
          }
        ]
        
        console.log('直接返回菜单数组:', directMenuArray)
        // 绕过响应拦截器的数据结构处理，直接返回数组
        return Promise.resolve({
          data: directMenuArray,
          status: 200,
          statusText: 'OK',
          headers: {},
          config: config
        })
      }
    
    return config
  })
}

// 响应拦截：统一处理后端的 {code,message,data,timestamp}
http.interceptors.response.use(
  (response) => {
    console.log('===== 响应拦截器 =====')
    console.log('原始响应:', response)
    
    // 二进制下载等直接放行
    const rt = response.request?.responseType
    const ct = response.headers?.['content-type'] || ''
    if (rt === 'blob' || rt === 'arraybuffer' || ct.includes('octet-stream')) {
      return response
    }

    const payload = response.data
    console.log('响应数据payload:', payload)
    
    // 按后端统一结构解包
    if (payload && typeof payload === 'object' && 'code' in payload && 'data' in payload) {
      console.log('检测到统一结构响应，code:', payload.code)
      if (payload.code === 200) {
        console.log('成功响应，返回payload.data:', payload.data)
        return payload.data
      }
      
      // 处理token失效
      if (payload.code === 401) {
        localStorage.removeItem('token')
        ElMessage.error(payload.message || '登录已过期，请重新登录')
        // 延迟跳转到登录页，确保消息显示
        setTimeout(() => {
          window.location.href = '/login'
        }, 1500)
      }
      
      const err = new Error(payload.message || '业务失败')
      err.code = payload.code
      err.response = response
      throw err
    }
    // 非统一结构（极少数兼容场景）
    return payload
  },
  (error) => {
    if (error.response) {
      const p = error.response.data
      const msg = p?.message || `HTTP ${error.response.status}`
      const err = new Error(msg)
      err.code = p?.code ?? error.response.status
      err.response = error.response
      
      // 处理HTTP 401错误
      if (error.response.status === 401 || err.code === 401) {
        localStorage.removeItem('token')
        ElMessage.error(msg || '登录已过期，请重新登录')
        setTimeout(() => {
          window.location.href = '/login'
        }, 1500)
      }
      
      throw err
    } else if (error.request) {
      throw new Error('网络不可用或服务器无响应')
    } else {
      throw new Error(error.message || '请求发生错误')
    }
  }
)

export { http, USE_MOCK }
