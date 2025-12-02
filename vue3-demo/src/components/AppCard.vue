<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { Download, ChatDotSquare, User } from '@element-plus/icons-vue'

// 修改prop名称为app，与父组件传递的保持一致
const props = defineProps({ app: { type: Object, required: true } })

const router = useRouter()

// 处理卡片点击事件
function handleCardClick() {
  console.log('[DEBUG] AppCard clicked, appId:', props.app.id)
  // 直接跳转到聊天界面，传递应用ID
  router.push({ path: '/chat', query: { appId: props.app.id } })
}

// 计算属性
const isFree = computed(() => Number(props.app.price) === 0)
const priceLabel = computed(() => isFree.value ? '免费' : `¥${Number(props.app.price).toLocaleString()}`)

// 处理avatar中的额外空格
const avatarUrl = computed(() => {
  const url = props.app.avatar || ''
  // 移除可能存在的额外空格和反引号
  return url.replace(/[`\s]/g, '') || 'https://via.placeholder.com/80x80'
})
</script> 

<template>
  <el-card
    class="app-card"
    shadow="hover"
    border="0"
    @click="handleCardClick"
    style="cursor: pointer; transition: all 0.3s;"
  >
    <template #header>
      <div class="card-header">
        <img :src="avatarUrl" :alt="app.name"
             class="avatar"
        />
        <div class="header-info">
          <h3 class="app-name">{{ app.name }}</h3>
          <el-tag :type="isFree ? 'success' : 'warning'" size="small">
            {{ priceLabel }}
          </el-tag>
        </div>
      </div>
    </template>
    
    <div class="card-content">
      <p class="description">{{ app.description }}</p>
      
      <div class="metrics">
        <el-rate :model-value="app.rating" disabled show-score score-template="{value}" />
        <div class="metric-item">
          <el-icon><Download /></el-icon>
          <span>{{ app.downloads }}</span>
        </div>
        <div class="metric-item">
          <el-icon><ChatDotSquare /></el-icon>
          <span>{{ app.reviews }}</span>
        </div>
      </div>
      
      <div v-if="app.author" class="author">
        <el-icon><User /></el-icon>
        <span>作者: {{ app.author }}</span>
      </div>
      
      <div v-if="app.publishedAt" class="published-at">
        发布于: {{ new Date(app.publishedAt).toLocaleDateString() }}
      </div>
      
      <div v-if="app.tags && app.tags.length" class="tags">
        <el-tag v-for="t in app.tags" :key="t" size="small" effect="plain" type="info" round>{{ t }}</el-tag>
      </div>
    </div>
  </el-card>
</template>

<style scoped>
.app-card {
  height: 100%;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.app-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  object-fit: cover;
}

.header-info {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.app-name {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.card-content {
  padding: 12px 0 0 0;
}

.description {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.metrics {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 12px;
}

.metric-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
}

.author {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.published-at {
  font-size: 12px;
  color: #c0c4cc;
  margin-bottom: 12px;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
</style>
