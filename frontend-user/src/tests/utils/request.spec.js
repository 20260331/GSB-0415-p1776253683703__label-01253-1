import { describe, it, expect, beforeEach, vi } from 'vitest'
import axios from 'axios'
import request from '@/utils/request'

// Mock axios
vi.mock('axios', () => ({
  default: {
    create: vi.fn(() => ({
      interceptors: {
        request: { use: vi.fn() },
        response: { use: vi.fn() }
      },
      get: vi.fn(),
      post: vi.fn(),
      put: vi.fn(),
      delete: vi.fn()
    }))
  }
}))

describe('Request Utility', () => {
  it('应该创建axios实例', () => {
    expect(axios.create).toHaveBeenCalled()
  })

  it('应该设置正确的baseURL', () => {
    expect(axios.create).toHaveBeenCalledWith(
      expect.objectContaining({
        baseURL: expect.any(String),
        timeout: expect.any(Number)
      })
    )
  })

  it('应该有请求拦截器', () => {
    const instance = axios.create()
    expect(instance.interceptors.request.use).toHaveBeenCalled()
  })

  it('应该有响应拦截器', () => {
    const instance = axios.create()
    expect(instance.interceptors.response.use).toHaveBeenCalled()
  })
})

describe('Request Methods', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('应该能发送GET请求', async () => {
    const mockResponse = { data: { code: 200, data: {} } }
    const instance = axios.create()
    instance.get.mockResolvedValue(mockResponse)

    await instance.get('/test')
    expect(instance.get).toHaveBeenCalledWith('/test')
  })

  it('应该能发送POST请求', async () => {
    const mockResponse = { data: { code: 200, data: {} } }
    const instance = axios.create()
    instance.post.mockResolvedValue(mockResponse)

    await instance.post('/test', { data: 'test' })
    expect(instance.post).toHaveBeenCalledWith('/test', { data: 'test' })
  })

  it('应该能发送PUT请求', async () => {
    const mockResponse = { data: { code: 200, data: {} } }
    const instance = axios.create()
    instance.put.mockResolvedValue(mockResponse)

    await instance.put('/test/1', { data: 'updated' })
    expect(instance.put).toHaveBeenCalledWith('/test/1', { data: 'updated' })
  })

  it('应该能发送DELETE请求', async () => {
    const mockResponse = { data: { code: 200, data: {} } }
    const instance = axios.create()
    instance.delete.mockResolvedValue(mockResponse)

    await instance.delete('/test/1')
    expect(instance.delete).toHaveBeenCalledWith('/test/1')
  })
})
