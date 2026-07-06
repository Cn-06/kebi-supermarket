<template>
  <div class="page-container">
    <div class="page-header">
      <h2>商品分类</h2>
      <div class="header-actions">
        <el-autocomplete
          v-model="searchKeyword"
          :fetch-suggestions="querySearch"
          placeholder="搜索分类名称..."
          class="search-input"
          :trigger-on-focus="false"
          @select="handleSelect"
          @keyup.enter="handleSearch"
        >
          <template #suffix-icon>
            <i class="el-icon-search" @click="handleSearch"></i>
          </template>
        </el-autocomplete>
        <el-button type="primary" @click="openAddModal">+ 添加分类</el-button>
      </div>
    </div>
    
        <el-table :data="categories" border :pagination="false">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="分类名称" />
      <el-table-column prop="parentId" label="父分类">
        <template #default="scope">
          {{ getParentName(scope.row.parentId) || '顶级分类' }}
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'danger'">
            {{ scope.row.status === 'ACTIVE' ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="scope">
          <div class="table-actions">
            <el-button size="small" @click="handleEdit(scope.row.id)">编辑</el-button>
            <el-button size="small" @click="handleToggleStatus(scope.row.id)">
              {{ scope.row.status === 'ACTIVE' ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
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
    
    <el-dialog :title="isEdit ? '编辑分类' : '添加分类'" v-model="dialogVisible" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="分类名称 *" required>
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="父分类">
          <el-select v-model="form.parentId" placeholder="顶级分类">
            <el-option :value="null" label="顶级分类" />
            <el-option v-for="cat in parentCategories" :key="cat.id" :value="cat.id" :label="cat.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-textarea v-model="form.description" rows="3" placeholder="请输入分类描述" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input v-model.number="form.sortOrder" type="number" placeholder="排序数字" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="启用" value="ACTIVE" />
            <el-option label="禁用" value="INACTIVE" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">{{ isEdit ? '更新分类' : '添加分类' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { getCategories, createCategory, updateCategory, deleteCategory } from '../api/categories'
import { ElMessage } from 'element-plus'

const categories = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const form = ref({
  id: null,
  name: '',
  parentId: null,
  description: '',
  sortOrder: 0,
  status: 'ACTIVE'
})

const parentCategories = computed(() => {
  return categories.value.filter(c => !c.parentId || c.parentId === 0)
})

onMounted(() => {
  loadCategories()
})

const loadCategories = async () => {
  const params = {
    keyword: searchKeyword.value,
    page: currentPage.value,
    size: pageSize.value
  }
  const response = await getCategories(params)
  if (response.code === 200) {
    categories.value = response.data.list || response.data
    total.value = response.data.total || categories.value.length
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadCategories()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadCategories()
}

const resetSearch = () => {
  searchKeyword.value = ''
  currentPage.value = 1
  loadCategories()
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
  const response = await getCategories(params)
  if (response.code === 200) {
    const categoryList = response.data.list || response.data
    const suggestions = categoryList.map(cat => ({
      value: cat.name,
      label: cat.parentId ? `${cat.name} (子分结算` : `${cat.name} (顶级分类)`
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
  loadCategories()
}

watch(searchKeyword, (newVal, oldVal) => {
  if (!newVal && oldVal) {
    loadCategories()
  }
})

const openAddModal = () => {
  isEdit.value = false
  form.value = {
    id: null,
    name: '',
    parentId: null,
    description: '',
    sortOrder: 0,
    status: 'ACTIVE'
  }
  dialogVisible.value = true
}

const openEditModal = (category) => {
  isEdit.value = true
  form.value = { ...category }
  dialogVisible.value = true
}

const handleEdit = (id) => {
  const category = categories.value.find(c => c.id === id)
  if (category) {
    openEditModal(category)
  }
}

const handleSubmit = async () => {
  if (!form.value.name) {
    ElMessage.warning('请填写分类名称')
    return
  }
  
  try {
    if (isEdit.value) {
      await updateCategory(form.value.id, form.value)
      ElMessage.success('分类更新成功')
    } else {
      await createCategory(form.value)
      ElMessage.success('分类添加成功')
    }
    dialogVisible.value = false
    loadCategories()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const toggleStatus = async (category) => {
  try {
    await updateCategory(category.id, { ...category, status: category.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE' })
    ElMessage.success('状态已更新')
    loadCategories()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleToggleStatus = async (id) => {
  const category = categories.value.find(c => c.id === id)
  if (category) {
    await toggleStatus(category)
  }
}

const handleDelete = async (id) => {
  ElMessageBox.confirm(
    '确定删除该分类吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteCategory(id)
      ElMessage.success('删除成功')
      loadCategories()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const getParentName = (parentId) => {
  if (!parentId) return null
  const parent = categories.value.find(c => c.id === parentId)
  return parent ? parent.name : null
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
</style>