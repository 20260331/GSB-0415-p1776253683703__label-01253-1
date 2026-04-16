import { createPinia, setActivePinia } from 'pinia'
import { vi } from 'vitest'

// Mock Axios
export const mockAxios = {
  get: vi.fn(),
  post: vi.fn(),
  put: vi.fn(),
  delete: vi.fn(),
  create: vi.fn(() => mockAxios),
  interceptors: {
    request: { use: vi.fn(), eject: vi.fn() },
    response: { use: vi.fn(), eject: vi.fn() }
  }
}

// Mock Router
export const mockRouter = {
  push: vi.fn(),
  replace: vi.fn(),
  go: vi.fn(),
  back: vi.fn(),
  forward: vi.fn(),
  currentRoute: { value: { path: '/', query: {}, params: {} } }
}

// Mock Route
export const mockRoute = {
  path: '/',
  query: {},
  params: {},
  name: 'home',
  meta: {}
}

// Setup Pinia for tests
export function setupPinia() {
  const pinia = createPinia()
  setActivePinia(pinia)
  return pinia
}

// Mock Element Plus Message
export const mockElMessage = {
  success: vi.fn(),
  error: vi.fn(),
  warning: vi.fn(),
  info: vi.fn()
}

// Mock Element Plus MessageBox
export const mockElMessageBox = {
  confirm: vi.fn(),
  alert: vi.fn(),
  prompt: vi.fn()
}

// Mock localStorage
export const mockLocalStorage = (() => {
  let store = {}
  return {
    getItem: vi.fn((key) => store[key] || null),
    setItem: vi.fn((key, value) => {
      store[key] = value.toString()
    }),
    removeItem: vi.fn((key) => {
      delete store[key]
    }),
    clear: vi.fn(() => {
      store = {}
    })
  }
})()

// Setup global mocks
export function setupGlobalMocks() {
  global.localStorage = mockLocalStorage
  vi.stubGlobal('localStorage', mockLocalStorage)
}

// Create mock vehicle data
export function createMockVehicle(overrides = {}) {
  return {
    id: 1,
    plateNumber: '京A88888',
    brand: '大众',
    model: '朗逸',
    categoryId: 1,
    categoryName: '经济型',
    dailyRent: 150,
    color: '白色',
    seats: 5,
    imageUrl: 'https://example.com/image.jpg',
    status: 1,
    description: '经济实惠，油耗低',
    ...overrides
  }
}

// Create mock user data
export function createMockUser(overrides = {}) {
  return {
    id: 1,
    username: 'testuser',
    realName: '张三',
    phone: '13900139000',
    role: 1,
    status: 1,
    ...overrides
  }
}

// Create mock order data
export function createMockOrder(overrides = {}) {
  return {
    id: 1,
    orderNo: 'RO20260131000001',
    userId: 1,
    vehicleId: 1,
    vehicleInfo: '大众 朗逸',
    userRealName: '张三',
    startTime: '2026-02-01 10:00:00',
    endTime: '2026-02-03 10:00:00',
    rentalDays: 2,
    totalAmount: 300,
    status: 1,
    createTime: '2026-01-31 15:30:00',
    ...overrides
  }
}

// Wait for async operations
export async function flushPromises() {
  return new Promise(resolve => setTimeout(resolve, 0))
}
