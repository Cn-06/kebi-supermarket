<template>
  <div class="simple-chat-container">
    <div class="chat-header">
      <h2>💬 AI智能助手测试</h2>
      <div :class="['status', isOnline ? 'online' : 'offline']">
        {{ isOnline ? '✅ 在线' : '❌ 离线' }}
      </div>
    </div>

    <div class="chat-messages" ref="messagesRef">
      <div v-for="(msg, index) in messages" :key="index" :class="['message', msg.type]">
        <div class="avatar">{{ msg.type === 'user' ? '👤' : '🤖' }}</div>
        <div class="content">
          <p>{{ msg.content }}</p>
          <span class="time">{{ msg.time }}</span>
        </div>
      </div>
      <div v-if="loading" class="message ai">
        <div class="avatar">🤖</div>
        <div class="content">
          <div class="loading">
            <span></span>
            <span></span>
            <span></span>
          </div>
        </div>
      </div>
    </div>

    <div class="chat-input">
      <textarea
        v-model="inputMessage"
        placeholder="输入你的问题..."
        @keydown.enter.exact.prevent="sendMessage"
      ></textarea>
      <button @click="sendMessage" :disabled="!inputMessage.trim() || loading">
        {{ loading ? '发送中...' : '发送' }}
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'

const inputMessage = ref('')
const messages = ref([])
const loading = ref(false)
const isOnline = ref(false)
const messagesRef = ref(null)

onMounted(() => {
  checkHealth()
})

const checkHealth = async () => {
  try {
    const res = await fetch('/api/deepseek/health')
    const data = await res.json()
    if (data.code === 200) {
      isOnline.value = true
      messages.value.push({
        type: 'ai',
        content: '你好！我是AI助手，有什么可以帮助你的？',
        time: new Date().toLocaleTimeString()
      })
    }
  } catch (error) {
    isOnline.value = false
    messages.value.push({
      type: 'ai',
      content: '抱歉，AI服务暂时不可用，请稍后再试。',
      time: new Date().toLocaleTimeString()
    })
  }
}

const sendMessage = async () => {
  const message = inputMessage.value.trim()
  if (!message || loading.value) return

  messages.value.push({
    type: 'user',
    content: message,
    time: new Date().toLocaleTimeString()
  })
  inputMessage.value = ''

  await nextTick()
  scrollToBottom()

  loading.value = true
  try {
    const res = await fetch('/api/deepseek/chat', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({ question: message })
    })
    const data = await res.json()
    
    if (data.code === 200) {
      messages.value.push({
        type: 'ai',
        content: data.data,
        time: new Date().toLocaleTimeString()
      })
    } else {
      messages.value.push({
        type: 'ai',
        content: '错误: ' + data.message,
        time: new Date().toLocaleTimeString()
      })
    }
  } catch (error) {
    messages.value.push({
      type: 'ai',
      content: '网络错误，请检查连接',
      time: new Date().toLocaleTimeString()
    })
  } finally {
    loading.value = false
    await nextTick()
    scrollToBottom()
  }
}

const scrollToBottom = () => {
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight
  }
}
</script>

<style scoped>
.simple-chat-container {
  max-width: 600px;
  margin: 20px auto;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
  overflow: hidden;
}

.chat-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 16px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chat-header h2 {
  margin: 0;
  font-size: 18px;
}

.status {
  font-size: 12px;
  padding: 4px 12px;
  border-radius: 20px;
}

.status.online {
  background: rgba(255,255,255,0.2);
}

.status.offline {
  background: rgba(255,0,0,0.3);
}

.chat-messages {
  height: 400px;
  overflow-y: auto;
  padding: 16px;
  background: #f8f9fa;
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.message.user {
  flex-direction: row-reverse;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #e9ecef;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  flex-shrink: 0;
}

.message.user .avatar {
  background: #667eea;
  color: white;
}

.content {
  max-width: 70%;
}

.message.user .content {
  text-align: right;
}

.content p {
  background: white;
  padding: 12px 16px;
  border-radius: 12px;
  margin: 0;
  line-height: 1.6;
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
}

.message.user .content p {
  background: #667eea;
  color: white;
}

.time {
  font-size: 11px;
  color: #999;
  margin-top: 4px;
  display: block;
}

.loading {
  display: flex;
  gap: 4px;
  padding: 12px;
}

.loading span {
  width: 8px;
  height: 8px;
  background: #999;
  border-radius: 50%;
  animation: bounce 1.4s infinite ease-in-out both;
}

.loading span:nth-child(1) { animation-delay: -0.32s; }
.loading span:nth-child(2) { animation-delay: -0.16s; }

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}

.chat-input {
  padding: 16px;
  background: white;
  border-top: 1px solid #eee;
  display: flex;
  gap: 12px;
}

.chat-input textarea {
  flex: 1;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 8px;
  resize: none;
  font-size: 14px;
  min-height: 48px;
}

.chat-input button {
  padding: 12px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  transition: opacity 0.3s;
}

.chat-input button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
