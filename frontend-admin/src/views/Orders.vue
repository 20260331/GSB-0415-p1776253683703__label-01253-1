<template>
  <div class="page-container">
    <div class="page-header">
      <h2>订单管理</h2>
    </div>
    
    <!-- 搜索表单 -->
    <div class="search-form">
      <el-form :inline="true" :model="searchForm" class="search-form-inline">
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 160px;">
            <el-option label="待支付" :value="0" />
            <el-option label="待审核" :value="1" />
            <el-option label="租赁中" :value="2" />
            <el-option label="已归还" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 订单列表 -->
    <div class="table-container">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="userRealName" label="客户姓名" width="120" />
        <el-table-column prop="vehicleInfo" label="车辆信息" width="200" />
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column prop="rentalDays" label="租赁天数" width="100" align="center" />
        <el-table-column prop="totalAmount" label="总金额" width="120">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: 600;">¥{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 1"
              link
              type="success"
              size="small"
              @click="handleApprove(row)"
            >
              审核通过
            </el-button>
            <el-button
              v-if="row.status === 2"
              link
              type="success"
              size="small"
              @click="handleReturn(row)"
            >
              归还
            </el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1"
              link
              type="danger"
              size="small"
              @click="handleCancel(row)"
            >
              取消
            </el-button>
            <el-button link type="primary" size="small" @click="handleDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="fetchData"
        @size-change="fetchData"
        style="margin-top: 16px; justify-content: flex-end;"
      />
    </div>
    
    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailVisible" title="" width="560px" class="order-detail-dialog" :show-close="false">
      <template #header>
        <div class="detail-header">
          <div class="header-icon">
            <el-icon><Document /></el-icon>
          </div>
          <span class="header-title">订单详情</span>
          <button class="close-btn" @click="detailVisible = false">
            <el-icon><Close /></el-icon>
          </button>
        </div>
      </template>
      
      <div class="detail-content" v-if="currentOrder">
        <!-- 订单状态卡片 -->
        <div class="status-card" :class="getStatusClass(currentOrder.status)">
          <div class="status-icon">
            <el-icon v-if="currentOrder.status === 0"><Clock /></el-icon>
            <el-icon v-else-if="currentOrder.status === 1"><Bell /></el-icon>
            <el-icon v-else-if="currentOrder.status === 2"><Van /></el-icon>
            <el-icon v-else-if="currentOrder.status === 3"><CircleCheck /></el-icon>
            <el-icon v-else><CircleClose /></el-icon>
          </div>
          <div class="status-info">
            <span class="status-text">{{ getStatusText(currentOrder.status) }}</span>
            <span class="order-no">{{ currentOrder.orderNo }}</span>
          </div>
          <div class="status-amount">
            <span class="amount-label">订单金额</span>
            <span class="amount-value">¥{{ currentOrder.totalAmount }}</span>
          </div>
        </div>
        
        <!-- 客户信息 -->
        <div class="info-section">
          <div class="section-title">
            <el-icon><User /></el-icon>
            <span>客户信息</span>
          </div>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">客户姓名</span>
              <span class="value">{{ currentOrder.userRealName || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">联系方式</span>
              <span class="value">{{ currentOrder.username || '-' }}</span>
            </div>
          </div>
        </div>
        
        <!-- 车辆信息 -->
        <div class="info-section">
          <div class="section-title">
            <el-icon><Van /></el-icon>
            <span>车辆信息</span>
          </div>
          <div class="vehicle-card">
            <img :src="currentOrder.vehicleImage || 'https://via.placeholder.com/80x60?text=Car'" alt="车辆图片" />
            <div class="vehicle-info">
              <h4>{{ currentOrder.vehicleInfo || '-' }}</h4>
              <p>车牌号：{{ currentOrder.plateNumber || '-' }}</p>
            </div>
          </div>
        </div>
        
        <!-- 租赁信息 -->
        <div class="info-section">
          <div class="section-title">
            <el-icon><Calendar /></el-icon>
            <span>租赁信息</span>
          </div>
          <div class="rental-timeline">
            <div class="timeline-item start">
              <div class="timeline-dot"></div>
              <div class="timeline-content">
                <span class="time-label">取车时间</span>
                <span class="time-value">{{ formatDateTime(currentOrder.startTime) }}</span>
              </div>
            </div>
            <div class="timeline-line">
              <span class="duration">{{ currentOrder.rentalDays }} 天</span>
            </div>
            <div class="timeline-item end">
              <div class="timeline-dot"></div>
              <div class="timeline-content">
                <span class="time-label">还车时间</span>
                <span class="time-value">{{ formatDateTime(currentOrder.endTime) }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 备注信息 -->
        <div class="info-section" v-if="currentOrder.remark">
          <div class="section-title">
            <el-icon><ChatLineSquare /></el-icon>
            <span>备注信息</span>
          </div>
          <div class="remark-box">{{ currentOrder.remark }}</div>
        </div>
        
        <!-- 评价信息 -->
        <div class="info-section" v-if="currentOrder.status === 3">
          <div class="section-title">
            <el-icon><Star /></el-icon>
            <span>用户评价</span>
          </div>
          <div v-if="orderReview" class="review-card">
            <div class="review-rating">
              <el-rate v-model="orderReview.rating" disabled :colors="['#667eea', '#667eea', '#667eea']" />
              <span class="rating-text">{{ getRatingText(orderReview.rating) }}</span>
            </div>
            <p class="review-content" v-if="orderReview.content">{{ orderReview.content }}</p>
            <p class="review-content empty" v-else>用户未填写评价内容</p>
            <div class="review-time">评价时间：{{ formatDateTime(orderReview.createTime) }}</div>
          </div>
          <div v-else class="no-review">
            <el-icon><ChatLineSquare /></el-icon>
            <span>用户暂未评价</span>
          </div>
        </div>
        
        <!-- 下单时间 -->
        <div class="create-time">
          下单时间：{{ formatDateTime(currentOrder.createTime) }}
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getOrderList, cancelOrder, returnVehicle, approveOrder } from '@/api/order'
import { getReviewByOrderId } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, Close, Clock, Bell, Van, CircleCheck, CircleClose, User, Calendar, ChatLineSquare, Star } from '@element-plus/icons-vue'

const loading = ref(false)
const tableData = ref([])
const detailVisible = ref(false)
const currentOrder = ref(null)
const orderReview = ref(null)

const searchForm = reactive({
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'info', 2: 'primary', 3: 'success', 4: 'danger' }
  return map[status] || 'info'
}

const getStatusClass = (status) => {
  const map = { 0: 'pending', 1: 'audit', 2: 'renting', 3: 'completed', 4: 'cancelled' }
  return map[status] || 'pending'
}

const getStatusText = (status) => {
  const map = { 0: '待支付', 1: '待审核', 2: '租赁中', 3: '已归还', 4: '已取消' }
  return map[status] || '未知'
}

const getRatingText = (rating) => {
  const texts = ['', '很差', '较差', '一般', '满意', '非常满意']
  return texts[rating] || ''
}

const formatDateTime = (datetime) => {
  if (!datetime) return '-'
  if (typeof datetime === 'number') {
    const date = new Date(datetime)
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
  }
  return datetime
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    }
    const data = await getOrderList(params)
    tableData.value = data.records
    pagination.total = data.total
  } catch (error) {
    // 错误已在request拦截器中统一处理
    console.error('获取订单列表失败', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchData()
}

const handleReset = () => {
  searchForm.status = null
  handleSearch()
}

const handleReturn = (row) => {
  ElMessageBox.confirm('确认该车辆已归还？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await returnVehicle(row.id)
      ElMessage.success('归还成功')
      fetchData()
    } catch (error) {
      console.error('归还失败', error)
    }
  }).catch(() => {})
}

const handleApprove = (row) => {
  ElMessageBox.confirm('确认审核通过该订单？通过后用户可以取车。', '审核确认', {
    confirmButtonText: '通过',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await approveOrder(row.id)
      ElMessage.success('审核通过，订单已进入租赁中状态')
      fetchData()
    } catch (error) {
      console.error('审核失败', error)
    }
  }).catch(() => {})
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await cancelOrder(row.id)
      ElMessage.success('订单已取消')
      fetchData()
    } catch (error) {
      console.error('取消失败', error)
    }
  }).catch(() => {})
}

const handleDetail = async (row) => {
  currentOrder.value = row
  orderReview.value = null
  detailVisible.value = true
  
  // 如果是已完成订单，获取评价
  if (row.status === 3) {
    try {
      orderReview.value = await getReviewByOrderId(row.id)
    } catch (error) {
      // 没有评价，忽略错误
      orderReview.value = null
    }
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
$primary: #667eea;
$primary-dark: #764ba2;

.order-detail-dialog {
  :deep(.el-dialog) {
    border-radius: 16px;
    overflow: hidden;
    --el-dialog-padding-primary: 0 !important;
  }
  
  :deep(.el-dialog__header) {
    padding: 0 !important;
    margin: 0 !important;
  }
  
  :deep(.el-dialog__body) {
    padding: 0 !important;
  }
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
  color: #fff;
  
  .header-icon {
    width: 36px;
    height: 36px;
    background: rgba(255,255,255,0.2);
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 18px;
  }
  
  .header-title {
    flex: 1;
    font-size: 17px;
    font-weight: 600;
  }
  
  .close-btn {
    width: 32px;
    height: 32px;
    border: none;
    background: rgba(255,255,255,0.15);
    border-radius: 8px;
    color: #fff;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    
    &:hover {
      background: rgba(255,255,255,0.25);
    }
  }
}

.detail-content {
  padding: 20px;
  max-height: 70vh;
  overflow-y: auto;
}

.status-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 18px 20px;
  border-radius: 14px;
  margin-bottom: 20px;
  
  &.pending {
    background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
    .status-icon { background: rgba(245, 158, 11, 0.2); color: #d97706; }
    .status-text { color: #b45309; }
  }
  
  &.audit {
    background: linear-gradient(135deg, #e0e7ff 0%, #c7d2fe 100%);
    .status-icon { background: rgba(99, 102, 241, 0.2); color: #4f46e5; }
    .status-text { color: #4338ca; }
  }
  
  &.renting {
    background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
    .status-icon { background: rgba(59, 130, 246, 0.2); color: #2563eb; }
    .status-text { color: #1d4ed8; }
  }
  
  &.completed {
    background: linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%);
    .status-icon { background: rgba(16, 185, 129, 0.2); color: #059669; }
    .status-text { color: #047857; }
  }
  
  &.cancelled {
    background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
    .status-icon { background: rgba(239, 68, 68, 0.2); color: #dc2626; }
    .status-text { color: #b91c1c; }
  }
  
  .status-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24px;
    flex-shrink: 0;
  }
  
  .status-info {
    flex: 1;
    min-width: 0;
    
    .status-text {
      display: block;
      font-size: 18px;
      font-weight: 700;
      margin-bottom: 4px;
    }
    
    .order-no {
      font-size: 11px;
      color: #64748b;
      font-family: monospace;
      word-break: break-all;
    }
  }
  
  .status-amount {
    text-align: right;
    flex-shrink: 0;
    
    .amount-label {
      display: block;
      font-size: 12px;
      color: #64748b;
      margin-bottom: 4px;
    }
    
    .amount-value {
      font-size: 24px;
      font-weight: 700;
      color: #ef4444;
    }
  }
}

.info-section {
  margin-bottom: 20px;
  
  .section-title {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    font-weight: 600;
    color: #1f2937;
    margin-bottom: 12px;
    
    .el-icon {
      color: $primary;
    }
  }
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  
  .info-item {
    padding: 12px 16px;
    background: #f8fafc;
    border-radius: 10px;
    
    .label {
      display: block;
      font-size: 12px;
      color: #94a3b8;
      margin-bottom: 4px;
    }
    
    .value {
      font-size: 14px;
      font-weight: 500;
      color: #1f2937;
    }
  }
}

.vehicle-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px;
  background: #f8fafc;
  border-radius: 12px;
  
  img {
    width: 80px;
    height: 60px;
    object-fit: cover;
    border-radius: 8px;
  }
  
  .vehicle-info {
    h4 {
      font-size: 15px;
      font-weight: 600;
      color: #1f2937;
      margin-bottom: 4px;
    }
    
    p {
      font-size: 13px;
      color: #64748b;
    }
  }
}

.rental-timeline {
  display: flex;
  align-items: stretch;
  padding: 20px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 12px;
  
  .timeline-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;
    
    .timeline-dot {
      width: 16px;
      height: 16px;
      border-radius: 50%;
      background: $primary;
      margin-bottom: 12px;
      box-shadow: 0 0 0 4px rgba($primary, 0.2);
    }
    
    .timeline-content {
      .time-label {
        display: block;
        font-size: 13px;
        color: #64748b;
        margin-bottom: 6px;
        font-weight: 500;
      }
      
      .time-value {
        font-size: 14px;
        font-weight: 600;
        color: #1f2937;
      }
    }
    
    &.end .timeline-dot {
      background: #10b981;
      box-shadow: 0 0 0 4px rgba(#10b981, 0.2);
    }
  }
  
  .timeline-line {
    width: 120px;
    display: flex;
    align-items: center;
    justify-content: center;
    position: relative;
    margin: 8px 0;
    
    &::before {
      content: '';
      position: absolute;
      top: 50%;
      left: 0;
      right: 0;
      height: 3px;
      background: linear-gradient(90deg, $primary, #10b981);
      border-radius: 2px;
      transform: translateY(-50%);
    }
    
    .duration {
      position: relative;
      z-index: 1;
      padding: 6px 16px;
      background: #fff;
      border: 2px solid #e2e8f0;
      border-radius: 20px;
      font-size: 13px;
      font-weight: 700;
      color: $primary;
      white-space: nowrap;
    }
  }
}

.remark-box {
  padding: 14px 16px;
  background: #f8fafc;
  border-radius: 10px;
  font-size: 14px;
  color: #64748b;
  line-height: 1.6;
}

.review-card {
  padding: 16px;
  background: linear-gradient(135deg, #faf5ff 0%, #f0f9ff 100%);
  border-radius: 12px;
  
  .review-rating {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;
    
    .rating-text {
      font-size: 14px;
      font-weight: 500;
      color: $primary;
    }
  }
  
  .review-content {
    font-size: 14px;
    color: #374151;
    line-height: 1.6;
    margin-bottom: 12px;
    
    &.empty {
      color: #94a3b8;
      font-style: italic;
    }
  }
  
  .review-time {
    font-size: 12px;
    color: #94a3b8;
  }
}

.no-review {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 24px;
  background: #f8fafc;
  border-radius: 12px;
  color: #94a3b8;
  font-size: 14px;
  
  .el-icon {
    font-size: 20px;
  }
}

.create-time {
  text-align: center;
  font-size: 12px;
  color: #94a3b8;
  padding-top: 16px;
  border-top: 1px solid #f1f5f9;
}
</style>
