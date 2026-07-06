<template>
  <div class="shop-container">
    <el-container>
      <el-header class="shop-header">
        <div class="header-content">
          <div class="logo">
            <span class="logo-icon">🛒</span>
            <span class="logo-text">克比商城</span>
          </div>
          <div class="search-bar">
            <el-autocomplete
              v-model="searchKeyword"
              :fetch-suggestions="querySearch"
              placeholder="搜索商品"
              class="search-input"
              @select="handleSelect"
              @keyup.enter="handleSearch"
              @focus="showSearchHistory = true"
            >
              <template #prefix>
                <span class="search-icon">🔍</span>
              </template>
              <template #suffix>
                <button v-if="searchKeyword" class="clear-search" @click="searchKeyword = ''">✕</button>
              </template>
            </el-autocomplete>
            
            <!-- 搜索历史下拉框 -->
            <transition name="fade">
              <div v-if="showSearchHistory && searchHistory.length > 0 && !searchKeyword" class="search-history-dropdown">
                <div class="history-header">
                  <span class="history-title">🔍 搜索历史</span>
                  <button class="clear-history" @click="clearSearchHistory">清空历史</button>
                </div>
                <div class="history-list">
                  <div
                    v-for="(keyword, index) in searchHistory"
                    :key="index"
                    class="history-item"
                    @click="searchKeyword = keyword; handleSearch(); showSearchHistory = false"
                  >
                    <span class="history-icon">📝</span>
                    <span>{{ keyword }}</span>
                  </div>
                </div>
              </div>
            </transition>
          </div>
          <div class="header-actions">
            <Notification v-if="isCustomer" />
            <div v-if="isCustomer" class="customer-welcome">
              <span class="welcome-icon">👋</span>
              <span>{{ isMember ? '尊贵的会员' : '欢迎' }}, {{ customerNickname }}</span>
              <span v-if="isMember" class="member-badge">VIP会员</span>
            </div>
            <el-button v-if="isCustomer && !isMember" @click="showRegister = true" class="register-btn">
              <span class="btn-icon">🎁</span>
              注册会员享更多优惠
            </el-button>
            <el-button @click="showAIAssistant = true" class="ai-btn" title="AI智能助手">
              <span class="ai-icon">🤖</span>
              <span>AI助手</span>
            </el-button>
            <el-badge :value="cartCount" :hidden="cartCount === 0" class="cart-badge">
              <el-button @click="showCart = true" class="cart-btn">
                <span class="cart-icon">🛒</span>
                <span>购物车</span>
              </el-button>
            </el-badge>
            <el-button v-if="isCustomer" type="text" @click="handleLogout" class="logout-btn">
              <span>退出登录</span>
            </el-button>
          </div>
        </div>
      </el-header>

      <el-container class="shop-body">
        <el-aside :width="showSidebar ? '220px' : '0px'" class="category-sidebar" :class="{ collapsed: !showSidebar }">
          <div v-if="showSidebar" class="sidebar-header">
            <div class="sidebar-title">
              <span class="title-icon">📂</span>
              商品分类
            </div>
            <button class="collapse-btn" @click="showSidebar = false" title="隐藏侧边栏">
              <span>✕</span>
            </button>
          </div>
          <el-menu
            :default-active="activeCategory"
            class="category-menu"
            @select="handleCategorySelect"
          >
            <el-menu-item index="all">
              <span class="menu-icon">🏪</span>
              <span>全部商品</span>
            </el-menu-item>
            <el-menu-item
              v-for="category in categories"
              :key="category.id"
              :index="String(category.id)"
            >
              <span class="menu-icon">📦</span>
              <span>{{ category.name }}</span>
            </el-menu-item>
          </el-menu>

          <div class="promotion-card" v-if="activePromotions.length > 0">
            <div class="promo-title">
              <span class="promo-icon">🎁</span>
              优惠活动
            </div>
            <div
              v-for="promo in activePromotions"
              :key="promo.id"
              class="promo-item"
            >
              <span class="promo-name">{{ promo.name }}</span>
              <span class="promo-desc">{{ getPromoDesc(promo) }}</span>
            </div>
          </div>
          
          <!-- 侧边栏底部占位，防止塌陷 -->
          <div class="sidebar-footer"></div>
        </el-aside>

        <!-- 移动端分类栏 -->
        <div class="mobile-category-bar" v-if="isMobile">
          <div
            :class="['mobile-category-item', { active: activeCategory === 'all' }]"
            @click="handleCategorySelect('all')"
          >
            全部商品
          </div>
          <div
            v-for="category in categories"
            :key="category.id"
            :class="['mobile-category-item', { active: activeCategory === String(category.id) }]"
            @click="handleCategorySelect(String(category.id))"
          >
            {{ category.name }}
          </div>
        </div>

        <!-- 展开侧边栏按钮 -->
        <button v-if="!showSidebar" class="expand-sidebar-btn" @click="showSidebar = true" title="展开侧边栏">
          <span>☰</span>
        </button>
        
        <el-main class="shop-main">
          <div class="banner-section">
            <el-carousel height="320px" indicator-position="outside" class="promo-carousel" :autoplay="true" :interval="4000">
              <el-carousel-item v-for="(banner, index) in bannerList" :key="index">
                <div class="banner-content" :style="{ backgroundImage: `url(${banner.image})` }">
                  <div class="banner-overlay"></div>
                  <div class="banner-text">
                    <span class="banner-subtitle">{{ banner.subtitle }}</span>
                    <h2>{{ banner.title }}</h2>
                    <p>{{ banner.description }}</p>
                    <el-button type="primary" size="large" class="banner-btn" @click="handleBannerClick(banner)">
                      {{ banner.buttonText }}
                    </el-button>
                  </div>
                </div>
              </el-carousel-item>
            </el-carousel>
          </div>

          <!-- 智能推荐区域 -->
          <div v-if="recommendedProducts.length > 0" class="recommendation-section">
            <div class="section-header">
              <h3 class="section-title">
                <span class="title-icon">🎯</span>
                为你推荐
              </h3>
              <span class="section-subtitle">根据您的浏览记录和购买偏好</span>
            </div>
            <div class="recommendation-grid">
              <div
                v-for="product in recommendedProducts"
                :key="product.id"
                class="product-card"
                @click="showProductDetail(product)"
              >
                <div class="product-image">
                  <img :src="getProductImage(product)" class="product-img" alt="商品图片">
                  <div class="product-tags">
                    <el-tag type="warning" size="small">推荐</el-tag>
                  </div>
                </div>
                <div class="product-info">
                  <h4 class="product-name">{{ product.name }}</h4>
                  <p class="product-sku">SKU: {{ product.sku }}</p>
                  <div class="product-price">
                    <span v-if="isMember" class="member-price">会员价: ¥{{ formatPrice(product.salePrice * 0.8) }}</span>
                    <span class="current-price">¥{{ formatPrice(getDiscountPrice(product)) }}</span>
                    <span class="original-price">¥{{ formatPrice(product.salePrice) }}</span>
                  </div>
                  <div class="product-stock">
                    <span :class="['stock-status', product.stock > 10 ? 'in-stock' : 'low-stock']">
                      {{ product.stock > 10 ? `库存充足 (${product.stock})` : `仅剩 ${product.stock} 件` }}
                    </span>
                  </div>
                  <button class="add-btn" @click.stop="addToCart(product)">
                    <span class="btn-icon">🛒</span>
                    加入购物车
                  </button>
                </div>
              </div>
            </div>
          </div>

          <div ref="productsSectionRef" class="products-section">
            <div class="section-header">
              <h3 class="section-title">
                <span class="title-icon">🔥</span>
                热门商品
              </h3>
              <div class="sort-options">
                <el-radio-group v-model="sortBy" size="small" @change="loadProducts">
                  <el-radio-button label="default">默认排序</el-radio-button>
                  <el-radio-button label="price-asc">价格升序</el-radio-button>
                  <el-radio-button label="price-desc">价格降序</el-radio-button>
                  <el-radio-button label="sales">销量</el-radio-button>
                </el-radio-group>
              </div>
            </div>

            <div class="products-grid">
              <div
                v-for="product in products"
                :key="product.id"
                class="product-card"
                @click="showProductDetail(product)"
              >
                <div class="product-image">
                  <img :src="getProductImage(product)" class="product-img" alt="商品图片">
                  <div class="product-tags">
                    <el-tag v-if="getProductPromotion(product.id)" type="danger" size="small">
                      优惠
                    </el-tag>
                  </div>
                </div>
                <div class="product-info">
                  <h4 class="product-name">{{ product.name }}</h4>
                  <p class="product-sku">SKU: {{ product.sku }}</p>
                  <div class="product-price">
                    <span v-if="isMember" class="member-price">会员价: ¥{{ formatPrice(product.salePrice * 0.8) }}</span>
                    <span class="current-price">¥{{ formatPrice(getDiscountPrice(product)) }}</span>
                    <span class="original-price">¥{{ formatPrice(product.salePrice) }}</span>
                  </div>
                  <div class="product-stock">
                    <span class="stock-status in-stock">有货</span>
                    <span class="unit">/{{ product.unit }}</span>
                  </div>
                  <div class="product-actions">
                    <el-input-number
                      v-model="quantities[product.id]"
                      :min="1"
                      :max="99"
                      size="small"
                      class="quantity-input"
                    />
                    <el-button
                      type="primary"
                      size="small"
                      @click.stop="addToCart(product)"
                      class="add-btn"
                    >
                      加入购物车                    </el-button>
                  </div>
                </div>
              </div>
            </div>

            <div v-if="products.length === 0" class="empty-products">
              <div class="empty-animation">
                <span class="empty-icon">🛒</span>
              </div>
              <h3>暂无商品</h3>
              <p>该分类下暂时没有商品，换个分类看看吧~</p>
              <el-button type="primary" @click="activeCategory = 'all'; loadProducts()" size="large" class="back-btn">
                查看全部商品
              </el-button>
            </div>

            <el-pagination
              v-if="total > 0"
              class="pagination"
              background
              layout="prev, pager, next"
              :total="total"
              :page-size="pageSize"
              :current-page="currentPage"
              @current-change="handlePageChange"
            />
          </div>
        </el-main>
      </el-container>
    </el-container>

    <el-drawer
      v-model="showCart"
      title="购物车"
      direction="rtl"
      size="400px"
      class="cart-drawer"
    >
      <div class="cart-content">
        <div v-if="cartItems.length === 0" class="cart-empty">
          <span class="empty-icon">🛒</span>
          <p>购物车是空的</p>
          <el-button type="primary" @click="showCart = false">去逛逛</el-button>
        </div>
        <div v-else>
          <div class="cart-items">
            <div
              v-for="item in cartItems"
              :key="item.id"
              class="cart-item"
            >
              <div class="cart-item-info">
                <span class="item-name">{{ item.name }}</span>
                <span class="item-price">¥{{ formatPrice(getDiscountPrice(item)) }}</span>
              </div>
              <div class="cart-item-actions">
                <el-input-number
                  v-model="item.quantity"
                  :min="1"
                  :max="99"
                  size="small"
                  @change="updateCartItem(item)"
                />
                <el-button
                  type="danger"
                  size="small"
                  @click="removeFromCart(item)"
                  circle
                >
                  结算                </el-button>
              </div>
            </div>
          </div>
          <div class="cart-summary">
            <div class="summary-row">
              <span>商品件数:</span>
              <span>{{ cartCount }} </span>
            </div>
            <div class="summary-row total">
              <span>合计:</span>
              <span class="total-price">¥{{ formatPrice(cartTotal) }}</span>
            </div>
            <div v-if="savedMoney > 0" class="summary-row saved">
              <span>节省:</span>
              <span>-¥{{ formatPrice(savedMoney) }}</span>
            </div>
            <el-button
              type="primary"
              class="checkout-btn"
              @click="handleCheckout"
              :disabled="cartItems.length === 0"
            >
              结算
            </el-button>
          </div>
        </div>
      </div>
    </el-drawer>

    <el-dialog
      v-model="showProductDialog"
      :title="selectedProduct?.name"
      width="600px"
      class="product-dialog draggable-dialog"
      :close-on-click-modal="false"
    >
      <div class="product-detail" v-if="selectedProduct">
        <div class="detail-image">
          <el-image
            :src="getProductImage(selectedProduct)"
            fit="contain"
            class="detail-img"
          >
            <template #error>
              <div class="image-placeholder large">
                <span>📦</span>
              </div>
            </template>
          </el-image>
        </div>
        <div class="detail-info">
          <div class="detail-row">
            <span class="label">商品编号:</span>
            <span>{{ selectedProduct.sku }}</span>
          </div>
          <div class="detail-row">
            <span class="label">分类:</span>
            <span>{{ getCategoryName(selectedProduct.categoryId) }}</span>
          </div>
          <div class="detail-row">
            <span class="label">单位:</span>
            <span>{{ selectedProduct.unit }}</span>
          </div>
          <div class="detail-row">
            <span class="label">库存:</span>
            <span class="in-stock">充足</span>
          </div>
          <div class="detail-row price-row">
            <span class="label">价格:</span>
            <div class="price-info">
              <span class="current-price">¥{{ formatPrice(getDiscountPrice(selectedProduct)) }}</span>
              <span v-if="getProductPromotion(selectedProduct.id)" class="original-price">
                ¥{{ formatPrice(selectedProduct.salePrice) }}
              </span>
            </div>
          </div>
          <div class="detail-row" v-if="getProductPromotion(selectedProduct.id)">
            <span class="label">优惠:</span>
            <el-tag type="danger" size="small">
              {{ getProductPromotion(selectedProduct.id).name }}
            </el-tag>
          </div>
          <div class="detail-row">
            <span class="label">数量:</span>
            <el-input-number
              v-model="dialogQuantity"
              :min="1"
              :max="99"
              size="default"
            />
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showProductDialog = false">关闭</el-button>
        <el-button
          type="primary"
          @click="addToCart(selectedProduct); showProductDialog = false"
        >
          加入购物车        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showCheckoutDialog"
      title="确认订单"
      width="500px"
      class="checkout-dialog"
    >
      <div class="checkout-content">
        <div class="checkout-info">
          <h4>订单信息</h4>
          <div class="info-row">
            <span>顾客:</span>
            <span>{{ customerNickname }}</span>
          </div>
          <div class="info-row">
            <span>商品数量:</span>
            <span>{{ cartCount }} </span>
          </div>
          <div class="info-row total">
            <span>订单金额:</span>
            <span class="checkout-price">¥{{ formatPrice(cartTotal) }}</span>
          </div>
          <div v-if="savedMoney > 0" class="info-row saved">
            <span>优惠节省:</span>
            <span>-¥{{ formatPrice(savedMoney) }}</span>
          </div>
        </div>
        <el-divider />
        <div class="checkout-items">
          <h4>商品明细</h4>
          <div v-for="item in cartItems" :key="item.id" class="checkout-item">
            <span>{{ item.name }} × {{ item.quantity }}</span>
            <span>¥{{ formatPrice(getDiscountPrice(item) * item.quantity) }}</span>
          </div>
        </div>
        <el-divider />
        <div class="payment-section">
          <h4>支付方式</h4>
          <el-radio-group v-model="paymentMethod" class="payment-options">
            <el-radio label="alipay">
              <span class="payment-icon">💳</span>
              <span>支付</span>
            </el-radio>
          </el-radio-group>
        </div>
      </div>
      <template #footer>
        <el-button @click="showCheckoutDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmCheckout" :loading="isSubmitting">确认下单</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showPaymentDialog"
      width="480px"
      class="payment-dialog"
      :close-on-click-modal="false"
      :show-close="true"
    >
      <template #header>
        <div class="payment-header">
          <div class="alipay-logo">
            <svg viewBox="0 0 1024 1024" width="32" height="32">
              <path d="M512 64C264.6 64 64 264.6 64 512s200.6 448 448 448 448-200.6 448-448S759.4 64 512 64z" fill="#1677FF"/>
              <path d="M704 512H320c-17.7 0-32 14.3-32 32s14.3 32 32 32h384c17.7 0 32-14.3 32-32s-14.3-32-32-32z" fill="#fff"/>
            </svg>
            <span class="alipay-title">支付宝支付</span>
          </div>
        </div>
      </template>
      
      <div class="payment-content" v-if="paymentData">
        <div v-if="paymentData.isRealPayment && paymentData.alipayForm" class="alipay-form-section">
          <div class="alipay-form-tip">
            <svg viewBox="0 0 24 24" width="20" height="20" fill="#1677FF">
              <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
            </svg>
            <span>正在跳转支付宝支付页面...</span>
          </div>
          <div class="alipay-form-content" v-html="paymentData.alipayForm"></div>
        </div>
        
        <div v-else class="qr-code-section">
          <div class="qr-code-wrapper">
            <div class="qr-code-border">
              <img :src="paymentData.qrCode" class="qr-code" alt="支付二维码">
            </div>
          </div>
          <p class="qr-tip">请使用支付宝扫描二维码完成支付</p>
        </div>
        
        <div class="payment-info-card">
          <div class="info-row">
            <div class="info-label">
              <svg viewBox="0 0 24 24" width="16" height="16" fill="#999">
                <path d="M20 4H4c-1.11 0-1.99.89-1.99 2L2 18c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V6c0-1.11-.89-2-2-2zm0 14H4v-6h16v6zm0-10H4V6h16v2z"/>
              </svg>
              订单金额
            </div>
            <div class="info-value amount">¥{{ paymentData.totalAmount }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">
              <svg viewBox="0 0 24 24" width="16" height="16" fill="#999">
                <path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-7 14H6v-2h6v2zm4-4H6v-2h10v2zm0-4H6V7h10v2z"/>
              </svg>
              交易编号
            </div>
            <div class="info-value trade-no">{{ paymentData.tradeNo }}</div>
          </div>
        </div>
        
        <div class="payment-actions">
          <el-button 
            type="primary" 
            size="large"
            @click="handleConfirmPayment" 
            :loading="isPaying"
            class="pay-button"
            v-if="!paymentData.isRealPayment"
          >
            确认支付 ¥{{ paymentData.totalAmount }}
          </el-button>
        </div>
      </div>
      
      <div v-else class="payment-loading">
        <div class="loading-spinner">
          <svg viewBox="0 0 50 50" width="50" height="50">
            <circle cx="25" cy="25" r="20" fill="none" stroke="#1677FF" stroke-width="4" stroke-dasharray="31.4 31.4" stroke-linecap="round">
              <animateTransform attributeName="transform" type="rotate" from="0 25 25" to="360 25 25" dur="1s" repeatCount="indefinite"/>
            </circle>
          </svg>
        </div>
        <p class="loading-text">正在生成支付订单...</p>
        <p class="loading-subtext">请稍候，正在连接支付宝</p>
      </div>
    </el-dialog>

    <el-dialog
      v-model="showRegister"
      title="注册会员"
      width="500px"
      class="register-dialog"
    >
      <div class="register-content">
        <div class="form-grid">
          <div class="form-item">
            <label class="form-label">会员卡号</label>
            <el-input v-model="registerForm.cardNo" disabled placeholder="自动生成" />
          </div>
          <div class="form-item">
            <label class="form-label">会员姓名 *</label>
            <el-input v-model="registerForm.name" placeholder="请输入姓名" />
          </div>
          <div class="form-item">
            <label class="form-label">手机号 *</label>
            <el-input v-model="registerForm.phone" placeholder="请输入手机号" />
          </div>
          <div class="form-item">
            <label class="form-label">密码 *</label>
            <el-input v-model="registerForm.password" type="password" placeholder="请设置密码" />
          </div>
          <div class="form-item">
            <label class="form-label">确认密码 *</label>
            <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请确认密码" />
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showRegister = false">取消</el-button>
        <el-button type="primary" @click="handleRegisterSubmit">
          完成注册
        </el-button>
      </template>
    </el-dialog>

    <el-drawer
      v-model="showAIAssistant"
      title="🤖 AI智能助手"
      direction="rtl"
      size="450px"
      class="ai-drawer"
    >
      <div class="ai-chat-container">
        <div class="chat-messages">
          <div
            v-for="(msg, index) in aiMessages"
            :key="index"
            :class="['chat-message', msg.type]"
          >
            <div class="message-avatar">
              {{ msg.type === 'user' ? '👤' : '🤖' }}
            </div>
            <div class="message-content">
              <p>{{ msg.content }}</p>
            </div>
          </div>
          <div v-if="isAILoading" class="loading-indicator">
            <span class="loading-dot"></span>
            <span class="loading-dot"></span>
            <span class="loading-dot"></span>
            <span>AI正在思考...</span>
          </div>
        </div>
        <div class="chat-input-area">
          <el-input
            v-model="aiInput"
            placeholder="请问有什么可以帮助您的？"
            class="ai-input"
            @keyup.enter="sendAIRequest"
          >
            <template #append>
              <el-button type="primary" @click="sendAIRequest" :disabled="!aiInput.trim() || isAILoading">
                发送
              </el-button>
            </template>
          </el-input>
        </div>
        <div class="ai-tips">
          <span class="tip-icon">💡</span>
          <span>试试问：推荐商品、查询优惠、购物指南</span>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { getProducts } from '../api/products'
import { getCategories } from '../api/categories'
import { promotionsApi } from '../api/promotions'
import { ElMessage } from 'element-plus'
import Notification from '@/components/Notification.vue'

const router = useRouter()

const products = ref([])
const categories = ref([])
const activePromotions = ref([])
const searchKeyword = ref('')
const activeCategory = ref('all')
const sortBy = ref('default')
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const quantities = ref({})
const showCart = ref(false)
const showProductDialog = ref(false)
const showCheckoutDialog = ref(false)
const selectedProduct = ref(null)
const dialogQuantity = ref(1)
const isMobile = ref(false)
const searchHistory = ref([])
const showSearchHistory = ref(false)
const recommendedProducts = ref([])

const cartItems = ref([])
const customerNickname = ref('')
const isCustomer = ref(false)
const productsSectionRef = ref(null)
const paymentMethod = ref('alipay')
const showPaymentDialog = ref(false)
const paymentData = ref(null)
const currentOrderId = ref(null)
const isSubmitting = ref(false)
const isPaying = ref(false)
const showRegister = ref(false)
const showAIAssistant = ref(false)
const showSidebar = ref(true)
const aiInput = ref('')
const aiMessages = ref([
  {
    type: 'assistant',
    content: '您好！我是克比商城的AI智能助手，有什么可以帮助您的吗？\n\n🎯 我可以帮您：\n• 推荐热门商品\n• 查询优惠活动\n• 解答购物疑问\n• 提供购物指南'
  }
])
const isAILoading = ref(false)

const registerForm = ref({
  cardNo: '',
  name: '',
  phone: '',
  password: '',
  confirmPassword: ''
})

const generateCardNo = () => {
  const timestamp = Date.now().toString().slice(-8)
  const random = Math.floor(Math.random() * 1000).toString().padStart(3, '0')
  return `KB${timestamp}${random}`
}

watch(showRegister, (val) => {
  if (val) {
    registerForm.value.cardNo = generateCardNo()
  }
})

const handleRegisterSubmit = async () => {
  if (!registerForm.value.name || !registerForm.value.phone || !registerForm.value.password) {
    ElMessage.warning('请填写姓名、手机号和密码')
    return
  }
  
  if (registerForm.value.password !== registerForm.value.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  
  try {
    const token = localStorage.getItem('token')
    const response = await fetch('/api/members', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : ''
      },
      body: JSON.stringify({
        cardNo: registerForm.value.cardNo,
        name: registerForm.value.name,
        phone: registerForm.value.phone,
        password: registerForm.value.password
      })
    })
    
    const data = await response.json()
    
    if (data.code === 200) {
      ElMessage.success('会员注册成功！')
      
      // 更新本地存储的用户信息
      const customer = JSON.parse(localStorage.getItem('customer') || '{}')
      customer.cardNo = registerForm.value.cardNo
      customer.isMember = true
      customer.memberId = data.data.id
      // 使用会员注册时输入的名字
      customer.realName = registerForm.value.name
      localStorage.setItem('customer', JSON.stringify(customer))
      
      // 同时更新前端显示的昵称
      customerNickname.value = registerForm.value.name
      
      showRegister.value = false
      
      // 重置表单
      registerForm.value = {
        cardNo: '',
        name: '',
        nickname: '',
        phone: '',
        password: '',
        confirmPassword: '',
        email: '',
        birthday: ''
      }
    } else {
      ElMessage.error(data.message || '注册失败')
    }
  } catch (error) {
    console.error('注册失败:', error)
    ElMessage.error('注册失败，请检查网络连接')
  }
}
const countdown = ref(300)
let countdownTimer = null

const bannerList = ref([
  {
    image: 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=1400&h=400&fit=crop',
    subtitle: '限时特惠',
    title: '夏季大促销',
    description: '全场商品低至5折起，限时抢购！',
    buttonText: '立即抢购'
  },
  {
    image: 'https://images.unsplash.com/photo-1556740755-069a402277a4?w=1400&h=400&fit=crop',
    subtitle: '新品上市',
    title: '数码新品首发',
    description: '最新科技产品，抢先体验！',
    buttonText: '查看详情'
  },
  {
    image: 'https://images.unsplash.com/photo-1501339847302-ac426a4a7cbb?w=1400&h=400&fit=crop',
    subtitle: '会员专享',
    title: '会员日特惠',
    description: '会员尊享8折优惠，积分翻倍！',
    buttonText: '立即领取'
  }
])

const startCountdown = () => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
  countdownTimer = setInterval(() => {
    if (countdown.value > 0) {
      countdown.value--
    } else {
      clearInterval(countdownTimer)
      if (showPaymentDialog.value) {
        ElMessage.warning('支付二维码已过期，请重新下单')
        showPaymentDialog.value = false
      }
    }
  }, 1000)
}

const handleBannerClick = (banner) => {
  switch (banner.buttonText) {
    case '立即抢购':
      activeCategory.value = 'all'
      currentPage.value = 1
      loadProducts()
      productsSectionRef.value?.scrollIntoView({ behavior: 'smooth' })
      ElMessage.info('正在跳转到商品列表...')
      break
    case '查看详情':
      activeCategory.value = 'Electronics'
      currentPage.value = 1
      loadProducts()
      productsSectionRef.value?.scrollIntoView({ behavior: 'smooth' })
      ElMessage.info('正在跳转到数码商品...')
      break
    case '立即领取':
      handleMemberDiscount()
      break
    default:
      break
  }
}

const handleMemberDiscount = () => {
  if (!isMember.value) {
    showRegister.value = true
    ElMessage.info('注册会员即可享受8折优惠')
    return
  }
  
  const customer = JSON.parse(localStorage.getItem('customer') || '{}')
  const memberId = customer.memberId || customer.id
  const claimedKey = `discount_claimed_${memberId}`
  
  if (localStorage.getItem(claimedKey)) {
    ElMessage.info('您已经领取过该优惠了')
    return
  }
  
  localStorage.setItem(claimedKey, 'true')
  ElMessage.success('已成功领取会员日特惠！会员专享8折优惠已生效')
}

const isAuthenticated = computed(() => {
  return localStorage.getItem('token') || localStorage.getItem('customer')
})

const role = computed(() => localStorage.getItem('role'))

let isDragging = false
let startX = 0
let startY = 0
let dialogLeft = 0
let dialogTop = 0

const initDrag = () => {
  document.addEventListener('mousedown', handleMouseDown)
}

const handleMouseDown = (e) => {
  if (e.target.closest('.draggable-dialog .el-dialog__header')) {
    isDragging = true
    startX = e.clientX
    startY = e.clientY
    
    const dialog = document.querySelector('.draggable-dialog .el-dialog')
    if (dialog) {
      const rect = dialog.getBoundingClientRect()
      dialogLeft = rect.left
      dialogTop = rect.top
    }
    
    document.addEventListener('mousemove', handleMouseMove)
    document.addEventListener('mouseup', handleMouseUp)
  }
}

const handleMouseMove = (e) => {
  if (!isDragging) return
  
  const deltaX = e.clientX - startX
  const deltaY = e.clientY - startY
  
  const dialog = document.querySelector('.draggable-dialog .el-dialog')
  if (dialog) {
    dialog.style.left = `${dialogLeft + deltaX}px`
    dialog.style.top = `${dialogTop + deltaY}px`
    dialog.style.transform = 'none'
  }
}

const handleMouseUp = () => {
  isDragging = false
  document.removeEventListener('mousemove', handleMouseMove)
  document.removeEventListener('mouseup', handleMouseUp)
}

const cleanupDrag = () => {
  document.removeEventListener('mousedown', handleMouseDown)
}

const getProductImage = (product) => {
  if (product.imageUrl && product.imageUrl.trim()) {
    if (product.imageUrl.startsWith('http')) {
      return product.imageUrl.replace('http://localhost:8080', '')
    }
    if (product.imageUrl.startsWith('/')) {
      return product.imageUrl
    }
    return `/api/products/image/${product.imageUrl}`
  }
  
  const imageMap = {
    1: 'https://images.unsplash.com/photo-1600566753086-00f18fb6b3ea?w=300&h=300&fit=crop',
    2: 'https://images.unsplash.com/photo-1566478989037-eec170784d0b?w=300&h=300&fit=crop',
    3: 'https://images.unsplash.com/photo-1558961363-fa8fdf82db35?w=300&h=300&fit=crop',
    4: 'https://images.unsplash.com/photo-1628233810772-1a3e5f03d3e4?w=300&h=300&fit=crop',
    5: 'https://images.unsplash.com/photo-1563636619-e9143da7973b?w=300&h=300&fit=crop',
    6: 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=300&h=300&fit=crop',
    7: 'https://images.unsplash.com/photo-1558346490-a72e53ae2d4f?w=300&h=300&fit=crop',
    8: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=300&h=300&fit=crop',
    9: 'https://images.unsplash.com/photo-1616628185198-7b2e1d102517?w=300&h=300&fit=crop',
    10: 'https://images.unsplash.com/photo-1597484661741-3999edf68e0a?w=300&h=300&fit=crop',
    11: 'https://images.unsplash.com/photo-1548839140-29a749e1cf4d?w=300&h=300&fit=crop',
    12: 'https://images.unsplash.com/photo-1488477181946-6428a0291777?w=300&h=300&fit=crop',
    13: 'https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=300&h=300&fit=crop',
    14: 'https://images.unsplash.com/photo-1527960471264-932f39eb5846?w=300&h=300&fit=crop',
    15: 'https://images.unsplash.com/photo-1585298723682-7115561c51b7?w=300&h=300&fit=crop',
    16: 'https://images.unsplash.com/photo-1532629345422-7515f3d16bb6?w=300&h=300&fit=crop',
    17: 'https://images.unsplash.com/photo-1585155770447-2f66e2a397e9?w=300&h=300&fit=crop',
    18: 'https://images.unsplash.com/photo-1571175442864-6704e37147a9?w=300&h=300&fit=crop',
    19: 'https://images.unsplash.com/photo-1546435770-a3e426bf472b?w=300&h=300&fit=crop',
    20: 'https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?w=300&h=300&fit=crop',
    21: 'https://images.unsplash.com/photo-1505075106905-fb052892c116?w=300&h=300&fit=crop',
    22: 'https://images.unsplash.com/photo-1621939556432-b49b919ac97c?w=300&h=300&fit=crop',
    23: 'https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=300&h=300&fit=crop',
    24: 'https://images.unsplash.com/photo-1556228453-efd6c1ff04f6?w=300&h=300&fit=crop'
  }
  return imageMap[product.id] || `https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=300&h=300&fit=crop`
}

const handleLogout = () => {
  localStorage.removeItem('customer')
  localStorage.removeItem('token')
  localStorage.removeItem('role')
  localStorage.removeItem('shoppingCart')
  customerNickname.value = ''
  isCustomer.value = false
  cartItems.value = []
  ElMessage.success('退出登录成功')
  router.push('/login')
}

const checkMobile = () => {
  isMobile.value = window.innerWidth < 768
}

onMounted(() => {
  const customer = localStorage.getItem('customer')
  if (customer) {
    const customerData = JSON.parse(customer)
    // 使用 realName，如果没有则回退到 nickname 或者其他字段
    customerNickname.value = customerData.realName || customerData.nickname || '顾客'
    isCustomer.value = true
  }

  const savedCart = localStorage.getItem('shoppingCart')
  if (savedCart) {
    cartItems.value = JSON.parse(savedCart)
  }
  
  // 检查是否是移动设备
  checkMobile()
  window.addEventListener('resize', checkMobile)
  
  // 加载搜索历史
  loadSearchHistory()

  Promise.all([
    loadProducts(),
    loadCategories(),
    loadActivePromotions(),
    loadRecommendedProducts()
  ]).catch(err => {
    console.error('加载数据失败:', err)
  })
})

const loadProducts = async () => {
  const params = {
    keyword: searchKeyword.value,
    page: currentPage.value,
    size: pageSize.value
  }
  
  try {
    const response = await getProducts(params)
    if (response.code === 200) {
      let productList = response.data.list || response.data || []
      
      if (activeCategory.value !== 'all') {
        const categoryId = parseInt(activeCategory.value)
        productList = productList.filter(p => {
          return p.categoryId === categoryId || String(p.categoryId) === String(categoryId)
        })
      }
      
      if (sortBy.value === 'price-asc') {
        productList.sort((a, b) => (a.salePrice || 0) - (b.salePrice || 0))
      } else if (sortBy.value === 'price-desc') {
        productList.sort((a, b) => (b.salePrice || 0) - (a.salePrice || 0))
      } else if (sortBy.value === 'sales') {
        productList.sort((a, b) => (b.salesCount || 0) - (a.salesCount || 0))
      }
      
      products.value = productList
      total.value = response.data.total || productList.length
      
      productList.forEach(p => {
        if (!quantities.value[p.id]) {
          quantities.value[p.id] = 1
        }
      })
    }
  } catch (error) {
    console.error('加载商品失败:', error)
  }
}

const loadCategories = async () => {
  try {
    const response = await getCategories({ size: 100 })
    if (response.code === 200) {
      categories.value = response.data.list || response.data || []
    }
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const loadActivePromotions = async () => {
  try {
    const response = await promotionsApi.getActive()
    if (response.code === 200) {
      activePromotions.value = (response.data.list || response.data || [])
        .filter(p => p.status === 'ACTIVE')
    }
  } catch (error) {
    console.log('促销活动加载失败（可能需要登录），暂不显示:', error.message)
    // 静默失败，不显示错误提示
  }
}

const querySearch = async (queryString, cb) => {
  if (!queryString) {
    cb([])
    return
  }
  const params = {
    keyword: queryString,
    page: 1,
    size: 10
  }
  const response = await getProducts(params)
  if (response.code === 200) {
    const suggestions = (response.data.list || []).map(product => ({
      value: product.name,
      label: `${product.name} - ¥${formatPrice(product.salePrice)}`
    }))
    cb(suggestions)
  } else {
    cb([])
  }
}

const handleSelect = () => {
  handleSearch()
}

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    addSearchHistory(searchKeyword.value.trim())
  }
  currentPage.value = 1
  loadProducts()
}

const addSearchHistory = (keyword) => {
  if (!keyword.trim()) return
  
  const index = searchHistory.value.indexOf(keyword)
  if (index > -1) {
    searchHistory.value.splice(index, 1)
  }
  
  searchHistory.value.unshift(keyword)
  
  if (searchHistory.value.length > 10) {
    searchHistory.value = searchHistory.value.slice(0, 10)
  }
  
  localStorage.setItem('searchHistory', JSON.stringify(searchHistory.value))
}

const loadSearchHistory = () => {
  const saved = localStorage.getItem('searchHistory')
  if (saved) {
    searchHistory.value = JSON.parse(saved)
  }
}

const clearSearchHistory = () => {
  searchHistory.value = []
  localStorage.removeItem('searchHistory')
}

const loadRecommendedProducts = async () => {
  try {
    if (searchHistory.value.length > 0) {
      const recentKeyword = searchHistory.value[0]
      const params = {
        keyword: recentKeyword,
        page: 1,
        size: 6
      }
      const response = await getProducts(params)
      if (response.code === 200) {
        const products = response.data.list || []
        if (products.length > 0) {
          recommendedProducts.value = products.slice(0, 6)
          return
        }
      }
    }
    
    const hotParams = {
      page: 1,
      size: 6,
      sortBy: 'sales'
    }
    const response = await getProducts(hotParams)
    if (response.code === 200) {
      recommendedProducts.value = (response.data.list || []).slice(0, 6)
    }
  } catch (error) {
    console.error('加载推荐商品失败:', error)
  }
}

const handleCategorySelect = (index) => {
  activeCategory.value = index
  currentPage.value = 1
  loadProducts()
}

const handlePageChange = (page) => {
  currentPage.value = page
  loadProducts()
}

const getProductPromotion = (productId) => {
  return activePromotions.value.find(p => {
    if (p.type === 'DISCOUNT' && p.discountValue) {
      return true
    }
    return false
  })
}

const isMember = computed(() => {
  const customer = localStorage.getItem('customer')
  if (!customer) return false
  const customerData = JSON.parse(customer)
  return customerData.cardNo !== undefined && customerData.cardNo !== null
})

const getDiscountPrice = (product) => {
  let price = product.salePrice
  
  const promo = getProductPromotion(product.id)
  if (promo && promo.discountValue) {
    price = price * promo.discountValue
  }
  
  if (isMember.value) {
    price = price * 0.8
  }
  
  return price
}

const getPromoDesc = (promo) => {
  if (promo.type === 'DISCOUNT' && promo.discountValue) {
    return `全场${Math.round(promo.discountValue * 10)}折`
  }
  if (promo.type === 'FULL_REDUCTION' && promo.discountValue) {
    return `结算{promo.minAmount}结算{promo.discountValue}`
  }
  if (promo.type === 'POINT_MULTIPLIER' && promo.pointMultiplier) {
    return `${promo.pointMultiplier}倍积分`
  }
  return promo.remark || ''
}

const getPromoTag = (promo) => {
  if (promo.type === 'DISCOUNT' && promo.discountValue) {
    return `${Math.round(promo.discountValue * 10)}折起`
  }
  if (promo.type === 'FULL_REDUCTION') {
    return `满减优惠`
  }
  return `进行中`
}

const getCategoryName = (categoryId) => {
  const category = categories.value.find(c => c.id === categoryId)
  return category ? category.name : '未分类'
}

const formatPrice = (price) => {
  return parseFloat(price || 0).toFixed(2)
}

const showProductDetail = (product) => {
  selectedProduct.value = product
  dialogQuantity.value = 1
  showProductDialog.value = true
}

const addToCart = (product) => {
  const quantity = quantities.value[product.id] || 1
  const existingItem = cartItems.value.find(item => item.id === product.id)
  
  if (existingItem) {
    existingItem.quantity += quantity
  } else {
    cartItems.value.push({
      ...product,
      quantity: quantity
    })
  }
  
  saveCart()
  quantities.value[product.id] = 1
  ElMessage.success('已加入购物车')
}

const updateCartItem = (item) => {
  saveCart()
}

const removeFromCart = (item) => {
  const index = cartItems.value.findIndex(i => i.id === item.id)
  if (index > -1) {
    cartItems.value.splice(index, 1)
    saveCart()
  }
}

const saveCart = () => {
  localStorage.setItem('shoppingCart', JSON.stringify(cartItems.value))
}

const cartCount = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + item.quantity, 0)
})

const cartTotal = computed(() => {
  return cartItems.value.reduce((sum, item) => {
    return sum + getDiscountPrice(item) * item.quantity
  }, 0)
})

const savedMoney = computed(() => {
  return cartItems.value.reduce((sum, item) => {
    const promo = getProductPromotion(item.id)
    if (promo && promo.discountValue) {
      return sum + (item.salePrice - getDiscountPrice(item)) * item.quantity
    }
    return sum
  }, 0)
})

const handleCheckout = () => {
  if (!isAuthenticated.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  showCart.value = false
  showCheckoutDialog.value = true
}

const confirmCheckout = async () => {
  isSubmitting.value = true
  try {
    const customer = JSON.parse(localStorage.getItem('customer'))
    const orderData = {
      memberId: customer?.memberId || customer?.id || null,
      payMethod: paymentMethod.value.toUpperCase(),
      items: cartItems.value.map(item => {
        const price = getDiscountPrice(item)
        return ({
          productId: item.id,
          quantity: item.quantity,
          unitPrice: price,
          amount: price * item.quantity
        })
      }),
      totalAmount: cartTotal.value,
      discountAmount: savedMoney.value,
      payAmount: cartTotal.value
    }

    console.log('创建订单数据:', orderData)
    
    const token = localStorage.getItem('token')
    const response = await fetch('/api/sales-orders', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify(orderData)
    })

    console.log('订单响应状态:', response.status)
    const result = await response.json()
    console.log('订单响应结果:', result)
    
    if (result.code === 200) {
      currentOrderId.value = result.data.id
      showCheckoutDialog.value = false
      
      await createAlipayOrder(result.data.id, cartTotal.value)
    } else {
      ElMessage.error(result.message || '订单创建失败')
    }
  } catch (error) {
    console.error('订单创建失败:', error)
    ElMessage.error('订单创建失败，请重试')
  } finally {
    isSubmitting.value = false
  }
}

const createAlipayOrder = async (orderId, totalAmount) => {
  try {
    countdown.value = 300
    startCountdown()
    
    console.log('创建支付订单, orderId:', orderId, 'totalAmount:', totalAmount)
    
    const token = localStorage.getItem('token')
    const response = await fetch('/api/payment/alipay', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({
        orderId: orderId,
        totalAmount: totalAmount.toFixed(2)
      })
    })

    const result = await response.json()
    
    if (result.code === 200) {
      paymentData.value = result.data
      showPaymentDialog.value = true
    } else {
      ElMessage.error(result.message || '支付订单创建失败')
    }
  } catch (error) {
    console.error('支付订单创建失败:', error)
    ElMessage.error('支付订单创建失败')
  }
}

const handleConfirmPayment = async () => {
  if (paymentData.value && paymentData.value.isRealPayment && paymentData.value.alipayForm) {
    const container = document.createElement('div')
    container.innerHTML = paymentData.value.alipayForm
    container.style.display = 'none'
    document.body.appendChild(container)
    
    setTimeout(() => {
      const form = container.querySelector('form')
      if (form) {
        form.submit()
      }
      document.body.removeChild(container)
    }, 100)
  } else {
    await simulatePayment()
  }
}

const simulatePayment = async () => {
  isPaying.value = true
  try {
    if (countdownTimer) {
      clearInterval(countdownTimer)
    }
    
    const token = localStorage.getItem('token')
    const response = await fetch('/api/payment/alipay/simulate', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({
        orderId: currentOrderId.value
      })
    })

    const result = await response.json()
    
    if (result.code === 200 && result.data.success) {
      ElMessage.success('支付成功！感谢您的购买')
      cartItems.value = []
      saveCart()
      showPaymentDialog.value = false
      paymentData.value = null
      currentOrderId.value = null
    } else {
      ElMessage.error(result.message || '支付失败')
    }
  } catch (error) {
    console.error('支付失败:', error)
    ElMessage.error('支付失败，请重试')
  } finally {
    isPaying.value = false
  }
}

const checkPaymentStatus = async () => {
  try {
    const token = localStorage.getItem('token')
    const response = await fetch(`/api/payment/status/${currentOrderId.value}`, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })
    const result = await response.json()
    
    if (result.code === 200) {
      if (result.data.paid) {
        ElMessage.success('支付成功')
        cartItems.value = []
        saveCart()
        showPaymentDialog.value = false
        paymentData.value = null
        currentOrderId.value = null
      } else {
        ElMessage.info('订单尚未支付')
      }
    } else {
      ElMessage.error(result.message || '查询失败')
    }
  } catch (error) {
    console.error('查询支付状态失', error)
    ElMessage.error('查询失败')
  }
}

const sendAIRequest = async () => {
  if (!aiInput.value.trim() || isAILoading.value) return
  
  const question = aiInput.value.trim()
  aiMessages.value.push({ type: 'user', content: question })
  aiInput.value = ''
  isAILoading.value = true
  
  try {
    const response = await fetch('/api/deepseek/chat', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({ question })
    })
    
    const result = await response.json()
    
    if (result.code === 200 && result.data) {
      aiMessages.value.push({ type: 'assistant', content: result.data })
    } else {
      aiMessages.value.push({ type: 'assistant', content: '抱歉，我暂时无法回答您的问题，请稍后再试。' })
    }
  } catch (error) {
    console.error('AI请求失败:', error)
    aiMessages.value.push({ type: 'assistant', content: '网络连接异常，请检查网络后重试。' })
  } finally {
    isAILoading.value = false
  }
}

watch(searchKeyword, (newVal) => {
  if (!newVal) {
    loadProducts()
  }
})

onMounted(() => {
  initDrag()
})

onUnmounted(() => {
  cleanupDrag()
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})
</script>

<style scoped>
.shop-container {
  min-height: 100vh;
  background: 
    radial-gradient(circle at 10% 20%, rgba(102, 126, 234, 0.08) 0%, transparent 20%),
    radial-gradient(circle at 90% 80%, rgba(118, 75, 162, 0.08) 0%, transparent 25%),
    radial-gradient(circle at 50% 50%, rgba(240, 147, 251, 0.05) 0%, transparent 30%),
    linear-gradient(135deg, #f8f9ff 0%, #f0f4f8 50%, #f8f9ff 100%);
  position: relative;
}

.shop-container::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: 
    radial-gradient(circle at 20% 30%, rgba(102, 126, 234, 0.03) 0%, transparent 50%),
    radial-gradient(circle at 80% 70%, rgba(118, 75, 162, 0.03) 0%, transparent 50%);
  pointer-events: none;
  z-index: 0;
}

.shop-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 0;
  height: auto;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.3);
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 15px 30px;
  max-width: 1400px;
  margin: 0 auto;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo-icon {
  font-size: 32px;
}

.logo-text {
  font-size: 24px;
  font-weight: bold;
  color: white;
}

.search-bar {
  flex: 1;
  max-width: 500px;
  margin: 0 30px;
  position: relative;
}

.search-input {
  width: 100%;
  height: 42px;
  border-radius: 25px;
  padding: 0 20px 0 45px;
  font-size: 14px;
  background: rgba(255, 255, 255, 0.95);
  border: 1px solid rgba(255, 255, 255, 0.3);
  box-shadow: 0 2px 15px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.search-input:focus {
  box-shadow: 0 4px 25px rgba(102, 126, 234, 0.3);
  border-color: rgba(102, 126, 234, 0.5);
}

.search-icon {
  position: absolute;
  left: 15px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 16px;
  color: #666;
  pointer-events: none;
}

.clear-search {
  position: absolute;
  right: 15px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  font-size: 14px;
  color: #999;
  cursor: pointer;
  padding: 4px;
  border-radius: 50%;
  transition: all 0.2s ease;
}

.clear-search:hover {
  background: #eee;
  color: #666;
}

.search-history-dropdown {
  position: absolute;
  top: calc(100% + 8px);
  left: 0;
  right: 0;
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.15);
  border: 1px solid #eee;
  z-index: 100;
  overflow: hidden;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
}

.history-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.clear-history {
  background: none;
  border: none;
  font-size: 12px;
  color: #999;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: all 0.2s ease;
}

.clear-history:hover {
  background: #f5f5f5;
  color: #666;
}

.history-list {
  max-height: 200px;
  overflow-y: auto;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  cursor: pointer;
  transition: background 0.2s ease;
}

.history-item:hover {
  background: #f8f9fa;
}

.history-icon {
  font-size: 14px;
}

.history-item span:last-child {
  font-size: 14px;
  color: #666;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 20px;
}

.customer-welcome {
  color: white;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.cart-badge :deep(.el-badge__content) {
  background: #ff4757;
}

.cart-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
  border-radius: 25px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 22px;
  backdrop-filter: blur(5px);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.cart-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent);
  transition: left 0.5s ease;
}

.cart-btn:hover::before {
  left: 100%;
}

.cart-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: scale(1.05);
  box-shadow: 0 5px 20px rgba(0,0,0,0.2);
}

.logout-btn {
  color: rgba(255, 255, 255, 0.9);
  font-size: 14px;
  padding: 10px 20px;
  border-radius: 20px;
  transition: all 0.3s ease;
}

.logout-btn:hover {
  color: white;
  background: rgba(255, 255, 255, 0.15);
  transform: translateY(-2px);
}

.shop-body {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
  gap: 20px;
  display: flex;
  flex-direction: row;
  min-height: calc(100vh - 120px);
  width: 100%;
  box-sizing: border-box;
}

.shop-body > .el-aside {
  flex-shrink: 0;
}

.shop-body > .el-main {
  flex: 1;
  min-width: 0;
}

.category-sidebar {
  background: white;
  border-radius: 20px;
  padding: 25px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(255,255,255,0.8);
  backdrop-filter: blur(10px);
  min-height: calc(100vh - 200px);
  height: auto;
  display: flex;
  flex-direction: column;
}

.sidebar-footer {
  flex: 1;
  min-height: 100px;
}

.category-sidebar::before {
  content: '';
  position: absolute;
  top: -2px;
  left: -2px;
  right: -2px;
  bottom: -2px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  border-radius: 20px;
  z-index: -1;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.category-sidebar:hover::before {
  opacity: 0.3;
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.sidebar-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  display: flex;
  align-items: center;
  gap: 10px;
}

.title-icon {
  font-size: 24px;
}

.collapse-btn {
  width: 28px;
  height: 28px;
  border: none;
  border-radius: 50%;
  background: #f5f5f5;
  color: #666;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.collapse-btn:hover {
  background: #e0e0e0;
  color: #333;
}

.category-sidebar.collapsed {
  overflow: hidden;
  padding: 0;
}

.expand-sidebar-btn {
  position: fixed;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 40px;
  height: 80px;
  border: none;
  border-radius: 0 10px 10px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 20px;
  cursor: pointer;
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 2px 2px 10px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
}

.expand-sidebar-btn:hover {
  width: 50px;
  box-shadow: 4px 2px 15px rgba(0, 0, 0, 0.3);
}

.category-menu {
  border: none;
}

.category-menu :deep(.el-menu-item) {
  border-radius: 10px;
  margin-bottom: 5px;
  height: 45px;
}

.category-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.promotion-card {
  margin-top: 30px;
  padding: 15px;
  background: linear-gradient(135deg, #fff5f5 0%, #fff0f0 100%);
  border-radius: 12px;
  border: 1px solid #ffe0e0;
}

.promo-title {
  font-size: 14px;
  font-weight: bold;
  color: #ff4757;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.promo-item {
  padding: 10px 0;
  border-bottom: 1px dashed #ffc0c0;
}

.promo-item:last-child {
  border-bottom: none;
}

.promo-name {
  display: block;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.promo-desc {
  font-size: 12px;
  color: #666;
}

.shop-main {
  padding: 0;
  flex: 1;
  min-width: 0;
}

.banner-section {
  margin-bottom: 30px;
}

.promo-carousel {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.1);
}

.banner-content {
  height: 280px;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 40px;
}

.banner-section {
  margin-bottom: 25px;
}

.promo-carousel {
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
}

.banner-content {
  height: 100%;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  position: relative;
  display: flex;
  align-items: center;
  padding: 40px;
}

.banner-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.7) 0%, rgba(118, 75, 162, 0.7) 100%);
}

.banner-text {
  position: relative;
  z-index: 1;
  max-width: 500px;
}

.banner-subtitle {
  display: inline-block;
  font-size: 14px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.9);
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  padding: 6px 16px;
  border-radius: 20px;
  margin-bottom: 15px;
}

.banner-text h2 {
  font-size: 42px;
  font-weight: 800;
  color: white;
  margin-bottom: 15px;
  text-shadow: 2px 2px 8px rgba(0, 0, 0, 0.2);
  letter-spacing: 1px;
}

.banner-text p {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.95);
  margin-bottom: 25px;
  line-height: 1.6;
}

.banner-btn {
  background: white !important;
  color: #667eea !important;
  border: none !important;
  font-weight: 700 !important;
  padding: 14px 32px !important;
  border-radius: 30px !important;
  font-size: 16px !important;
  transition: all 0.3s ease !important;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.banner-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.25);
}

.promo-carousel :deep(.el-carousel__indicators) {
  bottom: 20px;
}

.promo-carousel :deep(.el-carousel__indicator) {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.4);
  border: none;
}

.promo-carousel :deep(.el-carousel__indicator.is-active) {
  background: white;
  transform: scale(1.2);
}

.promo-carousel :deep(.el-carousel__arrow) {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  border: none;
}

.promo-carousel :deep(.el-carousel__arrow:hover) {
  background: rgba(255, 255, 255, 0.3);
}

.recommendation-section {
  background: linear-gradient(135deg, #fff9f0 0%, #fff5e6 100%);
  border-radius: 16px;
  padding: 25px;
  margin-bottom: 25px;
  border: 1px solid #ffe5cc;
}

.recommendation-section .section-header {
  margin-bottom: 20px;
}

.section-subtitle {
  font-size: 13px;
  color: #999;
  margin-left: 10px;
}

.recommendation-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  width: 100%;
}

@media (max-width: 1200px) {
  .recommendation-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 900px) {
  .recommendation-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .recommendation-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
  
  .recommendation-section {
    padding: 15px;
  }
  
  .section-subtitle {
    display: none;
  }
}

@media (max-width: 480px) {
  .recommendation-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
  }
}

.products-section {
  background: white;
  border-radius: 16px;
  padding: 25px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  width: 100%;
  box-sizing: border-box;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.section-title {
  font-size: 20px;
  color: #333;
  display: flex;
  align-items: center;
  gap: 10px;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  width: 100%;
}

@media (max-width: 1200px) {
  .products-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 900px) {
  .products-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 600px) {
  .products-grid {
    grid-template-columns: repeat(1, 1fr);
  }
}

.product-card {
  background: white;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.06);
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  cursor: pointer;
  border: none;
  position: relative;
  display: flex;
  flex-direction: column;
  width: 100%;
}

.product-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 5px;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
  z-index: 10;
}

.product-card:hover {
  transform: translateY(-12px);
  box-shadow: 0 20px 50px rgba(102, 126, 234, 0.18);
}

.product-card:hover::before {
  opacity: 1;
}

.product-image {
  position: relative;
  height: 220px;
  background: linear-gradient(135deg, #f8f9ff 0%, #f0f4f8 100%);
  overflow: hidden;
}

.product-image::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(45deg, rgba(255,255,255,0.4) 0%, transparent 60%, rgba(255,255,255,0.2) 100%);
  pointer-events: none;
}

.product-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

.product-card:hover .product-img {
  transform: scale(1.15);
}

.product-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 60px;
}

.product-icon {
  font-size: 60px;
}

.product-placeholder.category-1 {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
}

.product-placeholder.category-2 {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
}

.product-placeholder.category-3 {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
}

.product-placeholder.category-4 {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
}

.product-placeholder.category-5 {
  background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
}

.product-placeholder.category-6 {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
}

.product-placeholder.category-7 {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
}

.product-placeholder.category-8 {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
}

.product-placeholder.category-9 {
  background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
}

.product-placeholder.category-10 {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 60px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ec 100%);
}

.image-placeholder.large {
  height: 300px;
  font-size: 100px;
}

.product-tags {
  position: absolute;
  top: 10px;
  left: 10px;
}

.product-info {
  padding: 18px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.product-name {
  font-size: 17px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.3;
}

.product-sku {
  font-size: 12px;
  color: #a0a0a0;
  margin-bottom: 12px;
  letter-spacing: 0.3px;
}

.product-price {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 10px;
}

.current-price {
  font-size: 26px;
  font-weight: 800;
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.original-price {
  font-size: 14px;
  color: #b0b0b0;
  text-decoration: line-through;
}

.product-stock {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 16px;
}

.stock-status {
  font-size: 13px;
  font-weight: 600;
  padding: 4px 10px;
  border-radius: 20px;
}

.stock-status.in-stock {
  color: #52c41a;
  background: rgba(82, 196, 26, 0.1);
}

.stock-status.low-stock {
  color: #ff4d4f;
  background: rgba(255, 77, 79, 0.1);
}

.unit {
  font-size: 12px;
  color: #a0a0a0;
}

.product-actions {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-top: auto;
}

.quantity-input {
  width: 100px;
}

.quantity-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  background: #f8f9ff;
  box-shadow: none;
  border: 2px solid #e8ecf4;
  transition: all 0.3s ease;
}

.quantity-input :deep(.el-input__wrapper:hover) {
  border-color: #667eea;
}

.quantity-input :deep(.el-input__wrapper.is-focus) {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.add-btn {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 12px;
  font-weight: 700;
  font-size: 14px;
  padding: 12px 0;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  height: 44px;
}

.add-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.3), transparent);
  transition: left 0.6s ease;
}

.add-btn:hover::before {
  left: 100%;
}

.add-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.4);
}

.add-btn:active {
  transform: translateY(0);
}

.empty-products {
  text-align: center;
  padding: 80px 40px;
  background: linear-gradient(180deg, #f8f9ff 0%, #ffffff 100%);
  border-radius: 20px;
  margin: 20px 0;
}

.empty-animation {
  margin-bottom: 30px;
  animation: bounce 2s infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-15px); }
}

.empty-icon {
  font-size: 100px;
  display: block;
  margin-bottom: 20px;
  filter: drop-shadow(0 4px 10px rgba(0,0,0,0.1));
}

.empty-products h3 {
  font-size: 24px;
  color: #333;
  margin-bottom: 15px;
  font-weight: 600;
}

.empty-products p {
  font-size: 16px;
  color: #666;
  margin-bottom: 30px;
}

.back-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  padding: 12px 30px;
  font-size: 16px;
  border-radius: 25px;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
  transition: all 0.3s ease;
}

.back-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.pagination {
  margin-top: 30px;
  justify-content: center;
}

.cart-content {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.cart-empty {
  text-align: center;
  padding: 60px 20px;
}

.cart-empty .empty-icon {
  font-size: 80px;
  margin-bottom: 20px;
}

.cart-items {
  flex: 1;
  overflow-y: auto;
  padding: 0 20px;
}

.cart-item {
  padding: 15px 0;
  border-bottom: 1px solid #eee;
}

.cart-item-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}

.item-name {
  font-weight: 500;
  color: #333;
}

.item-price {
  color: #ff4757;
  font-weight: bold;
}

.cart-item-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.cart-summary {
  padding: 20px;
  background: #f8f9fa;
  border-top: 1px solid #eee;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  color: #666;
}

.summary-row.total {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.summary-row.saved {
  color: #52c41a;
}

.total-price {
  color: #ff4757;
  font-size: 24px;
}

.checkout-btn {
  width: 100%;
  margin-top: 15px;
  height: 50px;
  font-size: 18px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.product-dialog :deep(.el-dialog__body) {
  padding: 20px;
  max-height: 60vh;
  overflow-y: auto;
}

.product-dialog :deep(.el-dialog__footer) {
  position: sticky;
  bottom: 0;
  background: white;
  z-index: 10;
  border-top: 1px solid #eee;
}

.draggable-dialog :deep(.el-dialog) {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  margin: 0;
}

.draggable-dialog :deep(.el-dialog__header) {
  cursor: move;
  user-select: none;
}

.draggable-dialog :deep(.el-dialog__header):active {
  cursor: grabbing;
}

.product-detail {
  display: flex;
  gap: 30px;
}

.detail-image {
  flex: 1;
  background: #f8f9fa;
  border-radius: 12px;
  overflow: hidden;
}

.detail-img {
  width: 100%;
  height: 250px;
}

.detail-info {
  flex: 1;
}

.detail-row {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}

.detail-row .label {
  color: #999;
  min-width: 70px;
}

.detail-row.price-row .price-info {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.checkout-content {
  padding: 10px 0;
}

.checkout-info h4,
.checkout-items h4 {
  margin-bottom: 15px;
  color: #333;
}

.info-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  color: #666;
}

.info-row.total {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.info-row.saved {
  color: #52c41a;
}

.checkout-price {
  color: #ff4757;
  font-size: 24px;
}

.checkout-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  color: #666;
  font-size: 14px;
}

.payment-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

.payment-dialog :deep(.el-dialog__header) {
  margin: 0;
  padding: 0;
}

.payment-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.payment-header {
  background: linear-gradient(135deg, #1677FF 0%, #0958d9 100%);
  padding: 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.alipay-logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.alipay-title {
  color: white;
  font-size: 20px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.payment-badge {
  background: rgba(255, 255, 255, 0.2);
  color: white;
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  backdrop-filter: blur(10px);
}

.sandbox-notice {
  background: #fffbe6;
  border: 1px solid #ffe58f;
  border-radius: 8px;
  padding: 16px;
  margin: 20px;
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.sandbox-notice p {
  margin: 4px 0 0 0;
  font-size: 13px;
  color: #faad14;
  line-height: 1.5;
}

.sandbox-text strong {
  color: #faad14;
  font-size: 14px;
}

.sandbox-badge {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background: rgba(22, 119, 255, 0.9);
  color: white;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.simulate-payment-section {
  background: linear-gradient(135deg, #e6f7ff 0%, #f0f5ff 100%);
  border-radius: 12px;
  padding: 20px;
  margin: 0 20px 20px;
  border: 2px solid #91caff;
}

.customer-welcome {
  display: flex;
  align-items: center;
  gap: 8px;
  color: white;
  font-size: 14px;
}

.member-badge {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(245, 158, 11, 0.4);
}

.shop-header .register-btn {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: white;
  border: none;
  border-radius: 20px;
  padding: 8px 16px;
  font-size: 13px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(245, 158, 11, 0.4);
}

.shop-header .register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(245, 158, 11, 0.5);
}

.shop-header .register-btn .btn-icon {
  font-size: 16px;
}

.register-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px 24px;
}

.register-dialog :deep(.el-dialog__title) {
  color: white;
  font-size: 18px;
  font-weight: 600;
}

.register-content {
  padding: 10px 0;
}

.register-content .form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.register-content .form-grid .full-width {
  grid-column: span 2;
}

.register-content .form-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.register-content .form-label {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.simulate-title {
  text-align: center;
  font-size: 14px;
  font-weight: 600;
  color: #1677FF;
  margin-bottom: 12px;
}

.payment-content {
  padding: 24px;
}

.payment-status-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 20px;
  padding: 12px;
  background: #fff7e6;
  border-radius: 8px;
  border: 1px solid #ffd591;
}

.status-dot {
  width: 10px;
  height: 10px;
  background: #fa8c16;
  border-radius: 50%;
}

.status-dot.pulsing {
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(250, 140, 22, 0.7);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(250, 140, 22, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(250, 140, 22, 0);
  }
}

.status-text {
  color: #fa8c16;
  font-weight: 600;
  font-size: 14px;
}

.alipay-form-section {
  margin-bottom: 24px;
}

.alipay-form-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 16px;
  background: #E6F7FF;
  border-radius: 8px;
  margin-bottom: 16px;
  color: #1677FF;
  font-size: 14px;
}

.alipay-form-content {
  padding: 20px;
  background: #FAFAFA;
  border-radius: 8px;
  text-align: center;
}

.alipay-form-content form {
  display: inline-block;
}

.qr-code-section {
  margin-bottom: 24px;
}

.qr-code-wrapper {
  display: flex;
  justify-content: center;
}

.qr-code-border {
  position: relative;
  padding: 16px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(22, 119, 255, 0.15);
  border: 2px solid #e6f4ff;
  transition: all 0.3s ease;
}

.qr-code-border:hover {
  box-shadow: 0 6px 30px rgba(22, 119, 255, 0.25);
  transform: translateY(-2px);
}

.qr-code {
  width: 220px;
  height: 220px;
  display: block;
  border-radius: 8px;
}

.qr-overlay {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 60px;
  height: 60px;
  background: white;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.qr-tip {
  margin-top: 16px;
  color: #1677FF;
  font-size: 14px;
  font-weight: 500;
  display: flex;
  align-items: center;
  justify-content: center;
}

.payment-info-card {
  background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 20px;
  border: 1px solid #e8e8e8;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #666;
  font-size: 14px;
}

.info-value {
  color: #333;
  font-size: 14px;
  font-weight: 500;
}

.info-value.amount {
  color: #ff4d4f;
  font-size: 24px;
  font-weight: 700;
}

.info-value.trade-no {
  font-family: 'Courier New', monospace;
  font-size: 12px;
  color: #999;
}

.payment-countdown {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 12px;
  background: #fffbe6;
  border-radius: 8px;
  margin-bottom: 20px;
  border: 1px solid #ffe58f;
  color: #fa8c16;
  font-size: 13px;
}

.countdown-time {
  font-weight: 600;
  font-family: 'Courier New', monospace;
}

.payment-divider {
  display: flex;
  align-items: center;
  margin: 20px 0;
}

.payment-divider::before,
.payment-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #e8e8e8;
}

.divider-text {
  padding: 0 16px;
  color: #999;
  font-size: 12px;
}

.pay-button {
  width: 100%;
  height: 52px;
  font-size: 17px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(135deg, #1677FF 0%, #0958d9 100%);
  border: none;
  box-shadow: 0 6px 20px rgba(22, 119, 255, 0.4);
  transition: all 0.3s ease;
}

.pay-button:hover {
  background: linear-gradient(135deg, #0958d9 0%, #003eb3 100%);
  box-shadow: 0 8px 24px rgba(22, 119, 255, 0.5);
  transform: translateY(-2px);
}

.payment-security {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
  color: #52c41a;
  font-size: 12px;
}

.payment-loading {
  text-align: center;
  padding: 60px 24px;
}

.loading-spinner {
  margin-bottom: 20px;
}

.loading-text {
  color: #333;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
}

.loading-subtext {
  color: #999;
  font-size: 13px;
}

.ai-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
  border-radius: 25px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 22px;
  backdrop-filter: blur(5px);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.ai-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent);
  transition: left 0.5s ease;
}

.ai-btn:hover::before {
  left: 100%;
}

.ai-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: scale(1.05);
  box-shadow: 0 5px 20px rgba(0,0,0,0.2);
}

.ai-icon {
  font-size: 18px;
}

.ai-drawer {
  padding: 0;
}

.ai-chat-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 500px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: linear-gradient(180deg, #f8f9ff 0%, #ffffff 100%);
}

.chat-message {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.chat-message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.chat-message.assistant .message-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.chat-message.user .message-avatar {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}

.message-content {
  max-width: 75%;
  padding: 12px 16px;
  border-radius: 18px;
  line-height: 1.6;
}

.chat-message.assistant .message-content {
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 4px 18px 18px 18px;
}

.chat-message.user .message-content {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 18px 4px 18px 18px;
}

.message-content p {
  margin: 0;
  word-break: break-word;
}

.loading-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 4px 18px 18px 18px;
  max-width: 50%;
}

.loading-dot {
  width: 8px;
  height: 8px;
  background: #667eea;
  border-radius: 50%;
  animation: bounce 1.4s infinite ease-in-out both;
}

.loading-dot:nth-child(1) {
  animation-delay: -0.32s;
}

.loading-dot:nth-child(2) {
  animation-delay: -0.16s;
}

.loading-dot:nth-child(3) {
  animation-delay: 0s;
}

@keyframes bounce {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

.chat-input-area {
  padding: 16px 20px;
  border-top: 1px solid #e5e7eb;
  background: white;
}

.ai-input {
  border-radius: 25px;
}

.ai-tips {
  padding: 12px 20px 20px;
  background: #f8fafc;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #64748b;
  font-size: 13px;
}

.tip-icon {
  font-size: 14px;
}

@media (max-width: 768px) {
  .shop-header {
    padding: 10px 15px;
    position: sticky;
    top: 0;
    z-index: 100;
    box-shadow: 0 2px 10px rgba(0,0,0,0.1);
  }
  
  .header-content {
    flex-wrap: wrap;
    gap: 10px;
  }
  
  .logo {
    flex: 1;
  }
  
  .logo-icon {
    font-size: 24px;
  }
  
  .logo-text {
    font-size: 18px;
  }
  
  .search-bar {
    width: 100%;
    order: 3;
  }
  
  .search-input {
    width: 100%;
  }
  
  .header-actions {
    flex: 1;
    justify-content: flex-end;
  }
  
  .customer-welcome {
    display: none;
  }
  
  .register-btn {
    display: none;
  }
  
  .ai-btn span:last-child {
    display: none;
  }
  
  .ai-btn {
    padding: 8px 12px;
  }
  
  .cart-btn span:last-child {
    display: none;
  }
  
  .cart-badge {
    right: -8px;
    top: -8px;
  }
  
  .shop-body {
    flex-direction: column;
    min-height: calc(100vh - 60px);
  }
  
  .category-sidebar {
    display: none;
  }
  
  .mobile-category-bar {
    display: flex;
    overflow-x: auto;
    padding: 10px 15px;
    background: white;
    border-bottom: 1px solid #eee;
    gap: 10px;
  }
  
  .mobile-category-item {
    padding: 8px 16px;
    background: #f5f5f5;
    border-radius: 20px;
    font-size: 14px;
    white-space: nowrap;
    flex-shrink: 0;
    transition: all 0.3s ease;
  }
  
  .mobile-category-item.active {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
  }
  
  .banner-content {
    padding: 20px;
  }
  
  .banner-text h2 {
    font-size: 28px;
  }
  
  .banner-text p {
    font-size: 14px;
  }
  
  .banner-btn {
    padding: 10px 20px;
    font-size: 14px;
  }
  
  .products-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
    padding: 10px;
  }
  
  .product-card {
    padding: 12px;
  }
  
  .product-image {
    height: 140px;
  }
  
  .product-name {
    font-size: 13px;
    height: 2.6em;
  }
  
  .product-price {
    font-size: 16px;
  }
  
  .add-btn {
    height: 38px;
    font-size: 13px;
  }
  
  .empty-icon {
    font-size: 60px;
  }
  
  .empty-products h3 {
    font-size: 18px;
  }
  
  .empty-products p {
    font-size: 14px;
  }
  
  .back-btn {
    padding: 10px 24px;
    font-size: 14px;
  }
  
  .product-detail {
    flex-direction: column;
    gap: 15px;
  }
  
  .detail-image {
    max-height: 200px;
  }
  
  .detail-img {
    height: 180px;
  }
  
  .detail-info {
    width: 100%;
  }
  
  .register-content .form-grid {
    grid-template-columns: 1fr;
  }
  
  .register-content .form-grid .full-width {
    grid-column: span 1;
  }
  
  .chat-message .message-content {
    max-width: 85%;
    padding: 10px 14px;
    font-size: 13px;
  }
  
  .message-avatar {
    width: 36px;
    height: 36px;
    font-size: 18px;
  }
  
  .cart-item-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 5px;
  }
  
  .cart-item-actions {
    flex-wrap: wrap;
    gap: 10px;
  }
  
  .checkout-btn {
    height: 46px;
    font-size: 16px;
  }
  
  .payment-dialog :deep(.el-dialog) {
    width: 95% !important;
    margin: 5px;
  }
  
  .payment-header {
    padding: 16px;
  }
  
  .alipay-title {
    font-size: 16px;
  }
  
  .qr-code {
    width: 180px;
    height: 180px;
  }
  
  .qr-code-border {
    padding: 12px;
  }
  
  .pay-button {
    height: 48px;
    font-size: 16px;
  }
  
  .info-value.amount {
    font-size: 20px;
  }
  
  .payment-content {
    padding: 16px;
  }
  
  .sandbox-notice {
    margin: 15px;
    padding: 12px;
  }
  
  .simulate-payment-section {
    margin: 0 15px 15px;
    padding: 15px;
  }
}

@media (max-width: 480px) {
  .shop-header {
    padding: 8px 10px;
  }
  
  .logo-text {
    font-size: 16px;
  }
  
  .logo-icon {
    font-size: 22px;
  }
  
  .ai-btn, .cart-btn {
    padding: 6px 10px;
    font-size: 14px;
  }
  
  .banner-text h2 {
    font-size: 22px;
  }
  
  .banner-text p {
    font-size: 12px;
  }
  
  .products-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
    padding: 8px;
  }
  
  .product-card {
    padding: 10px;
  }
  
  .product-image {
    height: 120px;
  }
  
  .product-name {
    font-size: 12px;
    height: 2.4em;
  }
  
  .product-price {
    font-size: 14px;
  }
  
  .add-btn {
    height: 34px;
    font-size: 12px;
  }
  
  .mobile-category-item {
    padding: 6px 12px;
    font-size: 12px;
  }
  
  .chat-message .message-content {
    padding: 8px 12px;
    font-size: 12px;
  }
  
  .message-avatar {
    width: 32px;
    height: 32px;
    font-size: 16px;
  }
  
  .chat-input-area {
    padding: 10px 15px;
  }
  
  .qr-code {
    width: 150px;
    height: 150px;
  }
  
  .qr-code-border {
    padding: 10px;
  }
  
  .pay-button {
    height: 44px;
    font-size: 15px;
  }
  
  .info-value.amount {
    font-size: 18px;
  }
}
</style>
