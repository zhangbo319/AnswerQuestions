import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const listAdminPapers = vi.fn()

vi.mock('../../api/adminPaper', () => ({
  listAdminPapers,
}))

describe('AdminPaperListView', () => {
  beforeEach(() => {
    listAdminPapers.mockReset()
  })

  it('应加载试卷列表并展示发布状态', async () => {
    listAdminPapers.mockResolvedValue({
      total: 1,
      records: [
        {
          id: 1001,
          paperName: '企业竞赛试卷A',
          paperMode: 'exam',
          totalScore: 100,
          passScore: 60,
          publishStatus: 'published',
          versionNo: 2,
          randomSeed: 'seed-001',
        },
      ],
    })

    const { default: AdminPaperListView } = await import('../AdminPaperListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>session</div>' } },
        { path: '/admin/papers', name: 'admin-paper-list', component: AdminPaperListView },
        { path: '/admin/papers/new', name: 'admin-paper-create', component: { template: '<div>create</div>' } },
        { path: '/admin/papers/:paperId', name: 'admin-paper-detail', component: { template: '<div>detail</div>' } },
        { path: '/admin/question-banks', name: 'admin-question-bank-list', component: { template: '<div>bank</div>' } },
      ],
    })
    router.push({ name: 'admin-paper-list' })
    await router.isReady()

    const wrapper = mount(AdminPaperListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(listAdminPapers).toHaveBeenCalledWith({
      keyword: undefined,
      paperMode: undefined,
      publishStatus: undefined,
      pageNo: 1,
      pageSize: 20,
    })
    expect(wrapper.text()).toContain('企业竞赛试卷A')
    expect(wrapper.text()).toContain('published')
    expect(wrapper.text()).toContain('2')
    expect(wrapper.text()).toContain('新建试卷')
  })
})
