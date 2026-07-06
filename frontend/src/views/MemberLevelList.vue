<template>
  <div class="member-level-list">
    <el-card>
      <div class="card-header">
        <h2>会员等级管理</h2>
        <el-button type="primary" @click="showAddModal = true">添加等级</el-button>
      </div>

      <el-table :data="levels" border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="等级名称" />
        <el-table-column prop="code" label="等级编码" />
        <el-table-column prop="minPoints" label="最低积结算 />
        <el-table-column prop="maxPoints" label="最高积结算 />
        <el-table-column prop="discount" label="折扣" />
        <el-table-column prop="giftPoints" label="注册赠送积结算 />
        <el-table-column prop="privileges" label="特权" :show-overflow-tooltip="true" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'danger'">
              {{ scope.row.status === 'ACTIVE' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="180" fixed="right">
          <template #default="scope">
            <div class="table-actions">
              <el-button size="small" @click="editLevel(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" @click="deleteLevel(scope.row.id)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog :title="isEditing ? '编辑会员等级' : '添加会员等级'" :visible.sync="showAddModal" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="等级名称">
          <el-input v-model="form.name" required />
        </el-form-item>
        <el-form-item label="等级编码">
          <el-input v-model="form.code" required />
        </el-form-item>
        <el-form-item label="最低积>
          <el-input-number v-model="form.minPoints" :min="0" />
        </el-form-item>
        <el-form-item label="最高积>
          <el-input-number v-model="form.maxPoints" :min="0" />
          <span style="color:#999;">留空表示无上</span>
        </el-form-item>
        <el-form-item label="折扣">
          <el-input-number v-model="form.discount" :min="0.1" :max="1" :step="0.01" />
        </el-form-item>
        <el-form-item label="注册赠送积>
          <el-input-number v-model="form.giftPoints" :min="0" />
        </el-form-item>
        <el-form-item label="特权描述">
          <el-textarea v-model="form.privileges" rows="3" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="启用" value="ACTIVE" />
            <el-option label="禁用" value="INACTIVE" />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="showAddModal = false">取消</el-button>
        <el-button type="primary" @click="saveLevel">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { memberLevelsApi } from '../api/members'
import { ElMessage, ElMessageBox } from 'element-plus'

const levels = ref([])
const showAddModal = ref(false)
const isEditing = ref(false)
const form = ref({
  id: null,
  name: '',
  code: '',
  minPoints: 0,
  maxPoints: null,
  discount: 1,
  giftPoints: 0,
  privileges: '',
  sortOrder: 0,
  status: 'ACTIVE'
})

const loadLevels = async () => {
  try {
    const res = await memberLevelsApi.getAll()
    if (res.code === 200) {
      levels.value = res.data
    }
  } catch (error) {
    console.error('加载会员等级失败:', error)
  }
}

const resetForm = () => {
  form.value = {
    id: null,
    name: '',
    code: '',
    minPoints: 0,
    maxPoints: null,
    discount: 1,
    giftPoints: 0,
    privileges: '',
    sortOrder: 0,
    status: 'ACTIVE'
  }
}

const editLevel = (level) => {
  isEditing.value = true
  form.value = { ...level }
  showAddModal.value = true
}

const saveLevel = async () => {
  try {
    if (isEditing.value) {
      await memberLevelsApi.update(form.value.id, form.value)
    } else {
      await memberLevelsApi.create(form.value)
    }
    showAddModal.value = false
    resetForm()
    loadLevels()
  } catch (error) {
    console.error('保存失败:', error)
  }
}

const deleteLevel = async (id) => {
  ElMessageBox.confirm(
    '确定删除该会员等级吗？,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await memberLevelsApi.delete(id)
      ElMessage.success('删除成功')
      loadLevels()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

onMounted(() => {
  loadLevels()
})
</script>

<style scoped>
.member-level-list {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
</style>