import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const { hasAdminPerm } = vi.hoisted(() => ({
  hasAdminPerm: vi.fn(),
}))

const getAdminPaperDetail = vi.fn()
const listAdminPaperQuestions = vi.fn()
const listAdminPaperRules = vi.fn()
const listAdminPaperPublishHistories = vi.fn()
const publishCheckAdminPaper = vi.fn()
const publishAdminPaper = vi.fn()
const copyAdminPaperVersion = vi.fn()
const saveAdminPaperQuestions = vi.fn()
const saveAdminPaperQuestionOptions = vi.fn()
const saveAdminPaperRandomRules = vi.fn()
const listAdminQuestionBanks = vi.fn()
const listAdminQuestionBankQuestions = vi.fn()

vi.mock('../../api/adminPaper', () => ({
  getAdminPaperDetail,
  listAdminPaperQuestions,
  listAdminPaperRules,
  listAdminPaperPublishHistories,
  publishCheckAdminPaper,
  publishAdminPaper,
  copyAdminPaperVersion,
  saveAdminPaperQuestions,
  saveAdminPaperQuestionOptions,
  saveAdminPaperRandomRules,
}))

vi.mock('../../api/adminQuestionBank', () => ({
  listAdminQuestionBanks,
  listAdminQuestionBankQuestions,
}))

vi.mock('../../utils/adminAuth', () => ({
  hasAdminPerm,
}))

function buildDetail(overrides: Record<string, unknown> = {}) {
  return {
    id: 1001,
    paperName: '企业竞赛试卷A',
    paperMode: 'exam',
    durationMinutes: 30,
    totalScore: 100,
    passScore: 60,
    versionNo: 2,
    publishStatus: 'draft',
    randomSeed: null,
    rules: [],
    questions: [],
    ...overrides,
  }
}

function buildRule(expectedScore = 50) {
  return {
    id: 11,
    sourceBankId: 21,
    questionType: 'single',
    questionCount: 10,
    expectedScore,
    sortNo: 1,
  }
}

function buildQuestion(stem = '题目内容', optionText = '选项A') {
  return {
    id: 4001,
    questionType: 'single',
    stem,
    score: 5,
    categoryName: '安全合规',
    requiredFlag: 1,
    sortNo: 1,
    options: [
      { optionKey: 'A', optionText, sortNo: 1 },
    ],
  }
}

describe('AdminPaperDetailView', () => {
  beforeEach(() => {
    hasAdminPerm.mockReset()
    hasAdminPerm.mockReturnValue(true)
    getAdminPaperDetail.mockReset()
    listAdminPaperQuestions.mockReset()
    listAdminPaperRules.mockReset()
    listAdminPaperPublishHistories.mockReset()
    publishCheckAdminPaper.mockReset()
    publishAdminPaper.mockReset()
    copyAdminPaperVersion.mockReset()
    saveAdminPaperQuestions.mockReset()
    saveAdminPaperQuestionOptions.mockReset()
    saveAdminPaperRandomRules.mockReset()
    listAdminQuestionBanks.mockReset()
    listAdminQuestionBankQuestions.mockReset()
    listAdminQuestionBanks.mockResolvedValue({ total: 1, records: [{ id: 21, bankName: '默认题库', bankType: 'exam', sourceType: 'manual', status: 1 }] })
    listAdminQuestionBankQuestions.mockResolvedValue({ total: 0, records: [] })
  })

  async function mountView() {
    const { default: AdminPaperDetailView } = await import('../AdminPaperDetailView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/papers', name: 'admin-paper-list', component: { template: '<div>list</div>' } },
        { path: '/admin/papers/:paperId/edit', name: 'admin-paper-edit', component: { template: '<div>edit</div>' } },
        { path: '/admin/papers/:paperId', name: 'admin-paper-detail', component: AdminPaperDetailView },
      ],
    })
    router.push({ name: 'admin-paper-detail', params: { paperId: '1001' } })
    await router.isReady()
    const wrapper = mount(AdminPaperDetailView, {
      global: { plugins: [router] },
    })
    await flushPromises()
    return wrapper
  }

  it('应加载试卷详情并展示随机规则与发布历史', async () => {
    getAdminPaperDetail.mockResolvedValue(buildDetail({ publishStatus: 'published', randomSeed: 'seed-001' }))
    listAdminPaperRules.mockResolvedValue({ total: 1, records: [buildRule()] })
    listAdminPaperQuestions.mockResolvedValue({ total: 1, records: [buildQuestion()] })
    listAdminPaperPublishHistories.mockResolvedValue({
      total: 1,
      records: [
        {
          historyId: 1,
          paperId: 1001,
          versionNo: 2,
          publishStatus: 'published',
          randomSeed: 'seed-001',
          publishTime: '2026-03-24T10:00:00',
        },
      ],
    })

    const wrapper = await mountView()

    expect(getAdminPaperDetail).toHaveBeenCalledWith(1001)
    expect(listAdminPaperRules).toHaveBeenCalledWith({ paperId: 1001, pageNo: 1, pageSize: 10 })
    expect(listAdminPaperQuestions).toHaveBeenCalledWith({ paperId: 1001, pageNo: 1, pageSize: 10 })
    expect(listAdminPaperPublishHistories).toHaveBeenCalledWith({ paperId: 1001, pageNo: 1, pageSize: 10 })
    expect(wrapper.text()).toContain('企业竞赛试卷A')
    expect(wrapper.text()).toContain('single')
    expect(wrapper.text()).toContain('安全合规')
    expect(wrapper.text()).toContain('seed-001')
    expect(wrapper.text()).toContain('2026-03-24T10:00:00')
    expect(wrapper.text()).toContain('编辑试卷')
    expect(wrapper.text()).toContain('发布校验')
    expect(wrapper.text()).toContain('发布试卷')
    expect(wrapper.text()).toContain('复制版本')
  })

  it('缺少试卷操作权限时应隐藏对应按钮', async () => {
    hasAdminPerm.mockImplementation((permKey: string) => permKey === 'paper:list')
    getAdminPaperDetail.mockResolvedValue(buildDetail())
    listAdminPaperRules.mockResolvedValue({ total: 0, records: [] })
    listAdminPaperQuestions.mockResolvedValue({ total: 0, records: [] })
    listAdminPaperPublishHistories.mockResolvedValue({ total: 0, records: [] })

    const wrapper = await mountView()

    expect(wrapper.text()).not.toContain('编辑试卷')
    expect(wrapper.find('[data-testid="paper-publish-check"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="paper-publish"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="paper-copy-version"]').exists()).toBe(false)
  })

  it('应支持在详情页执行发布校验、发布和复制版本', async () => {
    getAdminPaperDetail.mockResolvedValue(buildDetail())
    listAdminPaperRules
      .mockResolvedValueOnce({ total: 0, records: [] })
      .mockResolvedValueOnce({ total: 0, records: [] })
    listAdminPaperQuestions
      .mockResolvedValueOnce({ total: 0, records: [] })
      .mockResolvedValueOnce({ total: 0, records: [] })
    listAdminPaperPublishHistories
      .mockResolvedValueOnce({ total: 0, records: [] })
      .mockResolvedValueOnce({ total: 0, records: [] })
    publishCheckAdminPaper.mockResolvedValue({ pass: true, errors: [] })
    publishAdminPaper.mockResolvedValue({
      paperId: 1001,
      publishStatus: 'published',
      versionNo: 2,
      randomSeed: 'seed-001',
      success: true,
    })
    copyAdminPaperVersion.mockResolvedValue({
      sourcePaperId: 1001,
      newPaperId: 1002,
      versionNo: 3,
      publishStatus: 'draft',
      success: true,
    })

    const wrapper = await mountView()

    await wrapper.get('[data-testid="paper-publish-check"]').trigger('click')
    await flushPromises()
    expect(publishCheckAdminPaper).toHaveBeenCalledWith({ paperId: 1001 })
    expect(wrapper.text()).toContain('发布校验通过')

    await wrapper.get('[data-testid="paper-publish"]').trigger('click')
    await flushPromises()
    expect(publishAdminPaper).toHaveBeenCalledWith({ paperId: 1001 })
    expect(wrapper.text()).toContain('试卷已发布')

    await wrapper.get('[data-testid="paper-copy-version"]').trigger('click')
    await flushPromises()
    expect(copyAdminPaperVersion).toHaveBeenCalledWith({ sourcePaperId: 1001 })
  })

  it('应支持在详情页保存题目快照、题目选项和随机规则', async () => {
    getAdminPaperDetail.mockResolvedValue(buildDetail())
    listAdminPaperRules.mockResolvedValue({ total: 1, records: [buildRule()] })
    listAdminPaperQuestions.mockResolvedValue({ total: 1, records: [buildQuestion()] })
    listAdminPaperPublishHistories.mockResolvedValue({ total: 0, records: [] })
    saveAdminPaperQuestions.mockResolvedValue(1)
    saveAdminPaperQuestionOptions.mockResolvedValue(1)
    saveAdminPaperRandomRules.mockResolvedValue(1)

    const wrapper = await mountView()

    await wrapper.get('[data-testid="question-stem-0"]').setValue('更新后的题干')
    await wrapper.get('[data-testid="save-paper-questions"]').trigger('click')
    await flushPromises()
    expect(saveAdminPaperQuestions).toHaveBeenCalledWith({
      paperId: 1001,
      questions: [
        {
          questionType: 'single',
          stem: '更新后的题干',
          score: 5,
          categoryName: '安全合规',
          requiredFlag: 1,
          sortNo: 1,
          options: [{ optionKey: 'A', optionText: '选项A', sortNo: 1 }],
        },
      ],
    })

    await wrapper.get('[data-testid="option-text-4001-0"]').setValue('更新后的选项A')
    await wrapper.get('[data-testid="save-paper-options-4001"]').trigger('click')
    await flushPromises()
    expect(saveAdminPaperQuestionOptions).toHaveBeenCalledWith({
      paperId: 1001,
      paperQuestionId: 4001,
      options: [
        {
          optionKey: 'A',
          optionText: '更新后的选项A',
          sortNo: 1,
        },
      ],
    })

    await wrapper.get('[data-testid="rule-expected-score-0"]').setValue('60')
    await wrapper.get('[data-testid="save-paper-rules"]').trigger('click')
    await flushPromises()
    expect(saveAdminPaperRandomRules).toHaveBeenCalledWith({
      paperId: 1001,
      rules: [
        {
          sourceBankId: 21,
          questionType: 'single',
          questionCount: 10,
          expectedScore: 60,
          sortNo: 1,
        },
      ],
    })
  })
})
