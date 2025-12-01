<template>
  <div class="chat-container">
    <!-- 聊天头部 -->
    <header class="chat-header">
      <h2>{{ chatTitle }}</h2>
      <div class="header-actions">
        <el-button type="text" @click="handleNewChat">
          <el-icon><Plus /></el-icon>
          新建会话
        </el-button>
        <el-button type="text" @click="handleDeleteChat" :disabled="!currentSessionId">
          <el-icon><Delete /></el-icon>
          删除会话
        </el-button>
      </div>
    </header>
    
    <!-- 聊天主体 -->
    <div class="chat-main">
      <!-- 左侧会话列表 -->
      <aside class="session-list">
        <div class="session-item" 
             v-for="session in sessions" 
             :key="session.id"
             :class="{ 'active': session.id === currentSessionId }"
             @click="switchSession(session.id, session.title)"
        >
          <div class="session-title">{{ session.title }}</div>
          <div class="session-last-message">{{ session.lastMessage || '暂无消息' }}</div>
        </div>
      </aside>
      
      <!-- 右侧聊天内容 -->
      <section class="chat-content">
        <div class="messages-container">
          <div v-for="message in messages" :key="message.id" class="message-item" :class="message.role">
            <div class="message-avatar">{{ message.role === 'user' ? '我' : 'AI' }}</div>
            <div class="message-content">{{ message.content }}</div>
          </div>
        </div>
        
        <!-- 输入区域 -->
        <div class="input-container">
          <el-input
            v-model="inputContent"
            type="textarea"
            placeholder="输入消息..."
            :rows="3"
            @keyup.enter.ctrl="sendMessage"
            resize="none"
          ></el-input>
          <div class="input-actions">
            <el-button type="primary" @click="sendMessage" :disabled="!inputContent.trim()">
              <el-icon><Message /></el-icon>
              发送
            </el-button>
            <el-button type="text" @click="sendMessage" :disabled="!inputContent.trim()">
              <el-icon><ArrowUp /></el-icon>
              Ctrl+Enter 发送
            </el-button>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { http } from '@/utils/http.js'
import { Plus, Delete, Message, ArrowUp } from '@element-plus/icons-vue'

// 响应式数据
const route = useRoute()
const chatTitle = ref('新会话')
const currentSessionId = ref(null)
const sessions = ref([])
const messages = ref([])
const inputContent = ref('')

// 获取会话列表
const fetchSessions = async () => {
  try {
    const response = await http.get('/chat/sessions')
    sessions.value = response || []
  } catch (error) {
    console.error('获取会话列表失败:', error)
  }
}

// 获取会话消息
const fetchMessages = async (sessionId) => {
  try {
    const response = await http.get(`/chat/sessions/${sessionId}/messages`)
    messages.value = response || []
  } catch (error) {
    console.error('获取会话消息失败:', error)
  }
}

// 发送消息
const sendMessage = async () => {
  if (!inputContent.value.trim()) return
  
  const content = inputContent.value.trim()
  inputContent.value = ''
  
  // 添加用户消息到界面
  const userMessage = {
    id: Date.now(),
    content,
    role: 'user',
    sessionId: currentSessionId.value
  }
  messages.value.push(userMessage)
  
  try {
    // 发送消息到后端
    const response = await http.post('/chat/message', {
      content,
      sessionId: currentSessionId.value
    })
    
    // 添加AI回复到界面
    if (response) {
      messages.value.push(response)
      
      // 更新当前会话ID和标题
      if (!currentSessionId.value) {
        currentSessionId.value = response.sessionId
        chatTitle.value = response.content.substring(0, 20) || '新会话'
        
        // 刷新会话列表
        fetchSessions()
      }
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    // 添加错误消息到界面
    messages.value.push({
      id: Date.now() + 1,
      content: '发送消息失败，请重试',
      role: 'ai',
      sessionId: currentSessionId.value
    })
  }
}

// 切换会话
const switchSession = (sessionId, title) => {
  currentSessionId.value = sessionId
  chatTitle.value = title
  fetchMessages(sessionId)
}

// 新建会话
const handleNewChat = () => {
  currentSessionId.value = null
  chatTitle.value = '新会话'
  messages.value = []
}

// 删除会话
const handleDeleteChat = async () => {
  if (!currentSessionId.value) return
  
  try {
    await http.delete(`/chat/sessions/${currentSessionId.value}`)
    // 刷新会话列表
    fetchSessions()
    // 新建会话
    handleNewChat()
  } catch (error) {
    console.error('删除会话失败:', error)
  }
}

// 初始化
onMounted(() => {
  fetchSessions()
  
  // 检查路由参数，是否从应用跳转过来
  if (route.query.appId) {
    console.log('从应用跳转过来，应用ID:', route.query.appId)
    // 这里可以根据appId加载特定的聊天配置或历史记录
  }
})
</script>

<style scoped>
.chat-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

/* 聊天头部 */
.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #e4e7ed;
}

.chat-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 12px;
}

/* 聊天主体 */
.chat-main {
  display: flex;
  flex: 1;
  overflow: hidden;
}

/* 左侧会话列表 */
.session-list {
  width: 280px;
  background-color: #f5f7fa;
  border-right: 1px solid #e4e7ed;
  overflow-y: auto;
}

.session-item {
  padding: 16px 20px;
  cursor: pointer;
  border-bottom: 1px solid #e4e7ed;
  transition: background-color 0.2s;
}

.session-item:hover {
  background-color: #ecf5ff;
}

.session-item.active {
  background-color: #ecf5ff;
  border-left: 4px solid #409eff;
}

.session-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.session-last-message {
  font-size: 12px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 右侧聊天内容 */
.chat-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.messages-container {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background-color: #fafafa;
}

.message-item {
  display: flex;
  margin-bottom: 16px;
  align-items: flex-start;
}

.message-item.user {
  justify-content: flex-end;
}

.message-item.ai {
  justify-content: flex-start;
}

.message-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background-color: #409eff;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  margin: 0 8px;
  flex-shrink: 0;
}

.message-item.user .message-avatar {
  background-color: #67c23a;
}

.message-content {
  max-width: 70%;
  padding: 12px 16px;
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.5;
  word-wrap: break-word;
}

.message-item.user .message-content {
  background-color: #409eff;
  color: #fff;
  border-bottom-right-radius: 2px;
}

.message-item.ai .message-content {
  background-color: #fff;
  color: #303133;
  border: 1px solid #e4e7ed;
  border-bottom-left-radius: 2px;
}

/* 输入区域 */
.input-container {
  padding: 20px;
  background-color: #fff;
  border-top: 1px solid #e4e7ed;
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 12px;
}
</style>
