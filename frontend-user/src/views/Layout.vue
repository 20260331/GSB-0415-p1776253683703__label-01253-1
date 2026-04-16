<template>
  <div class="layout-container">
    <!-- 顶部导航 -->
    <header class="layout-header">
      <div class="header-content">
        <div class="logo" @click="router.push('/')">
          <el-icon><Van /></el-icon>
          <span>稳驾到租车</span>
        </div>
        
        <nav class="nav-menu">
          <router-link to="/" class="nav-item">首页</router-link>
          <router-link to="/vehicles" class="nav-item">车辆列表</router-link>
          <router-link v-if="userStore.isLogin" to="/orders" class="nav-item">我的订单</router-link>
        </nav>
        
        <div class="user-actions">
          <template v-if="userStore.isLogin">
            <el-dropdown @command="handleCommand">
              <div class="user-info">
                <el-avatar :size="32" :icon="UserFilled" />
                <span>{{ userStore.userInfo.realName || userStore.userInfo.username }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>
                    个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button @click="router.push('/login')">登录</el-button>
            <el-button type="primary" @click="router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>
    
    <!-- 主内容区 -->
    <main class="layout-main">
      <router-view />
    </main>
    
    <!-- 底部 -->
    <footer class="layout-footer">
      <div class="footer-content">
        <p>&copy; 2026 稳驾到汽车租赁服务系统 - 基于SpringBoot+Vue3开发</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { UserFilled, ArrowDown, User, SwitchButton, Van } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
  } else if (command === 'profile') {
    router.push('/profile')
  }
}
</script>

<style scoped lang="scss">
.layout-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  
  .layout-header {
    background: #ffffff;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    position: sticky;
    top: 0;
    z-index: 100;
    
    .header-content {
      max-width: 1200px;
      margin: 0 auto;
      padding: 0 24px;
      height: 64px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .logo {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 20px;
        font-weight: 600;
        color: #409eff;
        cursor: pointer;
        
        .el-icon {
          font-size: 28px;
        }
      }
      
      .nav-menu {
        display: flex;
        gap: 32px;
        
        .nav-item {
          position: relative;
          color: #606266;
          text-decoration: none;
          font-size: 16px;
          font-weight: 500;
          padding: 8px 0;
          transition: all 0.3s ease;
          
          // 底部装饰线
          &::after {
            content: '';
            position: absolute;
            bottom: 0;
            left: 50%;
            transform: translateX(-50%);
            width: 0;
            height: 3px;
            background: linear-gradient(90deg, #409eff 0%, #667eea 100%);
            border-radius: 2px;
            transition: width 0.3s ease;
          }
          
          &:hover {
            color: #409eff;
            
            &::after {
              width: 100%;
            }
          }
          
          // 精确匹配激活状态
          &.router-link-exact-active {
            color: #409eff;
            font-weight: 600;
            
            &::after {
              width: 100%;
            }
          }
        }
      }
      
      .user-actions {
        display: flex;
        align-items: center;
        gap: 12px;
        
        .user-info {
          display: flex;
          align-items: center;
          gap: 8px;
          cursor: pointer;
          padding: 8px 12px;
          border-radius: 4px;
          transition: background-color 0.3s;
          
          &:hover {
            background-color: #f5f7fa;
          }
          
          span {
            font-size: 14px;
            color: #303133;
          }
        }
      }
    }
  }
  
  .layout-main {
    flex: 1;
    background-color: #f5f7fa;
  }
  
  .layout-footer {
    background: #303133;
    color: #ffffff;
    padding: 24px 0;
    
    .footer-content {
      max-width: 1200px;
      margin: 0 auto;
      padding: 0 24px;
      text-align: center;
      
      p {
        font-size: 14px;
        opacity: 0.8;
      }
    }
  }
}
</style>
