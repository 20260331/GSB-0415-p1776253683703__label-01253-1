import { describe, it, expect, vi, beforeEach } from 'vitest'
import { 
  getVehicleList, 
  addVehicle, 
  updateVehicle, 
  deleteVehicle 
} from '@/api/vehicle'
import { mockAxios, createMockVehicle } from '../test-utils'

vi.mock('axios', () => ({
  default: mockAxios
}))

describe('Admin Vehicle API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('getVehicleList', () => {
    it('应该获取所有车辆列表（包括已租出）', async () => {
      const mockVehicles = [
        createMockVehicle({ id: 1, status: 1 }),
        createMockVehicle({ id: 2, status: 2 }),
        createMockVehicle({ id: 3, status: 0 })
      ]
      const mockResponse = {
        data: {
          code: 200,
          data: {
            records: mockVehicles,
            total: 3
          }
        }
      }
      mockAxios.get.mockResolvedValue(mockResponse)

      const result = await getVehicleList({ current: 1, size: 10 })

      expect(result.records).toHaveLength(3)
      // 验证包含所有状态的车辆
      expect(result.records.some(v => v.status === 0)).toBe(true)
      expect(result.records.some(v => v.status === 1)).toBe(true)
      expect(result.records.some(v => v.status === 2)).toBe(true)
    })
  })

  describe('addVehicle', () => {
    it('应该成功添加新车辆', async () => {
      const newVehicle = {
        plateNumber: '京A12345',
        brand: '测试品牌',
        model: '测试型号',
        categoryId: 1,
        dailyRent: 200,
        color: '白色',
        seats: 5
      }
      const mockResponse = {
        data: {
          code: 200,
          data: { id: 1, ...newVehicle },
          message: '添加成功'
        }
      }
      mockAxios.post.mockResolvedValue(mockResponse)

      const result = await addVehicle(newVehicle)

      expect(mockAxios.post).toHaveBeenCalledWith('/api/vehicle/add', newVehicle)
      expect(result.id).toBe(1)
    })

    it('应该验证必填字段', async () => {
      mockAxios.post.mockRejectedValue(new Error('车牌号不能为空'))

      await expect(addVehicle({ brand: '测试' }))
        .rejects.toThrow('车牌号不能为空')
    })

    it('应该验证车牌号唯一性', async () => {
      mockAxios.post.mockRejectedValue(new Error('车牌号已存在'))

      const duplicateVehicle = {
        plateNumber: '京A88888', // 已存在
        brand: '测试',
        model: '测试',
        categoryId: 1,
        dailyRent: 200
      }

      await expect(addVehicle(duplicateVehicle))
        .rejects.toThrow('车牌号已存在')
    })
  })

  describe('updateVehicle', () => {
    it('应该更新车辆信息', async () => {
      const updates = {
        id: 1,
        dailyRent: 180,
        status: 1
      }
      const mockResponse = {
        data: {
          code: 200,
          message: '更新成功'
        }
      }
      mockAxios.put.mockResolvedValue(mockResponse)

      await updateVehicle(1, updates)

      expect(mockAxios.put).toHaveBeenCalledWith('/api/vehicle/update/1', updates)
    })

    it('应该验证状态转换规则', async () => {
      mockAxios.put.mockRejectedValue(
        new Error('车辆正在租赁中，不能修改状态')
      )

      await expect(updateVehicle(1, { status: 0 }))
        .rejects.toThrow('车辆正在租赁中，不能修改状态')
    })
  })

  describe('deleteVehicle', () => {
    it('应该删除车辆', async () => {
      const mockResponse = {
        data: {
          code: 200,
          message: '删除成功'
        }
      }
      mockAxios.delete.mockResolvedValue(mockResponse)

      await deleteVehicle(1)

      expect(mockAxios.delete).toHaveBeenCalledWith('/api/vehicle/delete/1')
    })

    it('应该阻止删除有订单的车辆', async () => {
      mockAxios.delete.mockRejectedValue(
        new Error('该车辆有关联订单，不能删除')
      )

      await expect(deleteVehicle(1))
        .rejects.toThrow('该车辆有关联订单，不能删除')
    })
  })
})
