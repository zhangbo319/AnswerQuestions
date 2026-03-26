import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { defineComponent } from 'vue'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const saveAdminSession = vi.fn()
const getAdminSessionDetail = vi.fn()
const listAdminPapers = vi.fn()

vi.mock('../../api/adminSession', () => ({
  saveAdminSession,
  getAdminSessionDetail,
}))

vi.mock('../../api/adminPaper', () => ({
  listAdminPapers,
}))

describe('AdminSessionEditorView', () => {
  beforeEach(() => {
    saveAdminSession.mockReset()
    getAdminSessionDetail.mockReset()
    listAdminPapers.mockReset()
    listAdminPapers.mockResolvedValue({
      total: 2,
      records: [
        { id: 1001, paperName: '试卷一', paperMode: 'exam', totalScore: 100, passScore: 60, publishStatus: 'draft', versionNo: 1, randomSeed: null },
        { id: 1002, paperName: '试卷二', paperMode: 'survey', totalScore: 20, passScore: 0, publishStatus: 'draft', versionNo: 1, randomSeed: null },
      ],
    })
  })

  it('应支持创建开启 H5 的场次', async () => {
    saveAdminSession.mockResolvedValue(101)

    const { default: AdminSessionEditorView } = await import('../AdminSessionEditorView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: defineComponent({ template: '<div>list</div>' }) },
        { path: '/admin/sessions/new', name: 'admin-session-create', component: AdminSessionEditorView },
        { path: '/admin/sessions/:sessionId', name: 'admin-session-detail', component: defineComponent({ template: '<div>detail</div>' }) },
      ],
    })
    router.push({ name: 'admin-session-create' })
    await router.isReady()

    const wrapper = mount(AdminSessionEditorView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="session-paper-id"]').setValue('1001')
    await wrapper.get('[data-testid="session-name"]').setValue('H5 公开试答场次')
    await wrapper.get('[data-testid="session-bg-type"]').setValue('image')
    await wrapper.get('[data-testid="session-bg-value"]').setValue('https://example.com/bg.png')
    await wrapper.get('[data-testid="session-enable-h5"]').setValue(true)
    await wrapper.get('[data-testid="session-enable-sse"]').setValue(true)
    await wrapper.get('[data-testid="save-session"]').trigger('click')
    await flushPromises()

    expect(saveAdminSession).toHaveBeenCalledWith({
      id: null,
      paperId: 1001,
      sessionName: 'H5 公开试答场次',
      bgType: 'image',
      bgValue: 'https://example.com/bg.png',
      enableH5Entry: 1,
      enableSseTrialMode: 1,
    })
  })

  it('应支持加载并编辑已有场次', async () => {
    getAdminSessionDetail.mockResolvedValue({
      id: 101,
      paperId: 1001,
      sessionName: '原场次',
      sessionCode: 'S-20260325001',
      status: 'draft',
      bgType: 'color',
      bgValue: '#ffffff',
      manualClosedFlag: 0,
      enableH5Entry: 0,
      enableSseTrialMode: 0,
    })
    saveAdminSession.mockResolvedValue(101)

    const { default: AdminSessionEditorView } = await import('../AdminSessionEditorView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: defineComponent({ template: '<div>list</div>' }) },
        { path: '/admin/sessions/new', name: 'admin-session-create', component: AdminSessionEditorView },
        { path: '/admin/sessions/:sessionId/edit', name: 'admin-session-edit', component: AdminSessionEditorView },
        { path: '/admin/sessions/:sessionId', name: 'admin-session-detail', component: defineComponent({ template: '<div>detail</div>' }) },
      ],
    })
    router.push({ name: 'admin-session-edit', params: { sessionId: '101' } })
    await router.isReady()

    const wrapper = mount(AdminSessionEditorView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(getAdminSessionDetail).toHaveBeenCalledWith(101)
    expect((wrapper.get('[data-testid="session-name"]').element as HTMLInputElement).value).toBe('原场次')

    await wrapper.get('[data-testid="session-name"]').setValue('修改后场次')
    await wrapper.get('[data-testid="save-session"]').trigger('click')
    await flushPromises()

    expect(saveAdminSession).toHaveBeenCalledWith({
      id: 101,
      paperId: 1001,
      sessionName: '修改后场次',
      bgType: 'color',
      bgValue: '#ffffff',
      enableH5Entry: 0,
      enableSseTrialMode: 0,
    })
  })

  it('背景类型为颜色时应使用颜色选择面板', async () => {
    saveAdminSession.mockResolvedValue(102)

    const { default: AdminSessionEditorView } = await import('../AdminSessionEditorView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: defineComponent({ template: '<div>list</div>' }) },
        { path: '/admin/sessions/new', name: 'admin-session-create', component: AdminSessionEditorView },
        { path: '/admin/sessions/:sessionId', name: 'admin-session-detail', component: defineComponent({ template: '<div>detail</div>' }) },
      ],
    })
    router.push({ name: 'admin-session-create' })
    await router.isReady()

    const wrapper = mount(AdminSessionEditorView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="session-paper-id"]').setValue('1002')
    await wrapper.get('[data-testid="session-name"]').setValue('颜色背景场次')
    await wrapper.get('[data-testid="session-bg-type"]').setValue('color')
    await wrapper.get('[data-testid="session-bg-value"]').setValue('#123456')
    await wrapper.get('[data-testid="save-session"]').trigger('click')
    await flushPromises()

    expect(saveAdminSession).toHaveBeenLastCalledWith({
      id: null,
      paperId: 1002,
      sessionName: '颜色背景场次',
      bgType: 'color',
      bgValue: '#123456',
      enableH5Entry: 1,
      enableSseTrialMode: 1,
    })
  })
})
