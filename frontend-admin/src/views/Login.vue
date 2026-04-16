<template>
  <div class="login-container">
    <!-- 背景装饰 -->
    <div class="background-decoration">
      <div class="decoration-circle circle-1"></div>
      <div class="decoration-circle circle-2"></div>
      <div class="decoration-circle circle-3"></div>
      <div class="grid-pattern"></div>
    </div>
    
    <!-- 左侧品牌区 -->
    <div class="brand-section">
      <div class="brand-content">
        <div class="logo-wrapper">
          <div class="logo-icon">
            <el-icon><Van /></el-icon>
          </div>
          <div class="logo-glow"></div>
        </div>
        <h1 class="brand-title">稳驾到</h1>
        <p class="brand-subtitle">汽车租赁管理系统</p>
        
        <div class="feature-list">
          <div class="feature-item">
            <el-icon><DataAnalysis /></el-icon>
            <span>数据可视化分析</span>
          </div>
          <div class="feature-item">
            <el-icon><Setting /></el-icon>
            <span>车辆订单管理</span>
          </div>
          <div class="feature-item">
            <el-icon><User /></el-icon>
            <span>用户权限控制</span>
          </div>
        </div>
        
        <div class="brand-footer">
          <p>© 2026 稳驾到汽车租赁 · 管理后台</p>
        </div>
      </div>
    </div>
    
    <!-- 右侧登录区 -->
    <div class="login-section">
      <div class="login-card">
        <div class="card-header">
          <div class="welcome-icon">
            <el-icon><Avatar /></el-icon>
          </div>
          <h2>欢迎回来</h2>
          <p>请登录您的管理员账户</p>
        </div>
        
        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="rules"
          class="login-form"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username" class="form-item-custom">
            <div class="input-wrapper">
              <el-input
                v-model="loginForm.username"
                placeholder="请输入用户名"
                size="large"
                class="custom-input"
              >
                <template #prefix>
                  <el-icon class="input-icon"><User /></el-icon>
                </template>
              </el-input>
            </div>
          </el-form-item>
          
          <el-form-item prop="password" class="form-item-custom">
            <div class="input-wrapper">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                size="large"
                show-password
                class="custom-input"
              >
                <template #prefix>
                  <el-icon class="input-icon"><Lock /></el-icon>
                </template>
              </el-input>
            </div>
          </el-form-item>
          
          <div class="form-options">
            <el-checkbox v-model="rememberMe">记住我</el-checkbox>
          </div>
          
          <el-button
            type="primary"
            size="large"
            @click="handleLogin"
            class="login-button"
          >
            <el-icon><Right /></el-icon>
            <span>登录系统</span>
          </el-button>
        </el-form>
        
        <div class="login-footer">
          <div class="divider">
            <span>测试账号</span>
          </div>
          <div class="test-account">
            <el-icon><InfoFilled /></el-icon>
            <span>admin / admin123</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElLoading, ElMessage } from 'element-plus'
import { Van, DataAnalysis, Setting, User, Lock, Right, Avatar, InfoFilled } from '@element-plus/icons-vue'

const userStore = useUserStore()
const loginFormRef = ref(null)
const rememberMe = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ]
}

// 页面加载时检查是否有保存的登录信息
onMounted(() => {
  const savedLogin = localStorage.getItem('admin_remember_login')
  if (savedLogin) {
    try {
      const { username, password } = JSON.parse(savedLogin)
      loginForm.username = username
      loginForm.password = password
      rememberMe.value = true
    } catch (e) {
      localStorage.removeItem('admin_remember_login')
    }
  }
})

const handleLogin = async () => {
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      // 处理记住我功能
      if (rememberMe.value) {
        localStorage.setItem('admin_remember_login', JSON.stringify({
          username: loginForm.username,
          password: loginForm.password
        }))
      } else {
        localStorage.removeItem('admin_remember_login')
      }
      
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
$primary: #667eea;
$primary-dark: #764ba2;

.login-container {
  position: relative;
  display: flex;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
  
  // 背景装饰
  .background-decoration {
    position: absolute;
    inset: 0;
    pointer-events: none;
    overflow: hidden;
    
    .decoration-circle {
      position: absolute;
      border-radius: 50%;
      background: rgba(255, 255, 255, 0.03);
      
      &.circle-1 {
        width: 500px;
        height: 500px;
        top: -150px;
        left: -150px;
        animation: float 20s ease-in-out infinite;
      }
      
      &.circle-2 {
        width: 350px;
        height: 350px;
        bottom: -100px;
        right: 30%;
        animation: float 15s ease-in-out infinite reverse;
      }
      
      &.circle-3 {
        width: 200px;
        height: 200px;
        top: 40%;
        left: 25%;
        animation: float 18s ease-in-out infinite;
      }
    }
    
    .grid-pattern {
      position: absolute;
      inset: 0;
      background-image: 
        linear-gradient(rgba(255,255,255,0.03) 1px, transparent 1px),
        linear-gradient(90deg, rgba(255,255,255,0.03) 1px, transparent 1px);
      background-size: 60px 60px;
    }
  }
  
  // 左侧品牌区
  .brand-section {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 60px;
    position: relative;
    z-index: 1;
    
    .brand-content {
      max-width: 400px;
      color: #fff;
      text-align: center;
      
      .logo-wrapper {
        position: relative;
        width: 100px;
        height: 100px;
        margin: 0 auto 32px;
        
        .logo-icon {
          width: 100%;
          height: 100%;
          background: rgba(255, 255, 255, 0.15);
          border-radius: 28px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 48px;
          backdrop-filter: blur(10px);
          border: 2px solid rgba(255, 255, 255, 0.2);
          position: relative;
          z-index: 1;
          animation: logoFloat 6s ease-in-out infinite;
        }
        
        .logo-glow {
          position: absolute;
          inset: -10px;
          background: radial-gradient(circle, rgba(255,255,255,0.3) 0%, transparent 70%);
          border-radius: 50%;
          animation: glowPulse 3s ease-in-out infinite;
        }
      }
      
      .brand-title {
        font-size: 48px;
        font-weight: 700;
        margin-bottom: 12px;
        letter-spacing: 4px;
        text-shadow: 0 4px 20px rgba(0,0,0,0.2);
      }
      
      .brand-subtitle {
        font-size: 18px;
        opacity: 0.9;
        margin-bottom: 60px;
        letter-spacing: 2px;
      }
      
      .feature-list {
        display: flex;
        flex-direction: column;
        gap: 20px;
        margin-bottom: 60px;
        
        .feature-item {
          display: flex;
          align-items: center;
          justify-content: center;
          gap: 12px;
          padding: 16px 24px;
          background: rgba(255, 255, 255, 0.1);
          border-radius: 12px;
          backdrop-filter: blur(10px);
          border: 1px solid rgba(255, 255, 255, 0.1);
          transition: all 0.3s ease;
          
          &:hover {
            background: rgba(255, 255, 255, 0.15);
            transform: translateX(8px);
          }
          
          .el-icon {
            font-size: 22px;
          }
          
          span {
            font-size: 15px;
            font-weight: 500;
          }
        }
      }
      
      .brand-footer {
        p {
          font-size: 13px;
          opacity: 0.6;
        }
      }
    }
  }
  
  // 右侧登录区
  .login-section {
    width: 520px;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 40px;
    background: rgba(255, 255, 255, 0.98);
    box-shadow: -20px 0 60px rgba(0, 0, 0, 0.1);
    position: relative;
    z-index: 1;
    
    .login-card {
      width: 100%;
      max-width: 380px;
      
      .card-header {
        text-align: center;
        margin-bottom: 40px;
        
        .welcome-icon {
          width: 72px;
          height: 72px;
          margin: 0 auto 20px;
          background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
          border-radius: 20px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 32px;
          color: #fff;
          box-shadow: 0 8px 24px rgba($primary, 0.3);
        }
        
        h2 {
          font-size: 28px;
          font-weight: 700;
          color: #1a1a2e;
          margin-bottom: 8px;
        }
        
        p {
          font-size: 15px;
          color: #64748b;
        }
      }
      
      .login-form {
        .form-item-custom {
          margin-bottom: 24px;
          
          :deep(.el-form-item__content) {
            width: 100%;
          }
          
          .input-wrapper {
            width: 100%;
            
            .custom-input {
              width: 100%;
              
              :deep(.el-input__wrapper) {
                padding: 16px 18px;
                border-radius: 14px;
                box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
                border: 2px solid #f0f0f0;
                transition: all 0.3s ease;
                
                &:hover {
                  border-color: rgba($primary, 0.3);
                }
                
                &.is-focus {
                  border-color: $primary;
                  box-shadow: 0 4px 16px rgba($primary, 0.15);
                }
              }
              
              :deep(.el-input__inner) {
                font-size: 15px;
              }
              
              .input-icon {
                font-size: 20px;
                color: $primary;
              }
            }
          }
        }
        
        .form-options {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 28px;
          
          :deep(.el-checkbox__label) {
            color: #64748b;
            font-size: 14px;
          }
        }
        
        .login-button {
          width: 100%;
          height: 54px;
          font-size: 16px;
          font-weight: 600;
          border-radius: 14px;
          background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
          border: none;
          box-shadow: 0 8px 24px rgba($primary, 0.35);
          transition: all 0.3s ease;
          
          span {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
          }
          
          &:hover {
            transform: translateY(-2px);
            box-shadow: 0 12px 28px rgba($primary, 0.45);
          }
          
          &:active {
            transform: translateY(0);
          }
        }
      }
      
      .login-footer {
        margin-top: 36px;
        
        .divider {
          display: flex;
          align-items: center;
          margin-bottom: 16px;
          
          &::before, &::after {
            content: '';
            flex: 1;
            height: 1px;
            background: #e2e8f0;
          }
          
          span {
            padding: 0 16px;
            font-size: 13px;
            color: #94a3b8;
          }
        }
        
        .test-account {
          display: flex;
          align-items: center;
          justify-content: center;
          gap: 8px;
          padding: 14px 20px;
          background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
          border-radius: 12px;
          border: 1px dashed #e2e8f0;
          
          .el-icon {
            font-size: 18px;
            color: $primary;
          }
          
          span {
            font-size: 14px;
            color: #64748b;
            font-family: 'Monaco', 'Menlo', monospace;
            letter-spacing: 1px;
          }
        }
      }
    }
  }
  
  // 动画
  @keyframes float {
    0%, 100% { transform: translateY(0) rotate(0deg); }
    50% { transform: translateY(-20px) rotate(3deg); }
  }
  
  @keyframes logoFloat {
    0%, 100% { transform: translateY(0); }
    50% { transform: translateY(-8px); }
  }
  
  @keyframes glowPulse {
    0%, 100% { opacity: 0.5; transform: scale(1); }
    50% { opacity: 1; transform: scale(1.1); }
  }
  
  // 响应式
  @media (max-width: 1024px) {
    flex-direction: column;
    
    .brand-section {
      flex: none;
      padding: 40px 24px;
      
      .brand-content {
        .logo-wrapper {
          width: 72px;
          height: 72px;
          margin-bottom: 20px;
          
          .logo-icon {
            font-size: 36px;
            border-radius: 20px;
          }
        }
        
        .brand-title {
          font-size: 32px;
        }
        
        .brand-subtitle {
          margin-bottom: 0;
        }
        
        .feature-list, .brand-footer {
          display: none;
        }
      }
    }
    
    .login-section {
      width: 100%;
      flex: 1;
      border-radius: 32px 32px 0 0;
      box-shadow: 0 -10px 40px rgba(0, 0, 0, 0.1);
    }
  }
}
</style>
