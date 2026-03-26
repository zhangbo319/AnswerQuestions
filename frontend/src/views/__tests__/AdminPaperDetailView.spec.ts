import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const { hasAdminPerm } = vi.hoisted(() => ({
  hasAdminPerm: vi.fn(),
}))

const getAdminPaperDetail = vi.fn()
const getAdminPaperPublishHistories = vi.fn()
const publishCheckAdminPaper = vi.fn()
const publishAdminPaper = vi.fn()
const copyAdminPaperVersion = vi.fn()

vi.mock('../../api/adminPaper', () => ({
  getAdminPaperDetail,
  getAdminPaperPublishHistories,
  publishCheckAdminPaper,
  publishAdminPaper,
  copyAdminPaperVersion,
}))

vi.mock('../../utils/adminAuth', () => ({
  hasAdminPerm,
}))

describe('AdminPaperDetailView', () => {
  beforeEach(() => {
    hasAdminPerm.mockReset()
    hasAdminPerm.mockReturnValue(true)
    getAdminPaperDetail.mockReset()
    getAdminPaperPublishHistories.mockReset()
    publishCheckAdminPaper.mockReset()
    publishAdminPaper.mockReset()
    copyAdminPaperVersion.mockReset()
  })

  it('应加载试卷详情并展示随机规则与发布历史', async () => {
    getAdminPaperDetail.mockResolvedValue({
      id: 1001,
      paperName: '企业竞赛试卷A',
      paperMode: 'exam',
      durationMinutes: 30,
      totalScore: 100,
      passScore: 60,
      versionNo: 2,
      publishStatus: 'published',
      randomSeed: 'seed-001',
      rules: [
        {
          id: 11,
          sourceBankId: 21,
          questionType: 'single',
          questionCount: 10,
          expectedScore: 50,
          sortNo: 1,
        },
      ],
      questions: [
        {
          id: 4001,
          questionType: 'single',
          stem: '题目内容',
          score: 5,
          categoryName: '安全合规',
          requiredFlag: 1,
          sortNo: 1,
          options: [
            { optionKey: 'A', optionText: '选项A', sortNo: 1 },
          ],
        },
      ],
    })
    getAdminPaperPublishHistories.mockResolvedValue([
      {
        historyId: 1,
        paperId: 1001,
        versionNo: 2,
        publishStatus: 'published',
        randomSeed: 'seed-001',
        publishTime: '2026-03-24T10:00:00',
      },
    ])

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

    expect(getAdminPaperDetail).toHaveBeenCalledWith(1001)
    expect(getAdminPaperPublishHistories).toHaveBeenCalledWith(1001)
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
    getAdminPaperDetail.mockResolvedValue({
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
    })
    getAdminPaperPublishHistories.mockResolvedValue([])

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

    expect(wrapper.text()).not.toContain('编辑试卷')
    expect(wrapper.find('[data-testid="paper-publish-check"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="paper-publish"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="paper-copy-version"]').exists()).toBe(false)
  })

  it('应支持在详情页执行发布校验、发布和复制版本', async () => {
    getAdminPaperDetail.mockResolvedValue({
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
    })
    getAdminPaperPublishHistories.mockResolvedValue([])
    publishCheckAdminPaper.mockResolvedValue({
      pass: true,
      errors: [],
    })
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
})
