import { describe, it, expect, vi, beforeEach } from 'vitest'
import { getVehicleList, getVehicleById, getCategoryList } from '@/api/vehicle'
import { mockAxios, createMockVehicle } from '../test-utils'

vi.mock('axios', () => ({
  default: mockAxios
}))

describe('Vehicle API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('getVehicleList', () => {
    it('应该成功获取车辆列表', async () => {
      const mockVehicles = [
        createMockVehicle({ id: 1 }),
        createMockVehicle({ id: 2, brand: '丰田' })
      ]
      const mockResponse = {
        data: {
          code: 200,
          data: {
            records: mockVehicles,
            total: 2,
            current: 1,
            size: 10
          }
        }
      }
      mockAxios.get.mockResolvedValue(mockResponse)

      const params = { current: 1, size: 10, categoryId: 1 }
      const result = await getVehicleList(params)

      expect(mockAxios.get).toHaveBeenCalledWith('/api/vehicle/page', { params })
      expect(result.records).toHaveLength(2)
      expect(result.total).toBe(2)
    })

    it('应该支持筛选参数', async () => {
      const mockResponse = {
        data: {
          code: 200,
          data: { records: [], total: 0 }
        }
      }
      mockAxios.get.mockResolvedValue(mockResponse)

      const params = {
        current: 1,
        size: 10,
        categoryId: 1,
        status: 1,
        keyword: '大众'
      }
      await getVehicleList(params)

      expect(mockAxios.get).toHaveBeenCalledWith('/api/vehicle/page', { params })
    })
  })

  describe('getVehicleById', () => {
    it('应该根据ID获取车辆详情', async () => {
      const mockVehicle = createMockVehicle({ id: 1 })
      const mockResponse = {
        data: {
          code: 200,
          data: mockVehicle
        }
      }
      mockAxios.get.mockResolvedValue(mockResponse)

      const result = await getVehicleById(1)

      expect(mockAxios.get).toHaveBeenCalledWith('/api/vehicle/1')
      expect(result).toEqual(mockVehicle)
    })

    it('应该处理车辆不存在的情况', async () => {
      mockAxios.get.mockRejectedValue(new Error('车辆不存在'))

      await expect(getVehicleById(999))
        .rejects.toThrow('车辆不存在')
    })
  })

  describe('getCategoryList', () => {
    it('应该获取车辆分类列表', async () => {
      const mockCategories = [
        { id: 1, name: '经济型' },
        { id: 2, name: '舒适型' }
      ]
      const mockResponse = {
        data: {
          code: 200,
          data: mockCategories
        }
      }
      mockAxios.get.mockResolvedValue(mockResponse)

      const result = await getCategoryList()

      expect(mockAxios.get).toHaveBeenCalledWith('/api/vehicle/category/list')
      expect(result).toHaveLength(2)
      expect(result[0].name).toBe('经济型')
    })
  })
})
