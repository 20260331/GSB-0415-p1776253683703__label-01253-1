<template>
  <div class="vehicles-page">
    <!-- Page Header -->
    <section class="page-header">
      <div class="header-bg">
        <div class="bg-gradient"></div>
        <div class="bg-pattern"></div>
        <div class="bg-shapes">
          <div class="shape shape-1"></div>
          <div class="shape shape-2"></div>
          <div class="shape shape-3"></div>
          <div class="shape shape-4"></div>
        </div>
        <div class="bg-glow"></div>
      </div>
      <div class="header-content">
        <div class="header-badge">
          <span class="badge-icon">
            <el-icon>
              <Van />
            </el-icon>
          </span>
          <span>车辆中心</span>
          <span class="badge-dot"></span>
        </div>
        <h1 class="header-title">
          <span class="title-main">精选车辆</span>
          <span class="title-sub">Premium Vehicles</span>
        </h1>
        <p class="header-desc">优质车型，任您挑选 · 品质出行从这里开始</p>
        <div class="header-stats">
          <div class="stat-card">
            <div class="stat-icon">
              <el-icon>
                <Van />
              </el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ total || '-' }}</span>
              <span class="stat-label">车辆总数</span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">
              <el-icon>
                <Grid />
              </el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ categories.length || '-' }}</span>
              <span class="stat-label">车型分类</span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">
              <el-icon>
                <StarFilled />
              </el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">4.9</span>
              <span class="stat-label">服务评分</span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">
              <el-icon>
                <CircleCheck />
              </el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">100<span class="stat-unit">%</span></span>
              <span class="stat-label">正品保障</span>
            </div>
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
        <!-- Filters -->
        <div class="filters-bar">
          <div class="filters-left">
            <el-select v-model="categoryId" placeholder="全部分类" clearable @change="handleSearch" size="large">
              <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
            <el-select v-model="status" placeholder="全部状态" clearable @change="handleSearch" size="large">
              <el-option label="可租赁" :value="1" />
              <el-option label="已租出" :value="2" />
              <el-option label="维护中" :value="0" />
            </el-select>
          </div>
          <div class="filters-right">
            <el-radio-group v-model="sortType" @change="handleSearch" size="large">
              <el-radio-button :value="0">默认</el-radio-button>
              <el-radio-button :value="1">价格↑</el-radio-button>
              <el-radio-button :value="2">价格↓</el-radio-button>
            </el-radio-group>
          </div>
        </div>

        <!-- Vehicles Grid -->
        <div class="vehicles-grid" v-loading="loading">
          <el-empty v-if="!loading && vehicles.length === 0" description="暂无车辆数据" />
          <div class="vehicle-card" v-for="vehicle in vehicles" :key="vehicle.id"
            @click="router.push(`/vehicle/${vehicle.id}`)">
            <div class="card-image">
              <img :src="vehicle.imageUrl" :alt="`${vehicle.brand} ${vehicle.model}`" />
              <div class="card-status" :class="getStatusClass(vehicle.status)">
                {{ getStatusText(vehicle.status) }}
              </div>
              <div class="card-overlay">
                <el-button type="primary" round>
                  <el-icon>
                    <View />
                  </el-icon>
                  查看详情
                </el-button>
              </div>
            </div>
            <div class="card-body">
              <div class="card-header">
                <span class="card-category">{{ vehicle.categoryName || '轿车' }}</span>
                <div class="card-rating">
                  <el-icon class="star">
                    <StarFilled />
                  </el-icon>
                  <span>4.8</span>
                </div>
              </div>
              <h3 class="card-title">{{ vehicle.brand }} {{ vehicle.model }}</h3>
              <p class="card-desc">{{ vehicle.description || '舒适驾乘体验，品质出行首选' }}</p>
              <div class="card-meta">
                <span class="meta-item"><el-icon>
                    <User />
                  </el-icon>{{ vehicle.seats }}座</span>
                <span class="meta-item"><el-icon>
                    <Brush />
                  </el-icon>{{ vehicle.color }}</span>
                <span class="meta-item"><el-icon>
                    <Coordinate />
                  </el-icon>{{ vehicle.plateNumber }}</span>
              </div>
              <div class="card-footer">
                <div class="card-price">
                  <span class="price-currency">¥</span>
                  <span class="price-amount">{{ vehicle.dailyRent }}</span>
                  <span class="price-unit">/天</span>
                </div>
                <el-button type="primary" round :disabled="vehicle.status !== 1"
                  @click.stop="router.push(`/vehicle/${vehicle.id}`)">
                  {{ vehicle.status === 1 ? '立即租车' : (vehicle.status === 0 ? '维护中' : '已租出') }}
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <!-- Pagination -->
        <div class="pagination-wrapper" v-if="total > 0">
          <el-pagination v-model:current-page="current" v-model:page-size="size" :total="total"
            :page-sizes="[8, 16, 24]" layout="total, sizes, prev, pager, next" @current-change="fetchData"
            @size-change="fetchData" />
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getVehicleList, getCategoryList } from '@/api/vehicle'
import { Van, View, User, Brush, Coordinate, StarFilled, Grid, CircleCheck } from '@element-plus/icons-vue'

const router = useRouter()
const loading = ref(false)
const vehicles = ref([])
const categories = ref([])
const categoryId = ref(null)
const status = ref(null)
const sortType = ref(0)
const current = ref(1)
const size = ref(8)
const total = ref(0)

const getStatusClass = (status) => {
  const map = { 0: 'maintenance', 1: 'available', 2: 'rented' }
  return map[status] || 'maintenance'
}

const getStatusText = (status) => {
  const map = { 0: '维护中', 1: '可租赁', 2: '已租出' }
  return map[status] || '未知'
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = { current: current.value, size: size.value, categoryId: categoryId.value, status: status.value }
    const data = await getVehicleList(params)
    vehicles.value = data.records || []
    total.value = data.total || 0
    if (sortType.value === 1) vehicles.value.sort((a, b) => a.dailyRent - b.dailyRent)
    else if (sortType.value === 2) vehicles.value.sort((a, b) => b.dailyRent - a.dailyRent)
  } catch (error) {
    console.error('获取车辆列表失败', error)
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  try {
    categories.value = await getCategoryList()
  } catch (error) {
    console.error('获取分类失败', error)
  }
}

const handleSearch = () => {
  current.value = 1
  fetchData()
}

onMounted(() => {
  fetchData()
  fetchCategories()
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

@keyframes float {

  0%,
  100% {
    transform: translateY(0) rotate(0deg);
  }

  50% {
    transform: translateY(-20px) rotate(3deg);
  }
}

@keyframes pulse {

  0%,
  100% {
    opacity: 1;
    transform: scale(1);
  }

  50% {
    opacity: 0.5;
    transform: scale(1.2);
  }
}

@keyframes shimmer {
  0% {
    transform: translateX(-100%);
  }

  100% {
    transform: translateX(100%);
  }
}

@keyframes gradientMove {
  0% {
    background-position: 0% 50%;
  }

  50% {
    background-position: 100% 50%;
  }

  100% {
    background-position: 0% 50%;
  }
}

.vehicles-page {
  min-height: 100vh;
  background: $bg-light;

  // Page Header - 全新设计
  .page-header {
    position: relative;
    padding: 120px 0 100px;
    overflow: hidden;

    .header-bg {
      position: absolute;
      inset: 0;

      .bg-gradient {
        position: absolute;
        inset: 0;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
        background-size: 200% 200%;
        animation: gradientMove 15s ease infinite;
      }

      .bg-pattern {
        position: absolute;
        inset: 0;
        background-image:
          radial-gradient(circle at 20% 80%, rgba(255, 255, 255, 0.1) 0%, transparent 50%),
          radial-gradient(circle at 80% 20%, rgba(255, 255, 255, 0.1) 0%, transparent 50%),
          radial-gradient(circle at 1px 1px, rgba(255, 255, 255, 0.08) 1px, transparent 0);
        background-size: 100% 100%, 100% 100%, 32px 32px;
      }

      .bg-shapes {
        position: absolute;
        inset: 0;

        .shape {
          position: absolute;
          border-radius: 50%;
          background: linear-gradient(135deg, rgba(255, 255, 255, 0.15) 0%, rgba(255, 255, 255, 0.05) 100%);
          backdrop-filter: blur(5px);

          &.shape-1 {
            width: 300px;
            height: 300px;
            top: -80px;
            left: -80px;
            animation: float 12s ease-in-out infinite;
          }

          &.shape-2 {
            width: 200px;
            height: 200px;
            top: 20%;
            right: 10%;
            animation: float 15s ease-in-out infinite reverse;
          }

          &.shape-3 {
            width: 150px;
            height: 150px;
            bottom: 20%;
            left: 15%;
            animation: float 10s ease-in-out infinite;
          }

          &.shape-4 {
            width: 100px;
            height: 100px;
            bottom: 30%;
            right: 20%;
            animation: float 8s ease-in-out infinite reverse;
          }
        }
      }

      .bg-glow {
        position: absolute;
        top: 50%;
        left: 50%;
        width: 600px;
        height: 600px;
        background: radial-gradient(circle, rgba(255, 255, 255, 0.15) 0%, transparent 70%);
        transform: translate(-50%, -50%);
        pointer-events: none;
      }
    }

    .header-content {
      position: relative;
      z-index: 2;
      text-align: center;
      color: $white;
      max-width: 900px;
      margin: 0 auto;
      padding: 0 24px;

      .header-badge {
        display: inline-flex;
        align-items: center;
        gap: 12px;
        padding: 12px 28px;
        background: rgba(255, 255, 255, 0.12);
        backdrop-filter: blur(20px);
        border: 1px solid rgba(255, 255, 255, 0.2);
        border-radius: 50px;
        font-size: 15px;
        font-weight: 500;
        margin-bottom: 32px;
        position: relative;
        overflow: hidden;

        &::before {
          content: '';
          position: absolute;
          top: 0;
          left: 0;
          width: 100%;
          height: 100%;
          background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
          animation: shimmer 3s infinite;
        }

        .badge-icon {
          display: flex;
          align-items: center;
          justify-content: center;
          width: 28px;
          height: 28px;
          background: rgba(255, 255, 255, 0.2);
          border-radius: 50%;

          .el-icon {
            font-size: 14px;
          }
        }

        .badge-dot {
          width: 8px;
          height: 8px;
          background: #4ade80;
          border-radius: 50%;
          animation: pulse 2s infinite;
        }
      }

      .header-title {
        margin-bottom: 20px;

        .title-main {
          display: block;
          font-size: 56px;
          font-weight: 800;
          letter-spacing: 4px;
          text-shadow: 0 4px 30px rgba(0, 0, 0, 0.3);
          background: linear-gradient(180deg, #fff 0%, rgba(255, 255, 255, 0.85) 100%);
          -webkit-background-clip: text;
          background-clip: text;
          -webkit-text-fill-color: transparent;
        }

        .title-sub {
          display: block;
          font-size: 14px;
          font-weight: 500;
          letter-spacing: 8px;
          text-transform: uppercase;
          opacity: 0.7;
          margin-top: 8px;
        }
      }

      .header-desc {
        font-size: 18px;
        opacity: 0.9;
        margin-bottom: 48px;
        font-weight: 400;
        letter-spacing: 1px;
      }

      .header-stats {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: 20px;
        max-width: 800px;
        margin: 0 auto;

        .stat-card {
          display: flex;
          flex-direction: column;
          align-items: center;
          gap: 16px;
          padding: 28px 20px;
          background: rgba(255, 255, 255, 0.1);
          backdrop-filter: blur(20px);
          border: 1px solid rgba(255, 255, 255, 0.15);
          border-radius: 20px;
          transition: all 0.3s ease;
          min-width: 0;

          &:hover {
            background: rgba(255, 255, 255, 0.18);
            transform: translateY(-6px);
            box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
          }

          .stat-icon {
            width: 56px;
            height: 56px;
            background: linear-gradient(135deg, rgba(255, 255, 255, 0.25) 0%, rgba(255, 255, 255, 0.1) 100%);
            border-radius: 16px;
            display: flex;
            align-items: center;
            justify-content: center;

            .el-icon {
              font-size: 26px;
              color: $white;
            }
          }

          .stat-info {
            text-align: center;
            min-width: 80px;

            .stat-value {
              display: block;
              font-size: 36px;
              font-weight: 800;
              line-height: 1;
              margin-bottom: 8px;

              .stat-unit {
                font-size: 20px;
                font-weight: 600;
                opacity: 0.8;
              }
            }

            .stat-label {
              font-size: 14px;
              opacity: 0.85;
              font-weight: 500;
            }
          }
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
        height: 80px;
      }
    }
  }

  // Main Content
  .main-content {
    padding: 40px 0 80px;

    .container {
      max-width: 1200px;
      margin: 0 auto;
      padding: 0 24px;
    }
  }

  // Filters
  .filters-bar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 16px;
    padding: 20px 24px;
    background: $white;
    border-radius: $radius-lg;
    margin-bottom: 32px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);

    .filters-left {
      display: flex;
      gap: 12px;

      .el-select {
        width: 140px;
      }
    }
  }

  // Vehicles Grid
  .vehicles-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 24px;
    min-height: 400px;

    // 空状态居中
    .el-empty {
      grid-column: 1 / -1;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
    }
  }

  .vehicle-card {
    background: $white;
    border-radius: $radius-lg;
    overflow: hidden;
    cursor: pointer;
    transition: all 0.3s ease;

    &:hover {
      transform: translateY(-8px);
      box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);

      .card-image img {
        transform: scale(1.05);
      }

      .card-overlay {
        opacity: 1;
      }
    }

    .card-image {
      position: relative;
      height: 200px;
      overflow: hidden;
      background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
        object-position: center;
        transition: transform 0.5s ease;
      }

      .card-status {
        position: absolute;
        top: 12px;
        right: 12px;
        padding: 6px 14px;
        border-radius: 50px;
        font-size: 12px;
        font-weight: 600;
        backdrop-filter: blur(10px);

        &.available {
          background: rgba(74, 222, 128, 0.95);
          color: $white;
        }

        &.rented {
          background: rgba(148, 163, 184, 0.95);
          color: $white;
        }

        &.maintenance {
          background: rgba(251, 191, 36, 0.95);
          color: $white;
        }
      }

      .card-overlay {
        position: absolute;
        inset: 0;
        background: rgba(0, 0, 0, 0.4);
        display: flex;
        align-items: center;
        justify-content: center;
        opacity: 0;
        transition: opacity 0.3s ease;
      }
    }

    .card-body {
      padding: 20px;

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12px;

        .card-category {
          padding: 4px 12px;
          background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
          color: $white;
          font-size: 12px;
          font-weight: 500;
          border-radius: 50px;
        }

        .card-rating {
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 13px;
          font-weight: 600;
          color: #f59e0b;

          .star {
            font-size: 14px;
          }
        }
      }

      .card-title {
        font-size: 18px;
        font-weight: 600;
        color: $text-primary;
        margin-bottom: 8px;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }

      .card-desc {
        font-size: 13px;
        color: $text-secondary;
        line-height: 1.5;
        height: 40px;
        overflow: hidden;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        margin-bottom: 16px;
      }

      .card-meta {
        display: flex;
        gap: 12px;
        padding: 12px 0;
        border-top: 1px solid #f1f5f9;
        border-bottom: 1px solid #f1f5f9;
        margin-bottom: 16px;

        .meta-item {
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 12px;
          color: $text-secondary;

          .el-icon {
            font-size: 14px;
            color: $primary;
          }
        }
      }

      .card-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .card-price {
          .price-currency {
            font-size: 14px;
            color: #ef4444;
            font-weight: 600;
          }

          .price-amount {
            font-size: 26px;
            color: #ef4444;
            font-weight: 700;
          }

          .price-unit {
            font-size: 13px;
            color: $text-muted;
          }
        }

        .el-button {
          border-radius: 50px;
        }
      }
    }
  }

  // Pagination
  .pagination-wrapper {
    display: flex;
    justify-content: center;
    margin-top: 48px;
  }

  // Responsive
  @media (max-width: 1024px) {
    .vehicles-grid {
      grid-template-columns: repeat(2, 1fr);
    }

    .page-header .header-content .header-stats {
      grid-template-columns: repeat(2, 1fr);
      gap: 16px;

      .stat-card {
        padding: 24px 16px;

        .stat-info .stat-value {
          font-size: 28px;
        }
      }
    }
  }

  @media (max-width: 768px) {
    .page-header {
      padding: 100px 0 80px;

      .header-content {
        .header-badge {
          padding: 10px 20px;
          font-size: 14px;
          gap: 8px;

          .badge-icon {
            width: 24px;
            height: 24px;
          }
        }

        .header-title {
          .title-main {
            font-size: 36px;
            letter-spacing: 2px;
          }

          .title-sub {
            font-size: 12px;
            letter-spacing: 4px;
          }
        }

        .header-desc {
          font-size: 15px;
          margin-bottom: 32px;
        }

        .header-stats {
          grid-template-columns: repeat(2, 1fr);
          gap: 12px;

          .stat-card {
            padding: 20px 12px;

            .stat-icon {
              width: 44px;
              height: 44px;

              .el-icon {
                font-size: 20px;
              }
            }

            .stat-info .stat-value {
              font-size: 24px;
            }
          }
        }
      }

      .header-wave svg {
        height: 50px;
      }
    }

    .filters-bar {
      flex-direction: column;
      align-items: stretch;

      .filters-left {
        flex-wrap: wrap;

        .el-select {
          flex: 1;
          min-width: 120px;
        }
      }

      .filters-right {
        .el-radio-group {
          width: 100%;
          display: flex;

          .el-radio-button {
            flex: 1;
          }
        }
      }
    }

    .vehicles-grid {
      grid-template-columns: 1fr;
    }

    .vehicle-card .card-image {
      height: 180px;
    }
  }
}
</style>
