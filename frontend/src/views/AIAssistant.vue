<template>
  <div class="ai-assistant-container">
    <el-card class="assistant-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-icon class="ai-icon"><MagicStick /></el-icon>
            <span class="title">AI智能助手</span>
          </div>
          <el-tag :type="isOnline ? 'success' : 'danger'" size="small">
            {{ isOnline ? '在线' : '离线' }}
          </el-tag>
        </div>
      </template>

      <!-- 欢迎信息 -->
      <div v-if="!chatHistory.length" class="welcome-section">
        <div class="welcome-icon">
          <el-icon size="48" color="#409EFF"><ChatDotRound /></el-icon>
        </div>
        <h3>👋 你好，我是AI智能助手</h3>
        <p>我可以帮你：</p>
        <ul class="feature-list">
          <li>📦 解答关于超市系统的问题</li>
          <li>💡 提供购物建议和商品推荐</li>
          <li>📋 解答会员相关问题</li>
          <li>🎯 解决常见使用问题</li>
        </ul>
        <el-button type="primary" @click="sendWelcomeQuestion" :loading="loading">
          试试问我一个问题
        </el-button>
      </div>

      <!-- 聊天记录 -->
      <div v-else class="chat-container">
        <div class="chat-messages" ref="chatMessagesRef">
          <div
            v-for="(msg, index) in chatHistory"
            :key="index"
            class="message-item"
            :class="msg.role"
          >
            <div class="message-avatar">
              <el-icon v-if="msg.role === 'user'" color="#409EFF"><User /></el-icon>
              <el-icon v-else color="#67C23A"><MagicStick /></el-icon>
            </div>
            <div class="message-content">
              <div class="message-bubble" :class="msg.role">
                <p v-if="msg.role === 'user'" class="user-text">{{ msg.content }}</p>
                <div v-else class="ai-content">
                  <pre class="ai-text">{{ msg.content }}</pre>
                </div>
              </div>
              <div class="message-time">{{ msg.time }}</div>
            </div>
          </div>

          <!-- 加载中 -->
          <div v-if="loading" class="message-item assistant">
            <div class="message-avatar">
              <el-icon color="#67C23A"><MagicStick /></el-icon>
            </div>
            <div class="message-content">
              <div class="message-bubble assistant loading">
                <div class="loading-dots">
                  <span></span>
                  <span></span>
                  <span></span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 输入区域 -->
        <div class="input-area">
          <el-input
            v-model="question"
            type="textarea"
            :rows="3"
            placeholder="请输入您的问题... (Shift+Enter换行，Enter发送)"
            :disabled="loading"
            @keydown.enter.exact.prevent="handleSend"
            @keydown.enter.shift.exact="handleNewLine"
          />
          <div class="input-actions">
            <el-button
              @click="clearChat"
              :disabled="loading"
              size="small"
            >
              <el-icon><Delete /></el-icon>
              清空对话
            </el-button>
            <el-button
              type="primary"
              @click="handleSend"
              :disabled="!question.trim() || loading"
              :loading="loading"
            >
              <el-icon v-if="!loading"><Promotion /></el-icon>
              {{ loading ? 'AI思考中...' : '发送' }}
            </el-button>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { MagicStick, ChatDotRound, User, Delete, Promotion } from '@element-plus/icons-vue'
import { deepSeekApi } from '../api/deepseek'

// 响应式变量
const question = ref('')
const loading = ref(false)
const isOnline = ref(false)
const chatHistory = ref([])
const chatMessagesRef = ref(null)

// 初始化时检查服务状态
onMounted(async () => {
  await checkHealth()
})

// 检查健康状态
const checkHealth = async () => {
  try {
    await deepSeekApi.health()
    isOnline.value = true
  } catch (error) {
    isOnline.value = false
    console.error('DeepSeek服务不可用:', error)
  }
}

// 发送欢迎问题
const sendWelcomeQuestion = () => {
  question.value = '你好，请介绍一下这个超市系统有哪些功能？'
  handleSend()
}

// 处理发送消息
const handleSend = async () => {
  const msg = question.value.trim()
  if (!msg) return

  if (!isOnline.value) {
    ElMessage.error('AI服务暂不可用，请稍后再试')
    return
  }

  // 添加用户消息
  const userMessage = {
    role: 'user',
    content: msg,
    time: formatTime(new Date())
  }
  chatHistory.value.push(userMessage)

  // 清空输入框
  question.value = ''

  // 滚动到底部
  await nextTick()
  scrollToBottom()

  // 调用AI
  loading.value = true
  try {
    const res = await deepSeekApi.chat(msg)

    // 添加AI消息
    const aiMessage = {
      role: 'assistant',
      content: res.data,
      time: formatTime(new Date())
    }
    chatHistory.value.push(aiMessage)

    // 滚动到底部
    await nextTick()
    scrollToBottom()

  } catch (error) {
    ElMessage.error('获取回答失败，请稍后重试')
    console.error('DeepSeek API调用失败:', error)
  } finally {
    loading.value = false
  }
}

// 处理换行
const handleNewLine = () => {
  // Shift+Enter 的默认行为就是换行，不需要额外处理
}

// 清空对话
const clearChat = () => {
  chatHistory.value = []
  question.value = ''
}

// 滚动到底部
const scrollToBottom = () => {
  if (chatMessagesRef.value) {
    chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
  }
}

// 格式化时间
const formatTime = (date) => {
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${hours}:${minutes}`
}
</script>

<style scoped>
.ai-assistant-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.assistant-card {
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.ai-icon {
  font-size: 24px;
  color: #409EFF;
}

.title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

/* 欢迎区域 */
.welcome-section {
  text-align: center;
  padding: 40px 20px;
}

.welcome-icon {
  margin-bottom: 20px;
}

.welcome-section h3 {
  color: #303133;
  margin-bottom: 10px;
  font-size: 20px;
}

.welcome-section p {
  color: #606266;
  margin-bottom: 15px;
}

.feature-list {
  list-style: none;
  padding: 0;
  margin: 20px 0;
  text-align: left;
  max-width: 400px;
  margin-left: auto;
  margin-right: auto;
}

.feature-list li {
  padding: 8px 0;
  color: #606266;
  font-size: 14px;
}

/* 聊天区域 */
.chat-container {
  display: flex;
  flex-direction: column;
  height: 500px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 10px 0;
}

.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  align-items: flex-start;
}

.message-item.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #f0f2f5;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.message-item.user .message-avatar {
  background: #ecf5ff;
}

.message-item.assistant .message-avatar {
  background: #f0f9eb;
}

.message-content {
  max-width: 70%;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 12px;
  word-wrap: break-word;
}

.message-bubble.user {
  background: #409EFF;
  color: white;
  border-bottom-right-radius: 4px;
}

.message-bubble.assistant {
  background: #f5f7fa;
  color: #303133;
  border-bottom-left-radius: 4px;
}

.user-text {
  margin: 0;
  line-height: 1.6;
  white-space: pre-wrap;
}

.ai-content {
  margin: 0;
}

.ai-text {
  margin: 0;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
  line-height: 1.6;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.message-time {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  padding: 0 4px;
}

.message-item.user .message-time {
  text-align: right;
}

/* 加载动画 */
.loading-dots {
  display: flex;
  gap: 4px;
  padding: 4px 0;
}

.loading-dots span {
  width: 8px;
  height: 8px;
  background: #909399;
  border-radius: 50%;
  animation: bounce 1.4s infinite ease-in-out both;
}

.loading-dots span:nth-child(1) {
  animation-delay: -0.32s;
}

.loading-dots span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes bounce {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

/* 输入区域 */
.input-area {
  border-top: 1px solid #ebeef5;
  padding-top: 16px;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .ai-assistant-container {
    padding: 10px;
  }

  .chat-container {
    height: 400px;
  }

  .message-content {
    max-width: 85%;
  }
}
</style>
