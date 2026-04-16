<template>
  <div class="vehicle-detail-page" v-loading="loading">
    <!-- 顶部导航 -->
    <div class="page-nav">
      <div class="container">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item :to="{ path: '/vehicles' }">车辆列表</el-breadcrumb-item>
          <el-breadcrumb-item>车辆详情</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
    </div>

    <div class="page-content" v-if="vehicle">
      <div class="container">
        <div class="detail-grid">
          <!-- 左侧：车辆图片 -->
          <div class="detail-left">
            <div class="image-showcase">
              <div class="main-image">
                <img :src="vehicle.imageUrl" :alt="vehicle.brand" />
                <div class="image-overlay">
                  <div class="overlay-badge" :class="getStatusClass(vehicle.status)">
                    <el-icon>
                      <CircleCheck v-if="vehicle.status === 1" />
                      <Warning v-else-if="vehicle.status === 0" />
                      <Clock v-else />
                    </el-icon>
                    {{ getStatusText(vehicle.status) }}
                  </div>
                </div>
              </div>
              <div class="image-features">
                <div class="feature-item">
                  <el-icon>
                    <CircleCheck />
                  </el-icon>
                  <span>全险保障</span>
                </div>
                <div class="feature-item">
                  <el-icon>
                    <Service />
                  </el-icon>
                  <span>24h服务</span>
                </div>
                <div class="feature-item">
                  <el-icon>
                    <Promotion />
                  </el-icon>
                  <span>免费送车</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 右侧：车辆信息 -->
          <div class="detail-right">
            <div class="info-card">
              <!-- 标题区域 -->
              <div class="info-header">
                <div class="title-row">
                  <h1 class="vehicle-title">{{ vehicle.brand }} {{ vehicle.model }}</h1>
                  <div class="title-rating">
                    <el-icon class="star">
                      <StarFilled />
                    </el-icon>
                    <span>4.9</span>
                  </div>
                </div>
                <div class="vehicle-tags">
                  <span class="tag tag-category">{{ vehicle.categoryName || 'SUV' }}</span>
                  <span class="tag tag-seats">{{ vehicle.seats }}座</span>
                  <span class="tag tag-color">{{ vehicle.color }}</span>
                </div>
              </div>

              <!-- 价格区域 -->
              <div class="price-section">
                <div class="price-main">
                  <span class="price-label">日租金</span>
                  <div class="price-value">
                    <span class="currency">¥</span>
                    <span class="amount">{{ vehicle.dailyRent }}</span>
                    <span class="unit">/天</span>
                  </div>
                </div>
                <div class="price-tips">
                  <el-icon>
                    <InfoFilled />
                  </el-icon>
                  <span>价格包含基础保险，节假日价格可能有所调整</span>
                </div>
              </div>

              <!-- 车辆参数 -->
              <div class="specs-section">
                <h3 class="section-title">
                  <el-icon>
                    <Document />
                  </el-icon>
                  车辆参数
                </h3>
                <div class="specs-grid">
                  <div class="spec-item">
                    <div class="spec-icon">
                      <el-icon>
                        <Ticket />
                      </el-icon>
                    </div>
                    <div class="spec-info">
                      <span class="spec-label">车牌号</span>
                      <span class="spec-value">{{ vehicle.plateNumber }}</span>
                    </div>
                  </div>
                  <div class="spec-item">
                    <div class="spec-icon">
                      <el-icon>
                        <Brush />
                      </el-icon>
                    </div>
                    <div class="spec-info">
                      <span class="spec-label">车身颜色</span>
                      <span class="spec-value">{{ vehicle.color }}</span>
                    </div>
                  </div>
                  <div class="spec-item">
                    <div class="spec-icon">
                      <el-icon>
                        <User />
                      </el-icon>
                    </div>
                    <div class="spec-info">
                      <span class="spec-label">座位数</span>
                      <span class="spec-value">{{ vehicle.seats }}座</span>
                    </div>
                  </div>
                  <div class="spec-item">
                    <div class="spec-icon">
                      <el-icon>
                        <Grid />
                      </el-icon>
                    </div>
                    <div class="spec-info">
                      <span class="spec-label">车型分类</span>
                      <span class="spec-value">{{ vehicle.categoryName || 'SUV' }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 车辆描述 -->
              <div class="desc-section">
                <h3 class="section-title">
                  <el-icon>
                    <ChatLineSquare />
                  </el-icon>
                  车辆描述
                </h3>
                <p class="desc-text">{{ vehicle.description ||
                  '这是一款性能卓越、舒适度极高的车型，适合商务出行和家庭旅游。配备先进的安全系统和舒适的内饰，为您提供愉悦的驾乘体验。' }}</p>
              </div>

              <!-- 操作按钮 -->
              <div class="action-section">
                <el-button v-if="vehicle.status === 1" type="primary" size="large" class="btn-rent"
                  @click="showRentalDialog = true">
                  <el-icon>
                    <ShoppingCart />
                  </el-icon>
                  立即租车
                </el-button>
                <el-button v-else size="large" class="btn-disabled" disabled>
                  <el-icon>
                    <Warning v-if="vehicle.status === 0" />
                    <Clock v-else />
                  </el-icon>
                  {{ vehicle.status === 0 ? '车辆维护中' : '车辆已租出' }}
                </el-button>
                <el-button size="large" class="btn-contact" @click="ElMessage.info('客服电话：400-888-8888')">
                  <el-icon>
                    <Phone />
                  </el-icon>
                  联系客服
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 租赁对话框 -->
    <el-dialog v-model="showRentalDialog" title="" width="480px" class="rental-dialog" :show-close="false"
      :append-to-body="false">
      <template #header>
        <div class="dialog-header">
          <div class="dialog-title">
            <div class="title-icon">
              <el-icon>
                <Calendar />
              </el-icon>
            </div>
            <span>租车预订</span>
          </div>
          <el-button class="dialog-close" :icon="Close" circle @click="showRentalDialog = false" />
        </div>
      </template>

      <div class="dialog-content">
        <!-- 车辆信息卡片 -->
        <div class="vehicle-card" v-if="vehicle">
          <div class="vehicle-image">
            <img :src="vehicle.imageUrl" :alt="vehicle.brand" />
          </div>
          <div class="vehicle-info">
            <h4>{{ vehicle.brand }} {{ vehicle.model }}</h4>
            <div class="vehicle-meta">
              <span class="tag">{{ vehicle.categoryName || 'SUV' }}</span>
              <span class="tag">{{ vehicle.seats }}座</span>
            </div>
          </div>
          <div class="vehicle-price">
            <span class="price-amount">¥{{ vehicle.dailyRent }}</span>
            <span class="price-unit">/天</span>
          </div>
        </div>

        <!-- 时间选择区域 -->
        <div class="time-section">
          <div class="section-label">
            <el-icon>
              <Clock />
            </el-icon>
            <span>选择租赁时间</span>
          </div>
          <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="rental-form">
            <div class="time-picker-grid">
              <el-form-item label="取车时间" prop="startTime">
                <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择取车时间" style="width: 100%;"
                  :disabled-date="disabledStartDate" format="MM-DD HH:mm" value-format="YYYY-MM-DD HH:mm:ss" />
              </el-form-item>
              <div class="time-arrow">
                <el-icon>
                  <Right />
                </el-icon>
              </div>
              <el-form-item label="还车时间" prop="endTime">
                <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择还车时间" style="width: 100%;"
                  :disabled-date="disabledEndDate" format="MM-DD HH:mm" value-format="YYYY-MM-DD HH:mm:ss" />
              </el-form-item>
            </div>
          </el-form>
        </div>

        <!-- 费用明细 -->
        <div class="cost-section">
          <div class="cost-row">
            <span class="cost-label">租赁天数</span>
            <span class="cost-value">{{ rentalDays }} 天</span>
          </div>
          <div class="cost-row">
            <span class="cost-label">日租金</span>
            <span class="cost-value">¥{{ vehicle?.dailyRent || 0 }}</span>
          </div>
          <div class="cost-divider"></div>
          <div class="cost-row total">
            <span class="cost-label">预估总价</span>
            <span class="cost-value">
              <span class="currency">¥</span>
              <span class="amount">{{ totalAmount }}</span>
            </span>
          </div>
        </div>

        <!-- 备注 -->
        <div class="remark-section">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="如有特殊需求请备注（选填）" resize="none" />
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showRentalDialog = false" class="btn-cancel">取消</el-button>
          <el-button type="primary" @click="handleSubmit" class="btn-submit">
            <el-icon>
              <Check />
            </el-icon>
            确认预订
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getVehicleById } from '@/api/vehicle'
import { createOrder } from '@/api/order'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElLoading } from 'element-plus'
import {
  CircleCheck, Clock, Service, Promotion, StarFilled,
  InfoFilled, Document, Ticket, Brush, User, Grid, ChatLineSquare,
  ShoppingCart, Phone, Calendar, Close, Check, Right, Warning
} from '@element-plus/icons-vue'

// 状态辅助函数
const getStatusClass = (status) => {
  const map = { 0: 'maintenance', 1: 'available', 2: 'rented' }
  return map[status] || 'maintenance'
}

const getStatusText = (status) => {
  const map = { 0: '维护中', 1: '可租赁', 2: '已租出' }
  return map[status] || '未知'
}

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const vehicle = ref(null)
const showRentalDialog = ref(false)
const formRef = ref(null)

const form = ref({
  startTime: null,
  endTime: null,
  remark: ''
})

const rules = {
  startTime: [{ required: true, message: '请选择取车时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择还车时间', trigger: 'change' }]
}

const rentalDays = computed(() => {
  if (form.value.startTime && form.value.endTime) {
    const start = new Date(form.value.startTime)
    const end = new Date(form.value.endTime)
    const days = Math.ceil((end - start) / (1000 * 60 * 60 * 24))
    return days > 0 ? days : 0
  }
  return 0
})

const totalAmount = computed(() => {
  if (vehicle.value && rentalDays.value > 0) {
    return (vehicle.value.dailyRent * rentalDays.value).toFixed(2)
  }
  return '0.00'
})

const disabledStartDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

const disabledEndDate = (time) => {
  if (form.value.startTime) {
    return time.getTime() < new Date(form.value.startTime).getTime()
  }
  return time.getTime() < Date.now() - 8.64e7
}

const fetchData = async () => {
  loading.value = true
  try {
    vehicle.value = await getVehicleById(route.params.id)
  } catch (error) {
    console.error('获取车辆详情失败', error)
    router.back()
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  await formRef.value.validate(async (valid) => {
    if (valid) {
      // 全屏loading
      const loadingInstance = ElLoading.service({
        lock: true,
        text: '正在提交订单...',
        background: 'rgba(255, 255, 255, 0.9)'
      })

      // 最小显示时间
      const minLoadingTime = new Promise(resolve => setTimeout(resolve, 2000))

      try {
        const orderData = {
          vehicleId: vehicle.value.id,
          startTime: form.value.startTime,
          endTime: form.value.endTime,
          remark: form.value.remark
        }

        await Promise.all([
          createOrder(orderData),
          minLoadingTime
        ])

        loadingInstance.close()
        ElMessage.success('预订成功')
        showRentalDialog.value = false
        router.push('/orders')
      } catch (error) {
        // 确保loading至少显示2秒
        await minLoadingTime
        loadingInstance.close()
        console.error('预订失败', error)
      }
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
$primary: #667eea;
$primary-dark: #764ba2;
$text-primary: #1a1a2e;
$text-secondary: #64748b;
$text-muted: #94a3b8;
$bg-light: #f8fafc;
$white: #ffffff;
$radius-md: 12px;
$radius-lg: 16px;
$radius-xl: 24px;

.vehicle-detail-page {
  min-height: 100vh;
  background: $bg-light;

  // 顶部导航
  .page-nav {
    background: $white;
    padding: 16px 0;
    border-bottom: 1px solid #e2e8f0;

    .container {
      max-width: 1200px;
      margin: 0 auto;
      padding: 0 24px;
    }
  }

  // 主内容区
  .page-content {
    padding: 40px 0 80px;

    .container {
      max-width: 1200px;
      margin: 0 auto;
      padding: 0 24px;
    }
  }

  // 详情网格
  .detail-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 48px;
    align-items: start;
  }

  // 左侧图片区
  .detail-left {
    position: sticky;
    top: 24px;

    .image-showcase {
      .main-image {
        position: relative;
        border-radius: $radius-xl;
        overflow: hidden;
        background: linear-gradient(135deg, #1a1a2e 0%, #2d2d44 100%);
        aspect-ratio: 4/3;

        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
          transition: transform 0.5s ease;
        }

        &:hover img {
          transform: scale(1.05);
        }

        .image-overlay {
          position: absolute;
          top: 20px;
          left: 20px;

          .overlay-badge {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            padding: 10px 20px;
            border-radius: 50px;
            font-size: 14px;
            font-weight: 600;
            backdrop-filter: blur(10px);

            &.available {
              background: rgba(74, 222, 128, 0.9);
              color: $white;
            }

            &.rented {
              background: rgba(148, 163, 184, 0.9);
              color: $white;
            }

            &.maintenance {
              background: rgba(251, 191, 36, 0.9);
              color: $white;
            }
          }
        }
      }

      .image-features {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 16px;
        margin-top: 20px;

        .feature-item {
          display: flex;
          align-items: center;
          justify-content: center;
          gap: 8px;
          padding: 16px;
          background: $white;
          border-radius: $radius-md;
          font-size: 14px;
          font-weight: 500;
          color: $text-secondary;
          transition: all 0.3s ease;

          .el-icon {
            font-size: 18px;
            color: $primary;
          }

          &:hover {
            background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
            color: $white;
            transform: translateY(-4px);
            box-shadow: 0 10px 30px rgba($primary, 0.3);

            .el-icon {
              color: $white;
            }
          }
        }
      }
    }
  }

  // 右侧信息区
  .detail-right {
    .info-card {
      background: $white;
      border-radius: $radius-xl;
      padding: 36px;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);

      // 标题区域
      .info-header {
        margin-bottom: 28px;
        padding-bottom: 28px;
        border-bottom: 1px solid #f1f5f9;

        .title-row {
          display: flex;
          justify-content: space-between;
          align-items: flex-start;
          margin-bottom: 16px;

          .vehicle-title {
            font-size: 32px;
            font-weight: 700;
            color: $text-primary;
            line-height: 1.2;
          }

          .title-rating {
            display: flex;
            align-items: center;
            gap: 6px;
            padding: 8px 16px;
            background: #fef3c7;
            border-radius: 50px;

            .star {
              color: #f59e0b;
              font-size: 18px;
            }

            span {
              font-size: 16px;
              font-weight: 700;
              color: #d97706;
            }
          }
        }

        .vehicle-tags {
          display: flex;
          gap: 10px;

          .tag {
            padding: 6px 16px;
            border-radius: 50px;
            font-size: 13px;
            font-weight: 500;

            &.tag-category {
              background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
              color: $white;
            }

            &.tag-seats {
              background: #e0f2fe;
              color: #0284c7;
            }

            &.tag-color {
              background: #f0fdf4;
              color: #16a34a;
            }
          }
        }
      }

      // 价格区域
      .price-section {
        background: linear-gradient(135deg, #faf5ff 0%, #f0f9ff 100%);
        border-radius: $radius-lg;
        padding: 24px;
        margin-bottom: 28px;

        .price-main {
          display: flex;
          align-items: baseline;
          gap: 12px;
          margin-bottom: 12px;

          .price-label {
            font-size: 14px;
            color: $text-secondary;
          }

          .price-value {
            .currency {
              font-size: 20px;
              color: #ef4444;
              font-weight: 600;
            }

            .amount {
              font-size: 42px;
              color: #ef4444;
              font-weight: 800;
              letter-spacing: -2px;
            }

            .unit {
              font-size: 16px;
              color: $text-muted;
              margin-left: 4px;
            }
          }
        }

        .price-tips {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 13px;
          color: $text-muted;

          .el-icon {
            font-size: 14px;
          }
        }
      }

      // 车辆参数
      .specs-section {
        margin-bottom: 28px;

        .section-title {
          display: flex;
          align-items: center;
          gap: 10px;
          font-size: 18px;
          font-weight: 600;
          color: $text-primary;
          margin-bottom: 20px;

          .el-icon {
            color: $primary;
          }
        }

        .specs-grid {
          display: grid;
          grid-template-columns: repeat(2, 1fr);
          gap: 16px;

          .spec-item {
            display: flex;
            align-items: center;
            gap: 14px;
            padding: 16px;
            background: $bg-light;
            border-radius: $radius-md;
            transition: all 0.3s ease;

            &:hover {
              background: #f1f5f9;
              transform: translateX(4px);
            }

            .spec-icon {
              width: 44px;
              height: 44px;
              background: $white;
              border-radius: 10px;
              display: flex;
              align-items: center;
              justify-content: center;
              box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

              .el-icon {
                font-size: 20px;
                color: $primary;
              }
            }

            .spec-info {
              .spec-label {
                display: block;
                font-size: 12px;
                color: $text-muted;
                margin-bottom: 4px;
              }

              .spec-value {
                font-size: 15px;
                font-weight: 600;
                color: $text-primary;
              }
            }
          }
        }
      }

      // 车辆描述
      .desc-section {
        margin-bottom: 32px;

        .section-title {
          display: flex;
          align-items: center;
          gap: 10px;
          font-size: 18px;
          font-weight: 600;
          color: $text-primary;
          margin-bottom: 16px;

          .el-icon {
            color: $primary;
          }
        }

        .desc-text {
          font-size: 15px;
          color: $text-secondary;
          line-height: 1.8;
        }
      }

      // 操作按钮
      .action-section {
        display: flex;
        gap: 16px;

        .btn-rent {
          flex: 1;
          height: 56px;
          font-size: 17px;
          font-weight: 600;
          border-radius: 14px;
          background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
          border: none;

          &:hover {
            transform: translateY(-2px);
            box-shadow: 0 12px 30px rgba($primary, 0.4);
          }
        }

        .btn-disabled {
          flex: 1;
          height: 56px;
          font-size: 17px;
          font-weight: 600;
          border-radius: 14px;
        }

        .btn-contact {
          height: 56px;
          padding: 0 28px;
          font-size: 15px;
          font-weight: 600;
          border-radius: 14px;
          border: 2px solid #e2e8f0;
          color: $text-secondary;

          &:hover {
            border-color: $primary;
            color: $primary;
            background: rgba($primary, 0.05);
          }
        }
      }
    }
  }

  // 响应式
  @media (max-width: 1024px) {
    .detail-grid {
      grid-template-columns: 1fr;
      gap: 32px;
    }

    .detail-left {
      position: static;
    }
  }

  @media (max-width: 768px) {
    .page-content {
      padding: 24px 0 60px;
    }

    .detail-right .info-card {
      padding: 24px;

      .info-header .title-row .vehicle-title {
        font-size: 24px;
      }

      .price-section .price-main .price-value .amount {
        font-size: 32px;
      }

      .specs-section .specs-grid {
        grid-template-columns: 1fr;
      }

      .action-section {
        flex-direction: column;

        .btn-contact {
          width: 100%;
        }
      }
    }

    .detail-left .image-showcase .image-features {
      grid-template-columns: 1fr;
    }
  }
}

// 租赁对话框样式
.rental-dialog {
  :deep(.el-dialog) {
    border-radius: 20px;
    overflow: hidden;
    --el-dialog-padding-primary: 0 !important;
  }

  :deep(.el-dialog__header) {
    padding: 0 !important;
    margin: 0;
  }

  :deep(.el-dialog__body) {
    padding: 0 !important;
  }

  :deep(.el-dialog__footer) {
    padding: 0 !important;
  }
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
  color: $white;

  .dialog-title {
    display: flex;
    align-items: center;
    gap: 12px;
    font-size: 18px;
    font-weight: 600;

    .title-icon {
      width: 36px;
      height: 36px;
      background: rgba(255, 255, 255, 0.2);
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;

      .el-icon {
        font-size: 20px;
      }
    }
  }

  .dialog-close {
    background: rgba(255, 255, 255, 0.2);
    border: none;
    color: $white;
    width: 32px;
    height: 32px;

    &:hover {
      background: rgba(255, 255, 255, 0.3);
    }
  }
}

.dialog-content {
  padding: 20px 24px;
}

// 车辆信息卡片
.vehicle-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 14px;
  margin-bottom: 20px;

  .vehicle-image {
    width: 80px;
    height: 60px;
    border-radius: 10px;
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
      margin-bottom: 6px;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }

    .vehicle-meta {
      display: flex;
      gap: 6px;

      .tag {
        padding: 2px 8px;
        background: $white;
        border-radius: 4px;
        font-size: 11px;
        color: $text-secondary;
      }
    }
  }

  .vehicle-price {
    text-align: right;
    flex-shrink: 0;

    .price-amount {
      font-size: 20px;
      font-weight: 700;
      color: $primary;
    }

    .price-unit {
      font-size: 12px;
      color: $text-muted;
    }
  }
}

// 时间选择区域
.time-section {
  margin-bottom: 20px;

  .section-label {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 14px;

    .el-icon {
      color: $primary;
      font-size: 16px;
    }
  }
}

.rental-form {
  :deep(.el-form-item) {
    margin-bottom: 0;
  }

  :deep(.el-form-item__label) {
    font-weight: 500;
    color: $text-secondary;
    font-size: 13px;
    padding-bottom: 6px;
  }

  :deep(.el-input__wrapper) {
    border-radius: 10px;
    box-shadow: 0 0 0 1px #e2e8f0 inset;

    &:hover {
      box-shadow: 0 0 0 1px $primary inset;
    }
  }
}

.time-picker-grid {
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  gap: 12px;
  align-items: end;

  .time-arrow {
    width: 32px;
    height: 32px;
    background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 4px;

    .el-icon {
      color: $white;
      font-size: 14px;
    }
  }
}

// 费用明细
.cost-section {
  background: $white;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  padding: 16px;
  margin-bottom: 16px;

  .cost-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 8px 0;

    .cost-label {
      font-size: 14px;
      color: $text-secondary;
    }

    .cost-value {
      font-size: 14px;
      font-weight: 500;
      color: $text-primary;
    }

    &.total {
      padding-top: 12px;

      .cost-label {
        font-weight: 600;
        color: $text-primary;
      }

      .cost-value {
        .currency {
          font-size: 14px;
          color: #ef4444;
        }

        .amount {
          font-size: 24px;
          font-weight: 700;
          color: #ef4444;
        }
      }
    }
  }

  .cost-divider {
    height: 1px;
    background: linear-gradient(90deg, transparent, #e2e8f0, transparent);
    margin: 4px 0;
  }
}

// 备注区域
.remark-section {
  :deep(.el-textarea__inner) {
    border-radius: 10px;
    border: 1px solid #e2e8f0;
    padding: 12px 14px;
    font-size: 14px;

    &:focus {
      border-color: $primary;
    }

    &::placeholder {
      color: $text-muted;
    }
  }
}

.dialog-footer {
  display: flex;
  gap: 12px;
  padding: 16px 24px 24px;
  background: #fafafa;
  border-top: 1px solid #f0f0f0;

  .btn-cancel {
    flex: 1;
    height: 46px;
    border-radius: 12px;
    font-size: 15px;
    font-weight: 500;
    border: 1px solid #e2e8f0;
    color: $text-secondary;

    &:hover {
      border-color: $primary;
      color: $primary;
      background: rgba($primary, 0.05);
    }
  }

  .btn-submit {
    flex: 2;
    height: 46px;
    border-radius: 12px;
    font-size: 15px;
    font-weight: 600;
    background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
    border: none;

    &:hover {
      transform: translateY(-1px);
      box-shadow: 0 8px 20px rgba($primary, 0.35);
    }
  }
}
</style>
