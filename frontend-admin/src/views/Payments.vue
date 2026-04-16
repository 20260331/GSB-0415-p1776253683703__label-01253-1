<template>
  <div class="page-container">
    <div class="page-header">
      <h2>支付中心</h2>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card primary">
        <div class="stat-icon"><el-icon>
            <Money />
          </el-icon></div>
        <div class="stat-info">
          <span class="stat-value">¥{{ stats.totalAmount || '0.00' }}</span>
          <span class="stat-label">总收入</span>
        </div>
      </div>
      <div class="stat-card success">
        <div class="stat-icon"><el-icon>
            <CircleCheck />
          </el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.paidCount || 0 }}</span>
          <span class="stat-label">已支付</span>
        </div>
      </div>
      <div class="stat-card warning">
        <div class="stat-icon"><el-icon>
            <Clock />
          </el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.pendingCount || 0 }}</span>
          <span class="stat-label">待支付</span>
        </div>
      </div>
      <div class="stat-card danger">
        <div class="stat-icon"><el-icon>
            <RefreshLeft />
          </el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.refundCount || 0 }}</span>
          <span class="stat-label">已退款</span>
        </div>
      </div>
    </div>

    <!-- 搜索表单 -->
    <div class="search-form">
      <el-form :inline="true" :model="searchForm" class="search-form-inline">
        <el-form-item label="支付状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 140px;">
            <el-option label="待支付" :value="0" />
            <el-option label="已支付" :value="1" />
            <el-option label="已退款" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="searchForm.paymentMethod" placeholder="全部方式" clearable style="width: 140px;">
            <el-option label="微信支付" :value="1" />
            <el-option label="支付宝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 支付记录列表 -->
    <div class="table-container">
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%;">
        <el-table-column prop="paymentNo" label="支付单号" min-width="180" />
        <el-table-column prop="orderNo" label="订单号" min-width="180" />
        <el-table-column prop="amount" label="金额" min-width="100">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: 600;">¥{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paymentMethod" label="支付方式" min-width="100">
          <template #default="{ row }">
            <el-tag :type="row.paymentMethod === 1 ? 'success' : 'primary'" size="small">
              {{ row.paymentMethod === 1 ? '微信支付' : '支付宝' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" min-width="80">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="paymentTime" label="支付时间" min-width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.paymentTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
      </el-table>

      <el-pagination v-model:current-page="pagination.current" v-model:page-size="pagination.size"
        :total="pagination.total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next, jumper"
        @current-change="fetchData" @size-change="fetchData" style="margin-top: 16px; justify-content: flex-end;" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getPaymentList, getPaymentStats } from '@/api/payment'
import { Money, CircleCheck, Clock, RefreshLeft } from '@element-plus/icons-vue'

const loading = ref(false)
const tableData = ref([])
const stats = ref({})

const searchForm = reactive({
  status: null,
  paymentMethod: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'info' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 0: '待支付', 1: '已支付', 2: '已退款' }
  return map[status] || '未知'
}

const formatDateTime = (timestamp) => {
  if (!timestamp) return '-'
  const date = new Date(timestamp)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    }
    const data = await getPaymentList(params)
    tableData.value = data.records
    pagination.total = data.total
  } catch (error) {
    console.error('获取支付列表失败', error)
  } finally {
    loading.value = false
  }
}

const fetchStats = async () => {
  try {
    stats.value = await getPaymentStats()
  } catch (error) {
    console.error('获取统计失败', error)
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchData()
}

const handleReset = () => {
  searchForm.status = null
  searchForm.paymentMethod = null
  handleSearch()
}

onMounted(() => {
  fetchData()
  fetchStats()
})
</script>

<style scoped lang="scss">
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  border-radius: 12px;
  color: #fff;

  .stat-icon {
    width: 50px;
    height: 50px;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24px;
  }

  .stat-info {
    .stat-value {
      display: block;
      font-size: 24px;
      font-weight: 700;
      margin-bottom: 4px;
    }

    .stat-label {
      font-size: 13px;
      opacity: 0.9;
    }
  }

  &.primary {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }

  &.success {
    background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  }

  &.warning {
    background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  }

  &.danger {
    background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  }
}

@media (max-width: 1200px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-row {
    grid-template-columns: 1fr;
  }
}
</style>
