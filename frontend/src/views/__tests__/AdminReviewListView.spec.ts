import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const listReviewTasks = vi.fn()

vi.mock('../../api/adminReview', () => ({
  listReviewTasks,
}))

describe('AdminReviewListView', () => {
  beforeEach(() => {
    listReviewTasks.mockReset()
  })

  it('应加载评分列表并展示待评分任务', async () => {
    listReviewTasks.mockResolvedValue({
      total: 1,
      records: [
        {
          sheetId: 9001,
          userId: 10,
          userName: '张三',
          employeeNo: '10001',
          departmentName: '技术部',
          pendingCount: 2,
          finalScore: 68,
          sheetStatus: 'reviewing',
          entryType: 'h5',
        },
      ],
    })

    const { default: AdminReviewListView } = await import('../AdminReviewListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>session-list</div>' } },
        { path: '/admin/reviews/:sessionId', name: 'admin-review-list', component: AdminReviewListView },
        { path: '/admin/reviews/detail/:sheetId', name: 'admin-review-detail', component: { template: '<div>detail</div>' } },
      ],
    })
    router.push({ name: 'admin-review-list', params: { sessionId: '2001' } })
    await router.isReady()

    const wrapper = mount(AdminReviewListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(listReviewTasks).toHaveBeenCalledWith({
      sessionId: 2001,
      reviewStatus: 'pending',
      keyword: undefined,
      entryType: undefined,
      pageNo: 1,
      pageSize: 20,
    })
    expect(wrapper.text()).toContain('张三')
    expect(wrapper.text()).toContain('2')
    expect(wrapper.text()).toContain('reviewing')
    expect(wrapper.text()).toContain('H5')
  })

  it('应支持按作答来源筛选评分列表', async () => {
    listReviewTasks.mockResolvedValue({
      total: 0,
      records: [],
    })

    const { default: AdminReviewListView } = await import('../AdminReviewListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>session-list</div>' } },
        { path: '/admin/reviews/:sessionId', name: 'admin-review-list', component: AdminReviewListView },
        { path: '/admin/reviews/detail/:sheetId', name: 'admin-review-detail', component: { template: '<div>detail</div>' } },
      ],
    })
    router.push({ name: 'admin-review-list', params: { sessionId: '2001' } })
    await router.isReady()

    const wrapper = mount(AdminReviewListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="review-entry-type-filter"]').setValue('feishu')
    await wrapper.get('.admin-review-list__button').trigger('click')
    await flushPromises()

    expect(listReviewTasks).toHaveBeenLastCalledWith({
      sessionId: 2001,
      reviewStatus: 'pending',
      keyword: undefined,
      entryType: 'feishu',
      pageNo: 1,
      pageSize: 20,
    })
  })
})
