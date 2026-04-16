import { describe, it, expect, vi, beforeEach } from 'vitest'
import { getOrderList, createOrder, getOrderById, cancelOrder } from '@/api/order'
import { mockAxios, createMockOrder } from '../test-utils'

vi.mock('axios', () => ({
  default: mockAxios
}))

describe('Order API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('getOrderList', () => {
    it('应该成功获取订单列表', async () => {
      const mockOrders = [
        createMockOrder({ id: 1 }),
        createMockOrder({ id: 2, status: 2 })
      ]
      const mockResponse = {
        data: {
          code: 200,
          data: {
            records: mockOrders,
            total: 2
          }
        }
      }
      mockAxios.get.mockResolvedValue(mockResponse)

      const params = { current: 1, size: 10 }
      const result = await getOrderList(params)

      expect(mockAxios.get).toHaveBeenCalledWith('/api/order/page', { params })
      expect(result.records).toHaveLength(2)
    })

    it('应该支持状态筛选', async () => {
      const mockResponse = {
        data: {
          code: 200,
          data: { records: [], total: 0 }
        }
      }
      mockAxios.get.mockResolvedValue(mockResponse)

      const params = { current: 1, size: 10, status: 1 }
      await getOrderList(params)

      expect(mockAxios.get).toHaveBeenCalledWith('/api/order/page', { params })
    })
  })

  describe('createOrder', () => {
    it('应该成功创建订单', async () => {
      const mockResponse = {
        data: {
          code: 200,
          data: { orderId: 1, orderNo: 'RO20260131000001' },
          message: '订单创建成功'
        }
      }
      mockAxios.post.mockResolvedValue(mockResponse)

      const orderData = {
        vehicleId: 1,
        startTime: '2026-02-01',
        endTime: '2026-02-03',
        rentalDays: 2
      }
      const result = await createOrder(orderData)

      expect(mockAxios.post).toHaveBeenCalledWith('/api/order/create', orderData)
      expect(result.orderId).toBe(1)
    })

    it('应该验证订单数据', async () => {
      mockAxios.post.mockRejectedValue(new Error('租赁时间不能为空'))

      await expect(createOrder({ vehicleId: 1 }))
        .rejects.toThrow('租赁时间不能为空')
    })
  })

  describe('getOrderById', () => {
    it('应该根据ID获取订单详情', async () => {
      const mockOrder = createMockOrder({ id: 1 })
      const mockResponse = {
        data: {
          code: 200,
          data: mockOrder
        }
      }
      mockAxios.get.mockResolvedValue(mockResponse)

      const result = await getOrderById(1)

      expect(mockAxios.get).toHaveBeenCalledWith('/api/order/1')
      expect(result).toEqual(mockOrder)
    })
  })

  describe('cancelOrder', () => {
    it('应该成功取消订单', async () => {
      const mockResponse = {
        data: {
          code: 200,
          message: '订单已取消'
        }
      }
      mockAxios.put.mockResolvedValue(mockResponse)

      await cancelOrder(1)

      expect(mockAxios.put).toHaveBeenCalledWith('/api/order/cancel/1')
    })

    it('应该处理已完成订单不能取消', async () => {
      mockAxios.put.mockRejectedValue(new Error('已完成订单不能取消'))

      await expect(cancelOrder(1))
        .rejects.toThrow('已完成订单不能取消')
    })
  })
})
