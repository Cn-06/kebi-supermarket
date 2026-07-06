<template>
  <div class="member-tag-list">
    <el-card>
      <div class="card-header">
        <h2>会员标签管理</h2>
        <el-button type="primary" @click="showAddModal = true">添加标签</el-button>
      </div>

      <el-table :data="tags" border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="标签名称" />
        <el-table-column prop="color" label="标签颜色" width="100">
          <template #default="scope">
            <div class="color-preview" :style="{ background: scope.row.color }"></div>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" :show-overflow-tooltip="true" />
        <el-table-column prop="memberCount" label="关联会员 width="100" />
        <el-table-column prop="status" label="状态>
          <template #default="scope">
            <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'danger'">
              {{ scope.row.status === 'ACTIVE' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="180" fixed="right">
          <template #default="scope">
            <div class="table-actions">
              <el-button size="small" @click="editTag(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" @click="deleteTag(scope.row.id)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog :title="isEditing ? '编辑会员标签' : '添加会员标签'" :visible.sync="showAddModal" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="标签名称">
          <el-input v-model="form.name" required />
        </el-form-item>
        <el-form-item label="标签颜色">
          <el-color-picker v-model="form.color" />
        </el-form-item>
        <el-form-item label="描述">
          <el-textarea v-model="form.description" rows="3" />
        </el-form-item>
        <el-form-item label="状态>
          <el-select v-model="form.status">
            <el-option label="启用" value="ACTIVE" />
            <el-option label="禁用" value="INACTIVE" />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="showAddModal = false">取消</el-button>
        <el-button type="primary" @click="saveTag">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { memberTagsApi } from '../api/members'
import { ElMessage, ElMessageBox } from 'element-plus'

const tags = ref([])
const showAddModal = ref(false)
const isEditing = ref(false)
const form = ref({
  id: null,
  name: '',
  color: '#1890ff',
  description: '',
  memberCount: 0,
  status: 'ACTIVE'
})

const loadTags = async () => {
  try {
    const res = await memberTagsApi.getAll()
    if (res.code === 200) {
      tags.value = res.data
    }
  } catch (error) {
    console.error('加载会员标签失败:', error)
  }
}

const resetForm = () => {
  form.value = {
    id: null,
    name: '',
    color: '#1890ff',
    description: '',
    memberCount: 0,
    status: 'ACTIVE'
  }
}

const editTag = (tag) => {
  isEditing.value = true
  form.value = { ...tag }
  showAddModal.value = true
}

const saveTag = async () => {
  try {
    if (isEditing.value) {
      await memberTagsApi.update(form.value.id, form.value)
    } else {
      await memberTagsApi.create(form.value)
    }
    showAddModal.value = false
    resetForm()
    loadTags()
  } catch (error) {
    console.error('保存失败:', error)
  }
}

const deleteTag = async (id) => {
  ElMessageBox.confirm(
    '确定删除该会员标签吗？,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await memberTagsApi.delete(id)
      ElMessage.success('删除成功')
      loadTags()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

onMounted(() => {
  loadTags()
})
</script>

<style scoped>
.member-tag-list {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.color-preview {
  width: 30px;
  height: 20px;
  border-radius: 4px;
}
</style>