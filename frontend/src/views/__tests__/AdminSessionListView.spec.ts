import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { defineComponent } from 'vue'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const listAdminSessions = vi.fn()

vi.mock('../../api/adminSession', () => ({
  listAdminSessions,
}))

describe('AdminSessionListView', () => {
  beforeEach(() => {
    listAdminSessions.mockReset()
  })

  it('应加载并展示场次列表', async () => {
    listAdminSessions.mockResolvedValue({
      total: 1,
      records: [
        {
          id: 101,
          sessionName: '三月竞赛',
          sessionCode: 'S-20260324001',
          status: 'published',
          paperName: '企业竞赛试卷A',
          manualClosedFlag: 0,
          enableH5Entry: 1,
          enableSseTrialMode: 1,
        },
      ],
    })

    const { default: AdminSessionListView } = await import('../AdminSessionListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/feishu', name: 'feishu-entry', component: defineComponent({ template: '<div>entry</div>' }) },
        { path: '/admin/sessions', name: 'admin-session-list', component: AdminSessionListView },
        { path: '/admin/sessions/new', name: 'admin-session-create', component: defineComponent({ template: '<div>create</div>' }) },
        { path: '/admin/sessions/:sessionId', name: 'admin-session-detail', component: defineComponent({ template: '<div>detail</div>' }) },
        { path: '/admin/papers', name: 'admin-paper-list', component: defineComponent({ template: '<div>paper</div>' }) },
      ],
    })
    router.push({ name: 'admin-session-list' })
    await router.isReady()

    const wrapper = mount(AdminSessionListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(listAdminSessions).toHaveBeenCalled()
    expect(wrapper.text()).toContain('三月竞赛')
    expect(wrapper.text()).toContain('企业竞赛试卷A')
    expect(wrapper.text()).toContain('新建场次')
  })
})
