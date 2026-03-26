import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { defineComponent, nextTick } from 'vue'
import { beforeEach, describe, expect, it, vi } from 'vitest'

vi.mock('../../api/h5', () => ({
  startH5Trial: vi.fn(),
}))

describe('H5EntryView', () => {
  beforeEach(() => {
    sessionStorage.clear()
  })

  it('存在本地会话时应展示继续试答入口并跳转到试答页', async () => {
    sessionStorage.setItem(
      'h5-trial-entry',
      JSON.stringify({
        sessionCode: 'SESSION-001',
        sheetId: 12,
        name: '张三',
        mobile: '13800000000',
      }),
    )

    const { default: H5EntryView } = await import('../H5EntryView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/', name: 'entry', component: H5EntryView },
        { path: '/trial', name: 'trial', component: defineComponent({ template: '<div>trial</div>' }) },
      ],
    })
    router.push('/')
    await router.isReady()

    const wrapper = mount(H5EntryView, {
      global: {
        plugins: [router],
      },
    })
    await flushPromises()

    expect(wrapper.text()).toContain('继续上次试答')

    await wrapper.get('[data-testid="resume-trial"]').trigger('click')
    await nextTick()
    await flushPromises()

    expect(router.currentRoute.value.name).toBe('trial')
    expect(router.currentRoute.value.query.sessionCode).toBe('SESSION-001')
    expect(router.currentRoute.value.query.sheetId).toBe('12')
  })

  it('开始试答失败时应展示错误提示且保留用户输入', async () => {
    const startH5Trial = (await import('../../api/h5')).startH5Trial as unknown as ReturnType<typeof vi.fn>
    startH5Trial.mockRejectedValue(new Error('手机号当天已答过'))

    const { default: H5EntryView } = await import('../H5EntryView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [{ path: '/', name: 'entry', component: H5EntryView }],
    })
    router.push('/')
    await router.isReady()

    const wrapper = mount(H5EntryView, {
      global: {
        plugins: [router],
      },
    })

    const inputs = wrapper.findAll('input')
    await inputs[0].setValue('SESSION-002')
    await inputs[1].setValue('李四')
    await inputs[2].setValue('13900000000')
    await wrapper.get('[data-testid="start-trial"]').trigger('click')
    await flushPromises()

    expect(wrapper.text()).toContain('手机号当天已答过')
    expect((inputs[0].element as HTMLInputElement).value).toBe('SESSION-002')
    expect((inputs[1].element as HTMLInputElement).value).toBe('李四')
    expect((inputs[2].element as HTMLInputElement).value).toBe('13900000000')
  })

  it('清除记录后应移除继续试答入口', async () => {
    sessionStorage.setItem(
      'h5-trial-entry',
      JSON.stringify({
        sessionCode: 'SESSION-003',
        sheetId: 13,
        name: '王五',
        mobile: '13700000000',
      }),
    )

    const { default: H5EntryView } = await import('../H5EntryView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [{ path: '/', name: 'entry', component: H5EntryView }],
    })
    router.push('/')
    await router.isReady()

    const wrapper = mount(H5EntryView, {
      global: {
        plugins: [router],
      },
    })
    await flushPromises()

    await wrapper.get('[data-testid="clear-resume"]').trigger('click')
    await flushPromises()

    expect(wrapper.text()).not.toContain('继续上次试答')
    expect(sessionStorage.getItem('h5-trial-entry')).toBeNull()
  })
})
