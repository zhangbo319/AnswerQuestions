import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const { hasAdminPerm } = vi.hoisted(() => ({
  hasAdminPerm: vi.fn(),
}))

const getReportSummary = vi.fn()
const getQuestionStats = vi.fn()
const getSubjectiveQuestionStats = vi.fn()

vi.mock('../../api/adminReport', () => ({
  getReportSummary,
  getQuestionStats,
  getSubjectiveQuestionStats,
}))

vi.mock('../../utils/adminAuth', () => ({
  hasAdminPerm,
}))

describe('AdminReportView', () => {
  beforeEach(() => {
    hasAdminPerm.mockReset()
    hasAdminPerm.mockReturnValue(true)
    getReportSummary.mockReset()
    getQuestionStats.mockReset()
    getSubjectiveQuestionStats.mockReset()
  })

  it('应加载并展示汇总统计与题目统计', async () => {
    getReportSummary.mockResolvedValue({
      sessionId: 101,
      paperName: '企业竞赛试卷A',
      receiverCount: 100,
      submittedCount: 80,
      passCount: 60,
      failCount: 20,
      highestScore: 98,
      lowestScore: 42,
      avgScore: 76,
    })
    getQuestionStats.mockResolvedValue({
      total: 1,
      records: [
        {
          paperQuestionId: 1,
          questionType: 'single',
          correctRate: 0.82,
          wrongRate: 0.18,
          optionDistribution: { A: 50, B: 30 },
        },
      ],
    })
    getSubjectiveQuestionStats.mockResolvedValue({
      total: 1,
      records: [
        {
          paperQuestionId: 7,
          questionType: 'subjective',
          reviewedCount: 40,
          pendingCount: 5,
          avgScore: 8,
          highestScore: 10,
          lowestScore: 4,
        },
      ],
    })

    const { default: AdminReportView } = await import('../AdminReportView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>list</div>' } },
        { path: '/admin/reports/:sessionId', name: 'admin-report', component: AdminReportView },
      ],
    })
    router.push({ name: 'admin-report', params: { sessionId: '101' } })
    await router.isReady()

    const wrapper = mount(AdminReportView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(getReportSummary).toHaveBeenCalledWith(101, {})
    expect(wrapper.text()).toContain('企业竞赛试卷A')
    expect(wrapper.text()).toContain('100')
    expect(wrapper.text()).toContain('single')
    expect(wrapper.text()).toContain('subjective')
    expect(wrapper.find('[data-testid="refresh-report"]').exists()).toBe(true)
  })

  it('应透传作答来源筛选参数', async () => {
    getReportSummary.mockResolvedValue({
      sessionId: 101,
      paperName: '企业竞赛试卷A',
      receiverCount: 100,
      submittedCount: 80,
      passCount: 60,
      failCount: 20,
      highestScore: 98,
      lowestScore: 42,
      avgScore: 76,
    })
    getQuestionStats.mockResolvedValue({ total: 0, records: [] })
    getSubjectiveQuestionStats.mockResolvedValue({ total: 0, records: [] })

    const { default: AdminReportView } = await import('../AdminReportView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>list</div>' } },
        { path: '/admin/reports/:sessionId', name: 'admin-report', component: AdminReportView },
      ],
    })
    router.push({ name: 'admin-report', params: { sessionId: '101' } })
    await router.isReady()

    const wrapper = mount(AdminReportView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="entry-type-filter"]').setValue('h5')
    await wrapper.get('[data-testid="refresh-report"]').trigger('click')
    await flushPromises()

    expect(getReportSummary).toHaveBeenLastCalledWith(101, { entryType: 'h5' })
    expect(getQuestionStats).toHaveBeenLastCalledWith(
      101,
      expect.objectContaining({ entryType: 'h5', pageNo: '1', pageSize: '10' }),
    )
    expect(getSubjectiveQuestionStats).toHaveBeenLastCalledWith(
      101,
      expect.objectContaining({ entryType: 'h5', pageNo: '1', pageSize: '10' }),
    )
  })

  it('缺少报表刷新权限时应隐藏刷新按钮', async () => {
    hasAdminPerm.mockImplementation((permKey: string) => permKey === 'report:export')
    getReportSummary.mockResolvedValue({
      sessionId: 101,
      paperName: '企业竞赛试卷A',
      receiverCount: 100,
      submittedCount: 80,
      passCount: 60,
      failCount: 20,
      highestScore: 98,
      lowestScore: 42,
      avgScore: 76,
    })
    getQuestionStats.mockResolvedValue({ total: 0, records: [] })
    getSubjectiveQuestionStats.mockResolvedValue({ total: 0, records: [] })

    const { default: AdminReportView } = await import('../AdminReportView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>list</div>' } },
        { path: '/admin/reports/:sessionId', name: 'admin-report', component: AdminReportView },
      ],
    })
    router.push({ name: 'admin-report', params: { sessionId: '101' } })
    await router.isReady()

    const wrapper = mount(AdminReportView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(wrapper.find('[data-testid="refresh-report"]').exists()).toBe(false)
  })

  it('应对客观题和主观题统计使用分页展示', async () => {
    getReportSummary.mockResolvedValue({
      sessionId: 101,
      paperName: '企业竞赛试卷A',
      receiverCount: 100,
      submittedCount: 80,
      passCount: 60,
      failCount: 20,
      highestScore: 98,
      lowestScore: 42,
      avgScore: 76,
    })
    getQuestionStats.mockResolvedValue({
      total: 12,
      records: Array.from({ length: 10 }).map((_, index) => ({
        paperQuestionId: index + 1,
        questionType: 'single',
        correctRate: 0.82,
        wrongRate: 0.18,
        optionDistribution: { A: 50, B: 30 },
      })),
    })
    getSubjectiveQuestionStats.mockResolvedValue({
      total: 11,
      records: Array.from({ length: 10 }).map((_, index) => ({
        paperQuestionId: 100 + index + 1,
        questionType: 'subjective',
        reviewedCount: 40,
        pendingCount: 5,
        avgScore: 8,
        highestScore: 10,
        lowestScore: 4,
      })),
    })

    const { default: AdminReportView } = await import('../AdminReportView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>list</div>' } },
        { path: '/admin/reports/:sessionId', name: 'admin-report', component: AdminReportView },
      ],
    })
    router.push({ name: 'admin-report', params: { sessionId: '101' } })
    await router.isReady()

    const wrapper = mount(AdminReportView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(wrapper.find('[data-testid="objective-row-1"]').exists()).toBe(true)
    expect(wrapper.find('[data-testid="objective-row-11"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="subjective-row-101"]').exists()).toBe(true)
    expect(wrapper.find('[data-testid="subjective-row-111"]').exists()).toBe(false)

    const nextButtons = wrapper.findAll('.admin-pagination__actions button').filter((button) => button.text() === '下一页')
    await nextButtons[0].trigger('click')
    await nextButtons[1].trigger('click')
    await flushPromises()

    expect(getQuestionStats).toHaveBeenLastCalledWith(101, { pageNo: '2', pageSize: '10' })
    expect(getSubjectiveQuestionStats).toHaveBeenLastCalledWith(101, { pageNo: '2', pageSize: '10' })
  })
})
