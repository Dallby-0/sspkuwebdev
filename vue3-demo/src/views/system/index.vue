<template>
  <div class="system-manage">
    <h2 class="page-title">系统管理</h2>
    
    <div class="system-content">
      <el-alert 
        title="系统管理模块"
        type="info" 
        show-icon
        description="系统管理模块包含用户管理、角色权限、系统设置等功能"
      />
      <div class="system-cards">
        <div class="system-card"
             @click="goToFeature('user-manage')"
        >
          <div class="card-icon card-icon-primary">
            <el-icon><User /></el-icon>
          </div>
          <div class="card-content">
            <h3 class="card-title">用户管理</h3>
            <p class="card-desc">管理平台用户、权限和角色</p>
          </div>
          <el-icon class="card-arrow"><ArrowRight /></el-icon>
        </div>
        
        <div class="system-card"
             @click="goToFeature('role-manage')"
        >
          <div class="card-icon card-icon-success">
            <el-icon><UserFilled /></el-icon>
          </div>
          <div class="card-content">
            <h3 class="card-title">角色权限管理</h3>
            <p class="card-desc">配置角色权限和访问控制</p>
          </div>
          <el-icon class="card-arrow"><ArrowRight /></el-icon>
        </div>
        
        <div class="system-card"
             @click="goToFeature('system-settings')"
        >
          <div class="card-icon card-icon-warning">
            <el-icon><Setting /></el-icon>
          </div>
          <div class="card-content">
            <h3 class="card-title">系统设置</h3>
            <p class="card-desc">配置系统参数和全局设置</p>
          </div>
          <el-icon class="card-arrow"><ArrowRight /></el-icon>
        </div>
        
        <div class="system-card"
             @click="goToFeature('log-manage')"
        >
          <div class="card-icon card-icon-info">
            <el-icon><Document /></el-icon>
          </div>
          <div class="card-content">
            <h3 class="card-title">日志管理</h3>
            <p class="card-desc">查看系统日志和操作记录</p>
          </div>
          <el-icon class="card-arrow"><ArrowRight /></el-icon>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { User, UserFilled, Setting, Document, ArrowRight } from '@element-plus/icons-vue'

// 前往功能页面
function goToFeature(feature) {
  switch (feature) {
    case 'user-manage':
      ElMessage.info('用户管理功能开发中')
      break
    case 'role-manage':
      ElMessage.info('角色权限管理功能开发中')
      break
    case 'system-settings':
      ElMessage.info('系统设置功能开发中')
      break
    case 'log-manage':
      ElMessage.info('日志管理功能开发中')
      break
    default:
      ElMessage.warning('功能不存在')
  }
}
</script>

<style scoped>
.system-manage {
  height: 100%;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
}

.system-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.system-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.system-card {
  background-color: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.system-card:hover {
  box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.card-icon {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
}

.card-icon-primary {
  background-color: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.card-icon-success {
  background-color: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.card-icon-warning {
  background-color: rgba(230, 162, 60, 0.1);
  color: #e6a23c;
}

.card-icon-info {
  background-color: rgba(144, 147, 153, 0.1);
  color: #909399;
}

.card-content {
  flex: 1;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 4px 0;
}

.card-desc {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.card-arrow {
  color: #c0c4cc;
  font-size: 16px;
  transition: color 0.3s ease;
}

.system-card:hover .card-arrow {
  color: #409eff;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .system-cards {
    grid-template-columns: 1fr;
  }
  
  .page-title {
    font-size: 20px;
  }
  
  .system-card {
    padding: 20px;
  }
}
</style>