<template>
  <div class="home">
    <h2 class="page-title">欢迎使用智能体平台</h2>
    
    <!-- 数据统计卡片 -->
    <div class="stats-container">
      <div class="stat-card">
        <div class="stat-icon stat-icon-primary">
          <el-icon :icon="Document" />
        </div>
        <div class="stat-content">
          <div class="stat-number">13</div>
          <div class="stat-label">智能应用数量</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon stat-icon-success">
          <el-icon :icon="DownloadIcon" />
        </div>
        <div class="stat-content">
          <div class="stat-number">10,250</div>
          <div class="stat-label">累计下载次数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon stat-icon-warning">
          <el-icon :icon="StarFilled" />
        </div>
        <div class="stat-content">
          <div class="stat-number">4.6</div>
          <div class="stat-label">平均评分</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon stat-icon-info">
          <el-icon><User /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-number">1,200+</div>
          <div class="stat-label">活跃用户数</div>
        </div>
      </div>
    </div>
    
    <!-- 热门应用区域 -->
    <div class="hot-apps-section">
      <h3 class="section-title">热门应用推荐</h3>
      <div class="hot-apps-list">
        <AppCard 
          v-for="app in hotApps" 
          :key="app.id" 
          :app="app"
          @click="goToApp(app.id)"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Document, Download, StarFilled, User } from '@element-plus/icons-vue'
import AppCard from '@/components/AppCard.vue'
import { getApps } from '@/data/getApps'

const router = useRouter()
const hotApps = ref([])

// 获取热门应用（按下载量排序）
async function fetchHotApps() {
  try {
    const apps = await getApps()
    // 按下载量排序并取前6个
    hotApps.value = apps
      .sort((a, b) => (b.downloads || 0) - (a.downloads || 0))
      .slice(0, 6)
  } catch (error) {
    console.error('获取热门应用失败:', error)
  }
}

// 跳转到应用详情
function goToApp(appId) {
  // 如果有应用详情页，可以跳转到详情页
  // router.push(`/app/detail/${appId}`)
}

onMounted(() => {
  fetchHotApps()
})
</script>

<style scoped>
.home {
  height: 100%;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
}

/* 统计卡片 */
.stats-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  transition: all 0.3s ease;
}

.stat-card:hover {
  box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 16px;
}

.stat-icon-primary {
  background-color: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.stat-icon-success {
  background-color: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.stat-icon-warning {
  background-color: rgba(230, 162, 60, 0.1);
  color: #e6a23c;
}

.stat-icon-info {
  background-color: rgba(144, 147, 153, 0.1);
  color: #909399;
}

.stat-content {
  flex: 1;
}

.stat-number {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  line-height: 1;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

/* 热门应用区域 */
.hot-apps-section {
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
}

.hot-apps-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .stats-container {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .hot-apps-list {
    grid-template-columns: 1fr;
  }
  
  .page-title {
    font-size: 20px;
  }
}

@media (max-width: 480px) {
  .stats-container {
    grid-template-columns: 1fr;
  }
  
  .stat-card {
    padding: 16px;
  }
  
  .stat-icon {
    width: 40px;
    height: 40px;
    font-size: 20px;
  }
  
  .stat-number {
    font-size: 20px;
  }
}
</style>