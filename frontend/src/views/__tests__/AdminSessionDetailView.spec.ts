import { flushPromises, mount } from '@vue/test-utils'
import { defineComponent } from 'vue'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const { hasAdminPerm } = vi.hoisted(() => ({
  hasAdminPerm: vi.fn(),
}))

const getAdminSessionDetail = vi.fn()
const listAdminSessionReceivers = vi.fn()
const publishCheckAdminSession = vi.fn()
const publishAdminSession = vi.fn()
const closeAdminSession = vi.fn()
const importAdminSessionReceivers = vi.fn()
const importAdminSessionReceiversByFile = vi.fn()
const sendAdminSessionCards = vi.fn()

vi.mock('../../api/adminSession', () => ({
  getAdminSessionDetail,
  listAdminSessionReceivers,
  publishCheckAdminSession,
  publishAdminSession,
  closeAdminSession,
  importAdminSessionReceivers,
  importAdminSessionReceiversByFile,
}))

vi.mock('../../api/adminSessionSendCard', () => ({
  sendAdminSessionCards,
}))

vi.mock('../../utils/adminAuth', () => ({
  hasAdminPerm,
}))

describe('AdminSessionDetailView', () => {
  beforeEach(() => {
    hasAdminPerm.mockReset()
    hasAdminPerm.mockReturnValue(true)
    getAdminSessionDetail.mockReset()
    listAdminSessionReceivers.mockReset()
    publishCheckAdminSession.mockReset()
    publishAdminSession.mockReset()
    closeAdminSession.mockReset()
    importAdminSessionReceivers.mockReset()
    importAdminSessionReceiversByFile.mockReset()
    sendAdminSessionCards.mockReset()
  })

  it('应加载场次详情与接收人列表', async () => {
    getAdminSessionDetail.mockResolvedValue({
      id: 101,
      paperId: 11,
      sessionName: '三月竞赛',
      sessionCode: 'S-20260324001',
      status: 'published',
      bgType: 'image',
      bgValue: 'https://example.com/bg.png',
      manualClosedFlag: 0,
      enableH5Entry: 1,
      enableSseTrialMode: 1,
    })
    listAdminSessionReceivers.mockResolvedValue({
      total: 1,
      records: [
        {
          receiverId: 9001,
          userId: 1001,
          userName: '张三',
          employeeNo: 'E001',
          departmentName: '研发部',
          receiveStatus: 'sent',
          answerStatus: 'answering',
          cardMessageId: 'om_001',
          receiveTime: '2026-03-24 10:00:00',
          sendErrorMessage: '',
          sendErrorCode: null,
        },
      ],
    })

    const { default: AdminSessionDetailView } = await import('../AdminSessionDetailView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: defineComponent({ template: '<div>list</div>' }) },
        { path: '/admin/sessions/:sessionId/edit', name: 'admin-session-edit', component: defineComponent({ template: '<div>edit</div>' }) },
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: defineComponent({ template: '<div>batches</div>' }) },
        { path: '/admin/reports/:sessionId', name: 'admin-report', component: defineComponent({ template: '<div>report</div>' }) },
        { path: '/admin/reviews/:sessionId', name: 'admin-review-list', component: defineComponent({ template: '<div>review</div>' }) },
        { path: '/admin/sessions/:sessionId', name: 'admin-session-detail', component: AdminSessionDetailView },
      ],
    })
    router.push({ name: 'admin-session-detail', params: { sessionId: '101' } })
    await router.isReady()

    const wrapper = mount(AdminSessionDetailView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(getAdminSessionDetail).toHaveBeenCalledWith(101)
    expect(listAdminSessionReceivers).toHaveBeenCalledWith({
      sessionId: 101,
      pageNo: 1,
      pageSize: 20,
    })
    expect(wrapper.text()).toContain('三月竞赛')
    expect(wrapper.text()).toContain('张三')
    expect(wrapper.text()).toContain('sent')
    expect(wrapper.text()).toContain('H5 入口')
    expect(wrapper.text()).toContain('SSE 试答')
    expect(wrapper.text()).toContain('编辑场次')
  })

  it('缺少场次操作权限时应隐藏对应按钮', async () => {
    hasAdminPerm.mockImplementation((permKey: string) => permKey === 'session:list')
    getAdminSessionDetail.mockResolvedValue({
      id: 101,
      paperId: 11,
      sessionName: '三月竞赛',
      sessionCode: 'S-20260324001',
      status: 'published',
      bgType: 'image',
      bgValue: 'https://example.com/bg.png',
      manualClosedFlag: 0,
      enableH5Entry: 1,
      enableSseTrialMode: 1,
    })
    listAdminSessionReceivers.mockResolvedValue({ total: 0, records: [] })

    const { default: AdminSessionDetailView } = await import('../AdminSessionDetailView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: defineComponent({ template: '<div>list</div>' }) },
        { path: '/admin/sessions/:sessionId/edit', name: 'admin-session-edit', component: defineComponent({ template: '<div>edit</div>' }) },
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: defineComponent({ template: '<div>batches</div>' }) },
        { path: '/admin/reports/:sessionId', name: 'admin-report', component: defineComponent({ template: '<div>report</div>' }) },
        { path: '/admin/reviews/:sessionId', name: 'admin-review-list', component: defineComponent({ template: '<div>review</div>' }) },
        { path: '/admin/sessions/:sessionId', name: 'admin-session-detail', component: AdminSessionDetailView },
      ],
    })
    router.push({ name: 'admin-session-detail', params: { sessionId: '101' } })
    await router.isReady()

    const wrapper = mount(AdminSessionDetailView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(wrapper.text()).not.toContain('编辑场次')
    expect(wrapper.find('[data-testid="publish-check-session"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="publish-session"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="close-session"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="import-receivers"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="send-session-cards"]').exists()).toBe(false)
  })

  it('应支持在详情页执行发布校验与发布场次', async () => {
    getAdminSessionDetail.mockResolvedValue({
      id: 101,
      paperId: 11,
      sessionName: '三月竞赛',
      sessionCode: 'S-20260324001',
      status: 'draft',
      bgType: 'image',
      bgValue: 'https://example.com/bg.png',
      manualClosedFlag: 0,
      enableH5Entry: 1,
      enableSseTrialMode: 1,
    })
    listAdminSessionReceivers.mockResolvedValue({
      total: 0,
      records: [],
    })
    publishCheckAdminSession.mockResolvedValue({
      pass: true,
      errors: [],
    })
    publishAdminSession.mockResolvedValue({
      sessionId: 101,
      status: 'published',
      manualClosedFlag: 0,
      success: true,
    })

    const { default: AdminSessionDetailView } = await import('../AdminSessionDetailView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: defineComponent({ template: '<div>list</div>' }) },
        { path: '/admin/sessions/:sessionId/edit', name: 'admin-session-edit', component: defineComponent({ template: '<div>edit</div>' }) },
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: defineComponent({ template: '<div>batches</div>' }) },
        { path: '/admin/reports/:sessionId', name: 'admin-report', component: defineComponent({ template: '<div>report</div>' }) },
        { path: '/admin/reviews/:sessionId', name: 'admin-review-list', component: defineComponent({ template: '<div>review</div>' }) },
        { path: '/admin/sessions/:sessionId', name: 'admin-session-detail', component: AdminSessionDetailView },
      ],
    })
    router.push({ name: 'admin-session-detail', params: { sessionId: '101' } })
    await router.isReady()

    const wrapper = mount(AdminSessionDetailView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="publish-check-session"]').trigger('click')
    expect(publishCheckAdminSession).toHaveBeenCalledWith(101)
    expect(wrapper.text()).toContain('发布校验通过')

    await wrapper.get('[data-testid="publish-session"]').trigger('click')
    expect(publishAdminSession).toHaveBeenCalledWith(101)
  })

  it('应支持在详情页关闭场次、导入接收人并发送卡片', async () => {
    getAdminSessionDetail.mockResolvedValue({
      id: 101,
      paperId: 11,
      sessionName: '三月竞赛',
      sessionCode: 'S-20260324001',
      status: 'published',
      bgType: 'image',
      bgValue: 'https://example.com/bg.png',
      manualClosedFlag: 0,
      enableH5Entry: 1,
      enableSseTrialMode: 1,
    })
    listAdminSessionReceivers.mockResolvedValue({
      total: 1,
      records: [
        {
          receiverId: 9001,
          userId: 1001,
          userName: '张三',
          employeeNo: 'E001',
          departmentName: '研发部',
          receiveStatus: 'pending',
          answerStatus: 'not_started',
          cardMessageId: '',
          receiveTime: '',
          sendErrorMessage: '',
          sendErrorCode: null,
        },
      ],
    })
    closeAdminSession.mockResolvedValue({
      sessionId: 101,
      status: 'closed',
      manualClosedFlag: 1,
      success: true,
    })
    importAdminSessionReceivers.mockResolvedValue({
      sessionId: 101,
      importedCount: 2,
      totalCount: 2,
      success: true,
    })
    sendAdminSessionCards.mockResolvedValue({
      sessionId: 101,
      sentCount: 1,
      totalCount: 1,
      batchNo: 'SEND-001',
      success: true,
    })

    const { default: AdminSessionDetailView } = await import('../AdminSessionDetailView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: defineComponent({ template: '<div>list</div>' }) },
        { path: '/admin/sessions/:sessionId/edit', name: 'admin-session-edit', component: defineComponent({ template: '<div>edit</div>' }) },
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: defineComponent({ template: '<div>batches</div>' }) },
        { path: '/admin/reports/:sessionId', name: 'admin-report', component: defineComponent({ template: '<div>report</div>' }) },
        { path: '/admin/reviews/:sessionId', name: 'admin-review-list', component: defineComponent({ template: '<div>review</div>' }) },
        { path: '/admin/sessions/:sessionId', name: 'admin-session-detail', component: AdminSessionDetailView },
      ],
    })
    router.push({ name: 'admin-session-detail', params: { sessionId: '101' } })
    await router.isReady()

    const wrapper = mount(AdminSessionDetailView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="close-session"]').trigger('click')
    expect(closeAdminSession).toHaveBeenCalledWith(101, '前端手动关闭')

    await wrapper.get('[data-testid="receiver-user-ids"]').setValue('1001,1002')
    await wrapper.get('[data-testid="import-receivers"]').trigger('click')
    expect(importAdminSessionReceivers).toHaveBeenCalledWith({
      sessionId: 101,
      userIds: [1001, 1002],
    })

    await wrapper.get('[data-testid="send-session-cards"]').trigger('click')
    expect(sendAdminSessionCards).toHaveBeenCalledWith({
      sessionId: 101,
      receiverUserIds: [],
    })
    expect(wrapper.text()).toContain('发卡已提交')
  })

  it('应支持在详情页上传 Excel 导入接收人', async () => {
    getAdminSessionDetail.mockResolvedValue({
      id: 101,
      paperId: 11,
      sessionName: '三月竞赛',
      sessionCode: 'S-20260324001',
      status: 'published',
      bgType: 'image',
      bgValue: 'https://example.com/bg.png',
      manualClosedFlag: 0,
      enableH5Entry: 1,
      enableSseTrialMode: 1,
    })
    listAdminSessionReceivers
      .mockResolvedValueOnce({
        total: 0,
        records: [],
      })
      .mockResolvedValueOnce({
        total: 1,
        records: [
          {
            receiverId: 9002,
            userId: 1002,
            userName: '李四',
            employeeNo: 'E002',
            departmentName: '运营部',
            receiveStatus: 'pending',
            answerStatus: 'not_started',
            cardMessageId: '',
            receiveTime: '',
            sendErrorMessage: '',
            sendErrorCode: null,
          },
        ],
      })
    importAdminSessionReceiversByFile.mockResolvedValue({
      sessionId: 101,
      importedCount: 1,
      totalCount: 1,
      success: true,
    })

    const { default: AdminSessionDetailView } = await import('../AdminSessionDetailView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: defineComponent({ template: '<div>list</div>' }) },
        { path: '/admin/sessions/:sessionId/edit', name: 'admin-session-edit', component: defineComponent({ template: '<div>edit</div>' }) },
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: defineComponent({ template: '<div>batches</div>' }) },
        { path: '/admin/reports/:sessionId', name: 'admin-report', component: defineComponent({ template: '<div>report</div>' }) },
        { path: '/admin/reviews/:sessionId', name: 'admin-review-list', component: defineComponent({ template: '<div>review</div>' }) },
        { path: '/admin/sessions/:sessionId', name: 'admin-session-detail', component: AdminSessionDetailView },
      ],
    })
    router.push({ name: 'admin-session-detail', params: { sessionId: '101' } })
    await router.isReady()

    const wrapper = mount(AdminSessionDetailView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    const file = new File(['excel-content'], 'receivers.xlsx', {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    })
    const fileInput = wrapper.get('[data-testid="receiver-excel-file"]')
    Object.defineProperty(fileInput.element, 'files', {
      value: [file],
      configurable: true,
    })
    await fileInput.trigger('change')
    await wrapper.get('[data-testid="import-receivers-file"]').trigger('click')
    await flushPromises()

    expect(importAdminSessionReceiversByFile).toHaveBeenCalledWith({
      sessionId: 101,
      file,
    })
    expect(wrapper.text()).toContain('已通过 Excel 导入 1 / 1 个接收人')
    expect(wrapper.text()).toContain('李四')
  })
})
