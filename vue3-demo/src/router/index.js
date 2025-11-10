import { createRouter, createWebHistory } from 'vue-router'
const Login = () => import('@/views/LoginView.vue')
const Home = () => import('@/views/HomeView.vue')
const Dashboard = () => import('@/views/dashboard/index.vue')
const UserManage = () => import('@/views/user/index.vue')
const RoleManage = () => import('@/views/role/index.vue')
const ContentManage = () => import('@/views/content/index.vue')
const Statistics = () => import('@/views/statistics/index.vue')

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/dashboard' },
    { path: '/login', name: 'login', component: Login, meta: { requiresAuth: false } },
    // 主布局路由，包含所有需要登录的页面
    {
      path: '/',
      component: Home,
      meta: { requiresAuth: true },
      children: [
        { path: '/dashboard', name: 'dashboard', component: Dashboard },
        { path: '/users', name: 'users', component: UserManage },
        { path: '/roles', name: 'roles', component: RoleManage },
        { path: '/content', name: 'content', component: ContentManage },
        { path: '/statistics', name: 'statistics', component: Statistics }
      ]
    }
  ],
})

// 路由守卫：检查token是否存在
router.beforeEach((to, from, next) => {
  const requiresAuth = to.meta.requiresAuth !== false
  const hasToken = localStorage.getItem('token')
  
  if (requiresAuth && !hasToken) {
    // 需要登录但没有token，重定向到登录页
    next({ name: 'login', query: { redirect: to.fullPath } })
  } else if (to.name === 'login' && hasToken) {
    // 已登录但访问登录页，重定向到首页
    next({ path: '/dashboard' })
  } else {
    // 正常访问
    next()
  }
})

export default router