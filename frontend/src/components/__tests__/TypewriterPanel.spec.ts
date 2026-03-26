import { mount } from '@vue/test-utils'
import { describe, expect, it } from 'vitest'

describe('TypewriterPanel', () => {
  it('text 有内容时渲染文字和光标', async () => {
    const { default: TypewriterPanel } = await import('../TypewriterPanel.vue')
    const wrapper = mount(TypewriterPanel, {
      props: { label: '题目', text: 'Hello', tone: 'question', done: false },
    })
    expect(wrapper.text()).toContain('Hello')
    expect(wrapper.find('.typewriter-panel__cursor').exists()).toBe(true)
    expect(wrapper.find('.typewriter-panel__placeholder').exists()).toBe(false)
  })

  it('text 为空时渲染占位符，不渲染光标', async () => {
    const { default: TypewriterPanel } = await import('../TypewriterPanel.vue')
    const wrapper = mount(TypewriterPanel, {
      props: { label: '题目', text: '', done: false },
    })
    expect(wrapper.find('.typewriter-panel__placeholder').exists()).toBe(true)
    expect(wrapper.find('.typewriter-panel__cursor').exists()).toBe(false)
  })

  it('done=true 时光标带 is-done class', async () => {
    const { default: TypewriterPanel } = await import('../TypewriterPanel.vue')
    const wrapper = mount(TypewriterPanel, {
      props: { label: '解析', text: '内容', done: true },
    })
    expect(wrapper.find('.typewriter-panel__cursor').classes()).toContain('is-done')
  })

  it('label 正确渲染', async () => {
    const { default: TypewriterPanel } = await import('../TypewriterPanel.vue')
    const wrapper = mount(TypewriterPanel, {
      props: { label: '正确答案', text: 'A', done: false },
    })
    expect(wrapper.text()).toContain('正确答案')
  })

  it('tone 属性正确设置到 data-tone', async () => {
    const { default: TypewriterPanel } = await import('../TypewriterPanel.vue')
    const wrapper = mount(TypewriterPanel, {
      props: { label: '答案', text: 'X', tone: 'answer', done: false },
    })
    expect(wrapper.find('.typewriter-panel').attributes('data-tone')).toBe('answer')
  })
})
