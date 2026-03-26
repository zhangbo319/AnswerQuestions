import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const { hasAdminPerm } = vi.hoisted(() => ({
  hasAdminPerm: vi.fn(),
}))

const getReviewDetail = vi.fn()
const getReviewQuestions = vi.fn()
const getReviewHistory = vi.fn()
const scoreReviewQuestion = vi.fn()
const reopenReviewQuestion = vi.fn()

vi.mock('../../api/adminReview', () => ({
  getReviewDetail,
  getReviewQuestions,
  getReviewHistory,
  scoreReviewQuestion,
  reopenReviewQuestion,
}))

vi.mock('../../utils/adminAuth', () => ({
  hasAdminPerm,
}))

function buildQuestion(index: number) {
  return {
    answerItemId: 3000 + index,
    paperQuestionId: 4000 + index,
    questionType: 'subjective',
    questionSortNo: index,
    stem: `题目 ${index}`,
    userAnswer: `[\"答案 ${index}\"]`,
    manualScore: 8,
    finalScore: 8,
    reviewPending: false,
    latestCommentText: `备注 ${index}`,
    currentReviewRound: 2,
    historyCount: 3,
  }
}

describe('AdminReviewDetailView', () => {
  beforeEach(() => {
    hasAdminPerm.mockReset()
    hasAdminPerm.mockReturnValue(true)
    getReviewDetail.mockReset()
    getReviewQuestions.mockReset()
    getReviewHistory.mockReset()
    scoreReviewQuestion.mockReset()
    reopenReviewQuestion.mockReset()
  })

  async function mountView() {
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
    return wrapper
  }

  it('应展示评分详情并支持打分、查看历史和打回复评', async () => {
    getReviewDetail.mockResolvedValue({
      sheetId: 9001,
      userId: 10,
      userName: '张三',
      employeeNo: '10001',
      departmentName: '技术部',
      finalScore: 76,
      sheetStatus: 'reviewing',
      questions: [],
    })
    getReviewQuestions.mockResolvedValue({
      total: 1,
      records: [
        {
          answerItemId: 3001,
          paperQuestionId: 4001,
          questionType: 'subjective',
          questionSortNo: 1,
          stem: '请描述你的解题思路',
          userAnswer: '[\"先分析题意\"]',
          manualScore: 8,
          finalScore: 8,
          reviewPending: false,
          latestCommentText: '回答较完整',
          currentReviewRound: 2,
          historyCount: 3,
        },
      ],
    })
    getReviewHistory.mockResolvedValue({
      total: 1,
      records: [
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
      ],
    })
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

    const wrapper = await mountView()

    expect(getReviewDetail).toHaveBeenCalledWith(9001)
    expect(getReviewQuestions).toHaveBeenCalledWith({ sheetId: 9001, pageNo: 1, pageSize: 10 })
    expect(wrapper.text()).toContain('张三')
    expect(wrapper.text()).toContain('请描述你的解题思路')
    expect(wrapper.text()).toContain('回答较完整')

    await wrapper.get('[data-testid="load-history"]').trigger('click')
    await flushPromises()
    expect(getReviewHistory).toHaveBeenCalledWith({ answerItemId: 3001, pageNo: 1, pageSize: 10 })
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
      questions: [],
    })
    getReviewQuestions.mockResolvedValue({
      total: 1,
      records: [buildQuestion(1)],
    })

    const wrapper = await mountView()

    expect(wrapper.find('[data-testid="submit-score"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="load-history"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="reopen-review"]').exists()).toBe(false)
  })

  it('应对评分题目列表和历史记录使用分页展示', async () => {
    getReviewDetail.mockResolvedValue({
      sheetId: 9001,
      userId: 10,
      userName: '张三',
      employeeNo: '10001',
      departmentName: '技术部',
      finalScore: 76,
      sheetStatus: 'reviewing',
      questions: [],
    })
    getReviewQuestions
      .mockResolvedValueOnce({
        total: 12,
        records: Array.from({ length: 10 }, (_, index) => buildQuestion(index + 1)),
      })
      .mockResolvedValueOnce({
        total: 12,
        records: Array.from({ length: 2 }, (_, index) => buildQuestion(index + 11)),
      })
    getReviewHistory.mockResolvedValue({
      total: 12,
      records: Array.from({ length: 10 }).map((_, index) => ({
        scoreRecordId: 7000 + index + 1,
        reviewerId: 10,
        reviewerName: `评委${index + 1}`,
        score: 8,
        commentText: `历史备注 ${index + 1}`,
        reviewRound: 2,
        effective: true,
        scoredAt: `2026-03-24T17:${String(index).padStart(2, '0')}:00`,
      })),
    })

    const wrapper = await mountView()

    expect(wrapper.text()).toContain('Q1')
    expect(wrapper.text()).not.toContain('Q11')

    await wrapper.get('[data-testid="load-history"]').trigger('click')
    await flushPromises()
    expect(wrapper.text()).toContain('评委1')
    expect(wrapper.text()).not.toContain('评委11')

    const nextButtons = wrapper.findAll('.admin-pagination__actions button').filter((button) => button.text() === '下一页')
    await nextButtons[0].trigger('click')
    await flushPromises()
    expect(wrapper.text()).toContain('Q11')
    expect(getReviewQuestions).toHaveBeenLastCalledWith({ sheetId: 9001, pageNo: 2, pageSize: 10 })

    await nextButtons[1].trigger('click')
    await flushPromises()
    expect(getReviewHistory).toHaveBeenLastCalledWith({ answerItemId: 3011, pageNo: 2, pageSize: 10 })
  })
})
