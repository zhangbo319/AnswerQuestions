import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const { hasAdminPerm } = vi.hoisted(() => ({
  hasAdminPerm: vi.fn(),
}))

const getReviewDetail = vi.fn()
const getReviewHistory = vi.fn()
const scoreReviewQuestion = vi.fn()
const reopenReviewQuestion = vi.fn()

vi.mock('../../api/adminReview', () => ({
  getReviewDetail,
  getReviewHistory,
  scoreReviewQuestion,
  reopenReviewQuestion,
}))

vi.mock('../../utils/adminAuth', () => ({
  hasAdminPerm,
}))

describe('AdminReviewDetailView', () => {
  beforeEach(() => {
    hasAdminPerm.mockReset()
    hasAdminPerm.mockReturnValue(true)
    getReviewDetail.mockReset()
    getReviewHistory.mockReset()
    scoreReviewQuestion.mockReset()
    reopenReviewQuestion.mockReset()
  })

  it('应展示评分详情并支持打分、查看历史和打回复评', async () => {
    getReviewDetail.mockResolvedValue({
      sheetId: 9001,
      userId: 10,
      userName: '张三',
      employeeNo: '10001',
      departmentName: '技术部',
      finalScore: 76,
      sheetStatus: 'reviewing',
      questions: [
        {
          answerItemId: 3001,
          paperQuestionId: 4001,
          questionType: 'subjective',
          questionSortNo: 1,
          stem: '请描述你的解题思路',
          userAnswer: '["先分析题意"]',
          manualScore: 8,
          finalScore: 8,
          reviewPending: false,
          latestCommentText: '回答较完整',
          currentReviewRound: 2,
          historyCount: 3,
        },
      ],
    })
    getReviewHistory.mockResolvedValue([
      {
        scoreRecordId: 7001,
        reviewerId: 10,
        reviewerName: '评委A',
        score: 8,
        commentText: '回答较完整',
        reviewRound: 2,
        effective: true,
        scoredAt: '2026-03-24T17:00:00',
      },
    ])
    scoreReviewQuestion.mockResolvedValue({
      answerItemId: 3001,
      scoreRecordId: 7002,
      effectiveScore: 9,
      sheetStatus: 'finished',
      reviewPending: false,
    })
    reopenReviewQuestion.mockResolvedValue({
      answerItemId: 3001,
      nextReviewRound: 3,
      sheetStatus: 'reviewing',
      reviewPending: true,
    })

    const { default: AdminReviewDetailView } = await import('../AdminReviewDetailView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/reviews/:sessionId', name: 'admin-review-list', component: { template: '<div>list</div>' } },
        { path: '/admin/reviews/detail/:sheetId', name: 'admin-review-detail', component: AdminReviewDetailView },
      ],
    })
    router.push({ name: 'admin-review-detail', params: { sheetId: '9001' } })
    await router.isReady()

    const wrapper = mount(AdminReviewDetailView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(getReviewDetail).toHaveBeenCalledWith(9001)
    expect(wrapper.text()).toContain('张三')
    expect(wrapper.text()).toContain('请描述你的解题思路')
    expect(wrapper.text()).toContain('回答较完整')

    await wrapper.get('[data-testid="load-history"]').trigger('click')
    await flushPromises()
    expect(getReviewHistory).toHaveBeenCalledWith({ answerItemId: 3001 })
    expect(wrapper.text()).toContain('评委A')

    await wrapper.get('input[name="score"]').setValue('9')
    await wrapper.get('textarea[name="commentText"]').setValue('这次补充分更准确')
    await wrapper.get('[data-testid="submit-score"]').trigger('click')
    await flushPromises()
    expect(scoreReviewQuestion).toHaveBeenCalledWith({
      answerItemId: 3001,
      reviewerId: 0,
      score: 9,
      commentText: '这次补充分更准确',
      reviewRound: 2,
      effectiveFlag: true,
    })

    await wrapper.get('[data-testid="reopen-review"]').trigger('click')
    await flushPromises()
    expect(reopenReviewQuestion).toHaveBeenCalledWith({
      answerItemId: 3001,
      reason: '需要复评',
    })
  })

  it('缺少评分操作权限时应隐藏对应按钮', async () => {
    hasAdminPerm.mockImplementation((permKey: string) => permKey === 'review:list')
    getReviewDetail.mockResolvedValue({
      sheetId: 9001,
      userId: 10,
      userName: '张三',
      employeeNo: '10001',
      departmentName: '技术部',
      finalScore: 76,
      sheetStatus: 'reviewing',
      questions: [
        {
          answerItemId: 3001,
          paperQuestionId: 4001,
          questionType: 'subjective',
          questionSortNo: 1,
          stem: '请描述你的解题思路',
          userAnswer: '["先分析题意"]',
          manualScore: 8,
          finalScore: 8,
          reviewPending: false,
          latestCommentText: '回答较完整',
          currentReviewRound: 2,
          historyCount: 3,
        },
      ],
    })

    const { default: AdminReviewDetailView } = await import('../AdminReviewDetailView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/reviews/:sessionId', name: 'admin-review-list', component: { template: '<div>list</div>' } },
        { path: '/admin/reviews/detail/:sheetId', name: 'admin-review-detail', component: AdminReviewDetailView },
      ],
    })
    router.push({ name: 'admin-review-detail', params: { sheetId: '9001' } })
    await router.isReady()

    const wrapper = mount(AdminReviewDetailView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(wrapper.find('[data-testid="submit-score"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="load-history"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="reopen-review"]').exists()).toBe(false)
  })
})
