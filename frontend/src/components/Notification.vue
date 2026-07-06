<template>
  <div class="notification-container">
    <!-- 通知图标按钮 -->
    <div class="notification-bell" @click="toggleNotifications">
      <span class="bell-icon">🔔</span>
      <span v-if="unreadCount > 0" class="badge">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
    </div>
    
    <!-- 通知下拉面板 -->
    <transition name="slide-down">
      <div v-if="showNotifications" class="notification-panel">
        <!-- 面板头部 -->
        <div class="panel-header">
          <h3 class="panel-title">
            <span class="title-icon">📬</span>
            我的消息
            <span v-if="unreadCount > 0" class="unread-tag">{{ unreadCount }}条未读</span>
          </h3>
          <div class="header-actions">
            <button v-if="unreadCount > 0" class="mark-all-btn" @click="markAllAsRead">
              全部已读
            </button>
            <button class="clear-all-btn" @click="clearAllNotifications">
              清空
            </button>
          </div>
        </div>
        
        <!-- 通知列表 -->
        <div class="notification-list" v-if="notifications.length > 0">
          <div
            v-for="notification in notifications"
            :key="notification.id"
            :class="['notification-item', { unread: notification.status === 'UNREAD' }]"
            @click="viewNotification(notification)"
          >
            <div class="item-icon" :class="notification.type.toLowerCase()">
              <span v-if="notification.type === 'ORDER'">📦</span>
              <span v-else-if="notification.type === 'PROMOTION'">🎉</span>
              <span v-else-if="notification.type === 'SYSTEM'">⚙️</span>
              <span v-else-if="notification.type === 'MEMBER'">👑</span>
              <span v-else>📢</span>
            </div>
            <div class="item-content">
              <div class="item-header">
                <span class="item-title">{{ notification.title }}</span>
                <span class="item-time">{{ formatTime(notification.createTime) }}</span>
              </div>
              <div class="item-body">{{ notification.content }}</div>
            </div>
            <div class="item-actions">
              <button
                v-if="notification.status === 'UNREAD'"
                class="action-btn read-btn"
                @click.stop="markAsRead(notification.id)"
                title="标记为已读"
              >
                ✓
              </button>
              <button
                class="action-btn delete-btn"
                @click.stop="deleteNotification(notification.id)"
                title="删除"
              >
                ✕
              </button>
            </div>
          </div>
        </div>
        
        <!-- 空状态 -->
        <div v-else class="empty-state">
          <span class="empty-icon">📭</span>
          <p class="empty-text">暂无消息通知</p>
        </div>
      </div>
    </transition>
    
    <!-- 遮罩层 -->
    <div v-if="showNotifications" class="overlay" @click="showNotifications = false"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import axios from 'axios'

const notifications = ref([])
const unreadCount = ref(0)
const showNotifications = ref(false)

const API_BASE = '/api'

// 加载通知列表
const loadNotifications = async () => {
  try {
    const response = await axios.get(`${API_BASE}/notifications/list`)
    if (response.data.code === 200) {
      notifications.value = response.data.data || []
      updateUnreadCount()
    }
  } catch (error) {
    console.error('加载通知失败:', error)
  }
}

// 加载未读数量
const loadUnreadCount = async () => {
  try {
    const response = await axios.get(`${API_BASE}/notifications/unread-count`)
    if (response.data.code === 200) {
      unreadCount.value = response.data.data.unreadCount || 0
    }
  } catch (error) {
    console.error('加载未读数量失败:', error)
  }
}

// 标记单条为已读
const markAsRead = async (id) => {
  try {
    const response = await axios.post(`${API_BASE}/notifications/mark-read/${id}`)
    if (response.data.code === 200) {
      const notification = notifications.value.find(n => n.id === id)
      if (notification) {
        notification.status = 'READ'
        updateUnreadCount()
      }
    }
  } catch (error) {
    console.error('标记已读失败:', error)
  }
}

// 标记全部为已读
const markAllAsRead = async () => {
  try {
    const response = await axios.post(`${API_BASE}/notifications/mark-all-read`)
    if (response.data.code === 200) {
      notifications.value.forEach(n => {
        n.status = 'READ'
      })
      unreadCount.value = 0
    }
  } catch (error) {
    console.error('标记全部已读失败:', error)
  }
}

// 删除通知
const deleteNotification = async (id) => {
  try {
    const response = await axios.delete(`${API_BASE}/notifications/${id}`)
    if (response.data.code === 200) {
      const index = notifications.value.findIndex(n => n.id === id)
      if (index !== -1) {
        const notification = notifications.value[index]
        if (notification.status === 'UNREAD') {
          unreadCount.value--
        }
        notifications.value.splice(index, 1)
      }
    }
  } catch (error) {
    console.error('删除通知失败:', error)
  }
}

// 清空所有通知
const clearAllNotifications = async () => {
  if (!confirm('确定要清空所有通知吗？')) return
  
  try {
    const response = await axios.delete(`${API_BASE}/notifications/clear-all`)
    if (response.data.code === 200) {
      notifications.value = []
      unreadCount.value = 0
    }
  } catch (error) {
    console.error('清空通知失败:', error)
  }
}

// 查看通知详情
const viewNotification = (notification) => {
  if (notification.status === 'UNREAD') {
    markAsRead(notification.id)
  }
  // 可以在这里添加查看详情的功能
}

// 切换通知面板显示
const toggleNotifications = () => {
  showNotifications.value = !showNotifications.value
  if (showNotifications.value) {
    loadNotifications()
  }
}

// 更新未读数量
const updateUnreadCount = () => {
  unreadCount.value = notifications.value.filter(n => n.status === 'UNREAD').length
}

// 格式化时间
const formatTime = (dateStr) => {
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  
  return date.toLocaleDateString()
}

// 点击外部关闭
const handleClickOutside = (event) => {
  const container = document.querySelector('.notification-container')
  if (container && !container.contains(event.target)) {
    showNotifications.value = false
  }
}

onMounted(() => {
  loadUnreadCount()
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<style scoped>
.notification-container {
  position: relative;
  display: inline-block;
}

.notification-bell {
  position: relative;
  cursor: pointer;
  padding: 8px;
  border-radius: 50%;
  transition: all 0.3s ease;
}

.notification-bell:hover {
  background: rgba(255, 255, 255, 0.1);
}

.bell-icon {
  font-size: 24px;
}

.badge {
  position: absolute;
  top: 2px;
  right: 2px;
  background: #ff4757;
  color: white;
  font-size: 10px;
  font-weight: bold;
  padding: 2px 5px;
  border-radius: 10px;
  min-width: 16px;
  text-align: center;
}

.notification-panel {
  position: absolute;
  top: 60px;
  right: 0;
  width: 380px;
  max-height: 520px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
  z-index: 1000;
  overflow: hidden;
}

.panel-header {
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.panel-title {
  margin: 0 0 15px 0;
  font-size: 18px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.title-icon {
  font-size: 24px;
}

.unread-tag {
  background: rgba(255, 255, 255, 0.2);
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  margin-left: auto;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.mark-all-btn,
.clear-all-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
  padding: 8px 16px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.3s ease;
}

.mark-all-btn:hover,
.clear-all-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.notification-list {
  max-height: 400px;
  overflow-y: auto;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  padding: 15px 20px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
}

.notification-item:hover {
  background: #f8f9fa;
}

.notification-item.unread {
  background: #f0f7ff;
}

.notification-item.unread::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background: #667eea;
}

.item-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  margin-right: 12px;
  flex-shrink: 0;
}

.item-icon.order {
  background: #e3f2fd;
}

.item-icon.promotion {
  background: #fff3e0;
}

.item-icon.system {
  background: #f5f5f5;
}

.item-icon.member {
  background: #fff8e1;
}

.item-content {
  flex: 1;
  min-width: 0;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.item-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.item-time {
  font-size: 12px;
  color: #999;
}

.item-body {
  font-size: 13px;
  color: #666;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.item-actions {
  display: flex;
  gap: 5px;
  margin-left: 10px;
}

.action-btn {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  border: none;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.3s ease;
  opacity: 0;
}

.notification-item:hover .action-btn {
  opacity: 1;
}

.read-btn {
  background: #4caf50;
  color: white;
}

.read-btn:hover {
  background: #45a049;
}

.delete-btn {
  background: #ff4757;
  color: white;
}

.delete-btn:hover {
  background: #ff3344;
}

.empty-state {
  padding: 60px 20px;
  text-align: center;
}

.empty-icon {
  font-size: 48px;
  display: block;
  margin-bottom: 15px;
}

.empty-text {
  color: #999;
  font-size: 14px;
  margin: 0;
}

.overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  z-index: 999;
}

.slide-down-enter-active,
.slide-down-leave-active {
  transition: all 0.3s ease;
}

.slide-down-enter-from,
.slide-down-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .notification-panel {
    position: fixed;
    top: 60px;
    left: 10px;
    right: 10px;
    width: auto;
  }
}
</style>
