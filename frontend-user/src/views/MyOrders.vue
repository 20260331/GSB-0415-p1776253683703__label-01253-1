<template>
  <div class="orders-page">
    <!-- Page Header -->
    <section class="page-header">
      <div class="header-bg">
        <div class="bg-pattern"></div>
        <div class="bg-shapes">
          <div class="shape shape-1"></div>
          <div class="shape shape-2"></div>
        </div>
      </div>
      <div class="header-content">
        <div class="header-icon">
          <el-icon>
            <List />
          </el-icon>
        </div>
        <h1 class="header-title">我的订单</h1>
        <p class="header-desc">查看和管理您的租车订单</p>
        <div class="header-stats">
          <div class="stat-item">
            <span class="stat-value">{{ statsTotal }}</span>
            <span class="stat-label">全部订单</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-value">{{ pendingCount }}</span>
            <span class="stat-label">待处理</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-value">{{ completedCount }}</span>
            <span class="stat-label">已完成</span>
          </div>
        </div>
      </div>
      <div class="header-wave">
        <svg viewBox="0 0 1440 120" preserveAspectRatio="none">
          <path d="M0,64 C288,120 576,0 864,64 C1152,128 1440,32 1440,32 L1440,120 L0,120 Z" fill="#f8fafc" />
        </svg>
      </div>
    </section>

    <!-- Main Content -->
    <section class="main-content">
      <div class="container">
        <!-- Status Tabs -->
        <div class="status-tabs">
          <div class="tab-item" :class="{ active: currentStatus === null }" @click="filterByStatus(null)">
            <el-icon>
              <Grid />
            </el-icon>
            <span class="tab-label">全部</span>
            <span class="tab-count" v-if="total > 0">{{ total }}</span>
          </div>
          <div class="tab-item" :class="{ active: currentStatus === 0 }" @click="filterByStatus(0)">
            <el-icon>
              <Clock />
            </el-icon>
            <span class="tab-label">待支付</span>
          </div>
          <div class="tab-item" :class="{ active: currentStatus === 1 }" @click="filterByStatus(1)">
            <el-icon>
              <Bell />
            </el-icon>
            <span class="tab-label">待审核</span>
          </div>
          <div class="tab-item" :class="{ active: currentStatus === 2 }" @click="filterByStatus(2)">
            <el-icon>
              <Van />
            </el-icon>
            <span class="tab-label">租赁中</span>
          </div>
          <div class="tab-item" :class="{ active: currentStatus === 3 }" @click="filterByStatus(3)">
            <el-icon>
              <CircleCheck />
            </el-icon>
            <span class="tab-label">已完成</span>
          </div>
        </div>

        <!-- Orders List -->
        <div class="orders-list" v-loading="loading">
          <!-- Empty State -->
          <div class="empty-state" v-if="!loading && orders.length === 0">
            <div class="empty-icon">
              <el-icon>
                <Document />
              </el-icon>
            </div>
            <h3 class="empty-title">暂无订单</h3>
            <p class="empty-desc">您还没有任何租车订单，快去挑选心仪的车辆吧</p>
            <el-button type="primary" round @click="$router.push('/vehicles')">
              <el-icon>
                <Van />
              </el-icon>
              去租车
            </el-button>
          </div>

          <div class="order-card" v-for="order in orders" :key="order.id">
            <div class="card-header">
              <div class="order-info">
                <span class="order-no">{{ order.orderNo }}</span>
                <span class="order-time">{{ formatDate(order.createTime) }}</span>
              </div>
              <div class="order-status" :class="getStatusClass(order.status)">
                <span class="status-dot"></span>
                <span class="status-text">{{ getStatusText(order.status) }}</span>
              </div>
            </div>

            <div class="card-body">
              <div class="vehicle-image">
                <img :src="order.vehicleImage || 'https://via.placeholder.com/120x80?text=Car'"
                  :alt="order.vehicleInfo" />
              </div>
              <div class="vehicle-details">
                <h3 class="vehicle-name">{{ order.vehicleInfo || '车辆信息' }}</h3>
                <div class="rental-info">
                  <div class="info-item">
                    <el-icon>
                      <Calendar />
                    </el-icon>
                    <span>{{ formatDate(order.startTime) }} - {{ formatDate(order.endTime) }}</span>
                  </div>
                  <div class="info-item">
                    <el-icon>
                      <Clock />
                    </el-icon>
                    <span>共 {{ order.rentalDays }} 天</span>
                  </div>
                </div>
              </div>
              <div class="order-amount">
                <span class="amount-label">订单金额</span>
                <span class="amount-value">
                  <span class="currency">¥</span>{{ order.totalAmount }}
                </span>
              </div>
            </div>

            <div class="card-footer" v-if="order.status === 0">
              <el-button type="primary" round @click="handlePay(order)">
                <el-icon>
                  <CreditCard />
                </el-icon>
                立即支付
              </el-button>
              <el-button round @click="handleCancel(order)">取消订单</el-button>
            </div>
            <div class="card-footer" v-else-if="order.status === 3">
              <el-button v-if="!order.reviewed" type="primary" round @click="handleReview(order)">
                <el-icon>
                  <Star />
                </el-icon>
                评价订单
              </el-button>
              <el-tag v-else type="success" round>已评价</el-tag>
            </div>
          </div>
        </div>

        <!-- Pagination -->
        <div class="pagination-wrapper" v-if="total > size">
          <el-pagination v-model:current-page="current" v-model:page-size="size" :total="total"
            layout="prev, pager, next" @current-change="fetchData" />
        </div>
      </div>
    </section>

    <!-- Pay Dialog -->
    <PaymentDialog v-model="showPayDialog" :order="currentOrder" @success="handlePaySuccess" />

    <!-- Review Dialog -->
    <el-dialog v-model="showReviewDialog" title="" width="420px" class="review-dialog" :show-close="false">
      <template #header>
        <div class="review-header">
          <div class="header-icon">
            <el-icon>
              <Star />
            </el-icon>
          </div>
          <span class="header-title">评价订单</span>
          <button class="close-btn" @click="showReviewDialog = false">
            <el-icon>
              <Close />
            </el-icon>
          </button>
        </div>
      </template>

      <div class="review-content">
        <!-- 车辆信息 -->
        <div class="review-vehicle-card">
          <div class="vehicle-image">
            <img :src="currentOrder?.vehicleImage || 'https://via.placeholder.com/60x40?text=Car'"
              :alt="currentOrder?.vehicleInfo" />
          </div>
          <div class="vehicle-info">
            <h4>{{ currentOrder?.vehicleInfo }}</h4>
            <p>订单号：{{ currentOrder?.orderNo }}</p>
          </div>
        </div>

        <!-- 评分区域 -->
        <div class="rating-section">
          <div class="rating-label">服务评分</div>
          <div class="rating-stars">
            <el-rate v-model="reviewForm.rating" :colors="['#667eea', '#667eea', '#667eea']" :void-color="'#e2e8f0'"
              size="large" />
            <span class="rating-text">{{ ratingText }}</span>
          </div>
        </div>

        <!-- 评价内容 -->
        <div class="content-section">
          <div class="content-label">评价内容</div>
          <el-input v-model="reviewForm.content" type="textarea" :rows="4" placeholder="分享您的租车体验，帮助其他用户做出选择..."
            maxlength="500" show-word-limit resize="none" />
        </div>

        <!-- 快捷标签 -->
        <div class="quick-tags">
          <span class="tag" v-for="tag in quickTags" :key="tag" :class="{ active: reviewForm.content.includes(tag) }"
            @click="addTag(tag)">{{ tag }}</span>
        </div>
      </div>

      <template #footer>
        <div class="review-footer">
          <el-button class="btn-cancel" @click="showReviewDialog = false">取消</el-button>
          <el-button type="primary" class="btn-submit" @click="submitReview" :loading="submittingReview">
            <el-icon>
              <Check />
            </el-icon>
            提交评价
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { getOrderList, cancelOrder } from '@/api/order'
import { addReview, checkReviewed } from '@/api/review'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'
import { List, Calendar, Clock, CreditCard, ChatDotRound, Wallet, Grid, Van, CircleCheck, Document, Star, Close, Check, Bell } from '@element-plus/icons-vue'
import PaymentDialog from '@/components/PaymentDialog.vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const orders = ref([])
const current = ref(1)
const size = ref(10)
const total = ref(0)
const currentStatus = ref(null)
const showPayDialog = ref(false)
const showReviewDialog = ref(false)
const currentOrder = ref(null)
const submittingReview = ref(false)

// 各状态订单数量（独立统计，不受筛选影响）
const statsTotal = ref(0)
const statsPending = ref(0)
const statsCompleted = ref(0)

const reviewForm = reactive({
  rating: 5,
  content: ''
})

// 快捷评价标签
const quickTags = ['车况良好', '服务周到', '取还方便', '价格实惠', '车内整洁', '准时交付']

// 评分文字
const ratingText = computed(() => {
  const texts = ['', '很差', '较差', '一般', '满意', '非常满意']
  return texts[reviewForm.rating] || ''
})

// 添加快捷标签
const addTag = (tag) => {
  if (reviewForm.content.includes(tag)) {
    reviewForm.content = reviewForm.content.replace(tag, '').replace(/\s+/g, ' ').trim()
  } else {
    reviewForm.content = reviewForm.content ? `${reviewForm.content} ${tag}` : tag
  }
}

// 获取统计数据
const fetchStats = async () => {
  try {
    // 获取全部订单数
    const allData = await getOrderList({ current: 1, size: 1 })
    statsTotal.value = allData.total || 0

    // 获取待处理（待支付+租赁中）
    const pendingData = await getOrderList({ current: 1, size: 1, status: 0 })
    const rentingData = await getOrderList({ current: 1, size: 1, status: 2 })
    statsPending.value = (pendingData.total || 0) + (rentingData.total || 0)

    // 获取已完成
    const completedData = await getOrderList({ current: 1, size: 1, status: 3 })
    statsCompleted.value = completedData.total || 0
  } catch (error) {
    console.error('获取统计数据失败', error)
  }
}

// 计算待处理和已完成订单数（使用独立统计数据）
const pendingCount = computed(() => statsPending.value)
const completedCount = computed(() => statsCompleted.value)

const getStatusClass = (status) => {
  const map = { 0: 'pending', 1: 'audit', 2: 'renting', 3: 'completed', 4: 'cancelled' }
  return map[status] || 'pending'
}

const getStatusText = (status) => {
  const map = { 0: '待支付', 1: '待审核', 2: '租赁中', 3: '已完成', 4: '已取消' }
  return map[status] || '未知'
}

const formatDate = (timestamp) => {
  if (!timestamp) return '-'
  const date = new Date(timestamp)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = { current: current.value, size: size.value }
    if (currentStatus.value !== null) params.status = currentStatus.value
    const data = await getOrderList(params)
    orders.value = data.records || []
    total.value = data.total || 0

    // 检查已完成订单是否已评价
    for (const order of orders.value) {
      if (order.status === 3) {
        try {
          order.reviewed = await checkReviewed(order.id)
        } catch {
          order.reviewed = false
        }
      }
    }
  } catch (error) {
    console.error('获取订单列表失败', error)
  } finally {
    loading.value = false
  }
}

const filterByStatus = (status) => {
  currentStatus.value = status
  current.value = 1
  fetchData()
}

const handlePay = (order) => {
  currentOrder.value = order
  showPayDialog.value = true
}

const handlePaySuccess = () => {
  fetchStats()
  fetchData()
}

const handleCancel = (order) => {
  ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const loadingInstance = ElLoading.service({
      lock: true,
      text: '正在取消订单...',
      background: 'rgba(255, 255, 255, 0.9)'
    })

    const minLoadingTime = new Promise(resolve => setTimeout(resolve, 1500))

    try {
      await Promise.all([cancelOrder(order.id), minLoadingTime])
      loadingInstance.close()
      ElMessage.success('订单已取消')
      fetchStats()
      fetchData()
    } catch (error) {
      await minLoadingTime
      loadingInstance.close()
      console.error('取消失败', error)
    }
  }).catch(() => { })
}

const handleReview = (order) => {
  currentOrder.value = order
  reviewForm.rating = 5
  reviewForm.content = ''
  showReviewDialog.value = true
}

const submitReview = async () => {
  if (!reviewForm.rating) {
    ElMessage.warning('请选择评分')
    return
  }

  submittingReview.value = true
  try {
    await addReview({
      orderId: currentOrder.value.id,
      rating: reviewForm.rating,
      content: reviewForm.content
    })
    ElMessage.success('评价成功')
    showReviewDialog.value = false
    fetchData()
  } catch (error) {
    console.error('评价失败', error)
  } finally {
    submittingReview.value = false
  }
}

onMounted(() => {
  // 检查是否登录
  if (!userStore.isLogin) {
    router.push('/login')
    return
  }
  fetchStats()
  fetchData()
})
</script>

<style scoped lang="scss">
$primary: #667eea;
$primary-dark: #764ba2;
$text-primary: #1a1a2e;
$text-secondary: #64748b;
$bg-light: #f8fafc;
$white: #ffffff;

@keyframes float {

  0%,
  100% {
    transform: translateY(0) rotate(0deg);
  }

  50% {
    transform: translateY(-15px) rotate(3deg);
  }
}

@keyframes pulse {

  0%,
  100% {
    opacity: 1;
  }

  50% {
    opacity: 0.5;
  }
}

.orders-page {
  min-height: 100vh;
  background: $bg-light;

  // Page Header
  .page-header {
    position: relative;
    padding: 60px 0 80px;
    overflow: hidden;

    .header-bg {
      position: absolute;
      inset: 0;
      background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);

      .bg-pattern {
        position: absolute;
        inset: 0;
        background-image: radial-gradient(circle at 1px 1px, rgba(255, 255, 255, 0.1) 1px, transparent 0);
        background-size: 32px 32px;
      }

      .bg-shapes {
        position: absolute;
        inset: 0;

        .shape {
          position: absolute;
          border-radius: 50%;
          background: rgba(255, 255, 255, 0.08);

          &.shape-1 {
            width: 200px;
            height: 200px;
            top: -50px;
            right: 10%;
            animation: float 12s ease-in-out infinite;
          }

          &.shape-2 {
            width: 120px;
            height: 120px;
            bottom: 20%;
            left: 5%;
            animation: float 10s ease-in-out infinite reverse;
          }
        }
      }
    }

    .header-content {
      position: relative;
      z-index: 1;
      text-align: center;
      color: $white;
      max-width: 600px;
      margin: 0 auto;
      padding: 0 24px;

      .header-icon {
        width: 80px;
        height: 80px;
        margin: 0 auto 24px;
        background: rgba(255, 255, 255, 0.15);
        border-radius: 24px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 36px;
        backdrop-filter: blur(10px);
        border: 2px solid rgba(255, 255, 255, 0.2);
      }

      .header-title {
        font-size: 40px;
        font-weight: 700;
        margin-bottom: 12px;
        letter-spacing: 2px;
      }

      .header-desc {
        font-size: 16px;
        opacity: 0.9;
        margin-bottom: 32px;
      }

      .header-stats {
        display: flex;
        justify-content: center;
        align-items: center;
        gap: 32px;
        padding: 24px 40px;
        background: rgba(255, 255, 255, 0.1);
        backdrop-filter: blur(10px);
        border-radius: 16px;
        border: 1px solid rgba(255, 255, 255, 0.15);

        .stat-item {
          text-align: center;

          .stat-value {
            display: block;
            font-size: 32px;
            font-weight: 700;
            line-height: 1;
            margin-bottom: 8px;
          }

          .stat-label {
            font-size: 14px;
            opacity: 0.85;
          }
        }

        .stat-divider {
          width: 1px;
          height: 40px;
          background: rgba(255, 255, 255, 0.2);
        }
      }
    }

    .header-wave {
      position: absolute;
      bottom: -1px;
      left: 0;
      right: 0;
      z-index: 1;

      svg {
        display: block;
        width: 100%;
        height: 60px;
      }
    }
  }

  // Main Content
  .main-content {
    padding: 0 0 80px;
    margin-top: -20px;
    position: relative;
    z-index: 2;

    .container {
      max-width: 900px;
      margin: 0 auto;
      padding: 0 24px;
    }
  }

  // Status Tabs
  .status-tabs {
    display: flex;
    gap: 12px;
    padding: 16px;
    background: $white;
    border-radius: 20px;
    margin-bottom: 24px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);

    .tab-item {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      padding: 16px 20px;
      text-align: center;
      border-radius: 14px;
      cursor: pointer;
      transition: all 0.3s ease;
      background: $bg-light;

      .el-icon {
        font-size: 18px;
      }

      &:hover {
        background: rgba($primary, 0.08);
        color: $primary;
      }

      &.active {
        background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
        color: $white;
        box-shadow: 0 4px 15px rgba($primary, 0.4);

        .tab-count {
          background: rgba(255, 255, 255, 0.25);
          color: $white;
        }
      }

      .tab-label {
        font-size: 15px;
        font-weight: 600;
      }

      .tab-count {
        padding: 2px 10px;
        background: rgba($primary, 0.15);
        color: $primary;
        border-radius: 20px;
        font-size: 12px;
        font-weight: 700;
      }
    }
  }

  // Empty State
  .empty-state {
    text-align: center;
    padding: 80px 40px;
    background: $white;
    border-radius: 20px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);

    .empty-icon {
      width: 100px;
      height: 100px;
      margin: 0 auto 24px;
      background: linear-gradient(135deg, rgba($primary, 0.1) 0%, rgba($primary-dark, 0.1) 100%);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;

      .el-icon {
        font-size: 48px;
        color: $primary;
      }
    }

    .empty-title {
      font-size: 22px;
      font-weight: 600;
      color: $text-primary;
      margin-bottom: 12px;
    }

    .empty-desc {
      font-size: 15px;
      color: $text-secondary;
      margin-bottom: 28px;
      line-height: 1.6;
    }

    .el-button {
      padding: 0 32px;
      height: 48px;
      font-size: 15px;
      font-weight: 600;
    }
  }

  // Orders List
  .orders-list {
    min-height: 300px;
  }

  .order-card {
    background: $white;
    border-radius: 20px;
    margin-bottom: 20px;
    overflow: hidden;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
    transition: all 0.3s ease;

    &:hover {
      box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
      transform: translateY(-4px);
    }

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 18px 24px;
      background: linear-gradient(135deg, #fafbfc 0%, #f5f7fa 100%);
      border-bottom: 1px solid #f0f2f5;

      .order-info {
        display: flex;
        align-items: center;
        gap: 16px;

        .order-no {
          font-size: 15px;
          font-weight: 600;
          color: $text-primary;
          font-family: 'Monaco', 'Menlo', monospace;
        }

        .order-time {
          font-size: 13px;
          color: $text-secondary;
        }
      }

      .order-status {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 8px 16px;
        border-radius: 24px;
        font-size: 13px;
        font-weight: 600;

        .status-dot {
          width: 8px;
          height: 8px;
          border-radius: 50%;
        }

        &.pending {
          background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
          color: #b45309;

          .status-dot {
            background: #f59e0b;
          }
        }

        &.audit {
          background: linear-gradient(135deg, #e0e7ff 0%, #c7d2fe 100%);
          color: #4338ca;

          .status-dot {
            background: #6366f1;
            animation: pulse 2s infinite;
          }
        }

        &.paid {
          background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
          color: #1d4ed8;

          .status-dot {
            background: #3b82f6;
          }
        }

        &.renting {
          background: linear-gradient(135deg, #e0e7ff 0%, #c7d2fe 100%);
          color: #4338ca;

          .status-dot {
            background: $primary;
            animation: pulse 2s infinite;
          }
        }

        &.completed {
          background: linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%);
          color: #047857;

          .status-dot {
            background: #10b981;
          }
        }

        &.cancelled {
          background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
          color: #b91c1c;

          .status-dot {
            background: #ef4444;
          }
        }
      }
    }

    .card-body {
      display: flex;
      align-items: center;
      gap: 24px;
      padding: 24px;

      .vehicle-image {
        width: 150px;
        height: 100px;
        border-radius: 14px;
        overflow: hidden;
        background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);
        flex-shrink: 0;

        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
          transition: transform 0.3s ease;
        }
      }

      &:hover .vehicle-image img {
        transform: scale(1.05);
      }

      .vehicle-details {
        flex: 1;

        .vehicle-name {
          font-size: 20px;
          font-weight: 700;
          color: $text-primary;
          margin-bottom: 14px;
        }

        .rental-info {
          display: flex;
          gap: 24px;

          .info-item {
            display: flex;
            align-items: center;
            gap: 8px;
            font-size: 14px;
            color: $text-secondary;
            padding: 8px 14px;
            background: $bg-light;
            border-radius: 10px;

            .el-icon {
              font-size: 16px;
              color: $primary;
            }
          }
        }
      }

      .order-amount {
        text-align: right;
        padding: 16px 20px;
        background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);
        border-radius: 14px;

        .amount-label {
          display: block;
          font-size: 13px;
          color: $text-secondary;
          margin-bottom: 6px;
        }

        .amount-value {
          font-size: 32px;
          font-weight: 800;
          color: #dc2626;

          .currency {
            font-size: 18px;
            font-weight: 600;
          }
        }
      }
    }

    .card-footer {
      display: flex;
      justify-content: flex-end;
      gap: 12px;
      padding: 18px 24px;
      background: linear-gradient(135deg, #fafbfc 0%, #f5f7fa 100%);
      border-top: 1px solid #f0f2f5;

      .el-button {
        padding: 0 24px;
        height: 42px;
        font-weight: 600;
      }
    }
  }

  // Pagination
  .pagination-wrapper {
    display: flex;
    justify-content: center;
    margin-top: 40px;
  }

  // Review Dialog
  .review-dialog {
    :deep(.el-dialog) {
      border-radius: 20px;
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

    :deep(.el-dialog__footer) {
      padding: 0 !important;
    }
  }

  .review-header {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 18px 24px;
    background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
    color: $white;

    .header-icon {
      width: 36px;
      height: 36px;
      background: rgba(255, 255, 255, 0.2);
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
      background: rgba(255, 255, 255, 0.15);
      border-radius: 8px;
      color: $white;
      cursor: pointer;
      display: flex;
      align-items: center;
      justify-content: center;
      transition: background 0.2s;

      &:hover {
        background: rgba(255, 255, 255, 0.25);
      }
    }
  }

  .review-content {
    padding: 20px 24px;
  }

  .review-vehicle-card {
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 14px;
    background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
    border-radius: 14px;
    margin-bottom: 24px;

    .vehicle-image {
      width: 70px;
      height: 50px;
      border-radius: 8px;
      overflow: hidden;
      flex-shrink: 0;

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
    }

    .vehicle-info {
      flex: 1;
      min-width: 0;

      h4 {
        font-size: 15px;
        font-weight: 600;
        color: $text-primary;
        margin-bottom: 4px;
      }

      p {
        font-size: 12px;
        color: $text-secondary;
      }
    }
  }

  .rating-section {
    margin-bottom: 20px;

    .rating-label {
      font-size: 14px;
      font-weight: 600;
      color: $text-primary;
      margin-bottom: 12px;
    }

    .rating-stars {
      display: flex;
      align-items: center;
      gap: 16px;

      :deep(.el-rate) {
        height: auto;

        .el-rate__icon {
          font-size: 28px;
          margin-right: 6px;
        }
      }

      .rating-text {
        font-size: 14px;
        font-weight: 500;
        color: $primary;
      }
    }
  }

  .content-section {
    margin-bottom: 16px;

    .content-label {
      font-size: 14px;
      font-weight: 600;
      color: $text-primary;
      margin-bottom: 10px;
    }

    :deep(.el-textarea__inner) {
      border-radius: 12px;
      border: 1px solid #e2e8f0;
      padding: 14px;
      font-size: 14px;

      &:focus {
        border-color: $primary;
      }
    }
  }

  .quick-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;

    .tag {
      padding: 6px 14px;
      background: #f1f5f9;
      border: 1px solid #e2e8f0;
      border-radius: 20px;
      font-size: 13px;
      color: $text-secondary;
      cursor: pointer;
      transition: all 0.2s;

      &:hover {
        border-color: $primary;
        color: $primary;
      }

      &.active {
        background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
        border-color: transparent;
        color: $white;
      }
    }
  }

  .review-footer {
    display: flex;
    gap: 12px;
    padding: 16px 24px 24px;
    background: #fafafa;
    border-top: 1px solid #f0f0f0;

    .btn-cancel {
      flex: 1;
      height: 44px;
      border-radius: 12px;
      font-size: 15px;
      border: 1px solid #e2e8f0;
    }

    .btn-submit {
      flex: 2;
      height: 44px;
      border-radius: 12px;
      font-size: 15px;
      font-weight: 600;
      background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
      border: none;
    }
  }

  // Responsive
  @media (max-width: 768px) {
    .page-header {
      padding: 40px 0 60px;

      .header-content {
        .header-icon {
          width: 64px;
          height: 64px;
          font-size: 28px;
        }

        .header-title {
          font-size: 28px;
        }

        .header-stats {
          flex-direction: column;
          gap: 16px;
          padding: 20px;

          .stat-divider {
            width: 60px;
            height: 1px;
          }

          .stat-item .stat-value {
            font-size: 24px;
          }
        }
      }
    }

    .status-tabs {
      flex-wrap: wrap;
      gap: 8px;
      padding: 12px;

      .tab-item {
        flex: none;
        width: calc(50% - 4px);
        padding: 14px 12px;

        .tab-label {
          font-size: 14px;
        }
      }
    }

    .order-card .card-body {
      flex-direction: column;
      align-items: stretch;

      .vehicle-image {
        width: 100%;
        height: 180px;
      }

      .vehicle-details .rental-info {
        flex-direction: column;
        gap: 10px;
      }

      .order-amount {
        text-align: center;
        margin-top: 8px;
      }
    }
  }
}
</style>
