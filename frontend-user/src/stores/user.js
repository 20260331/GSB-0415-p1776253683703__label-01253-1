import { defineStore } from 'pinia'
import { login, getUserInfo, logout } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}')
  }),

  getters: {
    isLogin: (state) => !!state.token,
    isAdmin: (state) => state.userInfo.role === 0
  },

  actions: {
    // 登录
    async login(loginData) {
      try {
        const data = await login(loginData)
        this.token = data.token
        this.userInfo = data.userInfo
        
        // 保存到本地存储
        localStorage.setItem('token', data.token)
        localStorage.setItem('userInfo', JSON.stringify(data.userInfo))
        
        router.push('/')
        return true
      } catch (error) {
        console.error('登录失败：', error)
        throw error
      }
    },

    // 获取用户信息
    async fetchUserInfo() {
      try {
        const data = await getUserInfo()
        this.userInfo = data
        localStorage.setItem('userInfo', JSON.stringify(data))
      } catch (error) {
        console.error('获取用户信息失败：', error)
        this.logout()
      }
    },

    // 退出登录
    async logout() {
      try {
        await logout()
      } catch (error) {
        console.error('退出登录失败：', error)
      } finally {
        this.token = ''
        this.userInfo = {}
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        router.push('/login')
      }
    }
  }
})
