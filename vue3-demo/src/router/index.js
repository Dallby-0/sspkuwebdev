import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import Layout from '../components/Layout.vue'
import { http } from '../utils/http.js'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {      path: '/',      redirect: '/home'    },
    {
      path: '/login',
      name: 'login',
      component: LoginView
    },
    // 主布局路由
    {
      path: '/',
      component: Layout,
      children: [
        {
          path: 'home',
          name: 'home',
          component: () => import('../views/HomeView.vue'),
          meta: { title: '首页' }
        },
        {
          path: 'app',
          name: 'app',
          component: () => import('../views/app/AppList.vue'),
          meta: { title: '应用列表' }
        },
        {
          path: 'profile',
          name: 'profile',
          component: () => import('../views/profile/index.vue'),
          meta: { title: '个人中心' }
        },
        {
          path: 'system',
          name: 'system',
          component: () => import('../views/system/index.vue'),
          meta: { title: '系统管理' }
        },
        {
          path: 'chat',
          name: 'chat',
          component: () => import('../views/ChatView.vue'),
          meta: { title: '聊天' }
        },
        // 应用跳转聊天界面
        {
          path: 'app/chat/:appId',
          name: 'appChat',
          component: () => import('../views/ChatView.vue'),
          meta: { title: '应用聊天' }
        }
      ]
    },
    // 保留原有的apps路由作为兼容
    {      path: '/apps',      redirect: '/app'    },
    // 从dashboard重定向到home
    {      path: '/dashboard',      redirect: '/home'    }
  ]
})

// 导航守卫：检查登录状态
router.beforeEach(async (to, from, next) => {
  // 白名单路由，不需要登录
  const whiteList = ['/login']
  
  // 获取本地存储的token
  const token = localStorage.getItem('token')
  
  // 如果访问登录页，直接放行
  if (whiteList.includes(to.path)) {
    next()
    return
  }
  
  // 如果没有token，重定向到登录页
  if (!token) {
    next('/login')
    return
  }
  
  try {
    // 验证token是否有效（这里可以调用后端验证接口）
    // 由于是模拟环境，我们暂时认为有token就是有效的
    // 实际项目中应该调用token验证接口
    next()
  } catch (error) {
    // token无效，清除token并重定向到登录页
    localStorage.removeItem('token')
    next('/login')
  }
})

export default router