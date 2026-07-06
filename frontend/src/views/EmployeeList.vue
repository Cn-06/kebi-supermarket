<template>
  <div class="page-container">
    <div class="page-header">
      <h2>员工管理</h2>
      <el-button type="primary" @click="openAddModal">+ 添加员工</el-button>
    </div>

        <el-table :data="employees" border :pagination="false">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="employeeNo" label="工号" />
      <el-table-column prop="name" label="姓名" />
      <el-table-column prop="phone" label="电话" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="department" label="部门" />
      <el-table-column prop="position" label="职位" />
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'danger'">
            {{ scope.row.status === 'ACTIVE' ? '在职' : '离职' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="入职时间" width="180" />
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="scope">
          <div class="table-actions">
            <el-button size="small" @click="openEditModal(scope.row)">编辑</el-button>
            <el-button size="small" @click="toggleStatus(scope.row)">
              {{ scope.row.status === 'ACTIVE' ? '离职' : '复职' }}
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

    <el-dialog :title="isEdit ? '编辑员工' : '添加员工'" v-model="dialogVisible" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="工号">
          <el-input v-model="form.employeeNo" placeholder="自动生成" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="姓名" required>
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" placeholder="请输入电话" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="form.department" placeholder="请选择部门">
            <el-option label="管理部" value="Management" />
            <el-option label="销售部" value="Sales" />
            <el-option label="采购部" value="Purchase" />
            <el-option label="仓储部" value="Warehouse" />
            <el-option label="财务部" value="Finance" />
            <el-option label="人事部" value="HR" />
          </el-select>
        </el-form-item>
        <el-form-item label="职位">
          <el-select v-model="form.position" placeholder="请选择职位">
            <el-option label="总经理" value="General Manager" />
            <el-option label="部门经理" value="Department Manager" />
            <el-option label="主管" value="Supervisor" />
            <el-option label="员工" value="Staff" />
            <el-option label="采购员" value="Purchaser" />
            <el-option label="销售员" value="Salesperson" />
            <el-option label="仓管员" value="Warehouse Keeper" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="在职" value="ACTIVE" />
            <el-option label="离职" value="INACTIVE" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">{{ isEdit ? '更新员工' : '添加员工' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { getEmployees, createEmployee, updateEmployee, deleteEmployee } from '../api/employees'
import { ElMessage, ElMessageBox } from 'element-plus'

const employees = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchOptions = ref([])

const form = ref({
  id: null,
  employeeNo: '',
  name: '',
  phone: '',
  email: '',
  department: '',
  position: '',
  status: 'ACTIVE'
})

onMounted(() => {
  loadEmployees()
})

const loadEmployees = async () => {
  const params = {
    keyword: searchKeyword.value,
    page: currentPage.value,
    size: pageSize.value
  }
  const response = await getEmployees(params)
  if (response.code === 200) {
    employees.value = response.data.list || response.data
    total.value = response.data.total || employees.value.length
    updateSearchOptions()
  }
}

const updateSearchOptions = () => {
  searchOptions.value = employees.value.map(employee => ({
    value: employee.name,
    label: `${employee.name} (${employee.employeeNo})`
  }))
}

const searchEmployees = (queryString, cb) => {
  const results = queryString
    ? searchOptions.value.filter(item => item.label.toLowerCase().includes(queryString.toLowerCase()))
    : searchOptions.value
  cb(results)
}

const handleSelect = (item) => {
  searchKeyword.value = item.value
  loadEmployees()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadEmployees()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadEmployees()
}

const resetSearch = () => {
  searchKeyword.value = ''
  currentPage.value = 1
  loadEmployees()
}

watch(searchKeyword, (newVal, oldVal) => {
  if (!newVal && oldVal) {
    loadEmployees()
  }
})

const openAddModal = () => {
  console.log('openAddModal called')
  isEdit.value = false
  form.value = {
    id: null,
    employeeNo: '',
    name: '',
    phone: '',
    email: '',
    department: '',
    position: '',
    status: 'ACTIVE'
  }
  dialogVisible.value = true
}

const openEditModal = (employee) => {
  isEdit.value = true
  form.value = { ...employee }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.value.name) {
    ElMessage.warning('请填写姓名')
    return
  }

  try {
    if (isEdit.value) {
      await updateEmployee(form.value.id, form.value)
      ElMessage.success('员工信息更新成功')
    } else {
      await createEmployee(form.value)
      ElMessage.success('员工添加成功')
    }
    dialogVisible.value = false
    loadEmployees()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const toggleStatus = async (employee) => {
  try {
    await updateEmployee(employee.id, { ...employee, status: employee.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE' })
    ElMessage.success('状态已更新')
    loadEmployees()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (id) => {
  ElMessageBox.confirm(
      '确定删除该员工吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteEmployee(id)
      ElMessage.success('删除成功')
      loadEmployees()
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

.pagination {
  margin-top: 20px;
  text-align: right;
  display: block;
}
</style>