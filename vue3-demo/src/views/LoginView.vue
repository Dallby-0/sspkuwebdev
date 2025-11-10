<template>
  <div class="login-container">
    <div class="login-form-wrapper">
      <h2 class="login-title">欢迎登录</h2>
      <el-form
        :model="loginForm"
        :rules="loginRules"
        ref="loginFormRef"
        label-position="top"
        class="login-form"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            class="login-button"
            @click="handleLogin"
            :loading="isLoading"
          >
            {{ isLoading ? '登录中...' : '登录' }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import { User, Lock } from '@element-plus/icons-vue'

export default {
  name: 'LoginView',
  components: {
    User,
    Lock
  },
  data() {
    return {
      loginForm: {
        username: '',
        password: ''
      },
      loginRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 30, message: '密码长度在 6 到 30 个字符', trigger: 'blur' }
        ]
      },
      isLoading: false
    }
  },
  methods: {
    async handleLogin() {
      this.$refs.loginFormRef.validate(async (valid) => {
        if (valid) {
          this.isLoading = true
          try {
            // 发送登录请求
            const response = await this.$http.post('/auth/login', this.loginForm)
            console.log('登录响应:', response)
            
            // 检查响应中的token
            if (response.token) {
              localStorage.setItem('token', response.token)
              console.log('Token已存储到localStorage:', response.token)
              this.$message.success({
                message: '登录成功',
                duration: 2000
              })
              // 登录成功后重定向到首页
            this.$router.push('/dashboard')
            } else if (response.data && response.data.token) {
              // 兼容data格式
              localStorage.setItem('token', response.data.token)
              console.log('Token(从data中)已存储到localStorage:', response.data.token)
              this.$message.success({
                message: '登录成功',
                duration: 2000
              })
              this.$router.push('/dashboard')
            } else {
              console.error('响应中没有token')
              this.$message.error({
                message: '登录失败：未返回token',
                duration: 2000
              })
            }
          } catch (error) {
            console.error('Login error:', error)
            this.$message.error(error.message || '登录失败，请重试')
          } finally {
            this.isLoading = false
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.login-form-wrapper {
  width: 100%;
  max-width: 400px;
  padding: 2rem;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.login-title {
  text-align: center;
  margin-bottom: 2rem;
  color: #303133;
}

.login-form {
  width: 100%;
}

.login-button {
  width: 100%;
  padding: 0.75rem 0;
  font-size: 1rem;
}
</style>