<template>
  <div class="dashboard">
    <div class="dashboard-header">
      <h2 class="dashboard-title">📊 数据看板</h2>
      <div class="dashboard-actions">
        <el-button 
          type="primary" 
          size="small" 
          @click="refreshData"
          :loading="isRefreshing"
          class="refresh-btn"
        >
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
        <el-button 
          type="success" 
          size="small" 
          @click="exportData"
          class="export-btn"
        >
          <el-icon><Download /></el-icon>
          导出报表
        </el-button>
        <span class="last-update">最后更新: {{ lastUpdateTime }}</span>
      </div>
    </div>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="6">
        <div class="stat-card" @click="router.push('/salesOrders')">
          <div class="stat-icon bg-blue">
            <el-icon><ShoppingCart /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">¥{{ formatNumber(todaySales) }}</div>
            <div class="stat-label">今日销售额</div>
            <div v-if="salesChange !== undefined" class="stat-change" :class="salesChange >= 0 ? 'positive' : 'negative'">
              {{ salesChange >= 0 ? '↑' : '↓' }} {{ Math.abs(salesChange).toFixed(1) }}%
            </div>
          </div>
          <div class="stat-arrow">📈</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" @click="router.push('/members')">
          <div class="stat-icon bg-green">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ memberCount }}</div>
            <div class="stat-label">会员总数</div>
            <div v-if="memberChange !== undefined" class="stat-change" :class="memberChange >= 0 ? 'positive' : 'negative'">
              {{ memberChange >= 0 ? '↑' : '↓' }} {{ Math.abs(memberChange).toFixed(1) }}%
            </div>
          </div>
          <div class="stat-arrow">👥</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" @click="router.push('/products')">
          <div class="stat-icon bg-purple">
            <el-icon><Box /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ productCount }}</div>
            <div class="stat-label">商品种类</div>
          </div>
          <div class="stat-arrow">📦</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" @click="router.push('/salesOrders')">
          <div class="stat-icon bg-orange">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ todayOrders }}</div>
            <div class="stat-label">今日订单</div>
            <div v-if="orderChange !== undefined" class="stat-change" :class="orderChange >= 0 ? 'positive' : 'negative'">
              {{ orderChange >= 0 ? '↑' : '↓' }} {{ Math.abs(orderChange).toFixed(1) }}%
            </div>
          </div>
          <div class="stat-arrow">📊</div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="6">
        <div class="stat-card" @click="router.push('/promotions')">
          <div class="stat-icon bg-red">
            <el-icon><Ticket /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ activePromotions }}</div>
            <div class="stat-label">进行中活动</div>
          </div>
          <div class="stat-arrow">🎟️</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card warning-card" @click="router.push('/inventory')">
          <div class="stat-icon bg-warning">
            <el-icon><Warning /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ lowStockProducts.length }}</div>
            <div class="stat-label">库存预警</div>
          </div>
          <div class="stat-arrow">⚠️</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" @click="router.push('/promotions')">
          <div class="stat-icon bg-yellow">
            <el-icon><Lightning /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ expiringPromotions.length }}</div>
            <div class="stat-label">即将结束活动</div>
          </div>
          <div class="stat-arrow">⏰</div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="8">
        <el-card title="⚠️ 库存预警提醒" class="alert-card">
          <div v-if="lowStockProducts.length === 0" class="empty-list">
            <el-icon size="48" color="#4caf50"><SuccessFilled /></el-icon>
            <p>所有商品库存充足</p>
          </div>
          <div v-else class="low-stock-list">
            <div v-for="item in lowStockProducts" :key="item.productId" class="low-stock-item">
              <span class="product-name">{{ item.productName }}</span>
              <span class="stock-quantity" :class="{ 'danger': item.quantity <= 5 }">
                库存: {{ item.quantity }}{{ item.unit }}
              </span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card title="📅 即将结束活动" class="alert-card">
          <div v-if="expiringPromotions.length === 0" class="empty-list">
            <el-icon size="48" color="#4caf50"><SuccessFilled /></el-icon>
            <p>暂无即将结束的活动</p>
          </div>
          <div v-else class="expiring-list">
            <div v-for="item in expiringPromotions" :key="item.id" class="expiring-item">
              <span class="promo-name">{{ item.name }}</span>
              <span class="days-left">{{ getDaysLeft(item.endTime) }}天后结束</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card title="💡 营销建议" class="alert-card">
          <div class="suggestion-list">
            <div class="suggestion-item">
              <span class="suggestion-icon">🎯</span>
              <span>当前有{{ lowStockProducts.length }} 件商品库存不足，请及时补货</span>
            </div>
            <div class="suggestion-item">
              <span class="suggestion-icon">🔥</span>
              <span>今日订单{{ todayOrders }} 单，销售额 ¥{{ formatNumber(todaySales) }}</span>
            </div>
            <div class="suggestion-item">
              <span class="suggestion-icon">🎁</span>
              <span>进行中活动{{ activePromotions }} 个，{{ expiringPromotions.length }} 个即将结束</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card title="📈 销售趋势（近30天）" class="chart-card">
          <div class="chart-container">
            <div v-if="salesTrend30Days.length === 0" class="empty-chart">
              <el-icon size="48" color="#ccc"><Histogram /></el-icon>
              <p>暂无销售数据</p>
            </div>
            <div v-else class="sales-trend-chart">
              <div class="trend-bars">
                <div v-for="item in salesTrend30Days" :key="item.date" class="trend-bar-wrapper">
                  <div class="trend-bar" :style="{ height: getTrendBarHeight(item.sales) + '%' }"></div>
                  <div class="trend-tooltip">
                    <div class="tooltip-date">{{ item.dateStr }}</div>
                    <div class="tooltip-sales">¥{{ formatNumber(item.sales) }}</div>
                    <div class="tooltip-orders">{{ item.orderCount }}单</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card title="📊 周销售对比" class="chart-card">
          <div class="weekly-comparison">
            <div class="comparison-header">
              <div class="week-info">
                <span class="week-label">本周</span>
                <span class="week-date">{{ weeklyComparison.thisWeek?.startDate }} ~ {{ weeklyComparison.thisWeek?.endDate }}</span>
              </div>
              <div class="growth-rate" :class="weeklyComparison.growthRate >= 0 ? 'positive' : 'negative'">
                <span class="growth-icon">{{ weeklyComparison.growthRate >= 0 ? '📈' : '📉' }}</span>
                <span class="growth-value">{{ Math.abs(weeklyComparison.growthRate || 0).toFixed(1) }}%</span>
              </div>
              <div class="week-info">
                <span class="week-label">上周</span>
                <span class="week-date">{{ weeklyComparison.lastWeek?.startDate }} ~ {{ weeklyComparison.lastWeek?.endDate }}</span>
              </div>
            </div>
            <div class="comparison-bars">
              <div class="bar-item">
                <div class="bar-label">销售额</div>
                <div class="bar-container">
                  <div class="bar this-week" :style="{ width: getComparisonWidth(weeklyComparison.thisWeek?.sales, weeklyComparison.lastWeek?.sales) + '%' }"></div>
                </div>
                <div class="bar-value">¥{{ formatNumber(weeklyComparison.thisWeek?.sales || 0) }}</div>
              </div>
              <div class="bar-item">
                <div class="bar-label">订单数</div>
                <div class="bar-container">
                  <div class="bar this-week" :style="{ width: getComparisonWidth(weeklyComparison.thisWeek?.orderCount, weeklyComparison.lastWeek?.orderCount) + '%' }"></div>
                </div>
                <div class="bar-value">{{ weeklyComparison.thisWeek?.orderCount || 0 }}单</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card title="🍕 分类销售占比" class="chart-card">
          <div class="chart-container">
            <div v-if="categorySales.length === 0" class="empty-chart">
              <el-icon size="48" color="#ccc"><PieChart /></el-icon>
              <p>暂无分类销售数据</p>
            </div>
            <div v-else class="category-pie">
              <div class="pie-chart">
                <svg viewBox="0 0 100 100">
                  <circle v-for="(item, index) in categoryPieData" :key="item.name"
                    :cx="50" :cy="50" :r="40"
                    :fill="item.color"
                    :stroke="'white'"
                    :stroke-width="2"
                    :d="item.path" />
                </svg>
              </div>
              <div class="pie-legend">
                <div v-for="item in categorySales" :key="item.categoryName" class="legend-item">
                  <span class="legend-color" :style="{ background: getCategoryColor(item.categoryName) }"></span>
                  <span class="legend-name">{{ item.categoryName }}</span>
                  <span class="legend-value">¥{{ formatNumber(item.amount) }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card title="💰 库存状态分布" class="chart-card">
          <div class="inventory-status">
            <div class="status-chart">
              <div v-for="item in inventoryStatus" :key="item.status" class="status-item">
                <div class="status-bar" :style="{ 
                  width: getStatusBarWidth(item.count) + '%',
                  background: item.color
                }"></div>
                <div class="status-info">
                  <span class="status-name">{{ item.status }}</span>
                  <span class="status-count">{{ item.count }}件</span>
                </div>
              </div>
            </div>
            <div class="status-summary">
              <div class="summary-item normal">
                <span class="summary-icon">✅</span>
                <span class="summary-label">库存正常</span>
                <span class="summary-value">{{ getNormalStockCount() }}件</span>
              </div>
              <div class="summary-item warning">
                <span class="summary-icon">⚠️</span>
                <span class="summary-label">库存不足</span>
                <span class="summary-value">{{ getLowStockCount() }}件</span>
              </div>
              <div class="summary-item danger">
                <span class="summary-icon">🚨</span>
                <span class="summary-label">严重不足</span>
                <span class="summary-value">{{ getCriticalStockCount() }}件</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="8">
        <el-card title="会员等级分布">
          <div class="level-distribution">
            <div v-for="item in levelDistribution" :key="item.level" class="level-item">
              <div class="level-header">
                <span class="level-name">{{ getLevelName(item.level) }}</span>
                <span class="level-count">{{ item.count }}人</span>
              </div>
              <el-progress :percentage="getLevelPercentage(item.count)" :color="getLevelColor(item.level)" :stroke-width="12" />
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card title="热销商品TOP5">
          <div v-if="topProducts.length === 0" class="empty-list">
            <el-icon size="48" color="#ccc"><ShoppingBag /></el-icon>
            <p>暂无销售数据</p>
          </div>
          <div v-else class="product-list">
            <div v-for="(item, index) in topProducts.slice(0, 5)" :key="item.productName" class="product-item">
              <span class="product-rank" :class="'rank-' + (index + 1)">{{ index + 1 }}</span>
              <span class="product-name">{{ item.productName }}</span>
              <span class="product-qty">销量 {{ item.quantity }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card title="最新订单">
          <div v-if="latestOrders.length === 0" class="empty-list">
            <el-icon size="48" color="#ccc"><Files /></el-icon>
            <p>暂无订单</p>
          </div>
          <div v-else class="order-list">
            <div v-for="order in latestOrders.slice(0, 5)" :key="order.id" class="order-item">
              <div class="order-no">{{ order.orderNo }}</div>
              <div class="order-info">
                <span class="order-amount">¥{{ formatNumber(order.amount) }}</span>
                <el-tag :type="getStatusType(order.status)">{{ getStatusName(order.status) }}</el-tag>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ShoppingCart, User, Box, TrendCharts, Ticket, ShoppingBag, Files, Histogram, PieChart, Refresh, Download, Warning, Lightning, SuccessFilled } from '@element-plus/icons-vue'
import { dashboardApi } from '../api/dashboard'
import { ElMessage } from 'element-plus'

const router = useRouter()

const formatDateTime = (date) => {
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}:${String(date.getSeconds()).padStart(2, '0')}`
}

const todaySales = ref(0)
const memberCount = ref(0)
const productCount = ref(0)
const todayOrders = ref(0)
const activePromotions = ref(0)
const salesTrend = ref([])
const categorySales = ref([])
const levelDistribution = ref([])
const topProducts = ref([])
const latestOrders = ref([])
const lowStockProducts = ref([])
const expiringPromotions = ref([])
const salesChange = ref(undefined)
const memberChange = ref(undefined)
const orderChange = ref(undefined)
const isRefreshing = ref(false)
const lastUpdateTime = ref(formatDateTime(new Date()))
const salesTrend30Days = ref([])
const weeklyComparison = ref({})
const inventoryStatus = ref([])

const maxSalesAmount = computed(() => {
  const amounts = salesTrend.value.map(item => parseFloat(item.amount) || 0)
  return amounts.length > 0 ? Math.max(...amounts) : 1
})

const maxTrendSales = computed(() => {
  const sales = salesTrend30Days.value.map(item => parseFloat(item.sales) || 0)
  return sales.length > 0 ? Math.max(...sales) : 1
})

const totalMembers = computed(() => {
  return levelDistribution.value.reduce((sum, item) => sum + (item.count || 0), 0)
})

const categoryPieData = computed(() => {
  let startAngle = -90
  const total = categorySales.value.reduce((sum, item) => sum + (parseFloat(item.amount) || 0), 0)
  return categorySales.value.map((item, index) => {
    const value = parseFloat(item.amount) || 0
    const angle = (value / total) * 360
    const endAngle = startAngle + angle
    const path = describeArc(50, 50, 40, startAngle, endAngle)
    startAngle = endAngle
    return {
      name: item.categoryName,
      color: getCategoryColor(item.categoryName),
      path
    }
  })
})

function polarToCartesian(cx, cy, r, angle) {
  const rad = (angle * Math.PI) / 180
  return {
    x: cx + r * Math.cos(rad),
    y: cy + r * Math.sin(rad)
  }
}

function describeArc(cx, cy, r, startAngle, endAngle) {
  const start = polarToCartesian(cx, cy, r, endAngle)
  const end = polarToCartesian(cx, cy, r, startAngle)
  const largeArcFlag = endAngle - startAngle <= 180 ? '0' : '1'
  return [
    'M', start.x, start.y,
    'A', r, r, 0, largeArcFlag, 0, end.x, end.y
  ].join(' ')
}

const getBarWidth = (amount) => {
  const value = parseFloat(amount) || 0
  return (value / maxSalesAmount.value) * 100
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

const getLevelColor = (level) => {
  const colors = {
    BRONZE: '#cd7f32',
    SILVER: '#c0c0c0',
    GOLD: '#ffd700',
    PLATINUM: '#e5e4e2',
    DIAMOND: '#b9f2ff'
  }
  return colors[level] || '#999'
}

const getLevelPercentage = (count) => {
  if (totalMembers.value === 0) return 0
  return Math.round((count / totalMembers.value) * 100)
}

const getCategoryColor = (name) => {
  const colors = ['#667eea', '#4ecdc4', '#ff6b6b', '#ffd93d', '#6bcb77', '#ff9f43', '#4d96ff']
  const index = name?.charCodeAt(0) % colors.length || 0
  return colors[index]
}

const getStatusType = (status) => {
  const types = { 'COMPLETED': 'success', 'PENDING': 'warning', 'CANCELLED': 'danger' }
  return types[status] || 'info'
}

const getStatusName = (status) => {
  const names = { 'COMPLETED': '已完成', 'PENDING': '待支付', 'CANCELLED': '已取消' }
  return names[status] || status
}

const getDaysLeft = (endTime) => {
  const now = new Date()
  const end = new Date(endTime)
  const diff = end - now
  const days = Math.ceil(diff / (1000 * 60 * 60 * 24))
  return Math.max(0, days)
}

const getTrendBarHeight = (sales) => {
  const value = parseFloat(sales) || 0
  return (value / maxTrendSales.value) * 100
}

const getComparisonWidth = (current, last) => {
  const curr = parseFloat(current) || 0
  const lastVal = parseFloat(last) || 0
  if (lastVal === 0) return curr > 0 ? 100 : 0
  return Math.min((curr / lastVal) * 100, 100)
}

const getStatusBarWidth = (count) => {
  const total = inventoryStatus.value.reduce((sum, item) => sum + (item.count || 0), 0)
  if (total === 0) return 0
  return (count / total) * 100
}

const getNormalStockCount = () => {
  const normal = inventoryStatus.value.find(item => item.status === '正常')
  return normal ? normal.count : 0
}

const getLowStockCount = () => {
  const low = inventoryStatus.value.find(item => item.status === '库存不足')
  return low ? low.count : 0
}

const getCriticalStockCount = () => {
  const critical = inventoryStatus.value.find(item => item.status === '严重不足')
  return critical ? critical.count : 0
}

const formatNumber = (num) => {
  const value = parseFloat(num) || 0
  return value.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

const formatDate = (dateStr) => {
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}/${date.getDate()}`
}

const refreshData = async () => {
  isRefreshing.value = true
  try {
    await Promise.all([
      loadSummary(),
      loadSalesTrend(),
      loadSalesTrend30Days(),
      loadWeeklyComparison(),
      loadInventoryStatus(),
      loadCategorySales(),
      loadLevelDistribution(),
      loadTopProducts(),
      loadLatestOrders(),
      loadLowStockProducts(),
      loadExpiringPromotions()
    ])
    lastUpdateTime.value = formatDateTime(new Date())
    ElMessage.success('数据刷新成功')
  } catch (error) {
    ElMessage.error('数据刷新失败')
  } finally {
    isRefreshing.value = false
  }
}

const exportData = () => {
  const data = {
    exportTime: new Date().toISOString(),
    summary: {
      todaySales: todaySales.value,
      memberCount: memberCount.value,
      productCount: productCount.value,
      todayOrders: todayOrders.value,
      activePromotions: activePromotions.value
    },
    salesTrend: salesTrend.value,
    categorySales: categorySales.value,
    topProducts: topProducts.value.slice(0, 5),
    latestOrders: latestOrders.value.slice(0, 5)
  }
  
  const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `dashboard_report_${new Date().toISOString().slice(0, 10)}.json`
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  URL.revokeObjectURL(url)
  ElMessage.success('报表导出成功')
}

const loadSummary = async () => {
  try {
    const res = await dashboardApi.getSummary()
    if (res.code === 200) {
      todaySales.value = res.data.todaySales
      memberCount.value = res.data.memberCount
      productCount.value = res.data.productCount
      todayOrders.value = res.data.todayOrders
      activePromotions.value = res.data.activePromotions
      salesChange.value = res.data.salesChange
      memberChange.value = res.data.memberChange
      orderChange.value = res.data.orderChange
    }
  } catch (error) {
    console.error('加载汇总数据失败', error)
  }
}

const loadLowStockProducts = async () => {
  try {
    const res = await dashboardApi.getLowStockProducts()
    if (res.code === 200) {
      lowStockProducts.value = res.data
    }
  } catch (error) {
    console.error('加载库存预警失败:', error)
  }
}

const loadExpiringPromotions = async () => {
  try {
    const res = await dashboardApi.getExpiringPromotions()
    if (res.code === 200) {
      expiringPromotions.value = res.data
    }
  } catch (error) {
    console.error('加载即将结束活动失败:', error)
  }
}

const loadSalesTrend30Days = async () => {
  try {
    const res = await axios.get('/api/statistics/sales/trend')
    if (res.data.code === 200) {
      salesTrend30Days.value = res.data.data || []
    }
  } catch (error) {
    console.error('加载30天销售趋势失败:', error)
  }
}

const loadWeeklyComparison = async () => {
  try {
    const res = await axios.get('/api/statistics/sales/weekly-comparison')
    if (res.data.code === 200) {
      weeklyComparison.value = res.data.data || {}
    }
  } catch (error) {
    console.error('加载周对比数据失败:', error)
  }
}

const loadInventoryStatus = async () => {
  try {
    const res = await axios.get('/api/statistics/inventory/status')
    if (res.data.code === 200) {
      inventoryStatus.value = res.data.data || []
    }
  } catch (error) {
    console.error('加载库存状态失败:', error)
  }
}

const loadSalesTrend = async () => {
  try {
    const res = await dashboardApi.getSalesTrend(7)
    if (res.code === 200) {
      salesTrend.value = res.data
    }
  } catch (error) {
    console.error('加载销售趋势失败', error)
  }
}

const loadCategorySales = async () => {
  try {
    const res = await dashboardApi.getCategorySales()
    if (res.code === 200) {
      categorySales.value = res.data
    }
  } catch (error) {
    console.error('加载分类销售失败', error)
  }
}

const loadLevelDistribution = async () => {
  try {
    const res = await dashboardApi.getMemberLevelDistribution()
    if (res.code === 200) {
      levelDistribution.value = res.data
    }
  } catch (error) {
    console.error('加载会员等级分布失败:', error)
  }
}

const loadTopProducts = async () => {
  try {
    const res = await dashboardApi.getTopProducts(5)
    if (res.code === 200) {
      topProducts.value = res.data
    }
  } catch (error) {
    console.error('加载热销商品失败:', error)
  }
}

const loadLatestOrders = async () => {
  try {
    const res = await dashboardApi.getLatestOrders(5)
    if (res.code === 200) {
      latestOrders.value = res.data
    }
  } catch (error) {
    console.error('加载最新订单失败', error)
  }
}

onMounted(() => {
  loadSummary()
  loadSalesTrend()
  loadSalesTrend30Days()
  loadWeeklyComparison()
  loadInventoryStatus()
  loadCategorySales()
  loadLevelDistribution()
  loadTopProducts()
  loadLatestOrders()
  loadLowStockProducts()
  loadExpiringPromotions()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.dashboard-title {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.dashboard-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.refresh-btn, .export-btn {
  display: flex;
  align-items: center;
  gap: 5px;
}

.last-update {
  font-size: 12px;
  color: #999;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
}

.stat-card.warning-card {
  border-left: 4px solid #f57c00;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 24px;
}

.stat-icon.bg-blue {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.stat-icon.bg-green {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  color: #fff;
}

.stat-icon.bg-purple {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
  color: #666;
}

.stat-icon.bg-orange {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
  color: #fff;
}

.stat-icon.bg-red {
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%);
  color: #fff;
}

.stat-icon.bg-warning {
  background: linear-gradient(135deg, #ff9800 0%, #f57c00 100%);
  color: #fff;
}

.stat-icon.bg-yellow {
  background: linear-gradient(135deg, #ffd93d 0%, #f9a825 100%);
  color: #333;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-top: 4px;
}

.stat-change {
  font-size: 12px;
  margin-top: 4px;
  font-weight: bold;
}

.stat-change.positive {
  color: #4caf50;
}

.stat-change.negative {
  color: #f44336;
}

.stat-arrow {
  font-size: 20px;
  color: #ccc;
  margin-left: auto;
  transition: color 0.3s ease;
}

.stat-card:hover .stat-arrow {
  color: #667eea;
}

.chart-card {
  height: 340px;
}

.chart-container {
  height: 280px;
}

/* 30天销售趋势图表 */
.sales-trend-chart {
  height: 250px;
  padding: 10px 0;
}

.trend-bars {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  height: 220px;
  gap: 2px;
}

.trend-bar-wrapper {
  flex: 1;
  position: relative;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  align-items: center;
}

.trend-bar {
  width: 100%;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
  border-radius: 4px 4px 0 0;
  min-height: 5px;
  transition: all 0.3s ease;
  cursor: pointer;
}

.trend-bar:hover {
  background: linear-gradient(180deg, #764ba2 0%, #667eea 100%);
  transform: scaleY(1.05);
}

.trend-tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.8);
  color: white;
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 12px;
  white-space: nowrap;
  opacity: 0;
  pointer-events: none;
  transition: opacity 0.3s ease;
  z-index: 10;
}

.trend-bar-wrapper:hover .trend-tooltip {
  opacity: 1;
}

.tooltip-date {
  font-weight: bold;
  margin-bottom: 4px;
}

.tooltip-sales {
  color: #4caf50;
  font-weight: bold;
}

.tooltip-orders {
  color: #999;
  font-size: 11px;
}

/* 周销售对比 */
.weekly-comparison {
  padding: 10px;
}

.comparison-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 8px;
}

.week-info {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.week-label {
  font-weight: bold;
  font-size: 14px;
  color: #333;
}

.week-date {
  font-size: 11px;
  color: #999;
  margin-top: 4px;
}

.growth-rate {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  border-radius: 20px;
  font-weight: bold;
}

.growth-rate.positive {
  background: #e8f5e9;
  color: #4caf50;
}

.growth-rate.negative {
  background: #ffebee;
  color: #f44336;
}

.growth-icon {
  font-size: 20px;
}

.growth-value {
  font-size: 18px;
}

.comparison-bars {
  margin-top: 20px;
}

.bar-item {
  margin-bottom: 20px;
}

.bar-label {
  font-size: 13px;
  color: #666;
  margin-bottom: 8px;
}

.bar-container {
  height: 24px;
  background: #f0f0f0;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 8px;
}

.bar {
  height: 100%;
  border-radius: 12px;
  transition: width 1s ease;
}

.bar.this-week {
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
}

.bar.last-week {
  background: #ddd;
}

.bar-value {
  font-size: 14px;
  font-weight: bold;
  color: #333;
}

/* 库存状态分布 */
.inventory-status {
  padding: 10px;
}

.status-chart {
  margin-bottom: 20px;
}

.status-item {
  margin-bottom: 15px;
}

.status-bar {
  height: 24px;
  border-radius: 12px;
  margin-bottom: 8px;
  transition: width 1s ease;
}

.status-info {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
}

.status-name {
  color: #666;
}

.status-count {
  font-weight: bold;
  color: #333;
}

.status-summary {
  display: flex;
  justify-content: space-around;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
}

.summary-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
}

.summary-icon {
  font-size: 24px;
}

.summary-label {
  font-size: 12px;
  color: #999;
}

.summary-value {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.summary-item.normal .summary-value {
  color: #4caf50;
}

.summary-item.warning .summary-value {
  color: #ff9800;
}

.summary-item.danger .summary-value {
  color: #f44336;
}

.empty-chart, .empty-list {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #999;
}

.empty-chart p, .empty-list p {
  margin-top: 10px;
  font-size: 14px;
}

.alert-card {
  height: 180px;
}

.low-stock-list, .expiring-list, .suggestion-list {
  padding: 10px;
}

.low-stock-item, .expiring-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.low-stock-item:last-child, .expiring-item:last-child {
  border-bottom: none;
}

.low-stock-item .product-name, .expiring-item .promo-name {
  font-size: 13px;
  color: #333;
  flex: 1;
}

.low-stock-item .stock-quantity {
  font-size: 12px;
  color: #999;
}

.low-stock-item .stock-quantity.danger {
  color: #f44336;
  font-weight: bold;
}

.expiring-item .days-left {
  font-size: 12px;
  color: #f57c00;
  font-weight: bold;
}

.suggestion-item {
  display: flex;
  align-items: flex-start;
  padding: 10px 0;
  gap: 10px;
}

.suggestion-icon {
  font-size: 18px;
}

.suggestion-item span:last-child {
  font-size: 13px;
  color: #666;
  line-height: 1.4;
}

.sales-trend-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 10px;
}

.trend-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.trend-date {
  width: 50px;
  font-size: 12px;
  color: #666;
}

.trend-bar-container {
  flex: 1;
  height: 20px;
  background: #f0f0f0;
  border-radius: 10px;
  overflow: hidden;
}

.trend-bar {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 10px;
  transition: width 0.3s ease;
}

.trend-amount {
  width: 80px;
  font-size: 12px;
  font-weight: bold;
  color: #333;
  text-align: right;
}

.category-pie {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 10px;
}

.pie-chart {
  width: 120px;
  height: 120px;
}

.pie-legend {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 3px;
}

.legend-name {
  flex: 1;
  font-size: 13px;
  color: #666;
}

.legend-value {
  font-size: 13px;
  font-weight: bold;
  color: #333;
}

.level-distribution {
  padding: 10px;
}

.level-item {
  margin-bottom: 15px;
}

.level-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
}

.level-name {
  font-size: 14px;
  color: #333;
}

.level-count {
  font-size: 14px;
  font-weight: bold;
  color: #667eea;
}

.product-list, .order-list {
  padding: 10px;
}

.product-item, .order-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.product-item:last-child, .order-item:last-child {
  border-bottom: none;
}

.product-rank {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
  color: #fff;
  margin-right: 10px;
}

.product-rank.rank-1 { background: #ff6b6b; }
.product-rank.rank-2 { background: #ff9f43; }
.product-rank.rank-3 { background: #ffd93d; }
.product-rank.rank-4 { background: #6bcb77; }
.product-rank.rank-5 { background: #4d96ff; }

.product-name {
  flex: 1;
  font-size: 13px;
  color: #333;
}

.product-qty {
  font-size: 12px;
  color: #999;
}

.order-no {
  font-size: 13px;
  font-weight: bold;
  color: #333;
  margin-right: 10px;
}

.order-info {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-amount {
  font-size: 13px;
  font-weight: bold;
  color: #667eea;
}

@media (max-width: 768px) {
  .dashboard {
    padding: 10px;
  }
  
  .dashboard-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }
  
  .dashboard-title {
    font-size: 18px;
  }
  
  .dashboard-actions {
    width: 100%;
    flex-wrap: wrap;
  }
  
  .stat-card {
    padding: 15px;
  }
  
  .stat-icon {
    width: 40px;
    height: 40px;
    font-size: 20px;
    margin-right: 12px;
  }
  
  .stat-value {
    font-size: 20px;
  }
  
  .stat-label {
    font-size: 12px;
  }
  
  .stat-change {
    font-size: 11px;
  }
  
  .chart-card {
    height: auto;
    min-height: 250px;
  }
  
  .alert-card {
    height: auto;
    min-height: 150px;
  }
  
  .chart-container {
    height: auto;
    min-height: 200px;
  }
  
  .category-pie {
    flex-direction: column;
    align-items: center;
  }
  
  .pie-chart {
    width: 100px;
    height: 100px;
  }
  
  .trend-item {
    gap: 8px;
  }
  
  .trend-date {
    width: 40px;
    font-size: 11px;
  }
  
  .trend-amount {
    width: 70px;
    font-size: 11px;
  }
  
  .product-item, .order-item {
    padding: 6px 0;
  }
  
  .product-rank {
    width: 20px;
    height: 20px;
    font-size: 10px;
    margin-right: 8px;
  }
  
  .product-name, .order-no {
    font-size: 12px;
  }
  
  .product-qty, .order-info {
    font-size: 11px;
  }
}

@media (max-width: 480px) {
  .dashboard {
    padding: 8px;
  }
  
  .dashboard-header {
    gap: 10px;
  }
  
  .dashboard-title {
    font-size: 16px;
  }
  
  .refresh-btn, .export-btn {
    font-size: 12px;
    padding: 8px 12px;
  }
  
  .stat-card {
    padding: 12px;
  }
  
  .stat-icon {
    width: 35px;
    height: 35px;
    font-size: 18px;
    margin-right: 10px;
  }
  
  .stat-value {
    font-size: 18px;
  }
  
  .stat-label {
    font-size: 11px;
  }
  
  .trend-bar-container {
    height: 15px;
  }
  
  .pie-chart {
    width: 80px;
    height: 80px;
  }
  
  .legend-item {
    gap: 6px;
  }
  
  .legend-name, .legend-value {
    font-size: 11px;
  }
}
</style>