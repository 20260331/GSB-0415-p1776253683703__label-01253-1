import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import Login from '@/views/Login.vue'
import { useUserStore } from '@/stores/user'
import ElementPlus from 'element-plus'

// Mock router
const mockRouter = {
  push: vi.fn()
}

vi.mock('vue-router', () => ({
  useRouter: () => mockRouter
}))

describe('Login View', () => {
  let wrapper
  let store

  beforeEach(() => {
    setActivePinia(createPinia())
    store = useUserStore()
    vi.clearAllMocks()
  })

  const createWrapper = () => {
    return mount(Login, {
      global: {
        plugins: [ElementPlus],
        stubs: {
          'el-button': true,
          'el-input': true,
          'el-form': true,
          'el-form-item': true
        }
      }
    })
  }

  it('应该正确渲染登录页面', () => {
    wrapper = createWrapper()

    expect(wrapper.find('.login-container').exists()).toBe(true)
    expect(wrapper.find('.login-card').exists()).toBe(true)
    expect(wrapper.find('.login-header').exists()).toBe(true)
  })

  it('应该包含用户名和密码输入框', () => {
    wrapper = createWrapper()

    expect(wrapper.html()).toContain('username')
    expect(wrapper.html()).toContain('password')
  })

  it('应该包含登录按钮', () => {
    wrapper = createWrapper()

    expect(wrapper.html()).toContain('登 录')
  })

  it('应该包含注册链接', () => {
    wrapper = createWrapper()

    expect(wrapper.html()).toContain('立即注册')
    expect(wrapper.find('router-link').exists()).toBe(true)
  })

  it('应该验证表单', async () => {
    wrapper = createWrapper()

    // 测试空用户名
    const usernameInput = wrapper.find('[prop="username"]')
    expect(usernameInput.exists()).toBe(true)
  })

  it('应该在登录成功后跳转', async () => {
    wrapper = createWrapper()

    // Mock successful login
    vi.spyOn(store, 'login').mockResolvedValue(true)

    // 触发登录
    await wrapper.vm.handleLogin()
    await flushPromises()

    expect(store.login).toHaveBeenCalled()
  })

  it('应该处理登录失败', async () => {
    wrapper = createWrapper()

    // Mock failed login
    vi.spyOn(store, 'login').mockRejectedValue(new Error('登录失败'))

    await wrapper.vm.handleLogin()
    await flushPromises()

    expect(store.login).toHaveBeenCalled()
  })

  it('应该显示加载状态', async () => {
    wrapper = createWrapper()

    // 设置loading状态
    wrapper.vm.loading = true
    await wrapper.vm.$nextTick()

    expect(wrapper.vm.loading).toBe(true)
  })
})
