<template>
  <div class="page-container">
    <div class="page-header">
      <h2>库存管理</h2>
      <el-button type="primary" @click="openAddModal">+ 入库记录</el-button>
    </div>
    
    <el-table :data="inventoryList" border :pagination="false">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="productName" label="商品名称" />
      <el-table-column prop="warehouseName" label="仓库" />
      <el-table-column prop="quantity" label="库存数量" />
      <el-table-column prop="minStock" label="最低库存" />
      <el-table-column prop="maxStock" label="最高库存" />
      <el-table-column prop="unit" label="单位" />
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="getStockStatusType(scope.row)">
            {{ getStockStatusLabel(scope.row) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="updatedAt" label="更新时间" width="180" />
      <el-table-column label="操作" min-width="180" fixed="right">
        <template #default="scope">
          <div class="table-actions">
            <el-button type="text" size="small" @click="openEditModal(scope.row)">编辑</el-button>
            <el-button type="text" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
    
    <el-pagination 
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="currentPage"
      :page-sizes="[10, 20, 50]"
      :page-size="pageSize"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      class="pagination"
    />
    
    <div v-if="dialogVisible" class="modal-overlay" @click.self="dialogVisible = false">
      <div class="modal-content">
        <div class="modal-header">
          <h3>{{ isEdit ? '编辑库存' : '入库记录' }}</h3>
          <span class="modal-close" @click="dialogVisible = false">×</span>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>商品 *</label>
            <select v-model="form.productId" class="form-input">
              <option :value="null">请选择商品</option>
              <option v-for="p in products" :key="p.id" :value="p.id">{{ p.name }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>仓库 *</label>
            <select v-model="form.warehouseId" class="form-input">
              <option :value="null">请选择仓库</option>
              <option v-for="w in warehouses" :key="w.id" :value="w.id">{{ w.name }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>数量 *</label>
            <input v-model="form.quantity" type="number" placeholder="请输入数量" class="form-input" />
          </div>
          <div class="form-group">
            <label>最低库存</label>
            <input v-model="form.minStock" type="number" placeholder="请输入最低库存" class="form-input" />
          </div>
          <div class="form-group">
            <label>最高库存</label>
            <input v-model="form.maxStock" type="number" placeholder="请输入最高库存" class="form-input" />
          </div>
          <div class="form-group">
            <label>单位</label>
            <input v-model="form.unit" placeholder="如：件、箱、个" class="form-input" />
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-default" @click="dialogVisible = false">取消</button>
          <button class="btn btn-primary" @click="handleSubmit">{{ isEdit ? '更新库存' : '确认入库' }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { getInventory, createInventory, updateInventory, deleteInventory } from '../api/inventory'
import { getProducts } from '../api/products'
import { getWarehouses } from '../api/warehouses'
import { ElMessage, ElMessageBox } from 'element-plus'

const inventoryList = ref([])
const products = ref([])
const warehouses = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const form = ref({
  id: null,
  productId: null,
  warehouseId: null,
  quantity: 0,
  minStock: 0,
  maxStock: 0,
  unit: ''
})

onMounted(() => {
  loadInventory()
  loadProducts()
  loadWarehouses()
})

const loadInventory = async () => {
  const params = {
    keyword: searchKeyword.value,
    page: currentPage.value,
    size: pageSize.value
  }
  const response = await getInventory(params)
  if (response.code === 200) {
    inventoryList.value = response.data.list || response.data
    total.value = response.data.total || inventoryList.value.length
  }
}

const loadProducts = async () => {
  const response = await getProducts({})
  if (response.code === 200) {
    products.value = response.data.list || response.data
  }
}

const loadWarehouses = async () => {
  const response = await getWarehouses({})
  if (response.code === 200) {
    warehouses.value = response.data.list || response.data
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadInventory()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadInventory()
}

const resetSearch = () => {
  searchKeyword.value = ''
  currentPage.value = 1
  loadInventory()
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
  const response = await getInventory(params)
  if (response.code === 200) {
    const suggestions = (response.data.list || []).map(inv => ({
      value: inv.productName,
      label: `${inv.productName} - ${inv.warehouseName}`
    }))
    cb(suggestions)
  } else {
    cb([])
  }
}

const handleSelect = () => {
  loadInventory()
}

watch(searchKeyword, (newVal, oldVal) => {
  if (!newVal && oldVal) {
    loadInventory()
  }
})

const openAddModal = () => {
  isEdit.value = false
  form.value = {
    id: null,
    productId: null,
    warehouseId: null,
    quantity: 0,
    minStock: 0,
    maxStock: 0,
    unit: ''
  }
  dialogVisible.value = true
}

const openEditModal = (inventory) => {
  isEdit.value = true
  form.value = { 
    id: inventory.id,
    productId: inventory.productId,
    warehouseId: inventory.warehouseId,
    quantity: inventory.quantity,
    minStock: inventory.minStock,
    maxStock: inventory.maxStock,
    unit: inventory.unit
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.value.productId || !form.value.warehouseId || !form.value.quantity) {
    ElMessage.warning('请填写商品、仓库和数量')
    return
  }
  
  try {
    if (isEdit.value) {
      await updateInventory(form.value.id, form.value)
      ElMessage.success('库存更新成功')
    } else {
      await createInventory(form.value)
      ElMessage.success('入库成功')
    }
    dialogVisible.value = false
    loadInventory()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (id) => {
  ElMessageBox.confirm(
    '确定删除该库存记录吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteInventory(id)
      ElMessage.success('删除成功')
      loadInventory()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const getStockStatusType = (inventory) => {
  if (inventory.quantity <= inventory.minStock) return 'danger'
  if (inventory.quantity >= inventory.maxStock) return 'warning'
  return 'success'
}

const getStockStatusLabel = (inventory) => {
  if (inventory.quantity <= inventory.minStock) return '库存不足'
  if (inventory.quantity >= inventory.maxStock) return '库存充足'
  return '正常'
}
</script>

<style>
.page-container {
  background: white;
  border-radius: 8px;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 8px;
  width: 500px;
  max-width: 90%;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #eee;
}

.modal-header h3 {
  margin: 0;
  font-size: 16px;
}

.modal-close {
  font-size: 24px;
  cursor: pointer;
  color: #999;
  line-height: 1;
}

.modal-close:hover {
  color: #666;
}

.modal-body {
  padding: 20px;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
}

.form-input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  box-sizing: border-box;
}

.form-input:focus {
  outline: none;
  border-color: #409eff;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 16px 20px;
  border-top: 1px solid #eee;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.btn-default {
  background: #f5f5f5;
  color: #666;
}

.btn-default:hover {
  background: #eee;
}

.btn-primary {
  background: #409eff;
  color: white;
}

.btn-primary:hover {
  background: #66b1ff;
}
</style>