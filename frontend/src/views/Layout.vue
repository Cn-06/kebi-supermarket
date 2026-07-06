<template>
  <el-container class="app-container">
    <el-aside width="200px" class="aside" v-if="role === 'ADMIN' && !isMobile">
      <div class="logo">
        <h2>克比超市</h2>
        <p>管理系统</p>
      </div>
      <el-menu :default-active="activeMenu" class="menu" @select="handleMenuSelect">
        <el-menu-item index="/dashboard">
          <span class="menu-icon">📊</span>
          <span>数据看板</span>
        </el-menu-item>
        <el-sub-menu index="1">
          <template #title>
            <span class="menu-icon">👤</span>
            <span>用户管理</span>
          </template>
          <el-menu-item index="/users">用户列表</el-menu-item>
          <el-menu-item index="/employees">员工管理</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="2">
          <template #title>
            <span class="menu-icon">🛒</span>
            <span>商品管理</span>
          </template>
          <el-menu-item index="/categories">商品分类</el-menu-item>
          <el-menu-item index="/products">商品列表</el-menu-item>
          <el-menu-item index="/suppliers">供应商管理</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="3">
          <template #title>
            <span class="menu-icon">📦</span>
            <span>库存管理</span>
          </template>
          <el-menu-item index="/warehouses">仓库管理</el-menu-item>
          <el-menu-item index="/inventory">库存管理</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="4">
          <template #title>
            <span class="menu-icon">📝</span>
            <span>订单管理</span>
          </template>
          <el-menu-item index="/purchaseOrders">采购订单</el-menu-item>
          <el-menu-item index="/salesOrders">销售订单</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="5">
          <template #title>
            <span class="menu-icon">👑</span>
            <span>会员管理</span>
          </template>
          <el-menu-item index="/members">会员列表</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="6">
          <template #title>
            <span class="menu-icon">🎁</span>
            <span>促销活动</span>
          </template>
          <el-menu-item index="/promotions">活动管理</el-menu-item>
            </el-sub-menu>
            <el-menu-item index="/ai-assistant">🤖 AI助手</el-menu-item>
          </el-menu>
        </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <button v-if="role === 'ADMIN'" class="mobile-menu-btn" @click="toggleMobileMenu">
            ☰
          </button>
          <span class="mobile-logo" v-if="isMobile">克比超市</span>
        </div>
        <div v-if="role === 'MEMBER' && member" class="member-info">
          <span>👤 {{ member.name }}</span>
          <span class="points">积分: {{ member.points }}</span>
          <span class="level">{{ getLevelName(member.level) }}</span>
        </div>
        <div v-if="role === 'CUSTOMER' && customer" class="customer-info">
          <span>👤 {{ customer.nickname }}</span>
          <span class="guest">{{ customer.isMember ? '尊贵会员' : '普通顾客' }}</span>
          <el-button type="primary" size="small" @click="goToShop">进入商城</el-button>
        </div>
        <div class="header-right">
          <span v-if="currentUser.username" class="user-name">{{ role === 'CUSTOMER' && customer?.isMember ? '尊贵的会员' : '欢迎' }}, {{ currentUser.realName || currentUser.username }}</span>
          <el-button v-if="role === 'ADMIN'" type="text" @click="goToShop" class="shop-btn">商城首页</el-button>
          <el-button type="text" @click="logout" class="logout-btn">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
    <transition name="slide">
      <div v-if="showMobileMenu" class="mobile-menu-overlay" @click="showMobileMenu = false">
        <div class="mobile-menu" @click.stop>
          <div class="mobile-menu-header">
            <span class="mobile-menu-title">菜单</span>
            <button class="mobile-menu-close" @click="showMobileMenu = false">×</button>
          </div>
          <el-menu :default-active="activeMenu" class="mobile-menu-list" @select="handleMobileMenuSelect">
            <el-menu-item index="/dashboard">
              <span class="menu-icon">📊</span>
              <span>数据看板</span>
            </el-menu-item>
            <el-sub-menu index="1">
              <template #title>
                <span class="menu-icon">👤</span>
                <span>用户管理</span>
              </template>
              <el-menu-item index="/users">用户列表</el-menu-item>
              <el-menu-item index="/employees">员工管理</el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="2">
              <template #title>
                <span class="menu-icon">🛒</span>
                <span>商品管理</span>
              </template>
              <el-menu-item index="/categories">商品分类</el-menu-item>
              <el-menu-item index="/products">商品列表</el-menu-item>
              <el-menu-item index="/suppliers">供应商管理</el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="3">
              <template #title>
                <span class="menu-icon">📦</span>
                <span>库存管理</span>
              </template>
              <el-menu-item index="/warehouses">仓库管理</el-menu-item>
              <el-menu-item index="/inventory">库存管理</el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="4">
              <template #title>
                <span class="menu-icon">📝</span>
                <span>订单管理</span>
              </template>
              <el-menu-item index="/purchaseOrders">采购订单</el-menu-item>
              <el-menu-item index="/salesOrders">销售订单</el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="5">
              <template #title>
                <span class="menu-icon">👑</span>
                <span>会员管理</span>
              </template>
              <el-menu-item index="/members">会员列表</el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="6">
              <template #title>
                <span class="menu-icon">🎁</span>
                <span>促销活动</span>
              </template>
              <el-menu-item index="/promotions">活动管理</el-menu-item>
              </el-sub-menu>
              <el-menu-item index="/ai-assistant">🤖 AI助手</el-menu-item>
            </el-menu>
          </div>
      </div>
    </transition>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const role = ref(localStorage.getItem('role') || 'ADMIN')
const currentUser = ref(JSON.parse(localStorage.getItem('user') || '{}'))
const member = ref(JSON.parse(localStorage.getItem('member') || '{}'))

const customer = computed(() => {
  return JSON.parse(localStorage.getItem('customer') || '{}')
})
const isMobile = ref(false)
const showMobileMenu = ref(false)

const activeMenu = computed(() => {
  return route.path
})

const checkMobile = () => {
  isMobile.value = window.innerWidth < 768
}

const toggleMobileMenu = () => {
  showMobileMenu.value = !showMobileMenu.value
}

const handleMobileMenuSelect = (index) => {
  router.push(index)
  showMobileMenu.value = false
}

const getLevelName = (level) => {
  const levels = {
    BRONZE: '青铜会员',
    SILVER: '白银会员',
    GOLD: '黄金会员',
    PLATINUM: '铂金会员',
    DIAMOND: '钻石会员'
  }
  return levels[level] || level
}

const handleMenuSelect = (index) => {
  router.push(index)
}

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  localStorage.removeItem('member')
  localStorage.removeItem('customer')
  localStorage.removeItem('role')
  localStorage.removeItem('shoppingCart')
  router.push('/login')
}

const goToShop = () => {
  router.push('/shop')
}

onMounted(() => {
  role.value = localStorage.getItem('role') || 'ADMIN'
  checkMobile()
  window.addEventListener('resize', checkMobile)
})
</script>

<style>
.app-container {
  height: 100vh;
}

.aside {
  background-color: #2d3748;
  color: white;
}

.logo {
  padding: 20px;
  text-align: center;
  border-bottom: 1px solid #4a5568;
}

.logo h2 {
  margin: 0;
  font-size: 20px;
}

.logo p {
  margin: 5px 0 0;
  font-size: 12px;
  color: #a0aec0;
}

.menu {
  border-right: none;
}

.menu :deep(.el-menu-item),
.menu :deep(.el-sub-menu__title) {
  color: #e2e8f0;
}

.menu :deep(.el-menu-item:hover),
.menu :deep(.el-sub-menu__title:hover) {
  background-color: #4a5568;
}

.menu :deep(.el-menu-item.is-active) {
  background-color: #4299e1;
}

.menu-icon {
  margin-right: 8px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.mobile-menu-btn {
  display: none;
  width: 40px;
  height: 40px;
  border: none;
  background: transparent;
  font-size: 20px;
  cursor: pointer;
  color: #333;
}

.mobile-logo {
  display: none;
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.member-info, .customer-info {
  display: flex;
  gap: 20px;
  align-items: center;
}

.member-info .points, .customer-info .points {
  color: #e74c3c;
  font-weight: bold;
}

.member-info .level {
  background-color: #f39c12;
  color: white;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
}

.customer-info .guest {
  background-color: #95a5a6;
  color: white;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-name {
  font-size: 14px;
  color: #666;
}

.main {
  padding: 20px;
  background-color: #f7fafc;
}

.mobile-menu-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 1000;
}

.mobile-menu {
  position: fixed;
  top: 0;
  left: 0;
  width: 280px;
  height: 100%;
  background: #2d3748;
  color: white;
  z-index: 1001;
  overflow-y: auto;
  animation: slideIn 0.3s ease;
}

@keyframes slideIn {
  from {
    transform: translateX(-100%);
  }
  to {
    transform: translateX(0);
  }
}

.mobile-menu-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #4a5568;
}

.mobile-menu-title {
  font-size: 18px;
  font-weight: bold;
}

.mobile-menu-close {
  width: 32px;
  height: 32px;
  border: none;
  background: #4a5568;
  color: white;
  border-radius: 8px;
  font-size: 20px;
  cursor: pointer;
}

.mobile-menu-list {
  border-right: none;
}

.mobile-menu-list :deep(.el-menu-item),
.mobile-menu-list :deep(.el-sub-menu__title) {
  color: #e2e8f0;
  font-size: 14px;
}

.mobile-menu-list :deep(.el-menu-item:hover),
.mobile-menu-list :deep(.el-sub-menu__title:hover) {
  background-color: #4a5568;
}

.mobile-menu-list :deep(.el-menu-item.is-active) {
  background-color: #4299e1;
}

@media (max-width: 768px) {
  .mobile-menu-btn {
    display: block;
  }
  
  .mobile-logo {
    display: block;
  }
  
  .header {
    padding: 0 10px;
    height: 50px;
  }
  
  .member-info, .customer-info {
    gap: 10px;
    font-size: 12px;
  }
  
  .member-info span:first-child,
  .customer-info span:first-child {
    display: none;
  }
  
  .member-info .level,
  .customer-info .guest {
    padding: 2px 8px;
    font-size: 10px;
  }
  
  .header-right {
    gap: 10px;
  }
  
  .user-name {
    display: none;
  }
  
  .shop-btn, .logout-btn {
    font-size: 12px;
    padding: 4px 8px;
  }
  
  .main {
    padding: 10px;
  }
}

@media (max-width: 480px) {
  .mobile-menu {
    width: 250px;
  }
  
  .header {
    padding: 0 8px;
  }
  
  .main {
    padding: 8px;
  }
}
</style>