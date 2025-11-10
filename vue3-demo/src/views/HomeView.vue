<template>
  <div class="flex h-screen bg-gray-50">
    <!-- 左侧菜单 -->
    <aside class="w-64 bg-white shadow-md flex-shrink-0 overflow-y-auto">
      <div class="p-4 bg-blue-600 text-white text-center">
        <h1 class="text-xl font-bold">系统管理</h1>
      </div>
      <nav class="p-4">
        <div v-if="loading" class="text-center py-4">
          <div class="text-sm text-gray-500">加载中...</div>
        </div>
        <div v-else>
          <!-- 调试信息 -->
          <div class="mb-4 p-2 bg-blue-50 text-sm text-blue-800 rounded">
            <div>菜单数据状态：</div>
            <div>菜单数量: {{ menus.length }}</div>
            <div>是否为空数组: {{ menus.length === 0 }}</div>
          </div>
          
          <div v-if="menus.length > 0">
            <el-menu
              :default-active="activePath"
              class="el-menu-vertical"
              router
              @select="handleMenuSelect"
            >
              <el-menu-item
                v-for="menu in menus"
                :key="menu.id"
                :index="menu.path"
              >
                <template #title>
                  <span class="menu-icon">{{ getMenuIcon(menu.icon) }}</span>
                  <span>{{ menu.name }}</span>
                </template>
              </el-menu-item>
            </el-menu>
          </div>
          <div v-else class="text-center text-gray-500 py-4">
            暂无菜单权限
          </div>
        </div>
      </nav>
    </aside>
    
    <!-- 主内容区域 -->
    <main class="flex-1 overflow-y-auto p-6">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { http } from '@/utils/http.js'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/menu/style/css'
import 'element-plus/es/components/menu-item/style/css'

export default {
  name: 'HomeView',
  setup() {
    const route = useRoute()
    const router = useRouter()
    const menus = ref([])
    const loading = ref(false)
    
    console.log('HomeView组件初始化')
    console.log('localStorage中的token:', localStorage.getItem('token'))
    
    // 计算当前活动路径
    const activePath = computed(() => {
      return route.path || '/dashboard'
    })
    
    // 获取菜单列表
    const fetchMenus = async () => {
      console.log('开始获取菜单列表')
      loading.value = true
      try {
        console.log('发送菜单请求到 /menus/current')
        const menuData = await http.get('/menus/current')
        
        // 添加详细的调试日志
        console.log('菜单数据类型:', typeof menuData)
        console.log('菜单数据是数组吗:', Array.isArray(menuData))
        console.log('菜单数据长度:', menuData?.length || 0)
        console.log('菜单数据内容:', JSON.stringify(menuData, null, 2))
        
        // 确保menus是数组类型
        menus.value = Array.isArray(menuData) ? menuData : []
        console.log('设置后的menus:', menus.value)
      } catch (error) {
        console.error('获取菜单失败:', error)
        console.error('错误详情:', { code: error.code, message: error.message })
        menus.value = []
        // 注意：token过期的错误已经在http拦截器中处理了
        if (error.code !== 401) {
          ElMessage.error('获取菜单失败，请刷新页面重试')
        }
      } finally {
        loading.value = false
        console.log('菜单获取完成，当前loading状态:', loading.value)
      }
    }
    
    // 处理菜单选择
    const handleMenuSelect = (key) => {
      router.push(key)
    }
    
    // 获取菜单图标
    const getMenuIcon = (iconName) => {
      // 根据图标名称返回相应的图标字符
      const iconMap = {
        home: '🏠',
        user: '👤',
        role: '🛡️',
        content: '📝',
        chart: '📊'
      }
      return iconMap[iconName] || '📄'
    }
    
    // 组件挂载时获取菜单
    onMounted(() => {
      console.log('HomeView组件已挂载，准备获取菜单')
      fetchMenus()
    })
    
    return {
      menus,
      loading,
      activePath,
      handleMenuSelect,
      getMenuIcon
    }
  }
}
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>