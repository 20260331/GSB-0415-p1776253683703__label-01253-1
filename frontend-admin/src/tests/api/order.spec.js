import { describe, it, expect, vi, beforeEach } from 'vitest'
import { getOrderStatistics, getOrderList, updateOrderStatus } from '@/api/order'
import { mockAxios, createMockOrder } from '../test-utils'

vi.mock('axios', () => ({
  default: mockAxios
}))

describe('Admin Order API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('getOrderStatistics', () => {
    it('应该获取订单统计数据', async () => {
      const mockStats = {
        totalOrders: 12,
        pendingOrders: 2,
        rentingOrders: 2,
        totalRevenue: 14925
      }
      const mockResponse = {
        data: {
          code: 200,
          data: mockStats
        }
      }
      mockAxios.get.mockResolvedValue(mockResponse)

      const result = await getOrderStatistics()

      expect(mockAxios.get).toHaveBeenCalledWith('/api/order/statistics')
      expect(result).toEqual(mockStats)
      expect(result.totalOrders).toBe(12)
      expect(result.totalRevenue).toBe(14925)
    })
  })

  describe('getOrderList', () => {
    it('应该获取所有订单列表', async () => {
      const mockOrders = [
        createMockOrder({ id: 1, status: 0 }),
        createMockOrder({ id: 2, status: 1 }),
        createMockOrder({ id: 3, status: 2 })
      ]
      const mockResponse = {
        data: {
          code: 200,
          data: {
            records: mockOrders,
            total: 3
          }
        }
      }
      mockAxios.get.mockResolvedValue(mockResponse)

      const result = await getOrderList({ current: 1, size: 10 })

      expect(result.records).toHaveLength(3)
      expect(result.total).toBe(3)
    })

    it('应该支持按状态筛选订单', async () => {
      const mockPendingOrders = [
        createMockOrder({ id: 1, status: 0 })
      ]
      const mockResponse = {
        data: {
          code: 200,
          data: {
            records: mockPendingOrders,
            total: 1
          }
        }
      }
      mockAxios.get.mockResolvedValue(mockResponse)

      const params = { current: 1, size: 10, status: 0 }
      const result = await getOrderList(params)

      expect(mockAxios.get).toHaveBeenCalledWith('/api/order/page', { params })
      expect(result.records).toHaveLength(1)
      expect(result.records[0].status).toBe(0)
    })
  })

  describe('updateOrderStatus', () => {
    it('应该更新订单状态', async () => {
      const mockResponse = {
        data: {
          code: 200,
          message: '订单状态更新成功'
        }
      }
      mockAxios.put.mockResolvedValue(mockResponse)

      await updateOrderStatus(1, 1)

      expect(mockAxios.put).toHaveBeenCalledWith('/api/order/status/1', { status: 1 })
    })

    it('应该验证状态更新权限', async () => {
      mockAxios.put.mockRejectedValue(new Error('无权限更新订单状态'))

      await expect(updateOrderStatus(1, 4))
        .rejects.toThrow('无权限更新订单状态')
    })
  })
})
