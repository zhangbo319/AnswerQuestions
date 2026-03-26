import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const listAdminQuestionBanks = vi.fn()

vi.mock('../../api/adminQuestionBank', () => ({
  listAdminQuestionBanks,
}))

describe('AdminQuestionBankListView', () => {
  beforeEach(() => {
    listAdminQuestionBanks.mockReset()
  })

  it('应加载题库列表并展示题库类型', async () => {
    listAdminQuestionBanks.mockResolvedValue({
      total: 1,
      records: [
        {
          id: 2001,
          bankName: '三月企业竞赛题库',
          bankType: 'exam',
          sourceType: 'import',
          status: 1,
        },
      ],
    })

    const { default: AdminQuestionBankListView } = await import('../AdminQuestionBankListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/papers', name: 'admin-paper-list', component: { template: '<div>paper</div>' } },
        { path: '/admin/categories', name: 'admin-category-list', component: { template: '<div>categories</div>' } },
        { path: '/admin/question-banks', name: 'admin-question-bank-list', component: AdminQuestionBankListView },
        { path: '/admin/question-banks/new', name: 'admin-question-bank-create', component: { template: '<div>create</div>' } },
        { path: '/admin/question-banks/import', name: 'admin-question-bank-import', component: { template: '<div>import</div>' } },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: { template: '<div>imports</div>' } },
        { path: '/admin/question-banks/:bankId', name: 'admin-question-bank-detail', component: { template: '<div>detail</div>' } },
      ],
    })
    router.push({ name: 'admin-question-bank-list' })
    await router.isReady()

    const wrapper = mount(AdminQuestionBankListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(listAdminQuestionBanks).toHaveBeenCalledWith({
      keyword: undefined,
      bankType: undefined,
      pageNo: 1,
      pageSize: 20,
    })
    expect(wrapper.text()).toContain('三月企业竞赛题库')
    expect(wrapper.text()).toContain('考试题库')
    expect(wrapper.text()).toContain('导入生成')
    expect(wrapper.text()).toContain('新建题库')
    expect(wrapper.text()).toContain('导入题库')
  })
})
