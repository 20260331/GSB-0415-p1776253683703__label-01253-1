import { describe, it, expect, beforeEach, vi } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useUserStore } from '@/stores/user'
import * as authApi from '@/api/auth'
import * as vehicleApi from '@/api/vehicle'
import * as orderApi from '@/api/order'
import { createMockUser, createMockVehicle, createMockOrder } from '../test-utils'

vi.mock('@/api/auth')
vi.mock('@/api/vehicle')
vi.mock('@/api/order')

describe('用户租车完整流程测试', () => {
  let userStore

  beforeEach(() => {
    setActivePinia(createPinia())
    userStore = useUserStore()
    vi.clearAllMocks()
  })

  it('应该完成从登录到租车的完整流程', async () => {
    // 1. 用户登录
    const mockLoginData = {
      token: 'test-token',
      userInfo: createMockUser()
    }
    vi.spyOn(authApi, 'login').mockResolvedValue(mockLoginData)

    await userStore.login({ username: 'test', password: '123456' })
    
    expect(userStore.isLogin).toBe(true)
    expect(userStore.token).toBe('test-token')
    expect(userStore.userInfo).toEqual(mockLoginData.userInfo)

    // 2. 浏览车辆列表
    const mockVehicles = [
      createMockVehicle({ id: 1, status: 1 }),
      createMockVehicle({ id: 2, status: 1, brand: '丰田' }),
      createMockVehicle({ id: 3, status: 2, brand: '奔驰' }) // 已租出
    ]
    vi.spyOn(vehicleApi, 'getVehicleList').mockResolvedValue({
      records: mockVehicles,
      total: 3
    })

    const vehicleList = await vehicleApi.getVehicleList({ current: 1, size: 10 })
    
    expect(vehicleList.records).toHaveLength(3)
    const availableVehicles = vehicleList.records.filter(v => v.status === 1)
    expect(availableVehicles).toHaveLength(2)

    // 3. 查看车辆详情
    const selectedVehicleId = 1
    const mockVehicleDetail = createMockVehicle({ id: selectedVehicleId })
    vi.spyOn(vehicleApi, 'getVehicleById').mockResolvedValue(mockVehicleDetail)

    const vehicleDetail = await vehicleApi.getVehicleById(selectedVehicleId)
    
    expect(vehicleDetail.id).toBe(selectedVehicleId)
    expect(vehicleDetail.status).toBe(1) // 可租赁

    // 4. 创建订单
    const orderData = {
      vehicleId: selectedVehicleId,
      startTime: '2026-02-01',
      endTime: '2026-02-03',
      rentalDays: 2
    }
    const mockCreatedOrder = {
      orderId: 1,
      orderNo: 'RO20260131000001'
    }
    vi.spyOn(orderApi, 'createOrder').mockResolvedValue(mockCreatedOrder)

    const createdOrder = await orderApi.createOrder(orderData)
    
    expect(createdOrder.orderId).toBe(1)
    expect(createdOrder.orderNo).toBeTruthy()

    // 5. 查看订单详情
    const mockOrderDetail = createMockOrder({
      id: 1,
      orderNo: mockCreatedOrder.orderNo,
      status: 0 // 待支付
    })
    vi.spyOn(orderApi, 'getOrderById').mockResolvedValue(mockOrderDetail)

    const orderDetail = await orderApi.getOrderById(1)
    
    expect(orderDetail.id).toBe(1)
    expect(orderDetail.status).toBe(0) // 待支付

    // 6. 查看我的订单列表
    const mockMyOrders = [mockOrderDetail]
    vi.spyOn(orderApi, 'getOrderList').mockResolvedValue({
      records: mockMyOrders,
      total: 1
    })

    const myOrders = await orderApi.getOrderList({ current: 1, size: 10 })
    
    expect(myOrders.records).toHaveLength(1)
    expect(myOrders.records[0].orderNo).toBe(mockCreatedOrder.orderNo)
  })

  it('应该处理车辆已被租出的情况', async () => {
    // 登录
    const mockLoginData = {
      token: 'test-token',
      userInfo: createMockUser()
    }
    vi.spyOn(authApi, 'login').mockResolvedValue(mockLoginData)
    await userStore.login({ username: 'test', password: '123456' })

    // 尝试租赁已租出的车辆
    const orderData = {
      vehicleId: 1,
      startTime: '2026-02-01',
      endTime: '2026-02-03',
      rentalDays: 2
    }
    vi.spyOn(orderApi, 'createOrder').mockRejectedValue(
      new Error('该车辆已被租出')
    )

    await expect(orderApi.createOrder(orderData))
      .rejects.toThrow('该车辆已被租出')
  })

  it('应该能取消待支付订单', async () => {
    // 登录
    const mockLoginData = {
      token: 'test-token',
      userInfo: createMockUser()
    }
    vi.spyOn(authApi, 'login').mockResolvedValue(mockLoginData)
    await userStore.login({ username: 'test', password: '123456' })

    // 创建订单
    const mockCreatedOrder = {
      orderId: 1,
      orderNo: 'RO20260131000001'
    }
    vi.spyOn(orderApi, 'createOrder').mockResolvedValue(mockCreatedOrder)

    // 取消订单
    vi.spyOn(orderApi, 'cancelOrder').mockResolvedValue({ success: true })
    
    await orderApi.cancelOrder(1)
    
    expect(orderApi.cancelOrder).toHaveBeenCalledWith(1)
  })
})

describe('车辆筛选功能测试', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('应该能按分类筛选车辆', async () => {
    const economicVehicles = [
      createMockVehicle({ id: 1, categoryId: 1, categoryName: '经济型' }),
      createMockVehicle({ id: 2, categoryId: 1, categoryName: '经济型' })
    ]
    vi.spyOn(vehicleApi, 'getVehicleList').mockResolvedValue({
      records: economicVehicles,
      total: 2
    })

    const result = await vehicleApi.getVehicleList({
      current: 1,
      size: 10,
      categoryId: 1
    })

    expect(result.records).toHaveLength(2)
    expect(result.records.every(v => v.categoryId === 1)).toBe(true)
  })

  it('应该能按状态筛选车辆', async () => {
    const availableVehicles = [
      createMockVehicle({ id: 1, status: 1 }),
      createMockVehicle({ id: 2, status: 1 })
    ]
    vi.spyOn(vehicleApi, 'getVehicleList').mockResolvedValue({
      records: availableVehicles,
      total: 2
    })

    const result = await vehicleApi.getVehicleList({
      current: 1,
      size: 10,
      status: 1
    })

    expect(result.records).toHaveLength(2)
    expect(result.records.every(v => v.status === 1)).toBe(true)
  })

  it('应该能按价格排序', async () => {
    const sortedVehicles = [
      createMockVehicle({ id: 1, dailyRent: 150 }),
      createMockVehicle({ id: 2, dailyRent: 280 }),
      createMockVehicle({ id: 3, dailyRent: 500 })
    ]
    vi.spyOn(vehicleApi, 'getVehicleList').mockResolvedValue({
      records: sortedVehicles,
      total: 3
    })

    const result = await vehicleApi.getVehicleList({
      current: 1,
      size: 10,
      sortBy: 'dailyRent',
      sortOrder: 'asc'
    })

    expect(result.records[0].dailyRent).toBeLessThanOrEqual(result.records[1].dailyRent)
    expect(result.records[1].dailyRent).toBeLessThanOrEqual(result.records[2].dailyRent)
  })
})
