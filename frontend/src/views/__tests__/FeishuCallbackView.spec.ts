import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { defineComponent } from 'vue'
import { describe, expect, it, vi } from 'vitest'

const completeFeishuCallback = vi.fn()

vi.mock('../../api/exam', () => ({
  completeFeishuCallback,
}))

describe('FeishuCallbackView', () => {
  it('回调成功后应跳转到准入页并带上 sessionCode', async () => {
    completeFeishuCallback.mockResolvedValue({
      sessionCode: 'SESSION-001',
      openId: 'ou_xxx',
      loggedIn: true,
    })

    const { default: FeishuCallbackView } = await import('../FeishuCallbackView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/callback', name: 'feishu-callback', component: FeishuCallbackView },
        { path: '/gate', name: 'exam-gate', component: defineComponent({ template: '<div>gate</div>' }) },
      ],
    })
    router.push({
      name: 'feishu-callback',
      query: {
        code: 'code-1',
        state: 'state-1',
      },
    })
    await router.isReady()

    mount(FeishuCallbackView, {
      global: {
        plugins: [router],
      },
    })
    await flushPromises()
    await flushPromises()

    expect(completeFeishuCallback).toHaveBeenCalledWith('code-1', 'state-1')
    expect(router.currentRoute.value.name).toBe('exam-gate')
    expect(router.currentRoute.value.query.sessionCode).toBe('SESSION-001')
  })
})
