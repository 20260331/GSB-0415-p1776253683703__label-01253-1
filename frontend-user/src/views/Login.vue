<template>
  <div class="login-container">
    <!-- 背景装饰 -->
    <div class="background-decoration">
      <div class="decoration-circle circle-1"></div>
      <div class="decoration-circle circle-2"></div>
      <div class="decoration-circle circle-3"></div>
      <div class="floating-car car-1">
        <el-icon><Van /></el-icon>
      </div>
      <div class="floating-car car-2">
        <el-icon><Promotion /></el-icon>
      </div>
    </div>
    
    <!-- 左侧展示区 -->
    <div class="login-showcase">
      <div class="showcase-content">
        <div class="logo-section">
          <div class="logo-icon">
            <el-icon><Van /></el-icon>
          </div>
          <h1 class="brand-name">稳驾到</h1>
          <p class="brand-slogan">让每一次出行都成为美好回忆</p>
        </div>
        
        <div class="features-list">
          <div class="feature-item" v-for="(feature, index) in features" :key="index">
            <div class="feature-icon">
              <el-icon>
                <component :is="feature.icon" />
              </el-icon>
            </div>
            <div class="feature-content">
              <h3>{{ feature.title }}</h3>
              <p>{{ feature.description }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 右侧登录区 -->
    <div class="login-section">
      <div class="login-card">
        <div class="card-header">
          <h2>欢迎回来</h2>
          <p>登录您的稳驾到账户，开启精彩旅程</p>
        </div>
        
        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="rules"
          class="login-form"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username" class="form-item-custom">
            <div class="input-label">
              <el-icon><User /></el-icon>
              <span>用户名</span>
            </div>
            <el-input
              v-model="loginForm.username"
              placeholder="请输入您的用户名"
              size="large"
              class="custom-input"
            >
              <template #prefix>
                <el-icon class="input-prefix-icon"><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item prop="password" class="form-item-custom">
            <div class="input-label">
              <el-icon><Lock /></el-icon>
              <span>密码</span>
            </div>
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入您的密码"
              size="large"
              show-password
              class="custom-input"
            >
              <template #prefix>
                <el-icon class="input-prefix-icon"><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <el-button
            type="primary"
            size="large"
            @click="handleLogin"
            class="login-button"
          >
            <el-icon><Right /></el-icon>
            立即登录
          </el-button>
          
          <div class="form-footer">
            <span>还没有账号？</span>
            <router-link to="/register" class="register-link">
              立即注册
              <el-icon><ArrowRight /></el-icon>
            </router-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElLoading, ElMessage } from 'element-plus'
import { 
  Van, 
  Promotion, 
  User, 
  Lock, 
  Right, 
  ArrowRight,
  CircleCheck,
  Clock,
  Star
} from '@element-plus/icons-vue'

const userStore = useUserStore()
const loginFormRef = ref(null)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ]
}

const features = [
  {
    icon: 'CircleCheck',
    title: '品质保证',
    description: '严格车辆检测，确保每一辆车都处于最佳状态'
  },
  {
    icon: 'Clock',
    title: '便捷租赁',
    description: '在线预订，快速取车，让租车变得简单高效'
  },
  {
    icon: 'Star',
    title: '优质服务',
    description: '7×24小时客服支持，随时为您提供帮助'
  }
]

const handleLogin = async () => {
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      const loadingInstance = ElLoading.service({
        lock: true,
        text: '正在登录...',
        background: 'rgba(255, 255, 255, 0.9)'
      })
      
      const minLoadingTime = new Promise(resolve => setTimeout(resolve, 1500))
      
      try {
        await Promise.all([userStore.login(loginForm), minLoadingTime])
        loadingInstance.close()
        setTimeout(() => {
          ElMessage.success('登录成功')
        }, 100)
      } catch (error) {
        await minLoadingTime
        loadingInstance.close()
        console.error('登录失败', error)
      }
    }
  })
}
</script>

<style scoped lang="scss">
.login-container {
  position: relative;
  display: flex;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  
  // 背景装饰
  .background-decoration {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    overflow: hidden;
    pointer-events: none;
    z-index: 0;
    
    .decoration-circle {
      position: absolute;
      border-radius: 50%;
      background: rgba(255, 255, 255, 0.05);
      backdrop-filter: blur(100px);
      
      &.circle-1 {
        width: 600px;
        height: 600px;
        top: -200px;
        left: -200px;
        animation: float 20s ease-in-out infinite;
      }
      
      &.circle-2 {
        width: 400px;
        height: 400px;
        bottom: -100px;
        right: -100px;
        animation: float 15s ease-in-out infinite reverse;
      }
      
      &.circle-3 {
        width: 300px;
        height: 300px;
        top: 50%;
        left: 30%;
        animation: float 25s ease-in-out infinite;
      }
    }
    
    .floating-car {
      position: absolute;
      color: rgba(255, 255, 255, 0.1);
      font-size: 120px;
      
      &.car-1 {
        top: 15%;
        left: 20%;
        animation: float 10s ease-in-out infinite;
      }
      
      &.car-2 {
        bottom: 20%;
        right: 15%;
        animation: float 12s ease-in-out infinite reverse;
      }
    }
  }
  
  // 左侧展示区
  .login-showcase {
    position: relative;
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 80px;
    z-index: 1;
    
    .showcase-content {
      max-width: 600px;
      color: #ffffff;
      
      .logo-section {
        margin-bottom: 80px;
        animation: fadeInUp 0.8s ease-out;
        
        .logo-icon {
          width: 80px;
          height: 80px;
          background: rgba(255, 255, 255, 0.15);
          border-radius: 20px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 40px;
          margin-bottom: 24px;
          backdrop-filter: blur(10px);
          border: 2px solid rgba(255, 255, 255, 0.2);
          box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
        }
        
        .brand-name {
          font-size: 48px;
          font-weight: 700;
          margin-bottom: 16px;
          letter-spacing: 2px;
          text-shadow: 0 2px 20px rgba(0, 0, 0, 0.2);
        }
        
        .brand-slogan {
          font-size: 20px;
          opacity: 0.9;
          line-height: 1.6;
        }
      }
      
      .features-list {
        margin-bottom: 60px;
        
        .feature-item {
          display: flex;
          align-items: flex-start;
          gap: 20px;
          margin-bottom: 32px;
          animation: fadeInLeft 0.8s ease-out;
          animation-fill-mode: both;
          
          &:nth-child(1) { animation-delay: 0.2s; }
          &:nth-child(2) { animation-delay: 0.4s; }
          &:nth-child(3) { animation-delay: 0.6s; }
          
          .feature-icon {
            width: 56px;
            height: 56px;
            background: rgba(255, 255, 255, 0.15);
            border-radius: 14px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 28px;
            flex-shrink: 0;
            backdrop-filter: blur(10px);
            border: 2px solid rgba(255, 255, 255, 0.2);
          }
          
          .feature-content {
            flex: 1;
            
            h3 {
              font-size: 20px;
              font-weight: 600;
              margin-bottom: 8px;
            }
            
            p {
              font-size: 15px;
              opacity: 0.85;
              line-height: 1.6;
            }
          }
        }
      }
    }
  }
  
  // 右侧登录区
  .login-section {
    position: relative;
    width: 550px;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 40px;
    background: rgba(255, 255, 255, 0.98);
    backdrop-filter: blur(20px);
    box-shadow: -10px 0 50px rgba(0, 0, 0, 0.1);
    z-index: 1;
    
    .login-card {
      width: 100%;
      max-width: 450px;
      animation: fadeInRight 0.8s ease-out;
      
      .card-header {
        margin-bottom: 40px;
        
        h2 {
          font-size: 32px;
          font-weight: 700;
          color: #1a1a1a;
          margin-bottom: 12px;
        }
        
        p {
          font-size: 15px;
          color: #666;
          line-height: 1.6;
        }
      }
      
      .login-form {
        .form-item-custom {
          margin-bottom: 24px;
          
          .input-label {
            display: flex;
            align-items: center;
            gap: 8px;
            margin-bottom: 8px;
            color: #333;
            font-size: 14px;
            font-weight: 600;
            
            .el-icon {
              font-size: 16px;
              color: #667eea;
            }
          }
          
          .custom-input {
            :deep(.el-input__wrapper) {
              padding: 14px 16px;
              border-radius: 12px;
              box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
              transition: all 0.3s ease;
              
              &:hover {
                box-shadow: 0 4px 12px rgba(102, 126, 234, 0.1);
              }
              
              &.is-focus {
                box-shadow: 0 4px 16px rgba(102, 126, 234, 0.2);
                border-color: #667eea;
              }
            }
            
            :deep(.el-input__inner) {
              font-size: 15px;
            }
            
            .input-prefix-icon {
              color: #667eea;
              font-size: 18px;
            }
          }
        }
        
        .login-button {
          width: 100%;
          height: 52px;
          font-size: 16px;
          font-weight: 600;
          border-radius: 12px;
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          border: none;
          box-shadow: 0 4px 16px rgba(102, 126, 234, 0.3);
          transition: all 0.3s ease;
          margin-top: 8px;
          
          span {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
          }
          
          &:hover {
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
          }
          
          &:active {
            transform: translateY(0);
          }
        }
        
        .form-footer {
          text-align: center;
          font-size: 14px;
          color: #666;
          margin-top: 24px;
          position: relative;
          z-index: 10;
          
          .register-link {
            display: inline-flex;
            align-items: center;
            gap: 4px;
            color: #667eea;
            text-decoration: none;
            font-weight: 600;
            margin-left: 4px;
            transition: all 0.3s ease;
            cursor: pointer;
            
            .el-icon {
              font-size: 14px;
              transition: transform 0.3s ease;
            }
            
            &:hover {
              color: #764ba2;
              
              .el-icon {
                transform: translateX(4px);
              }
            }
          }
        }
      }
      
    }
  }
  
  // 动画定义
  @keyframes float {
    0%, 100% {
      transform: translateY(0) rotate(0deg);
    }
    50% {
      transform: translateY(-20px) rotate(5deg);
    }
  }
  
  @keyframes fadeInUp {
    from {
      opacity: 0;
      transform: translateY(30px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }
  
  @keyframes fadeInLeft {
    from {
      opacity: 0;
      transform: translateX(-30px);
    }
    to {
      opacity: 1;
      transform: translateX(0);
    }
  }
  
  @keyframes fadeInRight {
    from {
      opacity: 0;
      transform: translateX(30px);
    }
    to {
      opacity: 1;
      transform: translateX(0);
    }
  }
  
  // 响应式设计
  @media screen and (max-width: 1200px) {
    flex-direction: column;
    
    .login-showcase {
      flex: none;
      width: 100%;
      min-height: auto;
      padding: 40px;
      
      .showcase-content {
        .logo-section {
          margin-bottom: 40px;
          
          .brand-name {
            font-size: 36px;
          }
          
          .brand-slogan {
            font-size: 16px;
          }
        }
        
        .features-list {
          display: none;
        }
      }
    }
    
    .login-section {
      width: 100%;
      max-width: 500px;
      margin: 0 auto;
      background: #fff;
      border-radius: 24px 24px 0 0;
    }
  }
  
  @media screen and (max-width: 768px) {
    .login-showcase {
      padding: 24px;
      
      .showcase-content {
        .logo-section {
          margin-bottom: 24px;
          
          .logo-icon {
            width: 60px;
            height: 60px;
            font-size: 32px;
          }
          
          .brand-name {
            font-size: 28px;
          }
        }
      }
    }
    
    .login-section {
      padding: 24px;
      
      .login-card {
        .card-header {
          margin-bottom: 32px;
          
          h2 {
            font-size: 26px;
          }
        }
      }
    }
  }
}
</style>
