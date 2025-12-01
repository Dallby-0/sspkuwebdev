<template>
  <div class="layout-container">
    <!-- 顶部导航栏 -->
    <header class="top-nav">
      <div class="nav-left">
        <div class="logo" @click="toggleSidebar" v-if="!isMobile">
          <el-icon><Menu /></el-icon>
        </div>
        <h1 class="system-title">智能体平台</h1>
      </div>
      <div class="nav-right">
        <span class="username">{{ username }}</span>
        <el-button type="text" @click="handleLogout" class="logout-btn">
          <el-icon><SwitchButton /></el-icon>
          退出
        </el-button>
      </div>
    </header>
    
    <!-- 主体内容 -->
    <div class="main-container">
      <!-- 左侧菜单 -->
      <aside 
        class="sidebar" 
        :class="{ 'sidebar-collapsed': collapsed && !isMobile }"
        v-if="!isMobile || !collapsed"
      >
        <el-menu
          :default-active="activeMenu"
          class="el-menu-vertical"
          @select="handleMenuSelect"
          background-color="#001529"
          text-color="#fff"
          active-text-color="#409EFF"
        >
          <template v-for="item in menuList" :key="item.id">
            <el-menu-item :index="item.path">
              <el-icon :icon="iconComponents[item.icon]" />
              <span>{{ item.name }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </aside>
      
      <!-- 内容区域 -->
      <main class="content" :class="{ 'content-expanded': collapsed && !isMobile }">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  HomeFilled, Document, User, Setting, Menu, SwitchButton
} from '@element-plus/icons-vue'
import { http } from '@/utils/http.js'

// 响应式数据
const collapsed = ref(false)
const isMobile = ref(false)
const menuList = ref([])
const userInfo = ref({})
// 初始化为空字符串，等待用户信息加载
const username = ref('')

// 图标组件映射 - 将API返回的图标名称映射到实际导入的图标组件
const iconComponents = {
  // API返回'Home'时使用HomeFilled
  Home: HomeFilled,
  HomeFilled,
  Document,
  User,
  Setting,
  // API返回'Appstore'时默认使用Document
  Appstore: Document
}

const router = useRouter()
const route = useRoute()

// 计算当前激活的菜单
const activeMenu = computed(() => {
  return route.path || '/home'
})

// 处理菜单选择
const handleMenuSelect = (key) => {
  router.push(key)
}

// 切换侧边栏
const toggleSidebar = () => {
  collapsed.value = !collapsed.value
}

const handleLogout = () => {
  // 退出登录逻辑
  localStorage.removeItem('token')
  router.push('/login')
}

// 获取用户信息的函数
const fetchUserInfo = async () => {
  try {
    // 由于响应拦截器的处理，response已经是payload.data部分（用户信息对象）
    const response = await http.get('/user/info')
    console.log('用户信息响应:', response)
    
    // 响应拦截器已经处理了状态码检查，这里直接使用返回的数据
    userInfo.value = response
    
    // 优先使用nickname字段
    username.value = response.nickname || response.username || '用户'
    console.log('设置的用户名:', username.value)
  } catch (error) {
    console.error('获取用户信息失败:', error)
    // 获取失败时仍显示默认文本，避免空白
    username.value = '用户'
    // 保留原有的错误处理逻辑
    localStorage.removeItem('token')
    router.push('/login')
  }
}

// 获取菜单的函数
const fetchMenus = async () => {
  try {
    // 由于响应拦截器的处理，response已经是payload.data部分（菜单数组）
    const response = await http.get('/menus/current')
    console.log('菜单响应:', response)
    
    // 完全根据获取的内容显示，只确保是数组
    let menus = []
    if (Array.isArray(response)) {
      // 过滤掉聊天菜单，只允许通过应用卡片进入聊天
      menus = response.filter(item => item.path !== '/chat')
      console.log('设置的菜单列表:', menus)
    } else {
      console.warn('菜单数据格式不正确，期望数组:', response)
      menus = []
    }
    
    menuList.value = menus
  } catch (error) {
    console.error('获取菜单失败:', error)
    // 出错时显示默认菜单，不包括聊天选项
    menuList.value = [
      {
        id: 'home',
        name: '首页',
        path: '/home',
        icon: 'Home'
      },
      {
        id: 'app',
        name: '应用',
        path: '/app',
        icon: 'Appstore'
      },
      {
        id: 'profile',
        name: '个人中心',
        path: '/profile',
        icon: 'User'
      },
      {
        id: 'system',
        name: '系统管理',
        path: '/system',
        icon: 'Setting'
      }
    ]
  }
}

// 监听窗口大小变化
const handleResize = () => {
  isMobile.value = window.innerWidth < 768
  if (isMobile.value) {
    collapsed.value = true
  }
}

onMounted(() => {
  handleResize()
  window.addEventListener('resize', handleResize)
  // 先获取用户信息，再获取菜单
  fetchUserInfo().then(() => {
    fetchMenus()
  })
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.layout-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  overflow: hidden;
}

/* 顶部导航栏 */
.top-nav {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  padding: 0 20px;
  z-index: 100;
}

.nav-left {
  display: flex;
  align-items: center;
}

.logo {
  margin-right: 20px;
  cursor: pointer;
  color: #606266;
  font-size: 20px;
}

.system-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.nav-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.username {
  color: #606266;
}

.logout-btn {
  color: #606266;
}

/* 主体内容 */
.main-container {
  display: flex;
  flex: 1;
  overflow: hidden;
}

/* 侧边栏 */
.sidebar {
  width: 240px;
  background-color: #001529;
  transition: width 0.3s;
  overflow-y: auto;
}

.sidebar-collapsed {
  width: 64px;
}

.sidebar-collapsed .el-menu-item__content {
  display: none;
}

/* 内容区域 */
.content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background-color: #f5f7fa;
  transition: margin-left 0.3s;
}

.content-expanded {
  margin-left: 0;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .sidebar {
    position: fixed;
    height: calc(100vh - 60px);
    z-index: 99;
  }
  
  .content {
    padding: 10px;
  }
  
  .system-title {
    font-size: 16px;
  }
}
</style>