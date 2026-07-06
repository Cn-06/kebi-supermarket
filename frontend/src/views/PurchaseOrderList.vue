<template>
  <div class="page-container">
    <div class="page-header">
      <h2>采购订单管理</h2>
      <div class="header-actions">
        <el-autocomplete
          v-model="searchKeyword"
          :fetch-suggestions="querySearch"
          placeholder="搜索订单编号、供应商..."
          class="search-input"
          :trigger-on-focus="false"
          @select="handleSelect"
          @keyup.enter="handleSearch"
        >
          <template #suffix-icon>
            <i class="el-icon-search" @click="handleSearch"></i>
          </template>
        </el-autocomplete>
        <el-button type="primary" @click="openAddModal">+ 新建采购单</el-button>
      </div>
    </div>
    
    <el-table :data="orders" border :pagination="false">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="orderNo" label="订单编号" />
      <el-table-column prop="supplierName" label="供应商" />
      <el-table-column prop="warehouseName" label="入库仓库" />
      <el-table-column prop="totalAmount" label="总金额" width="120" />
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">{{ getStatusLabel(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column prop="updatedAt" label="更新时间" width="180" />
      <el-table-column label="操作" min-width="200" fixed="right">
        <template #default="scope">
          <div class="table-actions">
            <el-button type="text" size="small" @click="viewOrder(scope.row)">详情</el-button>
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
      <div class="modal-content" style="width: 600px;">
        <div class="modal-header">
          <h3>{{ isEdit ? '编辑采购单' : '新建采购单' }}</h3>
          <span class="modal-close" @click="dialogVisible = false">×</span>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>订单编号</label>
            <input v-model="form.orderNo" placeholder="自动生成" disabled class="form-input" />
          </div>
          <div class="form-group">
            <label>供应商 *</label>
            <select v-model="form.supplierId" class="form-input">
              <option :value="null">请选择供应商</option>
              <option v-for="s in suppliers" :key="s.id" :value="s.id">{{ s.name }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>入库仓库 *</label>
            <select v-model="form.warehouseId" class="form-input">
              <option :value="null">请选择仓库</option>
              <option v-for="w in warehouses" :key="w.id" :value="w.id">{{ w.name }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>备注</label>
            <textarea v-model="form.remark" rows="3" placeholder="请输入备注" class="form-input"></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-default" @click="dialogVisible = false">取消</button>
          <button class="btn btn-primary" @click="handleSubmit">{{ isEdit ? '更新采购单' : '创建采购单' }}</button>
        </div>
      </div>
    </div>
    
    <div v-if="detailVisible" class="modal-overlay" @click.self="detailVisible = false">
      <div class="modal-content" style="width: 800px;">
        <div class="modal-header">
          <h3>采购单详情</h3>
          <span class="modal-close" @click="detailVisible = false">×</span>
        </div>
        <div class="modal-body" v-if="selectedOrder">
          <div class="detail-row">
            <span class="detail-label">订单编号</span>
            <span>{{ selectedOrder.orderNo }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">供应商：</span>
            <span>{{ selectedOrder.supplierName }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">入库仓库</span>
            <span>{{ selectedOrder.warehouseName }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">总金额：</span>
            <span>{{ selectedOrder.totalAmount }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">状态：</span>
            <span :class="['detail-tag', 'tag-' + getStatusType(selectedOrder.status)]">
              {{ getStatusLabel(selectedOrder.status) }}
            </span>
          </div>
          <div class="detail-row">
            <span class="detail-label">备注</span>
            <span>{{ selectedOrder.remark }}</span>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-default" @click="detailVisible = false">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { getPurchaseOrders, createPurchaseOrder, updatePurchaseOrder, deletePurchaseOrder } from '../api/purchaseOrders'
import { getSuppliers } from '../api/suppliers'
import { getWarehouses } from '../api/warehouses'
import { ElMessage, ElMessageBox } from 'element-plus'

const orders = ref([])
const suppliers = ref([])
const warehouses = ref([])
const dialogVisible = ref(false)
const detailVisible = ref(false)
const selectedOrder = ref(null)
const isEdit = ref(false)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const form = ref({
  id: null,
  orderNo: '',
  supplierId: null,
  warehouseId: null,
  remark: ''
})

onMounted(() => {
  loadOrders()
  loadSuppliers()
  loadWarehouses()
})

const loadOrders = async () => {
  const params = {
    keyword: searchKeyword.value,
    page: currentPage.value,
    size: pageSize.value
  }
  const response = await getPurchaseOrders(params)
  if (response.code === 200) {
    orders.value = response.data.list || response.data
    total.value = response.data.total || orders.value.length
  }
}

const loadSuppliers = async () => {
  const response = await getSuppliers({})
  if (response.code === 200) {
    suppliers.value = response.data.list || response.data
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
  loadOrders()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadOrders()
}

const resetSearch = () => {
  searchKeyword.value = ''
  currentPage.value = 1
  loadOrders()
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
  const response = await getPurchaseOrders(params)
  if (response.code === 200) {
    const suggestions = (response.data.list || []).map(order => ({
      value: order.orderNo,
      label: `${order.orderNo} - ${order.supplierName}`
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
  loadOrders()
}

watch(searchKeyword, (newVal, oldVal) => {
  if (!newVal && oldVal) {
    loadOrders()
  }
})

const openAddModal = () => {
  isEdit.value = false
  form.value = {
    id: null,
    orderNo: '',
    supplierId: null,
    warehouseId: null,
    remark: ''
  }
  dialogVisible.value = true
}

const openEditModal = (order) => {
  isEdit.value = true
  form.value = { 
    id: order.id,
    orderNo: order.orderNo,
    supplierId: order.supplierId,
    warehouseId: order.warehouseId,
    remark: order.remark
  }
  dialogVisible.value = true
}

const viewOrder = (order) => {
  selectedOrder.value = order
  detailVisible.value = true
}

const handleSubmit = async () => {
  if (!form.value.supplierId || !form.value.warehouseId) {
    ElMessage.warning('请选择供应商和仓库')
    return
  }
  
  try {
    if (isEdit.value) {
      await updatePurchaseOrder(form.value.id, form.value)
      ElMessage.success('采购单更新成功')
    } else {
      await createPurchaseOrder(form.value)
      ElMessage.success('采购单创建成功')
    }
    dialogVisible.value = false
    loadOrders()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (id) => {
  ElMessageBox.confirm(
    '确定删除该采购单吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deletePurchaseOrder(id)
      ElMessage.success('删除成功')
      loadOrders()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const getStatusType = (status) => {
  const types = { 'PENDING': 'warning', 'CONFIRMED': 'primary', 'COMPLETED': 'success', 'CANCELLED': 'danger' }
  return types[status] || 'default'
}

const getStatusLabel = (status) => {
  const labels = { 'PENDING': '待确认', 'CONFIRMED': '已确认', 'COMPLETED': '已完成', 'CANCELLED': '已取消' }
  return labels[status] || status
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

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.search-input {
  width: 300px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.detail-row {
  margin-bottom: 10px;
}

.detail-label {
  display: inline-block;
  width: 120px;
  font-weight: bold;
}

.detail-tag {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
}

.tag-success {
  background: #e8f5e9;
  color: #2e7d32;
}

.tag-danger {
  background: #ffebee;
  color: #c62828;
}

.tag-warning {
  background: #fff8e1;
  color: #f57c00;
}

.tag-primary {
  background: #e3f2fd;
  color: #1565c0;
}

.tag-default {
  background: #f5f5f5;
  color: #666;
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