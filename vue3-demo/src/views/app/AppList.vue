<template>
  <div class="app-list">
    <h2 class="page-title">应用列表</h2>
    
    <!-- 搜索和筛选区域 -->
    <div class="search-filter-section">
      <div class="search-box">
        <el-input
          v-model="searchText"
          placeholder="搜索应用名称或描述"
          prefix-icon="Search"
          clearable
          @input="handleSearch"
        />
      </div>
      <div class="filter-box">
        <el-select v-model="sortBy" placeholder="排序方式" @change="handleSort"
          clearable
          style="width: 150px"
        >
          <el-option 
            v-for="option in sortOptions" 
            :key="option.value" 
            :label="option.label" 
            :value="option.value"
          />
        </el-select>
      </div>
    </div>
    
    <!-- 条件渲染区域 -->
    <div v-if="loading">
      <el-loading 
        text="加载中..." 
        fullscreen
      />
    </div>
    <div v-else-if="sortedList.length > 0" class="apps-grid">
      <div v-for="app in sortedList" :key="app.id" class="app-card-container">
        <AppCard 
          :app="app"
          @click="viewAppDetail(app.id)"
        />
      </div>
    </div>
    <div v-else class="empty-state">
      <el-empty description="暂无应用数据" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import AppCard from '@/components/AppCard.vue'
import { http } from '@/utils/http.js'

const router = useRouter()
const list = ref([])
const loading = ref(false)
const error = ref('')
const sortBy = ref('default') // 排序方式
const searchText = ref('') // 搜索关键词

// 排序选项
const sortOptions = [
  { label: '默认排序', value: 'default' },
  { label: '按名称', value: 'name' },
  { label: '按下载量', value: 'downloads' },
  { label: '按评分', value: 'rating' },
  { label: '按评论数', value: 'reviews' }
]

// 计算排序后的列表
const sortedList = computed(() => {
  if (!list.value.length) return []
  
  // 先过滤
  let filtered = [...list.value]
  if (searchText.value) {
    const searchLower = searchText.value.toLowerCase()
    filtered = filtered.filter(app => 
      (app.name || '').toLowerCase().includes(searchLower) ||
      (app.description || '').toLowerCase().includes(searchLower)
    )
  }
  
  // 再排序
  const sorted = [...filtered]
  
  switch (sortBy.value) {
    case 'name':
      // 按名称升序排列（A-Z）
      return sorted.sort((a, b) => (a.name || '').localeCompare(b.name || ''))
    case 'downloads':
      // 按下载量降序排列（多的在前）
      return sorted.sort((a, b) => (b.downloads || 0) - (a.downloads || 0))
    case 'rating':
      // 按评分降序排列（高的在前）
      return sorted.sort((a, b) => (b.rating || 0) - (a.rating || 0))
    case 'reviews':
      // 按评论数降序排列（多的在前）
      return sorted.sort((a, b) => (b.reviews || 0) - (a.reviews || 0))
    default:
      // 默认排序（可能是原始顺序或按ID）
      return sorted
  }
})

// Mock数据，用于演示
const mockApps = [
  {
    "id": 1,
    "name": "智能客服助手",
    "description": "基于大语言模型的智能客服系统，支持多轮对话和知识库检索",
    "fullDescription": "这是一个功能强大的智能客服系统，能够理解用户意图，提供准确回答。支持多轮对话、知识库检索、情感分析等功能。",
    "avatar": "https://via.placeholder.com/80x80",
    "category": "customer-service",
    "price": 0,
    "rating": 4.8,
    "downloads": 1200,
    "reviews": 156,
    "author": "AI团队",
    "publishedAt": "2024-01-15",
    "tags": null,
    "features": null,
    "scenarios": null
  },
  {
    "id": 2,
    "name": "内容创作大师",
    "description": "AI驱动的内容生成和优化工具，支持多种文体创作",
    "fullDescription": "专业的内容创作工具，利用AI技术帮助用户快速生成高质量内容。支持文章、广告文案、社交媒体内容等多种文体的创作和优化。",
    "avatar": "https://via.placeholder.com/80x80",
    "category": "content-creation",
    "price": 0,
    "rating": 4.9,
    "downloads": 980,
    "reviews": 123,
    "author": "创作工坊",
    "publishedAt": "2024-01-10",
    "tags": null,
    "features": null,
    "scenarios": null
  }
]

// 获取应用列表
async function fetchApps() {
  loading.value = true
  error.value = ''
  try {
    // 调用真实API获取应用列表
    const response = await http.get('/api/apps')
    console.log('获取到的应用列表:', response)
    
    // 确保数据是数组格式
    if (Array.isArray(response)) {
      list.value = response
    } else {
      console.error('应用列表数据格式错误，使用mock数据', response)
      // 在开发环境中使用mock数据作为备用
      list.value = mockApps
    }
  } catch (e) {
    console.warn('获取应用列表失败，使用mock数据', e)
    // API调用失败时使用mock数据
    list.value = mockApps
  } finally {
    loading.value = false
  }
}

// 处理搜索
function handleSearch() {
  // 搜索逻辑在计算属性中处理
}

// 处理排序
function handleSort() {
  // 排序逻辑在计算属性中处理
}

// 查看应用详情 - 跳转到聊天界面
function viewAppDetail(appId) {
  console.log('[DEBUG] viewAppDetail called with appId:', appId)
  // 跳转到聊天界面，传递应用ID
  router.push({ path: '/chat', query: { appId } })
}

onMounted(() => {
  fetchApps()
})
</script>

<style scoped>
.app-list {
  height: 100%;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
}

/* 搜索和筛选区域 */
.search-filter-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  gap: 20px;
}

.search-box {
  flex: 1;
  max-width: 400px;
}

.filter-box {
  display: flex;
  gap: 10px;
}

/* 应用列表网格 */
.apps-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

/* 应用卡片容器 */
.app-card-container {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: flex-start;
}

/* 空状态 */
.empty-state {
  margin: 60px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .search-filter-section {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-box {
    max-width: 100%;
  }
  
  .filter-box {
    justify-content: center;
  }
  
  .apps-grid {
    grid-template-columns: 1fr;
  }
  
  .page-title {
    font-size: 20px;
  }
}
</style>