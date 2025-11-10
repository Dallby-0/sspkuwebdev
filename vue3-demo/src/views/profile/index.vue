<template>
  <div class="profile-page">
    <h2 class="page-title">个人中心</h2>
    
    <div class="profile-container">
      <!-- 用户信息卡片 -->
      <div class="user-info-card">
        <div class="avatar-section">
          <div class="avatar">
            <el-avatar :size="100" :src="userInfo.avatar || defaultAvatar" />
          </div>
          <div class="user-basic-info">
            <h3 class="user-name">{{ userInfo.name || '用户名' }}</h3>
            <p class="user-email">{{ userInfo.email || 'user@example.com' }}</p>
            <p class="user-role">{{ userInfo.role || '普通用户' }}</p>
          </div>
        </div>
        <div class="user-stats">
          <div class="stat-item">
            <div class="stat-value">{{ userInfo.downloadCount || 0 }}</div>
            <div class="stat-label">下载应用数</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ userInfo.favoriteCount || 0 }}</div>
            <div class="stat-label">收藏应用数</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ userInfo.usageDays || 0 }}</div>
            <div class="stat-label">使用天数</div>
          </div>
        </div>
      </div>
      
      <!-- 基本信息 -->
      <div class="info-section">
        <h3 class="section-title">基本信息</h3>
        <el-form label-position="top"
          :model="userInfo"
          class="user-form"
        >
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="用户名">
                <el-input v-model="userInfo.name" disabled />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="邮箱">
                <el-input v-model="userInfo.email" disabled />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="手机号">
                <el-input v-model="userInfo.phone" disabled />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="注册时间">
                <el-input v-model="userInfo.registerDate" disabled />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </div>
      
      <!-- 操作按钮 -->
      <div class="action-section">
        <el-button type="primary" @click="handleUpdateProfile">编辑资料</el-button>
        <el-button type="warning" @click="handleChangePassword">修改密码</el-button>
      </div>
      
      <!-- 调试功能区域 -->
      <div class="debug-section">
        <h3 class="section-title">调试功能</h3>
        <el-form label-position="top" class="debug-form">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="删除用户（调试用）">
                <el-input v-model="deleteUsername" placeholder="请输入要删除的用户名" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item>
                <el-button type="danger" @click="handleDeleteUser" :loading="isDeleting">
                  删除用户
                </el-button>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { http } from '@/utils/http.js'

// 用户信息 - 初始化为空对象，等待API数据
const userInfo = ref({})

const defaultAvatar = 'https://via.placeholder.com/100?text=User'

// 调试用变量
const deleteUsername = ref('')
const isDeleting = ref(false)

// 获取用户信息
async function fetchUserInfo() {
  try {
    // 调用真实API获取用户信息
    // 由于响应拦截器的处理，response已经是用户信息对象
    const response = await http.get('/user/info')
    console.log('获取到的用户信息:', response)
    
    // 映射API返回的数据到页面显示字段
    // 根据http.js中的模拟数据结构，调整字段映射
    userInfo.value = {
      // 基础信息
      name: response.nickname || response.username || '用户名',
      nickname: response.nickname,
      username: response.username,
      email: response.email || '未设置邮箱',
      
      // 其他信息（有些字段可能需要额外API获取，但为了演示我们保留原有字段）
      phone: userInfo.value.phone || '未设置手机号',
      role: response.role || (response.permissions && response.permissions.length > 0 ? '管理员' : '普通用户'), // 动态获取角色
      avatar: response.avatar,
      id: response.id,
      status: response.status,
      lastLoginTime: response.lastLoginTime,
      
      // 统计数据（暂时保留默认值，实际应用中可能需要额外API）
      downloadCount: userInfo.value.downloadCount || 0,
      favoriteCount: userInfo.value.favoriteCount || 0,
      usageDays: userInfo.value.usageDays || 0,
      registerDate: userInfo.value.registerDate || '未知'
    }
    
    console.log('处理后的用户信息:', userInfo.value)
  } catch (error) {
    ElMessage.error('获取用户信息失败')
    console.error('获取用户信息失败:', error)
    
    // 设置默认值避免页面空白
    userInfo.value = {
      name: '用户名',
      email: 'user@example.com',
      phone: '138****8888',
      role: '普通用户', // 错误情况下使用普通用户角色
      avatar: '',
      downloadCount: 0,
      favoriteCount: 0,
      usageDays: 0,
      registerDate: '未知'
    }
  }
}

// 编辑个人资料
function handleUpdateProfile() {
  ElMessage.info('编辑资料功能开发中')
}

// 修改密码
function handleChangePassword() {
  ElMessage.info('修改密码功能开发中')
}

// 删除用户（调试用）
async function handleDeleteUser() {
  if (!deleteUsername.value.trim()) {
    ElMessage.warning('请输入要删除的用户名')
    return
  }
  
  try {
    isDeleting.value = true
    // 调用删除用户API
    const response = await http.post('/admin/delete-user', {
      username: deleteUsername.value.trim()
    })
    
    console.log('删除用户响应:', response)
    ElMessage.success('删除用户成功')
    // 清空输入框
    deleteUsername.value = ''
  } catch (error) {
    console.error('删除用户失败:', error)
    ElMessage.error('删除用户失败: ' + (error.message || '未知错误'))
  } finally {
    isDeleting.value = false
  }
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
.profile-page {
  height: 100%;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
}

.profile-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 用户信息卡片 */
.user-info-card {
  background-color: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.avatar-section {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  gap: 30px;
}

.user-basic-info {
  flex: 1;
}

.user-name {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.user-email,
.user-role {
  color: #606266;
  margin: 0 0 4px 0;
}

.user-stats {
  display: flex;
  justify-content: space-around;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

/* 基本信息部分 */
.info-section {
  background-color: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
}

.user-form .el-form-item__label {
  font-weight: 500;
}

/* 操作按钮 */
.action-section {
  display: flex;
  gap: 12px;
  margin-top: 20px;
}

/* 调试功能区域样式 */
.debug-section {
  background-color: #f5f7fa;
  border-radius: 8px;
  padding: 24px;
  margin-top: 20px;
  border: 1px dashed #dcdfe6;
}

.debug-form .el-form-item__label {
  color: #606266;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .avatar-section {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }
  
  .user-stats {
    flex-direction: column;
    gap: 16px;
  }
  
  .stat-item {
    padding: 10px 0;
    border-bottom: 1px solid #f0f0f0;
  }
  
  .stat-item:last-child {
    border-bottom: none;
  }
  
  .action-section {
    flex-direction: column;
  }
  
  .page-title {
    font-size: 20px;
  }
}
</style>