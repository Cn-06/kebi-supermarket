<template>
  <div class="page-container">
    <div class="page-header">
      <h2>会员管理</h2>
      <div class="header-actions">
        <el-autocomplete
          v-model="searchKeyword"
          :fetch-suggestions="searchMembers"
          placeholder="搜索会员姓名、手机号、卡号..."
          class="search-input"
          :trigger-on-focus="false"
          @select="handleSelect"
          @keyup.enter="handleSearch"
        >
          <template #suffix-icon>
            <i class="el-icon-search" @click="handleSearch"></i>
          </template>
        </el-autocomplete>
        <el-button type="primary" @click="openAddModal">+ 添加会员</el-button>
      </div>
    </div>

        <el-table :data="members" border :pagination="false">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="cardNo" label="会员卡编号" />
      <el-table-column prop="name" label="姓名" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="birthday" label="生日" />
      <el-table-column prop="points" label="积分" width="100" />
      <el-table-column prop="level" label="等级">
        <template #default="scope">
          <el-tag :type="getLevelType(scope.row.level)">{{ getLevelLabel(scope.row.level) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'danger'">
            {{ scope.row.status === 'ACTIVE' ? '正常' : '冻结' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="注册时间" width="180" />
      <el-table-column label="操作" min-width="280" fixed="right">
        <template #default="scope">
          <div class="table-actions">
            <el-button type="text" size="small" @click="openEditModal(scope.row)">编辑</el-button>
            <el-button type="text" size="small" @click="openRechargeModal(scope.row)">充值</el-button>
            <el-button type="text" size="small" @click="toggleStatus(scope.row)">
              {{ scope.row.status === 'ACTIVE' ? '冻结' : '解冻' }}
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

    <el-dialog :title="isEdit ? '编辑会员' : '添加会员'" :visible.sync="dialogVisible" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="会员卡编号">
          <el-input v-model="form.cardNo" placeholder="自动生成" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="姓名 *" required>
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号*">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="生日">
          <el-input v-model="form.birthday" type="date" />
        </el-form-item>
        <el-form-item label="积分">
          <el-input v-model.number="form.points" type="number" placeholder="初始积分" />
        </el-form-item>
        <el-form-item label="等级">
          <el-select v-model="form.level">
            <el-option label="青铜" value="BRONZE" />
            <el-option label="白银" value="SILVER" />
            <el-option label="黄金" value="GOLD" />
            <el-option label="铂金" value="PLATINUM" />
            <el-option label="钻石" value="DIAMOND" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="正常" value="ACTIVE" />
            <el-option label="冻结" value="INACTIVE" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">{{ isEdit ? '更新会员' : '添加会员' }}</el-button>
      </template>
    </el-dialog>

    <el-dialog title="会员充值值" :visible.sync="rechargeDialogVisible" width="400px">
      <el-form :model="rechargeForm" label-width="80px">
        <el-form-item label="会员姓名">
          <span>{{ rechargeForm.name }}</span>
        </el-form-item>
        <el-form-item label="当前积分">
          <span>{{ rechargeForm.currentPoints }}</span>
        </el-form-item>
        <el-form-item label="充值金额" required>
          <el-input-number v-model="rechargeForm.amount" :min="1" :max="100000" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rechargeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRecharge">确认充</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { getMembers, createMember, updateMember, deleteMember, rechargeMember } from '../api/members'
import { ElMessage, ElMessageBox } from 'element-plus'

const members = ref([])
const dialogVisible = ref(false)
const rechargeDialogVisible = ref(false)
const isEdit = ref(false)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const form = ref({
  id: null,
  cardNo: '',
  name: '',
  phone: '',
  email: '',
  birthday: null,
  points: 0,
  level: 'BRONZE',
  status: 'ACTIVE'
})

const rechargeForm = ref({
  id: null,
  name: '',
  currentPoints: 0,
  amount: 100
})

onMounted(() => {
  loadMembers()
})

const loadMembers = async () => {
  const params = {
    keyword: searchKeyword.value,
    page: currentPage.value,
    size: pageSize.value
  }
  const response = await getMembers(params)
  if (response.code === 200) {
    members.value = response.data.list || response.data
    total.value = response.data.total || members.value.length
  }
}

const searchMembers = async (queryString, cb) => {
  if (!queryString) {
    cb([])
    return
  }
  const params = {
    keyword: queryString,
    page: 1,
    size: 10
  }
  const response = await getMembers(params)
  if (response.code === 200) {
    const suggestions = (response.data.list || []).map(member => ({
      value: member.name,
      label: `${member.name} - ${member.phone}`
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
  loadMembers()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadMembers()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadMembers()
}

const resetSearch = () => {
  searchKeyword.value = ''
  currentPage.value = 1
  loadMembers()
}

watch(searchKeyword, (newVal, oldVal) => {
  if (!newVal && oldVal) {
    loadMembers()
  }
})

const openAddModal = () => {
  isEdit.value = false
  form.value = {
    id: null,
    cardNo: '',
    name: '',
    phone: '',
    email: '',
    birthday: null,
    points: 0,
    level: 'BRONZE',
    status: 'ACTIVE'
  }
  dialogVisible.value = true
}

const openEditModal = (member) => {
  isEdit.value = true
  form.value = { ...member }
  dialogVisible.value = true
}

const openRechargeModal = (member) => {
  rechargeForm.value = {
    id: member.id,
    name: member.name,
    currentPoints: member.points,
    amount: 100
  }
  rechargeDialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.value.name || !form.value.phone) {
    ElMessage.warning('请填写姓名和手机号')
    return
  }

  try {
    if (isEdit.value) {
      await updateMember(form.value.id, form.value)
      ElMessage.success('会员信息更新成功')
    } else {
      await createMember(form.value)
      ElMessage.success('会员添加成功')
    }
    dialogVisible.value = false
    loadMembers()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleRecharge = async () => {
  if (rechargeForm.value.amount <= 0) {
    ElMessage.warning('充值金额必须大')
    return
  }

  try {
    await rechargeMember(rechargeForm.value.id, rechargeForm.value.amount)
    ElMessage.success('充值成功')
    rechargeDialogVisible.value = false
    loadMembers()
  } catch (error) {
    ElMessage.error('充值失败')
  }
}

const toggleStatus = async (member) => {
  try {
    await updateMember(member.id, { ...member, status: member.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE' })
    ElMessage.success('状态已更新')
    loadMembers()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (id) => {
  ElMessageBox.confirm(
      '确定删除该会员吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteMember(id)
      ElMessage.success('删除成功')
      loadMembers()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const getLevelType = (level) => {
  const types = { 'BRONZE': 'default', 'SILVER': 'info', 'GOLD': 'warning', 'PLATINUM': 'success', 'DIAMOND': 'danger' }
  return types[level] || 'default'
}

const getLevelLabel = (level) => {
  const labels = { 'BRONZE': '青铜', 'SILVER': '白银', 'GOLD': '黄金', 'PLATINUM': '铂金', 'DIAMOND': '钻石' }
  return labels[level] || level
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