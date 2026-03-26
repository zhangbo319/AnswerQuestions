import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const { hasAdminPerm } = vi.hoisted(() => ({
  hasAdminPerm: vi.fn(),
}))

const getAdminQuestionBankDetail = vi.fn()
const listAdminQuestionBankQuestions = vi.fn()
const saveAdminQuestionBankQuestions = vi.fn()

vi.mock('../../api/adminQuestionBank', () => ({
  getAdminQuestionBankDetail,
  listAdminQuestionBankQuestions,
  saveAdminQuestionBankQuestions,
}))

vi.mock('../../utils/adminAuth', () => ({
  hasAdminPerm,
}))

describe('AdminQuestionBankDetailView', () => {
  beforeEach(() => {
    hasAdminPerm.mockReset()
    hasAdminPerm.mockReturnValue(true)
    getAdminQuestionBankDetail.mockReset()
    listAdminQuestionBankQuestions.mockReset()
    saveAdminQuestionBankQuestions.mockReset()
  })

  it('应加载题库详情并展示题目与选项', async () => {
    getAdminQuestionBankDetail.mockResolvedValue({
      id: 2001,
      bankName: '三月企业竞赛题库',
      bankType: 'exam',
      sourceType: 'import',
      status: 1,
      questions: [],
    })
    listAdminQuestionBankQuestions.mockResolvedValue({
      total: 1,
      records: [
        {
          id: 1,
          questionType: 'single',
          stem: '企业文化的核心是什么？',
          correctAnswer: 'A',
          analysis: '核心价值观是企业文化的基础。',
          score: 5,
          categoryId: 11,
          requiredFlag: 1,
          sortNo: 1,
          options: [
            { optionKey: 'A', optionText: '核心价值观', sortNo: 1 },
            { optionKey: 'B', optionText: '办公环境', sortNo: 2 },
          ],
        },
      ],
    })

    const { default: AdminQuestionBankDetailView } = await import('../AdminQuestionBankDetailView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/question-banks', name: 'admin-question-bank-list', component: { template: '<div>list</div>' } },
        { path: '/admin/question-banks/:bankId/edit', name: 'admin-question-bank-edit', component: { template: '<div>edit</div>' } },
        { path: '/admin/question-banks/import', name: 'admin-question-bank-import', component: { template: '<div>import</div>' } },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: { template: '<div>imports</div>' } },
        { path: '/admin/question-banks/:bankId', name: 'admin-question-bank-detail', component: AdminQuestionBankDetailView },
      ],
    })
    router.push({ name: 'admin-question-bank-detail', params: { bankId: '2001' } })
    await router.isReady()

    const wrapper = mount(AdminQuestionBankDetailView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(getAdminQuestionBankDetail).toHaveBeenCalledWith(2001)
    expect(listAdminQuestionBankQuestions).toHaveBeenCalledWith({ bankId: 2001, pageNo: 1, pageSize: 10 })
    expect(wrapper.text()).toContain('三月企业竞赛题库')
    expect(wrapper.text()).toContain('编辑题库')
    expect(wrapper.text()).toContain('新增题目')
    expect(wrapper.text()).toContain('保存题目')
    expect((wrapper.get('[data-testid="question-stem-0"]').element as HTMLTextAreaElement).value).toBe('企业文化的核心是什么？')
    expect((wrapper.get('[data-testid="question-option-a-0"]').element as HTMLInputElement).value).toBe('核心价值观')
    expect((wrapper.get('[data-testid="question-analysis-0"]').element as HTMLTextAreaElement).value).toBe('核心价值观是企业文化的基础。')
  })

  it('缺少题库操作权限时应隐藏对应按钮', async () => {
    hasAdminPerm.mockImplementation((permKey: string) => permKey === 'questionbank:list')
    getAdminQuestionBankDetail.mockResolvedValue({
      id: 2001,
      bankName: '三月企业竞赛题库',
      bankType: 'exam',
      sourceType: 'import',
      status: 1,
      questions: [],
    })
    listAdminQuestionBankQuestions.mockResolvedValue({
      total: 0,
      records: [],
    })

    const { default: AdminQuestionBankDetailView } = await import('../AdminQuestionBankDetailView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/question-banks', name: 'admin-question-bank-list', component: { template: '<div>list</div>' } },
        { path: '/admin/question-banks/:bankId/edit', name: 'admin-question-bank-edit', component: { template: '<div>edit</div>' } },
        { path: '/admin/question-banks/import', name: 'admin-question-bank-import', component: { template: '<div>import</div>' } },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: { template: '<div>imports</div>' } },
        { path: '/admin/question-banks/:bankId', name: 'admin-question-bank-detail', component: AdminQuestionBankDetailView },
      ],
    })
    router.push({ name: 'admin-question-bank-detail', params: { bankId: '2001' } })
    await router.isReady()

    const wrapper = mount(AdminQuestionBankDetailView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(wrapper.text()).not.toContain('编辑题库')
    expect(wrapper.text()).not.toContain('导入题库')
    expect(wrapper.find('[data-testid="add-question"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="save-questions"]').exists()).toBe(false)
  })

  it('应支持在题库详情页新增题目并整批保存', async () => {
    getAdminQuestionBankDetail.mockResolvedValue({
      id: 2001,
      bankName: '三月企业竞赛题库',
      bankType: 'exam',
      sourceType: 'import',
      status: 1,
      questions: [],
    })
    listAdminQuestionBankQuestions
      .mockResolvedValueOnce({
        total: 0,
        records: [],
      })
      .mockResolvedValueOnce({
        total: 0,
        records: [],
      })
      .mockResolvedValueOnce({
        total: 0,
        records: [],
      })
    saveAdminQuestionBankQuestions.mockResolvedValue(1)

    const { default: AdminQuestionBankDetailView } = await import('../AdminQuestionBankDetailView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/question-banks', name: 'admin-question-bank-list', component: { template: '<div>list</div>' } },
        { path: '/admin/question-banks/:bankId/edit', name: 'admin-question-bank-edit', component: { template: '<div>edit</div>' } },
        { path: '/admin/question-banks/import', name: 'admin-question-bank-import', component: { template: '<div>import</div>' } },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: { template: '<div>imports</div>' } },
        { path: '/admin/question-banks/:bankId', name: 'admin-question-bank-detail', component: AdminQuestionBankDetailView },
      ],
    })
    router.push({ name: 'admin-question-bank-detail', params: { bankId: '2001' } })
    await router.isReady()

    const wrapper = mount(AdminQuestionBankDetailView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="add-question"]').trigger('click')
    await wrapper.get('[data-testid="question-stem-0"]').setValue('新的题目')
    await wrapper.get('[data-testid="question-answer-0"]').setValue('A')
    await wrapper.get('[data-testid="question-analysis-0"]').setValue('题目解析')
    await wrapper.get('[data-testid="question-score-0"]').setValue('5')
    await wrapper.get('[data-testid="question-option-a-0"]').setValue('选项A')
    await wrapper.get('[data-testid="question-option-b-0"]').setValue('选项B')
    await wrapper.get('[data-testid="save-questions"]').trigger('click')
    await flushPromises()

    expect(saveAdminQuestionBankQuestions).toHaveBeenCalledWith({
      bankId: 2001,
      questions: [
        {
          questionType: 'single',
          stem: '新的题目',
          correctAnswer: 'A',
          analysis: '题目解析',
          score: 5,
          categoryId: null,
          requiredFlag: 1,
          sortNo: 1,
          options: [
            { optionKey: 'A', optionText: '选项A', sortNo: 1 },
            { optionKey: 'B', optionText: '选项B', sortNo: 2 },
          ],
        },
      ],
    })
    expect(wrapper.text()).toContain('题目已保存')
  })

  it('应支持切换为非单选题并按题型保存', async () => {
    getAdminQuestionBankDetail.mockResolvedValue({
      id: 2001,
      bankName: '三月企业竞赛题库',
      bankType: 'exam',
      sourceType: 'import',
      status: 1,
      questions: [],
    })
    listAdminQuestionBankQuestions
      .mockResolvedValueOnce({
        total: 0,
        records: [],
      })
      .mockResolvedValueOnce({
        total: 0,
        records: [],
      })
      .mockResolvedValueOnce({
        total: 0,
        records: [],
      })
    saveAdminQuestionBankQuestions.mockResolvedValue(1)

    const { default: AdminQuestionBankDetailView } = await import('../AdminQuestionBankDetailView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/question-banks', name: 'admin-question-bank-list', component: { template: '<div>list</div>' } },
        { path: '/admin/question-banks/:bankId/edit', name: 'admin-question-bank-edit', component: { template: '<div>edit</div>' } },
        { path: '/admin/question-banks/import', name: 'admin-question-bank-import', component: { template: '<div>import</div>' } },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: { template: '<div>imports</div>' } },
        { path: '/admin/question-banks/:bankId', name: 'admin-question-bank-detail', component: AdminQuestionBankDetailView },
      ],
    })
    router.push({ name: 'admin-question-bank-detail', params: { bankId: '2001' } })
    await router.isReady()

    const wrapper = mount(AdminQuestionBankDetailView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="add-question"]').trigger('click')
    await wrapper.get('[data-testid="question-type-0"]').setValue('blank')
    await wrapper.get('[data-testid="question-stem-0"]').setValue('请填写系统默认管理员用户名')
    await wrapper.get('[data-testid="question-answer-0"]').setValue('admin')
    await wrapper.get('[data-testid="question-analysis-0"]').setValue('管理员用户名为 admin')
    await wrapper.get('[data-testid="save-questions"]').trigger('click')
    await flushPromises()

    expect(saveAdminQuestionBankQuestions).toHaveBeenCalledWith({
      bankId: 2001,
      questions: [
        {
          questionType: 'blank',
          stem: '请填写系统默认管理员用户名',
          correctAnswer: 'admin',
          analysis: '管理员用户名为 admin',
          score: 5,
          categoryId: null,
          requiredFlag: 1,
          sortNo: 1,
          options: [],
        },
      ],
    })
  })
})
