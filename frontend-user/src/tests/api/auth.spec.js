import { describe, it, expect, vi, beforeEach } from 'vitest'
import { login, register, getUserInfo } from '@/api/auth'
import { mockAxios } from '../test-utils'

// Mock axios
vi.mock('axios', () => ({
  default: mockAxios
}))

describe('Auth API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('login', () => {
    it('应该成功登录并返回token', async () => {
      const mockResponse = {
        data: {
          code: 200,
          data: { token: 'test-token', userInfo: { username: 'test' } },
          message: '登录成功'
        }
      }
      mockAxios.post.mockResolvedValue(mockResponse)

      const result = await login({ username: 'test', password: '123456' })

      expect(mockAxios.post).toHaveBeenCalledWith('/api/auth/login', {
        username: 'test',
        password: '123456'
      })
      expect(result).toEqual(mockResponse.data.data)
    })

    it('应该处理登录失败', async () => {
      mockAxios.post.mockRejectedValue(new Error('登录失败'))

      await expect(login({ username: 'test', password: 'wrong' }))
        .rejects.toThrow('登录失败')
    })
  })

  describe('register', () => {
    it('应该成功注册用户', async () => {
      const mockResponse = {
        data: {
          code: 200,
          data: { userId: 1 },
          message: '注册成功'
        }
      }
      mockAxios.post.mockResolvedValue(mockResponse)

      const userData = {
        username: 'newuser',
        password: '123456',
        realName: '测试用户',
        phone: '13800138000'
      }
      const result = await register(userData)

      expect(mockAxios.post).toHaveBeenCalledWith('/api/auth/register', userData)
      expect(result).toEqual(mockResponse.data.data)
    })
  })

  describe('getUserInfo', () => {
    it('应该获取用户信息', async () => {
      const mockResponse = {
        data: {
          code: 200,
          data: {
            id: 1,
            username: 'test',
            realName: '测试用户'
          }
        }
      }
      mockAxios.get.mockResolvedValue(mockResponse)

      const result = await getUserInfo()

      expect(mockAxios.get).toHaveBeenCalledWith('/api/user/info')
      expect(result).toEqual(mockResponse.data.data)
    })
  })
})
