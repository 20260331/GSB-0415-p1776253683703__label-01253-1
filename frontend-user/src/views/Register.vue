<template>
  <div class="register-container">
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
    <div class="register-showcase">
      <div class="showcase-content">
        <div class="logo-section">
          <div class="logo-icon">
            <el-icon><Van /></el-icon>
          </div>
          <h1 class="brand-name">稳驾到</h1>
          <p class="brand-slogan">开启您的租车之旅</p>
        </div>
        
        <div class="benefits-list">
          <div class="benefit-item" v-for="(benefit, index) in benefits" :key="index">
            <div class="benefit-icon">
              <el-icon>
                <component :is="benefit.icon" />
              </el-icon>
            </div>
            <div class="benefit-content">
              <h3>{{ benefit.title }}</h3>
              <p>{{ benefit.description }}</p>
            </div>
          </div>
        </div>
        
        <div class="trust-badges">
          <div class="badge-item">
            <el-icon><CircleCheckFilled /></el-icon>
            <span>实名认证</span>
          </div>
          <div class="badge-item">
            <el-icon><Lock /></el-icon>
            <span>信息安全</span>
          </div>
          <div class="badge-item">
            <el-icon><Medal /></el-icon>
            <span>品质保证</span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 右侧注册区 -->
    <div class="register-section">
      <div class="register-card">
        <div class="card-header">
          <h2>创建账户</h2>
          <p>加入稳驾到，享受便捷租车服务</p>
        </div>
        
        <el-form
          ref="registerFormRef"
          :model="registerForm"
          :rules="rules"
          class="register-form"
        >
          <el-form-item prop="username" class="form-item-custom">
            <div class="input-label">
              <el-icon><User /></el-icon>
              <span>用户名</span>
            </div>
            <el-input
              v-model="registerForm.username"
              placeholder="请输入用户名（3-20个字符）"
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
              v-model="registerForm.password"
              type="password"
              placeholder="请输入密码（至少6位）"
              size="large"
              show-password
              class="custom-input"
            >
              <template #prefix>
                <el-icon class="input-prefix-icon"><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item prop="realName" class="form-item-custom">
            <div class="input-label">
              <el-icon><UserFilled /></el-icon>
              <span>真实姓名</span>
            </div>
            <el-input
              v-model="registerForm.realName"
              placeholder="请输入您的真实姓名"
              size="large"
              class="custom-input"
            >
              <template #prefix>
                <el-icon class="input-prefix-icon"><UserFilled /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item prop="phone" class="form-item-custom">
            <div class="input-label">
              <el-icon><Iphone /></el-icon>
              <span>手机号码</span>
            </div>
            <el-input
              v-model="registerForm.phone"
              placeholder="请输入手机号码"
              size="large"
              class="custom-input"
            >
              <template #prefix>
                <el-icon class="input-prefix-icon"><Iphone /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <div class="agreement-section">
            <el-checkbox v-model="agreed">
              我已阅读并同意
            </el-checkbox>
            <div class="agreement-links">
              <el-button type="primary" link @click="showAgreement('user')">《用户协议》</el-button>
              <span>和</span>
              <el-button type="primary" link @click="showAgreement('privacy')">《隐私政策》</el-button>
            </div>
          </div>
          
          <el-button
            type="primary"
            size="large"
            :disabled="!agreed"
            @click="handleRegister"
            class="register-button"
          >
            <el-icon><Right /></el-icon>
            立即注册
          </el-button>
          
          <div class="form-footer">
            <span>已有账号？</span>
            <router-link to="/login" class="login-link">
              立即登录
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
import { useRouter } from 'vue-router'
import { register } from '@/api/auth'
import { ElMessage, ElLoading, ElMessageBox } from 'element-plus'
import {
  Van,
  Promotion,
  User,
  UserFilled,
  Lock,
  Iphone,
  Right,
  ArrowRight,
  CircleCheckFilled,
  Medal,
  Present,
  Timer,
  Service
} from '@element-plus/icons-vue'

const router = useRouter()
const registerFormRef = ref(null)
const agreed = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  realName: '',
  phone: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ]
}

const benefits = [
  {
    icon: 'Present',
    title: '新人专享',
    description: '注册即送200元优惠券大礼包'
  },
  {
    icon: 'Timer',
    title: '快速审核',
    description: '10分钟内完成账号审核，即刻用车'
  },
  {
    icon: 'Service',
    title: '专属客服',
    description: '一对一专属客服，全程贴心服务'
  }
]

const showAgreement = (type) => {
  const title = type === 'user' ? '用户协议' : '隐私政策'
  const content = type === 'user' 
    ? '欢迎使用稳驾到汽车租赁服务。本协议是您与稳驾到之间关于使用本平台服务的法律协议。使用本服务即表示您同意遵守本协议的所有条款。\n\n1. 服务内容：稳驾到为用户提供汽车租赁信息展示、在线预订、支付等服务。\n\n2. 用户责任：用户应提供真实、准确的个人信息，并对账户安全负责。\n\n3. 租赁规则：用户需遵守交通法规，爱护租赁车辆，按时归还。'
    : '稳驾到非常重视用户隐私保护。本政策说明我们如何收集、使用和保护您的个人信息。\n\n1. 信息收集：我们收集您的姓名、手机号、身份证号等必要信息用于提供服务。\n\n2. 信息使用：您的信息仅用于订单处理、客户服务和安全验证。\n\n3. 信息保护：我们采用加密技术保护您的数据安全，不会向第三方出售您的信息。'
  
  ElMessageBox.alert(content, title, {
    confirmButtonText: '我知道了',
    customClass: 'agreement-dialog'
  })
}

const handleRegister = async () => {
  if (!agreed.value) {
    ElMessage.warning('请先同意用户协议和隐私政策')
    return
  }
  
  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      const loadingInstance = ElLoading.service({
        lock: true,
        text: '正在注册...',
        background: 'rgba(255, 255, 255, 0.9)'
      })
      
      const minLoadingTime = new Promise(resolve => setTimeout(resolve, 1500))
      
      try {
        await Promise.all([register(registerForm), minLoadingTime])
        loadingInstance.close()
        ElMessage.success('注册成功，请登录')
        router.push('/login')
      } catch (error) {
        await minLoadingTime
        loadingInstance.close()
        console.error('注册失败', error)
      }
    }
  })
}
</script>

<style scoped lang="scss">
.register-container {
  position: relative;
  display: flex;
  width: 100vw;
  min-height: 100vh;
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
  .register-showcase {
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
      
      .benefits-list {
        margin-bottom: 60px;
        
        .benefit-item {
          display: flex;
          align-items: flex-start;
          gap: 20px;
          margin-bottom: 32px;
          animation: fadeInLeft 0.8s ease-out;
          animation-fill-mode: both;
          
          &:nth-child(1) { animation-delay: 0.2s; }
          &:nth-child(2) { animation-delay: 0.4s; }
          &:nth-child(3) { animation-delay: 0.6s; }
          
          .benefit-icon {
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
          
          .benefit-content {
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
      
      .trust-badges {
        display: flex;
        gap: 20px;
        padding: 24px;
        background: rgba(255, 255, 255, 0.1);
        border-radius: 16px;
        backdrop-filter: blur(20px);
        border: 2px solid rgba(255, 255, 255, 0.15);
        animation: fadeInUp 0.8s ease-out 0.8s;
        animation-fill-mode: both;
        
        .badge-item {
          flex: 1;
          display: flex;
          flex-direction: column;
          align-items: center;
          gap: 8px;
          
          .el-icon {
            font-size: 32px;
          }
          
          span {
            font-size: 14px;
            font-weight: 500;
          }
        }
      }
    }
  }
  
  // 右侧注册区
  .register-section {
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
    overflow-y: auto;
    
    .register-card {
      width: 100%;
      max-width: 450px;
      animation: fadeInRight 0.8s ease-out;
      
      .card-header {
        margin-bottom: 32px;
        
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
      
      .register-form {
        .form-item-custom {
          margin-bottom: 20px;
          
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
        
        .agreement-section {
          margin-bottom: 24px;
          display: flex;
          align-items: center;
          flex-wrap: wrap;
          gap: 4px;
          
          :deep(.el-checkbox) {
            margin-right: 0;
            
            .el-checkbox__label {
              font-size: 13px;
              color: #666;
              padding-left: 8px;
            }
          }
          
          .agreement-links {
            display: flex;
            align-items: center;
            gap: 2px;
            
            span {
              font-size: 13px;
              color: #666;
            }
            
            .el-button {
              font-size: 13px;
              font-weight: 600;
              padding: 4px 8px;
              border-radius: 6px;
              transition: all 0.3s ease;
              
              &:hover {
                background: rgba(102, 126, 234, 0.1);
                transform: translateY(-1px);
              }
            }
          }
        }
        
        .register-button {
          width: 100%;
          height: 52px;
          font-size: 16px;
          font-weight: 600;
          border-radius: 12px;
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          border: none;
          box-shadow: 0 4px 16px rgba(102, 126, 234, 0.3);
          transition: all 0.3s ease;
          margin-bottom: 24px;
          
          span {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
          }
          
          &:hover:not(:disabled) {
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
          }
          
          &:active:not(:disabled) {
            transform: translateY(0);
          }
          
          &:disabled {
            background: #e0e0e0;
            color: #999;
            cursor: not-allowed;
            box-shadow: none;
          }
        }
        
        .form-footer {
          text-align: center;
          font-size: 14px;
          color: #666;
          
          .login-link {
            display: inline-flex;
            align-items: center;
            gap: 4px;
            color: #667eea;
            text-decoration: none;
            font-weight: 600;
            margin-left: 4px;
            transition: all 0.3s ease;
            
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
    
    .register-showcase {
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
        
        .benefits-list {
          display: none;
        }
        
        .trust-badges {
          padding: 20px;
          gap: 16px;
        }
      }
    }
    
    .register-section {
      width: 100%;
      max-width: 500px;
      margin: 0 auto;
      background: #fff;
      border-radius: 24px 24px 0 0;
    }
  }
  
  @media screen and (max-width: 768px) {
    .register-showcase {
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
        
        .trust-badges {
          flex-direction: column;
          gap: 12px;
          
          .badge-item {
            flex-direction: row;
            justify-content: flex-start;
            padding: 8px;
          }
        }
      }
    }
    
    .register-section {
      padding: 24px;
      
      .register-card {
        .card-header {
          margin-bottom: 24px;
          
          h2 {
            font-size: 26px;
          }
        }
      }
    }
  }
}
</style>
