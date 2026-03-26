import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { defineComponent } from 'vue'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const getH5Result = vi.fn()

vi.mock('../../api/h5', () => ({
  getH5Result,
}))

describe('H5ResultView', () => {
  beforeEach(() => {
    sessionStorage.clear()
    getH5Result.mockReset()
  })

  it('查询参数缺失但本地缓存存在时应自动恢复结果查询', async () => {
    getH5Result.mockResolvedValue({
      sheetId: 12,
      name: '张三',
      mobile: '13800000000',
      sheetStatus: 'finished',
      objectiveScore: 10,
      subjectiveScore: 0,
      finalScore: 10,
      reviewPending: false,
      submitTime: '2026-03-24 10:00:00',
    })

    sessionStorage.setItem(
      'h5-trial-entry',
      JSON.stringify({
        sessionCode: 'SESSION-001',
        sheetId: 12,
        name: '张三',
        mobile: '13800000000',
      }),
    )

    const { default: H5ResultView } = await import('../H5ResultView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/', name: 'entry', component: defineComponent({ template: '<div>entry</div>' }) },
        { path: '/result', name: 'result', component: H5ResultView },
      ],
    })
    router.push({ name: 'result' })
    await router.isReady()

    mount(H5ResultView, {
      global: {
        plugins: [router],
      },
    })

    await flushPromises()
    await flushPromises()

    expect(getH5Result).toHaveBeenCalledWith('SESSION-001', 12)
  })

  it('待人工复核时应展示提示并支持返回入口', async () => {
    getH5Result.mockResolvedValue({
      sheetId: 12,
      name: '张三',
      mobile: '13800000000',
      sheetStatus: 'reviewing',
      objectiveScore: 10,
      subjectiveScore: 0,
      finalScore: 10,
      reviewPending: true,
      submitTime: '2026-03-24 10:00:00',
    })

    const { default: H5ResultView } = await import('../H5ResultView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/', name: 'entry', component: defineComponent({ template: '<div>entry</div>' }) },
        { path: '/result', name: 'result', component: H5ResultView },
      ],
    })
    router.push({ name: 'result', query: { sessionCode: 'SESSION-001', sheetId: '12' } })
    await router.isReady()

    const wrapper = mount(H5ResultView, {
      global: {
        plugins: [router],
      },
    })
    await flushPromises()
    await flushPromises()

    expect(wrapper.text()).toContain('当前仍有主观题待人工复核')
    await wrapper.get('[data-testid="back-to-h5-entry"]').trigger('click')
    await flushPromises()
    expect(router.currentRoute.value.name).toBe('entry')
  })
})
