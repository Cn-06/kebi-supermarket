<template>
  <div class="login-page">
    <div class="login-content">
      <div class="left-panel">
        <div class="brand-section">
          <div class="brand-logo">
            <svg viewBox="0 0 100 100" class="logo-svg">
              <defs>
                <linearGradient id="logoGradient" x1="0%" y1="0%" x2="100%" y2="100%">
                  <stop offset="0%" style="stop-color:#4F46E5"/>
                  <stop offset="100%" style="stop-color:#7C3AED"/>
                </linearGradient>
              </defs>
              <rect x="10" y="25" width="80" height="50" rx="8" fill="url(#logoGradient)"/>
              <rect x="25" y="35" width="15" height="30" rx="3" fill="white"/>
              <rect x="42" y="40" width="16" height="25" rx="3" fill="white"/>
              <rect x="63" y="35" width="12" height="30" rx="3" fill="white"/>
            </svg>
          </div>
          <h1 class="brand-title">克比超市</h1>
          <p class="brand-subtitle">智能零售管理系统</p>
        </div>
        
        <div class="decoration-circle circle-1"></div>
        <div class="decoration-circle circle-2"></div>
        <div class="decoration-circle circle-3"></div>
      </div>

      <div class="right-panel">
        <div class="login-box">
          <div class="login-header">
            <h2>欢迎回来</h2>
            <p>请登录您的账号</p>
          </div>

          <div class="role-tabs">
            <button 
              :class="['role-tab', { active: currentTab === 'admin' }]"
              @click="currentTab = 'admin'"
            >
              <span class="role-icon">💼</span>
              <span>管理员</span>
            </button>
            <button 
              :class="['role-tab', { active: currentTab === 'guest' }]"
              @click="currentTab = 'guest'"
            >
              <span class="role-icon">👤</span>
              <span>顾客</span>
            </button>
          </div>

          <form v-show="currentTab === 'admin'" @submit.prevent="handleAdminLogin" class="login-form">
            <div class="form-group">
              <label class="form-label">
                <span class="label-icon">👤</span>
                用户名
              </label>
              <div class="input-group">
                <span class="input-icon">👤</span>
                <input 
                  v-model="adminForm.username" 
                  type="text"
                  placeholder="请输入用户名" 
                  class="form-input"
                  autocomplete="username"
                />
              </div>
            </div>

            <div class="form-group">
              <label class="form-label">
                <span class="label-icon">🔒</span>
                密码
              </label>
              <div class="input-group">
                <span class="input-icon">🔒</span>
                <input 
                  v-model="adminForm.password" 
                  type="password"
                  placeholder="请输入密码" 
                  class="form-input"
                  autocomplete="current-password"
                />
              </div>
            </div>

            <button type="submit" class="submit-btn admin-btn" :loading="isLoading">
              管理员登录
            </button>
          </form>

          <form v-show="currentTab === 'guest'" @submit.prevent="handleUserLogin" class="login-form">
            <div class="form-group">
              <label class="form-label">
                <span class="label-icon">👤</span>
                用户名
              </label>
              <div class="input-group">
                <span class="input-icon">👤</span>
                <input 
                  v-model="guestForm.username" 
                  type="text"
                  placeholder="请输入用户名" 
                  class="form-input"
                  autocomplete="username"
                />
              </div>
            </div>

            <div class="form-group">
              <label class="form-label">
                <span class="label-icon">🔒</span>
                密码
              </label>
              <div class="input-group">
                <span class="input-icon">🔒</span>
                <input 
                  v-model="guestForm.password" 
                  type="password"
                  placeholder="请输入密码" 
                  class="form-input"
                  autocomplete="current-password"
                />
                <button type="button" class="toggle-password" @click="togglePassword">
                  {{ showPassword ? '🙈' : '👁' }}
                </button>
              </div>
            </div>

            <button type="submit" class="submit-btn" :loading="isLoading">
              登录购物
            </button>
            
            <button type="button" class="register-link" @click="showRegister = true">
              📝 注册新账号
            </button>
          </form>

          
        </div>
      </div>
    </div>

    <div v-if="showRegister" class="modal-overlay" @click.self="showRegister = false">
      <div class="register-modal">
        <div class="modal-header">
          <h3>创建新账号</h3>
          <button class="close-modal" @click="showRegister = false">×</button>
        </div>
        <form @submit.prevent="handleRegisterSubmit" class="register-form">
          <div class="form-row">
            <div class="form-group">
              <label>用户名 *</label>
              <input v-model="registerForm.username" placeholder="请输入用户名" class="form-input" />
            </div>
            <div class="form-group">
              <label>昵称</label>
              <input v-model="registerForm.nickname" placeholder="请输入昵称" class="form-input" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>密码 *</label>
              <input v-model="registerForm.password" type="password" placeholder="请设置密码" class="form-input" />
            </div>
            <div class="form-group">
              <label>确认密码 *</label>
              <input v-model="registerForm.confirmPassword" type="password" placeholder="请确认密码" class="form-input" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>手机号</label>
              <input v-model="registerForm.phone" placeholder="请输入手机号" class="form-input" />
            </div>
            <div class="form-group">
              <label>邮箱</label>
              <input v-model="registerForm.email" type="email" placeholder="请输入邮箱" class="form-input" />
            </div>
          </div>
          <button type="submit" class="submit-btn register-submit">
            立即注册
          </button>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '../api/auth'
import axios from '../api/axios'
import { ElMessage } from 'element-plus'

const router = useRouter()

const currentTab = ref('admin')
const showRegister = ref(false)
const showPassword = ref(false)
const isLoading = ref(false)

const guestForm = reactive({
  username: '',
  password: ''
})

const adminForm = reactive({
  username: '',
  password: ''
})

const registerForm = reactive({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: '',
  phone: '',
  email: ''
})

const togglePassword = () => {
  showPassword.value = !showPassword.value
}

const handleAdminLogin = async () => {
  if (!adminForm.username || !adminForm.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }
  
  isLoading.value = true
  try {
    const response = await login({ username: adminForm.username, password: adminForm.password })
    if (response.code === 200) {
      localStorage.setItem('token', response.data.token)
      localStorage.setItem('user', JSON.stringify(response.data.user))
      localStorage.setItem('role', 'ADMIN')
      ElMessage.success('欢迎您，管理员')
      router.push('/dashboard')
    } else {
      ElMessage.error(response.message)
    }
  } catch (error) {
    ElMessage.error('登录失败，请检查用户名和密码')
  } finally {
    isLoading.value = false
  }
}

const handleUserLogin = async () => {
  if (!guestForm.username || !guestForm.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }
  
  isLoading.value = true
  try {
    const response = await axios.post('/api/auth/login', {
      username: guestForm.username,
      password: guestForm.password
    })
    
    if (response.code === 200) {
      localStorage.setItem('token', response.data.token)
      localStorage.setItem('customer', JSON.stringify(response.data.user))
      localStorage.setItem('role', 'CUSTOMER')
      ElMessage.success('登录成功')
      router.push('/shop')
    } else {
      ElMessage.error(response.message || '登录失败')
    }
  } catch (error) {
    ElMessage.error('登录失败，请检查网络连接')
  } finally {
    isLoading.value = false
  }
}

const handleRegisterSubmit = async () => {
  if (!registerForm.username || !registerForm.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }
  
  if (registerForm.password !== registerForm.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  
  isLoading.value = true
  try {
    const response = await axios.post('/api/auth/register', {
      username: registerForm.username,
      nickname: registerForm.nickname || registerForm.username,
      password: registerForm.password,
      phone: registerForm.phone,
      email: registerForm.email
    })
    
    if (response.code === 200) {
      ElMessage.success('注册成功！请登录')
      showRegister.value = false
      guestForm.username = registerForm.username
      guestForm.password = ''
      Object.keys(registerForm).forEach(key => registerForm[key] = '')
    } else {
      ElMessage.error(response.message || '注册失败')
    }
  } catch (error) {
    ElMessage.error('注册失败，请检查网络连接')
  } finally {
    isLoading.value = false
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.login-content {
  display: flex;
  width: 100%;
  max-width: 1000px;
  background: white;
  border-radius: 32px;
  box-shadow: 0 25px 80px rgba(0, 0, 0, 0.2);
  overflow: hidden;
}

.left-panel {
  flex: 1;
  background: linear-gradient(135deg, #1e1b4b 0%, #312e81 50%, #4c1d95 100%);
  color: white;
  padding: 60px 50px;
  position: relative;
  overflow: hidden;
}

.brand-section {
  text-align: center;
  margin-bottom: 50px;
  position: relative;
  z-index: 1;
}

.brand-logo {
  width: 120px;
  height: 120px;
  margin: 0 auto 25px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
}

.logo-svg {
  width: 70px;
  height: 70px;
}

.brand-title {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 8px;
  background: linear-gradient(135deg, #c4b5fd 0%, #a78bfa 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.brand-subtitle {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.7);
}

.decoration-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.15;
}

.circle-1 {
  width: 300px;
  height: 300px;
  background: #818cf8;
  top: -100px;
  right: -50px;
  animation: float 8s ease-in-out infinite;
}

.circle-2 {
  width: 200px;
  height: 200px;
  background: #c084fc;
  bottom: -50px;
  left: -30px;
  animation: float 6s ease-in-out infinite reverse;
}

.circle-3 {
  width: 150px;
  height: 150px;
  background: #f472b6;
  top: 50%;
  left: 20%;
  animation: float 4s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(20px, -20px) scale(1.1); }
}

.right-panel {
  flex: 1;
  padding: 60px 50px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-box {
  width: 100%;
  max-width: 380px;
}

.login-header {
  text-align: center;
  margin-bottom: 35px;
}

.login-header h2 {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 8px;
}

.login-header p {
  font-size: 14px;
  color: #6b7280;
}

.role-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 30px;
}

.role-tab {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 14px;
  border: 2px solid #e5e7eb;
  border-radius: 14px;
  background: white;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
  font-weight: 500;
  color: #4b5563;
}

.role-tab:hover {
  border-color: #818cf8;
  background: rgba(129, 140, 248, 0.05);
}

.role-tab.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: transparent;
  color: white;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.4);
}

.role-icon {
  font-size: 20px;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #374151;
}

.label-icon {
  font-size: 14px;
}

.input-group {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 14px;
  font-size: 16px;
  color: #9ca3af;
}

.form-input {
  width: 100%;
  padding: 14px 16px 14px 44px;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  font-size: 15px;
  background: #f9fafb;
  transition: all 0.3s ease;
}

.form-input:focus {
  outline: none;
  border-color: #667eea;
  background: white;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-input::placeholder {
  color: #9ca3af;
}

.toggle-password {
  position: absolute;
  right: 14px;
  background: none;
  border: none;
  cursor: pointer;
  font-size: 16px;
}

.submit-btn {
  padding: 15px;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.submit-btn.admin-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.4);
}

.submit-btn:not(.admin-btn) {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
  box-shadow: 0 4px 20px rgba(16, 185, 129, 0.4);
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 25px rgba(102, 126, 234, 0.5);
}

.submit-btn:active {
  transform: translateY(0);
}

.submit-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.extra-options {
  text-align: center;
  margin-top: 15px;
}

.register-link {
  background: none;
  border: none;
  color: #667eea;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: color 0.3s ease;
}

.register-link:hover {
  color: #764ba2;
}

.divider {
  display: flex;
  align-items: center;
  gap: 15px;
  margin: 25px 0;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #e5e7eb;
}

.divider-text {
  font-size: 13px;
  color: #9ca3af;
}

.quick-tips {
  text-align: center;
  padding: 15px;
  background: #f3f4f6;
  border-radius: 12px;
}

.quick-tips p {
  font-size: 13px;
  color: #6b7280;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeIn 0.2s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.register-modal {
  background: white;
  border-radius: 20px;
  width: 90%;
  max-width: 550px;
  overflow: hidden;
  animation: scaleIn 0.3s ease;
}

@keyframes scaleIn {
  from {
    opacity: 0;
    transform: scale(0.95);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 25px 30px;
  border-bottom: 1px solid #f3f4f6;
}

.modal-header h3 {
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
}

.close-modal {
  width: 36px;
  height: 36px;
  border: none;
  background: #f3f4f6;
  border-radius: 10px;
  cursor: pointer;
  font-size: 20px;
  color: #6b7280;
  transition: all 0.2s;
}

.close-modal:hover {
  background: #e5e7eb;
}

.register-form {
  padding: 25px 30px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 16px;
}

.register-form .form-group {
  gap: 6px;
}

.register-form label {
  font-size: 13px;
  font-weight: 500;
  color: #374151;
}

.register-submit {
  width: 100%;
  margin-top: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

@media (max-width: 900px) {
  .login-content {
    flex-direction: column;
    max-width: 450px;
  }
  
  .left-panel {
    padding: 40px 30px;
  }
  
  .brand-logo {
    width: 80px;
    height: 80px;
    margin-bottom: 15px;
  }
  
  .logo-svg {
    width: 50px;
    height: 50px;
  }
  
  .brand-title {
    font-size: 24px;
  }
  
  .features {
    flex-direction: row;
    flex-wrap: wrap;
    gap: 12px;
  }
  
  .feature-card {
    flex: 1;
    min-width: calc(50% - 6px);
    padding: 15px;
  }
  
  .feature-icon {
    width: 40px;
    height: 40px;
    font-size: 18px;
  }
  
  .feature-info h3 {
    font-size: 14px;
  }
  
  .feature-info p {
    font-size: 12px;
  }
  
  .right-panel {
    padding: 40px 30px;
  }
}

@media (max-width: 500px) {
  .login-content {
    border-radius: 24px;
  }
  
  .left-panel,
  .right-panel {
    padding: 30px 20px;
  }
  
  .feature-card {
    min-width: 100%;
  }
  
  .form-row {
    grid-template-columns: 1fr;
  }
  
  .role-tab {
    padding: 12px 8px;
    font-size: 13px;
  }
  
  .role-icon {
    font-size: 16px;
  }
}
</style>