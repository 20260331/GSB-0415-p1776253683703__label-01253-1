<template>
  <div class="home-page">
    <!-- Hero Section -->
    <section class="hero">
      <div class="hero-bg">
        <div class="hero-pattern"></div>
        <div class="hero-gradient"></div>
        <div class="hero-shapes">
          <div class="shape shape-1"></div>
          <div class="shape shape-2"></div>
          <div class="shape shape-3"></div>
        </div>
      </div>
      <div class="hero-content">
        <div class="hero-badge animate-fade-down">
          <span class="badge-dot"></span>
          <span>专业汽车租赁平台</span>
        </div>
        <h1 class="hero-title">
          <span class="title-line animate-fade-up">稳驾到</span>
          <span class="title-highlight animate-fade-up delay-1">汽车租赁</span>
        </h1>
        <p class="hero-subtitle animate-fade-up delay-2">让每一次出行都成为美好回忆</p>
        <div class="hero-actions animate-fade-up delay-3">
          <el-button type="primary" size="large" class="btn-primary" @click="router.push('/vehicles')">
            <el-icon><Van /></el-icon>
            <span>立即租车</span>
          </el-button>
          <el-button size="large" class="btn-ghost" @click="router.push('/vehicles')">
            <el-icon><Search /></el-icon>
            <span>浏览车型</span>
          </el-button>
        </div>
        <div class="hero-stats animate-fade-up delay-4">
          <div class="stat-item">
            <span class="stat-value counter" data-target="2000">2000<span class="stat-plus">+</span></span>
            <span class="stat-label">服务用户</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-value counter" data-target="30">30<span class="stat-plus">+</span></span>
            <span class="stat-label">优质车辆</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-value counter" data-target="98">98<span class="stat-plus">%</span></span>
            <span class="stat-label">满意度</span>
          </div>
        </div>
      </div>
      <div class="scroll-indicator">
        <div class="mouse">
          <div class="wheel"></div>
        </div>
        <span>向下滚动</span>
      </div>
    </section>

    <!-- Features Section -->
    <section class="features" data-section="features" :class="{ 'section-visible': featuresVisible }">
      <div class="container">
        <div class="section-header">
          <span class="section-tag">我们的优势</span>
          <h2 class="section-title">为什么选择稳驾到</h2>
          <p class="section-desc">专业团队，贴心服务，让您的出行更加安心</p>
        </div>
        <div class="features-grid">
          <div class="feature-card" v-for="(feature, index) in features" :key="index" :style="{ '--delay': `${index * 0.15}s` }">
            <div class="feature-glow"></div>
            <div class="feature-icon" :style="{ background: feature.gradient }">
              <el-icon :size="28"><component :is="feature.icon" /></el-icon>
            </div>
            <h3 class="feature-title">{{ feature.title }}</h3>
            <p class="feature-desc">{{ feature.desc }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- Vehicles Section -->
    <section class="vehicles" data-section="vehicles" :class="{ 'section-visible': vehiclesVisible }">
      <div class="container">
        <div class="section-header">
          <span class="section-tag">精选推荐</span>
          <h2 class="section-title">热门车辆</h2>
          <p class="section-desc">精选优质车辆，总有一款适合您</p>
        </div>
        <div class="vehicles-grid" v-loading="loading">
          <div class="vehicle-card" v-for="(vehicle, index) in vehicles" :key="vehicle.id" @click="router.push(`/vehicle/${vehicle.id}`)" :style="{ '--delay': `${index * 0.08}s` }">
            <div class="vehicle-image">
              <img :src="vehicle.imageUrl" :alt="vehicle.brand" />
              <div class="vehicle-overlay">
                <span class="view-detail">查看详情</span>
              </div>
              <div class="vehicle-status" :class="vehicle.status === 1 ? 'available' : 'rented'">
                {{ vehicle.status === 1 ? '可租赁' : '已租出' }}
              </div>
            </div>
            <div class="vehicle-body">
              <div class="vehicle-category">{{ vehicle.categoryName || '轿车' }}</div>
              <h3 class="vehicle-name">{{ vehicle.brand }} {{ vehicle.model }}</h3>
              <p class="vehicle-desc">{{ vehicle.description || '舒适驾乘体验，品质出行首选' }}</p>
              <div class="vehicle-meta">
                <span class="meta-item"><el-icon><User /></el-icon>{{ vehicle.seats }}座</span>
                <span class="meta-item"><el-icon><Brush /></el-icon>{{ vehicle.color }}</span>
              </div>
              <div class="vehicle-footer">
                <div class="vehicle-price">
                  <span class="price-symbol">¥</span>
                  <span class="price-value">{{ vehicle.dailyRent }}</span>
                  <span class="price-unit">/天</span>
                </div>
                <el-button type="primary" size="small" round :disabled="vehicle.status !== 1">
                  {{ vehicle.status === 1 ? '立即租车' : '暂不可租' }}
                </el-button>
              </div>
            </div>
          </div>
        </div>
        <div class="section-action">
          <el-button size="large" @click="router.push('/vehicles')">
            查看全部车辆
            <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
      </div>
    </section>

    <!-- Process Section -->
    <!-- Process Section -->
    <section class="process" data-section="process" :class="{ 'section-visible': processVisible }">
      <div class="container">
        <div class="section-header">
          <span class="section-tag">简单四步</span>
          <h2 class="section-title">租车流程</h2>
          <p class="section-desc">轻松几步，即刻出发</p>
        </div>
        <div class="process-grid">
          <div class="process-card" v-for="(step, index) in steps" :key="index" :style="{ '--delay': `${index * 0.15}s` }">
            <div class="process-line" v-if="index < steps.length - 1"></div>
            <div class="process-number">{{ String(index + 1).padStart(2, '0') }}</div>
            <div class="process-icon">
              <el-icon :size="32"><component :is="step.icon" /></el-icon>
            </div>
            <h3 class="process-title">{{ step.title }}</h3>
            <p class="process-desc">{{ step.desc }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- CTA Section - 仅未登录时显示 -->
    <section class="cta" data-section="cta" :class="{ 'section-visible': ctaVisible }" v-if="!userStore.isLogin">
      <div class="cta-bg">
        <div class="cta-shape cta-shape-1"></div>
        <div class="cta-shape cta-shape-2"></div>
      </div>
      <div class="container">
        <div class="cta-content">
          <h2 class="cta-title">准备开始您的旅程了吗？</h2>
          <p class="cta-desc">立即注册，享受首单优惠</p>
          <div class="cta-actions">
            <el-button type="primary" size="large" @click="router.push('/register')">
              <el-icon><UserFilled /></el-icon>
              立即注册
            </el-button>
            <el-button size="large" class="btn-light" @click="router.push('/vehicles')">
              <el-icon><Van /></el-icon>
              浏览车辆
            </el-button>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { getVehicleList } from '@/api/vehicle'
import { useUserStore } from '@/stores/user'
import { Van, Search, User, ArrowRight, UserFilled, Clock, Wallet, CircleCheck, Calendar, CreditCard, Key, Brush } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const vehicles = ref([])

// Scroll animation refs
const featuresVisible = ref(false)
const vehiclesVisible = ref(false)
const processVisible = ref(false)
const ctaVisible = ref(false)

const features = [
  { icon: 'Van', title: '车型丰富', desc: '涵盖经济、舒适、商务、豪华及SUV多种车型', gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { icon: 'CircleCheck', title: '手续简单', desc: '在线预订快速取车，无需繁琐流程', gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { icon: 'Clock', title: '随时随地', desc: '7×24小时在线客服，全城多点取还车', gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { icon: 'Wallet', title: '价格透明', desc: '明码标价无隐藏费用，支持多种支付方式', gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' }
]

const steps = [
  { icon: 'Search', title: '选择车辆', desc: '浏览车型，选择心仪车辆' },
  { icon: 'Calendar', title: '预订下单', desc: '选择日期，在线提交订单' },
  { icon: 'CreditCard', title: '在线支付', desc: '安全支付，确认订单' },
  { icon: 'Key', title: '取车出行', desc: '凭证取车，开启旅程' }
]

const fetchVehicles = async () => {
  loading.value = true
  try {
    const data = await getVehicleList({ current: 1, size: 8 })
    vehicles.value = data.records || []
  } catch (error) {
    console.error('获取车辆列表失败', error)
  } finally {
    loading.value = false
  }
}

// Intersection Observer for scroll animations
let observer = null

const setupScrollAnimations = () => {
  observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        const section = entry.target.dataset.section
        if (section === 'features') featuresVisible.value = true
        if (section === 'vehicles') vehiclesVisible.value = true
        if (section === 'process') processVisible.value = true
        if (section === 'cta') ctaVisible.value = true
      }
    })
  }, { threshold: 0.2 })
  
  document.querySelectorAll('[data-section]').forEach(el => {
    observer.observe(el)
  })
}

onMounted(() => {
  fetchVehicles()
  setTimeout(setupScrollAnimations, 100)
})

onUnmounted(() => {
  if (observer) observer.disconnect()
})
</script>

<style scoped lang="scss">
// Variables
$primary: #667eea;
$primary-dark: #764ba2;
$text-primary: #1a1a2e;
$text-secondary: #64748b;
$text-muted: #94a3b8;
$bg-light: #f8fafc;
$white: #ffffff;
$radius-sm: 8px;
$radius-md: 12px;
$radius-lg: 16px;
$radius-xl: 24px;

// Animation Classes
.animate-fade-up {
  animation: fadeUp 0.8s ease forwards;
  opacity: 0;
}

.animate-fade-down {
  animation: fadeDown 0.8s ease forwards;
  opacity: 0;
}

.delay-1 { animation-delay: 0.1s; }
.delay-2 { animation-delay: 0.2s; }
.delay-3 { animation-delay: 0.3s; }
.delay-4 { animation-delay: 0.4s; }

@keyframes fadeUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes fadeDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(5deg); }
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.6; transform: scale(1.1); }
}

@keyframes shimmer {
  0% { background-position: -200% 0; }
  100% { background-position: 200% 0; }
}

@keyframes scrollDown {
  0% { transform: translateY(0); opacity: 1; }
  50% { transform: translateY(8px); opacity: 0.5; }
  100% { transform: translateY(0); opacity: 1; }
}

@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(60px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes scaleIn {
  from {
    opacity: 0;
    transform: scale(0.8);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

@keyframes glowPulse {
  0%, 100% { opacity: 0; transform: scale(0.8); }
  50% { opacity: 0.5; transform: scale(1.2); }
}

.home-page {
  // Hero Section
  .hero {
    position: relative;
    min-height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
    overflow: hidden;
    
    .hero-bg {
      position: absolute;
      inset: 0;
      
      .hero-pattern {
        position: absolute;
        inset: 0;
        background-image: radial-gradient(circle at 1px 1px, rgba(255,255,255,0.15) 1px, transparent 0);
        background-size: 40px 40px;
        animation: patternMove 20s linear infinite;
      }
      
      .hero-gradient {
        position: absolute;
        inset: 0;
        background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
      }
      
      .hero-shapes {
        position: absolute;
        inset: 0;
        overflow: hidden;
        
        .shape {
          position: absolute;
          border-radius: 50%;
          background: rgba(255,255,255,0.05);
          
          &.shape-1 {
            width: 400px;
            height: 400px;
            top: -100px;
            left: -100px;
            animation: float 15s ease-in-out infinite;
          }
          
          &.shape-2 {
            width: 300px;
            height: 300px;
            bottom: -50px;
            right: -50px;
            animation: float 12s ease-in-out infinite reverse;
          }
          
          &.shape-3 {
            width: 200px;
            height: 200px;
            top: 50%;
            left: 60%;
            animation: float 18s ease-in-out infinite;
          }
        }
      }
    }
    
    @keyframes patternMove {
      from { transform: translate(0, 0); }
      to { transform: translate(40px, 40px); }
    }
    
    .hero-content {
      position: relative;
      z-index: 1;
      text-align: center;
      padding: 0 24px;
      max-width: 800px;
      
      .hero-badge {
        display: inline-flex;
        align-items: center;
        gap: 8px;
        padding: 8px 20px;
        background: rgba(255,255,255,0.15);
        backdrop-filter: blur(10px);
        border-radius: 50px;
        color: $white;
        font-size: 14px;
        font-weight: 500;
        margin-bottom: 32px;
        border: 1px solid rgba(255,255,255,0.2);
        
        .badge-dot {
          width: 8px;
          height: 8px;
          background: #4ade80;
          border-radius: 50%;
          animation: pulse 2s infinite;
        }
      }
      
      .hero-title {
        font-size: clamp(40px, 8vw, 72px);
        font-weight: 800;
        color: $white;
        line-height: 1.1;
        margin-bottom: 24px;
        
        .title-line {
          display: block;
        }
        
        .title-highlight {
          display: block;
          background: linear-gradient(90deg, #fff 0%, rgba(255,255,255,0.8) 100%);
          -webkit-background-clip: text;
          -webkit-text-fill-color: transparent;
        }
      }
      
      .hero-subtitle {
        font-size: 20px;
        color: rgba(255,255,255,0.9);
        margin-bottom: 48px;
        font-weight: 400;
      }
      
      .hero-actions {
        display: flex;
        gap: 16px;
        justify-content: center;
        margin-bottom: 64px;
        
        .btn-primary {
          height: 56px;
          padding: 0 40px;
          font-size: 16px;
          font-weight: 600;
          background: $white;
          color: $primary;
          border: none;
          border-radius: 28px;
          
          &:hover {
            transform: translateY(-2px);
            box-shadow: 0 20px 40px rgba(0,0,0,0.2);
          }
        }
        
        .btn-ghost {
          height: 56px;
          padding: 0 40px;
          font-size: 16px;
          font-weight: 600;
          background: transparent;
          color: $white;
          border: 2px solid rgba(255,255,255,0.4);
          border-radius: 28px;
          
          &:hover {
            background: rgba(255,255,255,0.1);
            border-color: $white;
          }
        }
      }
      
      .hero-stats {
        display: flex;
        justify-content: center;
        align-items: center;
        gap: 48px;
        
        .stat-item {
          text-align: center;
          
          .stat-value {
            display: block;
            font-size: 36px;
            font-weight: 700;
            color: $white;
            line-height: 1;
            margin-bottom: 8px;
            
            .stat-plus {
              font-size: 24px;
              opacity: 0.8;
            }
          }
          
          .stat-label {
            font-size: 14px;
            color: rgba(255,255,255,0.8);
          }
        }
        
        .stat-divider {
          width: 1px;
          height: 48px;
          background: rgba(255,255,255,0.2);
        }
      }
    }
    
    .scroll-indicator {
      position: absolute;
      bottom: 40px;
      left: 0;
      right: 0;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      gap: 12px;
      color: rgba(255,255,255,0.6);
      font-size: 12px;
      animation: fadeUp 1s ease 1s forwards;
      opacity: 0;
      
      .mouse {
        width: 24px;
        height: 40px;
        border: 2px solid rgba(255,255,255,0.4);
        border-radius: 12px;
        position: relative;
        display: flex;
        justify-content: center;
        
        .wheel {
          width: 4px;
          height: 8px;
          background: rgba(255,255,255,0.6);
          border-radius: 2px;
          position: absolute;
          top: 8px;
          animation: scrollDown 1.5s ease infinite;
        }
      }
    }
  }
  
  // Container
  .container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 24px;
  }
  
  // Section Header
  .section-header {
    text-align: center;
    margin-bottom: 64px;
    
    .section-tag {
      display: inline-block;
      padding: 6px 16px;
      background: linear-gradient(135deg, rgba($primary, 0.1) 0%, rgba($primary-dark, 0.1) 100%);
      color: $primary;
      font-size: 14px;
      font-weight: 600;
      border-radius: 50px;
      margin-bottom: 16px;
    }
    
    .section-title {
      font-size: 40px;
      font-weight: 700;
      color: $text-primary;
      margin-bottom: 16px;
    }
    
    .section-desc {
      font-size: 16px;
      color: $text-secondary;
      max-width: 500px;
      margin: 0 auto;
    }
  }
  
  // Features Section
  .features {
    padding: 120px 0;
    background: $white;
    
    .section-header, .features-grid {
      opacity: 0;
      transform: translateY(40px);
      transition: all 0.8s cubic-bezier(0.4, 0, 0.2, 1);
    }
    
    &.section-visible {
      .section-header {
        opacity: 1;
        transform: translateY(0);
      }
      
      .features-grid {
        opacity: 1;
        transform: translateY(0);
        transition-delay: 0.2s;
      }
      
      .feature-card {
        animation: slideInUp 0.6s ease forwards;
        animation-delay: var(--delay);
      }
    }
    
    .features-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 24px;
    }
    
    .feature-card {
      position: relative;
      text-align: center;
      padding: 40px 24px;
      background: $white;
      border: 1px solid #e2e8f0;
      border-radius: $radius-lg;
      transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
      opacity: 0;
      overflow: hidden;
      
      .feature-glow {
        position: absolute;
        top: 50%;
        left: 50%;
        width: 150px;
        height: 150px;
        background: radial-gradient(circle, rgba($primary, 0.3) 0%, transparent 70%);
        border-radius: 50%;
        transform: translate(-50%, -50%) scale(0);
        transition: transform 0.5s ease;
        pointer-events: none;
      }
      
      &:hover {
        transform: translateY(-12px) scale(1.02);
        box-shadow: 0 25px 50px rgba(102, 126, 234, 0.15);
        border-color: rgba($primary, 0.2);
        
        .feature-icon {
          transform: scale(1.1) rotate(5deg);
          box-shadow: 0 15px 30px rgba(0,0,0,0.2);
        }
        
        .feature-title {
          color: $primary;
        }
      }
      
      .feature-icon {
        width: 72px;
        height: 72px;
        margin: 0 auto 24px;
        border-radius: $radius-md;
        display: flex;
        align-items: center;
        justify-content: center;
        color: $white;
        transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
      }
      
      .feature-title {
        font-size: 18px;
        transition: color 0.3s ease;
        font-weight: 600;
        color: $text-primary;
        margin-bottom: 12px;
      }
      
      .feature-desc {
        font-size: 14px;
        color: $text-secondary;
        line-height: 1.6;
      }
    }
  }
  
  // Vehicles Section
  .vehicles {
    padding: 120px 0;
    background: $bg-light;
    
    .vehicles-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 24px;
      min-height: 400px;
    }
    
    .vehicle-card {
      background: $white;
      border-radius: $radius-lg;
      overflow: hidden;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        transform: translateY(-8px);
        box-shadow: 0 20px 40px rgba(0,0,0,0.1);
        
        .vehicle-image img {
          transform: scale(1.05);
        }
      }
      
      .vehicle-image {
        position: relative;
        height: 180px;
        overflow: hidden;
        background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);
        
        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
          object-position: center;
          transition: transform 0.5s ease;
        }
        
        .vehicle-status {
          position: absolute;
          top: 12px;
          right: 12px;
          padding: 6px 12px;
          border-radius: 50px;
          font-size: 12px;
          font-weight: 600;
          
          &.available {
            background: rgba(74, 222, 128, 0.9);
            color: $white;
          }
          
          &.rented {
            background: rgba(148, 163, 184, 0.9);
            color: $white;
          }
        }
      }
      
      .vehicle-body {
        padding: 20px;
        
        .vehicle-category {
          display: inline-block;
          padding: 4px 10px;
          background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
          color: $white;
          font-size: 12px;
          font-weight: 500;
          border-radius: 50px;
          margin-bottom: 12px;
        }
        
        .vehicle-name {
          font-size: 18px;
          font-weight: 600;
          color: $text-primary;
          margin-bottom: 8px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }
        
        .vehicle-desc {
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
        
        .vehicle-meta {
          display: flex;
          gap: 16px;
          padding: 12px 0;
          border-top: 1px solid #f1f5f9;
          border-bottom: 1px solid #f1f5f9;
          margin-bottom: 16px;
          
          .meta-item {
            display: flex;
            align-items: center;
            gap: 4px;
            font-size: 13px;
            color: $text-secondary;
            
            .el-icon {
              font-size: 14px;
              color: $primary;
            }
          }
        }
        
        .vehicle-footer {
          display: flex;
          justify-content: space-between;
          align-items: center;
          
          .vehicle-price {
            .price-symbol {
              font-size: 14px;
              color: #ef4444;
              font-weight: 600;
            }
            
            .price-value {
              font-size: 24px;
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
    
    .section-action {
      text-align: center;
      margin-top: 48px;
      
      .el-button {
        height: 48px;
        padding: 0 32px;
        font-size: 15px;
        border-radius: 24px;
      }
    }
  }
  
  // Process Section
  .process {
    padding: 120px 0;
    background: $white;
    
    .process-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 24px;
    }
    
    .process-card {
      position: relative;
      text-align: center;
      padding: 40px 24px;
      background: $bg-light;
      border-radius: $radius-lg;
      transition: all 0.3s ease;
      
      &:hover {
        transform: translateY(-8px);
        box-shadow: 0 20px 40px rgba($primary, 0.15);
        
        .process-icon {
          background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
          color: $white;
        }
        
        .process-number {
          color: $primary;
        }
      }
      
      .process-number {
        position: absolute;
        top: 16px;
        right: 20px;
        font-size: 48px;
        font-weight: 800;
        color: #e2e8f0;
        line-height: 1;
        transition: color 0.3s ease;
      }
      
      .process-icon {
        width: 72px;
        height: 72px;
        margin: 0 auto 24px;
        background: $white;
        border-radius: $radius-md;
        display: flex;
        align-items: center;
        justify-content: center;
        color: $primary;
        transition: all 0.3s ease;
        box-shadow: 0 4px 12px rgba(0,0,0,0.05);
      }
      
      .process-title {
        font-size: 18px;
        font-weight: 600;
        color: $text-primary;
        margin-bottom: 12px;
      }
      
      .process-desc {
        font-size: 14px;
        color: $text-secondary;
        line-height: 1.6;
      }
    }
  }
  
  // CTA Section
  .cta {
    padding: 100px 0;
    background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
    
    .cta-content {
      text-align: center;
      
      .cta-title {
        font-size: 36px;
        font-weight: 700;
        color: $white;
        margin-bottom: 16px;
      }
      
      .cta-desc {
        font-size: 18px;
        color: rgba(255,255,255,0.9);
        margin-bottom: 40px;
      }
      
      .cta-actions {
        display: flex;
        gap: 16px;
        justify-content: center;
        
        .el-button--primary {
          height: 52px;
          padding: 0 36px;
          font-size: 16px;
          font-weight: 600;
          background: $white;
          color: $primary;
          border: none;
          border-radius: 26px;
          
          &:hover {
            transform: translateY(-2px);
            box-shadow: 0 12px 24px rgba(0,0,0,0.2);
          }
        }
        
        .btn-light {
          height: 52px;
          padding: 0 36px;
          font-size: 16px;
          font-weight: 600;
          background: transparent;
          color: $white;
          border: 2px solid rgba(255,255,255,0.4);
          border-radius: 26px;
          
          &:hover {
            background: rgba(255,255,255,0.1);
            border-color: $white;
          }
        }
      }
    }
  }
  
  // Animations
  @keyframes pulse {
    0%, 100% { opacity: 1; }
    50% { opacity: 0.5; }
  }
  
  // Responsive
  @media (max-width: 1024px) {
    .features .features-grid,
    .vehicles .vehicles-grid,
    .process .process-grid {
      grid-template-columns: repeat(2, 1fr);
    }
  }
  
  @media (max-width: 768px) {
    .hero {
      min-height: auto;
      padding: 120px 0 80px;
      
      .hero-content {
        .hero-title {
          font-size: 36px;
        }
        
        .hero-subtitle {
          font-size: 16px;
          margin-bottom: 32px;
        }
        
        .hero-actions {
          flex-direction: column;
          margin-bottom: 48px;
          
          .btn-primary, .btn-ghost {
            width: 100%;
          }
        }
        
        .hero-stats {
          flex-direction: column;
          gap: 24px;
          
          .stat-divider {
            width: 48px;
            height: 1px;
          }
        }
      }
    }
    
    .features, .vehicles, .process {
      padding: 80px 0;
    }
    
    .section-header {
      margin-bottom: 48px;
      
      .section-title {
        font-size: 28px;
      }
    }
    
    .cta {
      padding: 60px 0;
      
      .cta-content {
        .cta-title {
          font-size: 24px;
        }
        
        .cta-actions {
          flex-direction: column;
          
          .el-button--primary, .btn-light {
            width: 100%;
          }
        }
      }
    }
  }
}
</style>
