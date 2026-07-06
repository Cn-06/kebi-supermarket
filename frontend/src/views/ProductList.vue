<template>
  <div class="shop-container">
    <el-container>
      <el-header class="shop-header">
        <div class="header-content">
          <div class="logo">
            <span class="logo-icon">🛒</span>
            <span class="logo-text">商品管理</span>
          </div>
          <div class="header-actions">
            <el-autocomplete
              v-model="searchKeyword"
              :fetch-suggestions="querySearch"
              placeholder="搜索商品名称、SKU..."
              class="search-input"
              :trigger-on-focus="false"
              @select="handleSelect"
              @keyup.enter="handleSearch"
            >
              <template #suffix-icon>
                <i class="el-icon-search" @click="handleSearch"></i>
              </template>
            </el-autocomplete>
            <el-button type="primary" @click="openAddModal">添加商品</el-button>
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
            :default-active="searchCategory ? 'cat-' + searchCategory : 'all'"
            class="category-menu"
            @select="(key) => handleCategorySelect(key)"
          >
            <el-menu-item index="all">
              <span class="menu-icon">🏪</span>
              <span>全部分类</span>
            </el-menu-item>
            <el-menu-item
              v-for="category in categories"
              :key="category.id"
              :index="'cat-' + category.id"
            >
              <span class="menu-icon">📦</span>
              <span>{{ category.name }}</span>
            </el-menu-item>
          </el-menu>

          <div class="promotion-card" v-if="activePromotions.length > 0">
            <div class="promo-title">
              <span class="promo-icon">🎁</span>
              进行中活动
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
        </el-aside>

        <!-- 展开侧边栏按钮 -->
        <button v-if="!showSidebar" class="expand-sidebar-btn" @click="showSidebar = true" title="展开侧边栏">
          <span>☰</span>
        </button>

        <el-main class="shop-main">
          <div class="banner-section" v-if="activePromotions.length > 0">
            <el-carousel height="200px" indicator-position="outside" class="promo-carousel">
              <el-carousel-item v-for="(promo, index) in activePromotions.slice(0, 3)" :key="index">
                <div class="banner-content" :class="'banner-' + (index + 1)">
                  <div class="banner-text">
                    <h2>{{ promo.name }}</h2>
                    <p>{{ promo.remark }}</p>
                    <el-tag type="danger" effect="dark" size="large">
                      {{ getPromoTag(promo) }}
                    </el-tag>
                  </div>
                </div>
              </el-carousel-item>
            </el-carousel>
          </div>

          <div class="products-section">
            <div class="section-header">
              <h3 class="section-title">
                <span class="title-icon">📦</span>
                商品列表
              </h3>
              <div class="sort-options">
                <el-radio-group v-model="sortBy" size="small" @change="loadProducts">
                  <el-radio-button label="default">默认排序</el-radio-button>
                  <el-radio-button label="price-asc">价格升序</el-radio-button>
                  <el-radio-button label="price-desc">价格降序</el-radio-button>
                  <el-radio-button label="sales">销量</el-radio-button>
                </el-radio-group>
              </div>
              <div class="product-count">
                共{{ total }} 件商品
              </div>
            </div>

            <div class="products-grid">
              <div
                v-for="product in products"
                :key="product.id"
                class="product-card"
              >
                <div class="product-image">
                  <img :src="getProductImage(product)" class="product-img" alt="商品图片">
                  <div class="product-tags">
                    <el-tag v-if="getProductPromotion(product.id)" type="danger" size="small">
                      优惠
                    </el-tag>
                    <el-tag v-if="product.status === 'INACTIVE'" type="warning" size="small">
                      下架
                    </el-tag>
                  </div>
                </div>
                <div class="product-info">
                  <h4 class="product-name">{{ product.name }}</h4>
                  <p class="product-sku">SKU: {{ product.sku }}</p>
                  <p class="product-desc">{{ product.description }}</p>
                  <div class="product-price">
                    <span class="current-price">¥{{ formatPrice(getDiscountPrice(product)) }}</span>
                    <span v-if="getProductPromotion(product.id)" class="original-price">
                      ¥{{ formatPrice(product.salePrice) }}
                    </span>
                    <span class="unit">/{{ product.unit }}</span>
                  </div>
                  <div class="product-meta">
                    <span class="stock-info">库存: {{ product.stock || '充足' }}</span>
                    <span class="category-info">{{ getCategoryName(product.categoryId) }}</span>
                  </div>
                  <div class="product-actions">
                    <el-button type="warning" size="small" @click="openEditModal(product)">编辑</el-button>
                    <el-button 
                      type="danger" 
                      size="small" 
                      @click="deleteProduct(product.id)"
                      :disabled="product.status === 'DELETED'"
                    >删除</el-button>
                  </div>
                </div>
              </div>
            </div>

            <div v-if="products.length === 0" class="empty-products">
              <span class="empty-icon">📭</span>
              <p>暂无商品</p>
            </div>

            <div class="pagination-wrapper">
              <el-pagination
                v-if="total > 0"
                class="pagination"
                background
                layout="total, sizes, prev, pager, next, jumper"
                :total="total"
                :page-size="pageSize"
                :current-page="currentPage"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </div>
        </el-main>
      </el-container>
    </el-container>

    <el-dialog :title="isEdit ? '编辑商品' : '添加商品'" v-model="dialogVisible" width="700px" class="product-dialog">
      <div class="dialog-content">
        <el-form :model="form" label-width="100px">
          <el-form-item label="SKU">
            <el-input v-model="form.sku" />
          </el-form-item>
          <el-form-item label="商品名称">
            <el-input v-model="form.name" />
          </el-form-item>
          <el-form-item label="分类">
            <el-select v-model="form.categoryId" placeholder="请选择分类">
              <el-option v-for="cat in categories" :key="cat.id" :value="cat.id" :label="cat.name" />
            </el-select>
          </el-form-item>
          <el-form-item label="供应商">
            <el-select v-model="form.supplierId" placeholder="请选择供应商">
              <el-option v-for="sup in suppliers" :key="sup.id" :value="sup.id" :label="sup.name" />
            </el-select>
          </el-form-item>
          <el-form-item label="单位">
            <el-input v-model="form.unit" />
          </el-form-item>
          <el-form-item label="采购价">
            <el-input v-model.number="form.purchasePrice" type="number" />
          </el-form-item>
          <el-form-item label="销售价">
            <el-input v-model.number="form.salePrice" type="number" />
          </el-form-item>
          <el-form-item label="库存">
            <el-input v-model.number="form.stock" type="number" />
          </el-form-item>
          <el-form-item label="描述">
            <el-textarea v-model="form.description" rows="3" />
          </el-form-item>
          <el-form-item label="商品图片">
            <el-upload
              class="image-uploader"
              action="/api/products/upload"
              :file-list="imageFileList"
              :on-success="handleImageUpload"
              :before-upload="beforeImageUpload"
              accept="image/*"
              :limit="1"
            >
              <el-button size="small" type="primary">点击上传</el-button>
            </el-upload>
            <img v-if="form.imageUrl" :src="form.imageUrl" class="preview-image" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="form.status">
              <el-option label="上架" value="ACTIVE" />
              <el-option label="下架" value="INACTIVE" />
            </el-select>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button v-if="isEdit" type="danger" @click="handleDelete(form.id)">删除</el-button>
        <el-button type="primary" @click="handleSubmit">{{ isEdit ? '更新' : '添加' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getProducts, createProduct, updateProduct, deleteProduct } from '../api/products'
import { getCategories } from '../api/categories'
import { getSuppliers } from '../api/suppliers'
import { promotionsApi } from '../api/promotions'
import { ElMessage } from 'element-plus'

const products = ref([])
const categories = ref([])
const suppliers = ref([])
const promotions = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const imageFileList = ref([])
const searchKeyword = ref('')
const searchCategory = ref('')
const sortBy = ref('default')
const showSidebar = ref(true)
const currentPage = ref(1)
const pageSize = ref(9)
const total = ref(0)

const activePromotions = ref([])

const form = ref({
    id: null,
    sku: '',
    name: '',
    categoryId: null,
    supplierId: null,
    unit: '件',
    purchasePrice: 0,
    salePrice: 0,
    stock: 0,
    description: '',
    imageUrl: '',
    status: 'ACTIVE'
  })

onMounted(() => {
  loadData()
})

const loadData = async () => {
  await Promise.all([loadProducts(), loadCategories(), loadSuppliers(), loadPromotions()])
}

const loadProducts = async () => {
  try {
    const params = {
      keyword: searchKeyword.value,
      sortBy: sortBy.value,
      page: currentPage.value,
      size: pageSize.value
    }
    if (searchCategory.value) {
      params.categoryId = parseInt(searchCategory.value)
    }
    const response = await getProducts(params)
    products.value = response.data.list || response.data
    total.value = response.data.total || products.value.length
  } catch (error) {
    ElMessage.error('加载商品失败')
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
      label: `${product.name} (SKU: ${product.sku})`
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
  currentPage.value = 1
  loadProducts()
}

const loadCategories = async () => {
  try {
    const response = await getCategories()
    categories.value = response.data.list || response.data
  } catch (error) {
    ElMessage.error('加载分类失败')
  }
}

const loadSuppliers = async () => {
  try {
    const response = await getSuppliers()
    suppliers.value = response.data.list || response.data
  } catch (error) {
    ElMessage.error('加载供应商失败')
  }
}

const loadPromotions = async () => {
  try {
    const response = await promotionsApi.getAll()
    promotions.value = response.data.list || response.data
    const now = new Date()
    activePromotions.value = promotions.value.filter(p => {
      return new Date(p.startDate) <= now && new Date(p.endDate) >= now
    })
  } catch (error) {
    console.log('加载促销活动失败')
  }
}

const handleCategorySelect = (key) => {
  if (key === 'all') {
    searchCategory.value = ''
  } else if (key.startsWith('cat-')) {
    searchCategory.value = key.substring(4)
  } else {
    searchCategory.value = key
  }
  currentPage.value = 1
  loadProducts()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadProducts()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadProducts()
}

const openAddModal = () => {
  isEdit.value = false
  form.value = {
    id: null,
    sku: '',
    name: '',
    categoryId: null,
    supplierId: null,
    unit: '件',
    purchasePrice: 0,
    salePrice: 0,
    stock: 0,
    description: '',
    imageUrl: '',
    status: 'ACTIVE'
  }
  imageFileList.value = []
  dialogVisible.value = true
}

const openEditModal = (product) => {
  isEdit.value = true
  form.value = { ...product }
  imageFileList.value = product.imageUrl ? [{ url: product.imageUrl }] : []
  dialogVisible.value = true
}

const handleSubmit = async () => {
  try {
    if (isEdit.value) {
      await updateProduct(form.value)
      ElMessage.success('更新成功')
    } else {
      await createProduct(form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadProducts()
  } catch (error) {
    ElMessage.error(isEdit.value ? '更新失败' : '添加失败')
  }
}

const handleDelete = async (id) => {
  try {
    await deleteProduct(id)
    ElMessage.success('删除成功')
    loadProducts()
    dialogVisible.value = false
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const handleImageUpload = (response) => {
  form.value.imageUrl = response.data
}

const beforeImageUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('请上传图片文件')
    return false
  }
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过2MB')
    return false
  }
  return true
}

const getProductImage = (product) => {
  if (product.imageUrl) {
    if (product.imageUrl.startsWith('http://localhost:8080')) {
      return product.imageUrl.replace('http://localhost:8080', '')
    }
    return product.imageUrl
  }
  return 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=product%20placeholder&image_size=square'
}

const getCategoryName = (categoryId) => {
  const category = categories.value.find(c => c.id === categoryId)
  return category ? category.name : '未分类'
}

const getProductPromotion = (productId) => {
  if (!Array.isArray(promotions.value)) return null
  const now = new Date()
  return promotions.value.find(p => {
    if (!p.productIds) return false
    const productIds = p.productIds.split(',').map(id => parseInt(id.trim()))
    return productIds.includes(productId) &&
           new Date(p.startDate) <= now && 
           new Date(p.endDate) >= now
  })
}

const getDiscountPrice = (product) => {
  const promo = getProductPromotion(product.id)
  if (!promo) return product.salePrice
  
  const discountType = promo.discountType
  const discountValue = parseFloat(promo.discountValue)
  
  if (discountType === 'PERCENT') {
    return product.salePrice * (1 - discountValue / 100)
  } else if (discountType === 'FIXED') {
    return Math.max(0, product.salePrice - discountValue)
  } else if (discountType === 'BUY_GET') {
    return product.salePrice
  }
  return product.salePrice
}

const formatPrice = (price) => {
  return parseFloat(price).toFixed(2)
}

const getPromoDesc = (promo) => {
  if (promo.discountType === 'PERCENT') {
    return `${promo.discountValue}% OFF`
  } else if (promo.discountType === 'FIXED') {
    return `减{promo.discountValue}`
  } else if (promo.discountType === 'BUY_GET') {
    return '买赠活动'
  }
  return ''
}

const getPromoTag = (promo) => {
  if (promo.discountType === 'PERCENT') {
    return `${promo.discountValue}% OFF`
  } else if (promo.discountType === 'FIXED') {
    return `满减¥${promo.discountValue}`
  } else if (promo.discountType === 'BUY_GET') {
    return '买一送一'
  }
  return '优惠'
}
</script>

<style scoped>
.shop-container {
  min-height: 100vh;
  background: #f5f7fa;
}

.shop-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 0 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 60px;
}

.logo {
  display: flex;
  align-items: center;
  color: white;
}

.logo-icon {
  font-size: 24px;
  margin-right: 8px;
}

.logo-text {
  font-size: 20px;
  font-weight: bold;
}

.search-icon {
  color: #999;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.search-input {
  width: 300px;
}

.shop-body {
  margin-top: 20px;
}

.category-sidebar {
  background: white;
  border-radius: 8px;
  padding: 16px;
  margin-left: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  min-height: calc(100vh - 200px);
  height: auto;
  display: flex;
  flex-direction: column;
}

.category-sidebar.collapsed {
  overflow: hidden;
  padding: 0;
  margin-left: 0;
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.sidebar-title {
  font-size: 16px;
  font-weight: bold;
  display: flex;
  align-items: center;
  color: #333;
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

.title-icon {
  margin-right: 8px;
}

.category-menu {
  border: none;
}

.category-menu .el-menu-item {
  border-radius: 4px;
  margin-bottom: 4px;
}

.category-menu .el-menu-item:hover {
  background: #f5f7fa;
}

.menu-icon {
  margin-right: 8px;
}

.promotion-card {
  margin-top: 20px;
  padding: 12px;
  background: linear-gradient(135deg, #fff5f5 0%, #fff0f0 100%);
  border-radius: 8px;
}

.promo-title {
  font-size: 14px;
  font-weight: bold;
  color: #ff4d4f;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
}

.promo-icon {
  margin-right: 6px;
}

.promo-item {
  padding: 8px;
  background: white;
  border-radius: 4px;
  margin-bottom: 8px;
}

.promo-item:last-child {
  margin-bottom: 0;
}

.promo-name {
  display: block;
  font-weight: bold;
  color: #333;
  font-size: 13px;
}

.promo-desc {
  display: block;
  color: #ff4d4f;
  font-size: 12px;
  margin-top: 4px;
}

.shop-main {
  padding: 0 20px 20px;
}

.banner-section {
  margin-bottom: 20px;
}

.promo-carousel {
  border-radius: 8px;
  overflow: hidden;
}

.banner-content {
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.banner-1 {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.banner-2 {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.banner-3 {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.banner-text {
  text-align: center;
}

.banner-text h2 {
  font-size: 28px;
  margin-bottom: 10px;
}

.banner-text p {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 16px;
}

.products-section {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.section-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  display: flex;
  align-items: center;
}

.sort-options {
  display: flex;
  align-items: center;
}

.product-count {
  color: #999;
  font-size: 14px;
}

.products-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  justify-content: flex-start;
}

.product-card {
  flex: 0 0 calc(33.333% - 14px);
  max-width: calc(33.333% - 14px);
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s, box-shadow 0.3s;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.product-image {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.product-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-tags {
  position: absolute;
  top: 10px;
  left: 10px;
  display: flex;
  gap: 6px;
}

.product-info {
  padding: 16px;
}

.product-name {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-sku {
  font-size: 12px;
  color: #999;
  margin-bottom: 8px;
}

.product-desc {
  font-size: 13px;
  color: #666;
  margin-bottom: 12px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-price {
  margin-bottom: 10px;
}

.current-price {
  font-size: 20px;
  font-weight: bold;
  color: #ff4d4f;
}

.original-price {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
  margin-left: 8px;
}

.unit {
  font-size: 12px;
  color: #999;
  margin-left: 4px;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 12px;
  color: #999;
}

.product-actions {
  display: flex;
  gap: 8px;
}

.empty-products {
  text-align: center;
  padding: 60px 0;
  color: #999;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  display: block;
}

.pagination {
  margin-top: 30px;
  text-align: right;
}

.image-uploader {
  margin-bottom: 12px;
}

.preview-image {
  max-width: 200px;
  max-height: 150px;
  border-radius: 4px;
}

@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    gap: 12px;
    height: auto;
    padding: 12px 0;
  }
  
  .products-grid {
    grid-template-columns: 1fr;
  }
}
</style>