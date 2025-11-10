<template>
  <div class="login-container">
    <div class="login-form-wrapper">
      <h2 class="login-title">欢迎使用系统</h2>
      <el-tabs v-model="activeTab" class="login-tabs">
        <!-- 登录表单 -->
        <el-tab-pane label="登录" name="login">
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
        </el-tab-pane>

        <!-- 注册表单 -->
        <el-tab-pane label="注册" name="register">
          <el-form
            :model="registerForm"
            :rules="registerRules"
            ref="registerFormRef"
            label-position="top"
            class="login-form"
          >
            <el-form-item label="用户名" prop="username">
              <el-input
                v-model="registerForm.username"
                placeholder="请输入用户名"
                :prefix-icon="User"
                clearable
              />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input
                v-model="registerForm.password"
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
                @click="handleRegister"
                :loading="isRegistering"
              >
                {{ isRegistering ? '注册中...' : '注册' }}
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script>
import { User, Lock } from '@element-plus/icons-vue'
import { http } from '@/utils/http.js'

export default {
  name: 'LoginView',
  components: {
    User,
    Lock
  },
  created() {
    // 当用户进入登录页面时，检查localStorage中是否有token
    const token = localStorage.getItem('token')
    if (token) {
      // 如果有token，尝试获取用户信息
      this.checkTokenValidity()
    }
  },
  data() {
    return {
      activeTab: 'login', // 当前激活的选项卡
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
      registerForm: {
        username: '',
        password: ''
      },
      registerRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 30, message: '密码长度在 6 到 30 个字符', trigger: 'blur' }
        ]
      },
      isLoading: false,
      isRegistering: false
    }
  },
  methods: {
    // 检查token有效性
    async checkTokenValidity() {
      try {
        // 尝试获取用户信息
        const response = await http.get('/user/info')
        // 如果获取成功，跳转到home页面
        if (response) {
          console.log('Token有效，自动登录成功')
          this.$router.push('/home')
        }
      } catch (error) {
        // 如果获取失败，删除token
        console.error('Token无效或已过期:', error)
        localStorage.removeItem('token')
      }
    },
    
    // 处理注册
    async handleRegister() {
      this.$refs.registerFormRef.validate(async (valid) => {
        if (valid) {
          this.isRegistering = true
          try {
            // 发送注册请求
            const response = await http.post('/auth/register', this.registerForm)
            console.log('注册响应:', response)
            
            // 检查响应
            if (response == "注册成功") {
              this.$message.success({
                message: '注册成功',
                duration: 2000
              })
              // 注册成功后切换到登录选项卡
              this.activeTab = 'login'
              // 将注册的用户名填充到登录表单
              this.loginForm.username = this.registerForm.username
              // 清空注册表单的密码
              this.registerForm.password = ''
            } else {
              this.$message.error({
                message: response,
                duration: 2000
              })
            }
          } catch (error) {
            console.error('Register error:', error)
            this.$message.error(error.message || '注册失败，请重试')
          } finally {
            this.isRegistering = false
          }
        }
      })
    },
    
    async handleLogin() {
      this.$refs.loginFormRef.validate(async (valid) => {
        if (valid) {
          this.isLoading = true
          try {
            // 发送登录请求
            const response = await http.post('/auth/login', this.loginForm)
            console.log('登录响应:', response)
            
            // 检查响应中的token
            if (response.token) {
              localStorage.setItem('token', response.token)
              console.log('Token已存储到localStorage:', response.token)
              this.$message.success({
                message: '登录成功',
                duration: 2000
              })
              // 登录成功后重定向
              this.$router.push('/')
            } else if (response.data && response.data.token) {
              // 兼容data格式
              localStorage.setItem('token', response.data.token)
              console.log('Token(从data中)已存储到localStorage:', response.data.token)
              this.$message.success({
                message: '登录成功',
                duration: 2000
              })
              this.$router.push('/')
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