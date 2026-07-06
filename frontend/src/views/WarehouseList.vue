<template>
  <div class="page-container">
    <div class="page-header">
      <h2>仓库管理</h2>
      <div class="header-actions">
        <el-autocomplete
          v-model="searchKeyword"
          :fetch-suggestions="querySearch"
          placeholder="搜索仓库名称、负责人..."
          class="search-input"
          :trigger-on-focus="false"
          @select="handleSelect"
          @keyup.enter="handleSearch"
        >
          <template #suffix-icon>
            <i class="el-icon-search" @click="handleSearch"></i>
          </template>
        </el-autocomplete>
        <el-button type="primary" @click="openAddModal">+ 添加仓库</el-button>
      </div>
    </div>
    
    <el-table :data="warehouses" border :pagination="false">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="仓库名称" />
      <el-table-column prop="code" label="仓库编码" />
      <el-table-column prop="address" label="地址" />
      <el-table-column prop="manager" label="负责人" />
      <el-table-column prop="phone" label="电话" />
      <el-table-column prop="capacity" label="容量" />
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'danger'">
            {{ scope.row.status === 'ACTIVE' ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="scope">
          <div class="table-actions">
            <el-button type="text" size="small" @click="openEditModal(scope.row)">编辑</el-button>
            <el-button type="text" size="small" @click="toggleStatus(scope.row)">
              {{ scope.row.status === 'ACTIVE' ? '停用' : '启用' }}
            </el-button>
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
          <h3>{{ isEdit ? '编辑仓库' : '添加仓库' }}</h3>
          <span class="modal-close" @click="dialogVisible = false">×</span>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>仓库名称 *</label>
            <input v-model="form.name" placeholder="请输入仓库名称" class="form-input" />
          </div>
          <div class="form-group">
            <label>仓库编码</label>
            <input v-model="form.code" placeholder="自动生成" :disabled="isEdit" class="form-input" />
          </div>
          <div class="form-group">
            <label>地址</label>
            <textarea v-model="form.address" rows="3" placeholder="请输入地址" class="form-input"></textarea>
          </div>
          <div class="form-group">
            <label>负责人</label>
            <input v-model="form.manager" placeholder="请输入负责人" class="form-input" />
          </div>
          <div class="form-group">
            <label>电话</label>
            <input v-model="form.phone" placeholder="请输入电话" class="form-input" />
          </div>
          <div class="form-group">
            <label>容量</label>
            <input v-model="form.capacity" type="number" placeholder="请输入容量" class="form-input" />
          </div>
          <div class="form-group">
            <label>状态</label>
            <select v-model="form.status" class="form-input">
              <option value="ACTIVE">启用</option>
              <option value="INACTIVE">停用</option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-default" @click="dialogVisible = false">取消</button>
          <button class="btn btn-primary" @click="handleSubmit">{{ isEdit ? '更新仓库' : '添加仓库' }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { getWarehouses, createWarehouse, updateWarehouse, deleteWarehouse } from '../api/warehouses'
import { ElMessage, ElMessageBox } from 'element-plus'

const warehouses = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const form = ref({
  id: null,
  name: '',
  code: '',
  address: '',
  manager: '',
  phone: '',
  capacity: 0,
  status: 'ACTIVE'
})

onMounted(() => {
  loadWarehouses()
})

const loadWarehouses = async () => {
  const params = {
    keyword: searchKeyword.value,
    page: currentPage.value,
    size: pageSize.value
  }
  const response = await getWarehouses(params)
  if (response.code === 200) {
    warehouses.value = response.data.list || response.data
    total.value = response.data.total || warehouses.value.length
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadWarehouses()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadWarehouses()
}

const resetSearch = () => {
  searchKeyword.value = ''
  currentPage.value = 1
  loadWarehouses()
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
  const response = await getWarehouses(params)
  if (response.code === 200) {
    const suggestions = (response.data.list || []).map(warehouse => ({
      value: warehouse.name,
      label: `${warehouse.name} - ${warehouse.code}`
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
  loadWarehouses()
}

watch(searchKeyword, (newVal, oldVal) => {
  if (!newVal && oldVal) {
    loadWarehouses()
  }
})

const openAddModal = () => {
  isEdit.value = false
  form.value = {
    id: null,
    name: '',
    code: '',
    address: '',
    manager: '',
    phone: '',
    capacity: 0,
    status: 'ACTIVE'
  }
  dialogVisible.value = true
}

const openEditModal = (warehouse) => {
  isEdit.value = true
  form.value = { ...warehouse }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.value.name) {
    ElMessage.warning('请填写仓库名称')
    return
  }
  
  try {
    if (isEdit.value) {
      await updateWarehouse(form.value.id, form.value)
      ElMessage.success('仓库信息更新成功')
    } else {
      await createWarehouse(form.value)
      ElMessage.success('仓库添加成功')
    }
    dialogVisible.value = false
    loadWarehouses()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const toggleStatus = async (warehouse) => {
  try {
    await updateWarehouse(warehouse.id, { ...warehouse, status: warehouse.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE' })
    ElMessage.success('状态已更新')
    loadWarehouses()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (id) => {
  ElMessageBox.confirm(
    '确定删除该仓库吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteWarehouse(id)
      ElMessage.success('删除成功')
      loadWarehouses()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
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