import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useUserStore } from '@/stores/user'
import * as authApi from '@/api/auth'
import { mockLocalStorage, mockRouter, createMockUser } from '../test-utils'

// Mock API
vi.mock('@/api/auth')

// Mock router
vi.mock('vue-router', () => ({
  useRouter: () => mockRouter
}))

describe('User Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
    mockLocalStorage.clear()
  })

  it('应该初始化为未登录状态', () => {
    const store = useUserStore()
    
    expect(store.token).toBe('')
    expect(store.userInfo).toBeNull()
    expect(store.isLogin).toBe(false)
  })

  describe('login', () => {
    it('应该成功登录并保存token', async () => {
      const store = useUserStore()
      const mockLoginData = {
        token: 'test-token',
        userInfo: createMockUser()
      }
      
      vi.spyOn(authApi, 'login').mockResolvedValue(mockLoginData)

      await store.login({ username: 'test', password: '123456' })

      expect(store.token).toBe('test-token')
      expect(store.userInfo).toEqual(mockLoginData.userInfo)
      expect(store.isLogin).toBe(true)
      expect(mockLocalStorage.setItem).toHaveBeenCalledWith('token', 'test-token')
    })

    it('应该处理登录失败', async () => {
      const store = useUserStore()
      
      vi.spyOn(authApi, 'login').mockRejectedValue(new Error('用户名或密码错误'))

      await expect(store.login({ username: 'test', password: 'wrong' }))
        .rejects.toThrow('用户名或密码错误')
      
      expect(store.isLogin).toBe(false)
    })
  })

  describe('logout', () => {
    it('应该清除登录状态', async () => {
      const store = useUserStore()
      
      // 先设置登录状态
      store.token = 'test-token'
      store.userInfo = createMockUser()

      await store.logout()

      expect(store.token).toBe('')
      expect(store.userInfo).toBeNull()
      expect(store.isLogin).toBe(false)
      expect(mockLocalStorage.removeItem).toHaveBeenCalledWith('token')
      expect(mockRouter.push).toHaveBeenCalledWith('/login')
    })
  })

  describe('getUserInfo', () => {
    it('应该获取用户信息', async () => {
      const store = useUserStore()
      const mockUser = createMockUser()
      
      vi.spyOn(authApi, 'getUserInfo').mockResolvedValue(mockUser)
      store.token = 'test-token'

      await store.getUserInfo()

      expect(store.userInfo).toEqual(mockUser)
    })

    it('应该在token无效时跳转登录', async () => {
      const store = useUserStore()
      
      vi.spyOn(authApi, 'getUserInfo').mockRejectedValue(new Error('token无效'))

      await store.getUserInfo()

      expect(store.token).toBe('')
      expect(mockRouter.push).toHaveBeenCalledWith('/login')
    })
  })

  describe('updateUserInfo', () => {
    it('应该更新用户信息', () => {
      const store = useUserStore()
      store.userInfo = createMockUser()

      const updates = {
        realName: '新名字',
        phone: '13900000000'
      }

      store.updateUserInfo(updates)

      expect(store.userInfo.realName).toBe('新名字')
      expect(store.userInfo.phone).toBe('13900000000')
    })
  })
})
