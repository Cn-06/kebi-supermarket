<template>
  <div class="promotion-list">
    <el-card>
      <div class="card-header">
        <h2>促销活动管理</h2>
        <el-button type="primary" @click="showAddModal = true">添加活动</el-button>
      </div>

      <el-table :data="promotions" border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="活动名称" />
        <el-table-column prop="type" label="活动类型">
          <template #default="scope">
            <el-tag :type="getTypeTagType(scope.row.type)">
              {{ getTypeName(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="discountValue" label="折扣/金额" />
        <el-table-column prop="minAmount" label="最低消费" />
        <el-table-column prop="startTime" label="开始时间" />
        <el-table-column prop="endTime" label="结束时间" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">
              {{ getStatusName(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="220" fixed="right">
          <template #default="scope">
            <div class="table-actions">
              <el-button size="small" @click="editPromotion(scope.row)">编辑</el-button>
              <el-button size="small" @click="toggleStatus(scope.row)">
                {{ scope.row.status === 'ACTIVE' ? '暂停' : '启用' }}
              </el-button>
              <el-button size="small" type="danger" @click="deletePromotion(scope.row.id)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog :title="isEditing ? '编辑促销活动' : '添加促销活动'" v-model="showAddModal" width="700px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="活动名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="活动类型">
          <el-select v-model="form.type" @change="onTypeChange">
            <el-option label="折扣优惠" value="DISCOUNT" />
            <el-option label="满减活动" value="FULL_REDUCTION" />
            <el-option label="赠品活动" value="GIFT" />
            <el-option label="积分翻倍" value="POINT_MULTIPLIER" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.type === 'DISCOUNT'" label="折扣比例">
          <el-input-number v-model="form.discountValue" :min="0.1" :max="0.99" :step="0.01" />
          <span style="color:#999; margin-left:10px;">例如: 0.8 表示8折</span>
        </el-form-item>
        <el-form-item v-if="form.type === 'FULL_REDUCTION'" label="满减金额">
          <el-input-number v-model="form.minAmount" :min="0" />
          <span style="color:#999; margin-left:10px;">最低消费金额</span>
          <el-input-number v-model="form.discountValue" :min="0" style="margin-left:10px;" />
          <span style="color:#999; margin-left:10px;">减免金额</span>
        </el-form-item>
        <el-form-item v-if="form.type === 'GIFT'" label="赠品商品">
          <el-select v-model="form.giftProductId">
            <el-option v-for="product in products" :key="product.id" :label="product.name" :value="product.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.type === 'GIFT'" label="赠品数量">
          <el-input-number v-model="form.giftQuantity" :min="1" />
        </el-form-item>
        <el-form-item v-if="form.type === 'POINT_MULTIPLIER'" label="积分倍数">
          <el-input-number v-model="form.pointMultiplier" :min="2" :max="10" />
          <span style="color:#999; margin-left:10px;">倍积分</span>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="form.startTime" type="datetime" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="form.endTime" type="datetime" />
        </el-form-item>
        <el-form-item label="活动描述">
          <el-input v-model="form.remark" type="textarea" rows="3" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="启用" value="ACTIVE" />
            <el-option label="暂停" value="INACTIVE" />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="showAddModal = false">取消</el-button>
        <el-button type="primary" @click="savePromotion">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { promotionsApi } from '../api/promotions'
import { getProducts } from '../api/products'
import { ElMessage, ElMessageBox } from 'element-plus'

const promotions = ref([])
const products = ref([])
const showAddModal = ref(false)
const isEditing = ref(false)
const searchKeyword = ref('')
const searchStatus = ref('')
const form = ref({
  id: null,
  name: '',
  type: 'DISCOUNT',
  discountValue: null,
  minAmount: null,
  giftProductId: null,
  giftQuantity: 1,
  pointMultiplier: 2,
  startTime: null,
  endTime: null,
  remark: '',
  status: 'ACTIVE'
})

const getTypeName = (type) => {
  const types = {
    DISCOUNT: '折扣优惠',
    FULL_REDUCTION: '满减活动',
    GIFT: '赠品活动',
    POINT_MULTIPLIER: '积分翻倍'
  }
  return types[type] || type
}

const getTypeTagType = (type) => {
  const types = {
    DISCOUNT: 'primary',
    FULL_REDUCTION: 'success',
    GIFT: 'warning',
    POINT_MULTIPLIER: 'info'
  }
  return types[type] || 'info'
}

const getStatusName = (status) => {
  const types = {
    ACTIVE: '进行中',
    INACTIVE: '已暂停',
    EXPIRED: '已过期'
  }
  return types[status] || status
}

const getStatusTagType = (status) => {
  const types = {
    ACTIVE: 'success',
    INACTIVE: 'warning',
    EXPIRED: 'danger'
  }
  return types[status] || 'info'
}

const loadPromotions = async () => {
  try {
    const params = {
      keyword: searchKeyword.value,
      status: searchStatus.value || undefined
    }
    const res = await promotionsApi.getAll(params)
    if (res.code === 200) {
      promotions.value = res.data.data || res.data
    }
  } catch (error) {
    console.error('加载促销活动失败:', error)
  }
}

const resetSearch = () => {
  searchKeyword.value = ''
  searchStatus.value = ''
  loadPromotions()
}

const querySearch = async (queryString, cb) => {
  if (!queryString) {
    cb([])
    return
  }
  const params = {
    keyword: queryString
  }
  const res = await promotionsApi.getAll(params)
  if (res.code === 200) {
    const promotionList = res.data.data || res.data
    const suggestions = promotionList.map(promo => ({
      value: promo.name,
      label: `${promo.name} - ${getTypeName(promo.type)}`
    }))
    cb(suggestions)
  } else {
    cb([])
  }
}

const handleSelect = () => {
  loadPromotions()
}

watch(searchKeyword, (newVal, oldVal) => {
  if (!newVal && oldVal) {
    loadPromotions()
  }
})

const loadProducts = async () => {
  try {
    const res = await getProducts()
    if (res.code === 200) {
      products.value = res.data
    }
  } catch (error) {
    console.error('加载商品失败:', error)
  }
}

const resetForm = () => {
  form.value = {
    id: null,
    name: '',
    type: 'DISCOUNT',
    discountValue: null,
    minAmount: null,
    giftProductId: null,
    giftQuantity: 1,
    pointMultiplier: 2,
    startTime: null,
    endTime: null,
    remark: '',
    status: 'ACTIVE'
  }
}

const onTypeChange = () => {
  form.value.discountValue = null
  form.value.minAmount = null
  form.value.giftProductId = null
  form.value.giftQuantity = 1
  form.value.pointMultiplier = 2
}

const editPromotion = (promotion) => {
  isEditing.value = true
  form.value = { ...promotion }
  showAddModal.value = true
}

const savePromotion = async () => {
  try {
    if (isEditing.value) {
      await promotionsApi.update(form.value.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await promotionsApi.create(form.value)
      ElMessage.success('添加成功')
    }
    showAddModal.value = false
    resetForm()
    loadPromotions()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('操作失败')
  }
}

const toggleStatus = async (promotion) => {
  const newStatus = promotion.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'
  try {
    await promotionsApi.updateStatus(promotion.id, newStatus)
    promotion.status = newStatus
    ElMessage.success('状态已更新')
  } catch (error) {
    console.error('更新状态失败', error)
    ElMessage.error('操作失败')
  }
}

const deletePromotion = async (id) => {
  ElMessageBox.confirm(
    '确定删除该促销活动吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await promotionsApi.delete(id)
      ElMessage.success('删除成功')
      loadPromotions()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

onMounted(() => {
  loadPromotions()
  loadProducts()
})
</script>

<style scoped>
.promotion-list {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-select {
  width: 150px;
}
</style>