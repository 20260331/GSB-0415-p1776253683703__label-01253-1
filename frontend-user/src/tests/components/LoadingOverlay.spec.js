import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import LoadingOverlay from '@/components/LoadingOverlay.vue'

describe('LoadingOverlay Component', () => {
  it('应该在loading为false时不显示', () => {
    const wrapper = mount(LoadingOverlay, {
      props: {
        loading: false
      }
    })

    expect(wrapper.find('.loading-overlay').exists()).toBe(false)
  })

  it('应该在loading为true时显示', () => {
    const wrapper = mount(LoadingOverlay, {
      props: {
        loading: true
      }
    })

    expect(wrapper.find('.loading-overlay').exists()).toBe(true)
    expect(wrapper.find('.spinner').exists()).toBe(true)
  })

  it('应该显示默认加载文本', () => {
    const wrapper = mount(LoadingOverlay, {
      props: {
        loading: true
      }
    })

    expect(wrapper.find('.loading-text').text()).toBe('加载中...')
  })

  it('应该显示自定义加载文本', () => {
    const wrapper = mount(LoadingOverlay, {
      props: {
        loading: true,
        text: '正在处理中...'
      }
    })

    expect(wrapper.find('.loading-text').text()).toBe('正在处理中...')
  })

  it('应该有正确的样式类', () => {
    const wrapper = mount(LoadingOverlay, {
      props: {
        loading: true
      }
    })

    expect(wrapper.find('.loading-overlay').classes()).toContain('loading-overlay')
    expect(wrapper.find('.loading-content').exists()).toBe(true)
    expect(wrapper.find('.spinner').exists()).toBe(true)
  })
})
