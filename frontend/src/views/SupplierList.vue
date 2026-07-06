<template>
  <div class="page-container">
    <div class="page-header">
      <h2>供应商管理</h2>
      <div class="header-actions">
        <el-autocomplete
          v-model="searchKeyword"
          :fetch-suggestions="querySearch"
          placeholder="搜索供应商名称、联系人..."
          class="search-input"
          :trigger-on-focus="false"
          @select="handleSelect"
          @keyup.enter="handleSearch"
        >
          <template #suffix-icon>
            <i class="el-icon-search" @click="handleSearch"></i>
          </template>
        </el-autocomplete>
        <el-button type="primary" @click="openAddModal">+ 添加供应商</el-button>
      </div>
    </div>
    
    <el-table :data="suppliers" border :pagination="false">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="供应商名称" />
      <el-table-column prop="contactName" label="联系人" />
      <el-table-column prop="phone" label="电话" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="address" label="地址" />
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'danger'">
            {{ scope.row.status === 'ACTIVE' ? '合作中' : '已终止' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="合作时间" width="180" />
      <el-table-column label="操作" min-width="240" fixed="right">
        <template #default="scope">
          <div class="table-actions">
            <el-button type="text" size="small" @click="openEditModal(scope.row)">编辑</el-button>
            <el-button type="text" size="small" @click="toggleStatus(scope.row)">
              {{ scope.row.status === 'ACTIVE' ? '终止合作' : '恢复合作' }}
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
    
    <el-dialog :title="isEdit ? '编辑供应商' : '添加供应商'" v-model="dialogVisible" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="供应商名称" required>
          <el-input v-model="form.name" placeholder="请输入供应商名称" />
        </el-form-item>
        <el-form-item label="联系人" required>
          <el-input v-model="form.contactName" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" placeholder="请输入电话" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="行业分类">
          <el-select v-model="form.industry" placeholder="请选择行业分类">
            <el-option v-for="item in industries" :key="item.value" :value="item.value" :label="item.label" />
          </el-select>
        </el-form-item>
        <el-form-item label="供应商等级">
          <el-select v-model="form.level" placeholder="请选择供应商等级">
            <el-option v-for="item in levels" :key="item.value" :value="item.value" :label="item.label" />
          </el-select>
        </el-form-item>
        <el-form-item label="地区">
          <el-select v-model="form.region" placeholder="请选择地区">
            <el-option v-for="item in regions" :key="item.value" :value="item.value" :label="item.label" />
          </el-select>
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" type="textarea" :rows="3" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="合作中" value="ACTIVE" />
            <el-option label="已终止" value="INACTIVE" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">{{ isEdit ? '更新供应商' : '添加供应商' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { getSuppliers, createSupplier, updateSupplier, deleteSupplier } from '../api/suppliers'
import { ElMessage, ElMessageBox } from 'element-plus'

const suppliers = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const form = ref({
  id: null,
  name: '',
  contactName: '',
  phone: '',
  email: '',
  address: '',
  remark: '',
  status: 'ACTIVE',
  industry: '',
  level: '',
  region: ''
})

const industries = ref([
  { value: 'FOOD', label: '食品饮料' },
  { value: 'ELECTRONICS', label: '电子产品' },
  { value: 'CLOTHING', label: '服装鞋帽' },
  { value: 'DAILY', label: '日用百货' },
  { value: 'BEAUTY', label: '美妆护肤' },
  { value: 'OTHER', label: '其他' }
])

const levels = ref([
  { value: 'A', label: 'A级- 核心供应商' },
  { value: 'B', label: 'B级- 重要供应商' },
  { value: 'C', label: 'C级- 普通供应商' }
])

const regions = ref([
  { value: 'BEIJING', label: '北京' },
  { value: 'SHANGHAI', label: '上海' },
  { value: 'GUANGZHOU', label: '广州' },
  { value: 'SHENZHEN', label: '深圳' },
  { value: 'CHENGDU', label: '成都' },
  { value: 'HANGZHOU', label: '杭州' },
  { value: 'OTHER', label: '其他城市' }
])

onMounted(() => {
  loadSuppliers()
})

const loadSuppliers = async () => {
  const params = {
    keyword: searchKeyword.value,
    page: currentPage.value,
    size: pageSize.value
  }
  const response = await getSuppliers(params)
  if (response.code === 200) {
    suppliers.value = response.data.list || response.data
    total.value = response.data.total || suppliers.value.length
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
  const response = await getSuppliers(params)
  if (response.code === 200) {
    const suggestions = (response.data.list || []).map(supplier => ({
      value: supplier.name,
      label: `${supplier.name} - ${supplier.contactName} ${supplier.phone ? '(' + supplier.phone + ')' : ''}`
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
  loadSuppliers()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadSuppliers()
}

watch(searchKeyword, (newVal, oldVal) => {
  if (!newVal && oldVal) {
    loadSuppliers()
  }
})

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadSuppliers()
}

const openAddModal = () => {
  isEdit.value = false
  form.value = {
    id: null,
    name: '',
    contactName: '',
    phone: '',
    email: '',
    address: '',
    remark: '',
    status: 'ACTIVE',
    industry: '',
    level: '',
    region: ''
  }
  dialogVisible.value = true
}

const openEditModal = (supplier) => {
  isEdit.value = true
  form.value = { ...supplier }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.value.name || !form.value.contactName) {
    ElMessage.warning('请填写供应商名称和联系人')
    return
  }
  
  try {
    if (isEdit.value) {
      await updateSupplier(form.value.id, form.value)
      ElMessage.success('供应商信息更新成功')
    } else {
      await createSupplier(form.value)
      ElMessage.success('供应商添加成功')
    }
    dialogVisible.value = false
    loadSuppliers()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const toggleStatus = async (supplier) => {
  try {
    await updateSupplier(supplier.id, { ...supplier, status: supplier.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE' })
    ElMessage.success('状态已更新')
    loadSuppliers()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (id) => {
  ElMessageBox.confirm(
    '确定删除该供应商吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteSupplier(id)
      ElMessage.success('删除成功')
      loadSuppliers()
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

.table-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.table-actions .el-button {
  padding: 4px 10px;
  font-size: 12px;
}

@media (max-width: 768px) {
  .table-actions {
    gap: 4px;
  }
  
  .table-actions .el-button {
    padding: 2px 6px;
    font-size: 11px;
  }
}
</style>