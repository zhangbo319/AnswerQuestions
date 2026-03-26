import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const getSendCardBatchSummary = vi.fn()
const listSendCardBatchLogs = vi.fn()
const batchRetrySendCards = vi.fn()

vi.mock('../../api/adminSessionSendCard', () => ({
  getSendCardBatchSummary,
  listSendCardBatchLogs,
  batchRetrySendCards,
}))

describe('AdminSendCardBatchDetailView', () => {
  beforeEach(() => {
    getSendCardBatchSummary.mockReset()
    listSendCardBatchLogs.mockReset()
    batchRetrySendCards.mockReset()
  })

  it('应加载批次汇总和逐条发卡日志', async () => {
    getSendCardBatchSummary.mockResolvedValue({
      batchNo: 'batch-20260324-01',
      sessionId: 2001,
      totalCount: 120,
      successCount: 118,
      failedCount: 2,
      batchStatus: 'partial_failed',
      latestErrorCode: 10000,
      latestRawErrorCode: 'feishu_500',
      latestErrorMessage: '发送失败',
      startedAt: '2026-03-24T10:00:00',
      finishedAt: '2026-03-24T10:05:00',
    })
    listSendCardBatchLogs.mockResolvedValue({
      total: 1,
      records: [
        {
          receiverId: 9001,
          operationType: 'send_card_item',
          success: false,
          cardMessageId: '',
          errorMessage: '发送失败',
          errorCode: 10000,
          rawErrorCode: 'feishu_500',
          batchNo: 'batch-20260324-01',
          createdAt: '2026-03-24T10:01:00',
        },
      ],
    })

    const { default: AdminSendCardBatchDetailView } = await import('../AdminSendCardBatchDetailView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: { template: '<div>list</div>' } },
        { path: '/admin/send-card-batches/:batchNo', name: 'admin-send-card-batch-detail', component: AdminSendCardBatchDetailView },
      ],
    })
    router.push({ name: 'admin-send-card-batch-detail', params: { batchNo: 'batch-20260324-01' } })
    await router.isReady()

    const wrapper = mount(AdminSendCardBatchDetailView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(getSendCardBatchSummary).toHaveBeenCalledWith('batch-20260324-01')
    expect(listSendCardBatchLogs).toHaveBeenCalledWith({
      batchNo: 'batch-20260324-01',
      success: undefined,
      errorCode: undefined,
      rawErrorCode: undefined,
      createdAtFrom: undefined,
      createdAtTo: undefined,
      pageNo: 1,
      pageSize: 20,
    })
    expect(wrapper.text()).toContain('partial_failed')
    expect(wrapper.text()).toContain('发送失败')
    expect(wrapper.text()).toContain('send_card_item')
  })

  it('应支持批量重试同批次下的失败记录', async () => {
    getSendCardBatchSummary.mockResolvedValue({
      batchNo: 'batch-20260324-01',
      sessionId: 2001,
      totalCount: 120,
      successCount: 118,
      failedCount: 2,
      batchStatus: 'partial_failed',
      latestErrorCode: 10000,
      latestRawErrorCode: 'feishu_500',
      latestErrorMessage: '发送失败',
      startedAt: '2026-03-24T10:00:00',
      finishedAt: '2026-03-24T10:05:00',
    })
    listSendCardBatchLogs.mockResolvedValue({
      total: 3,
      records: [
        {
          receiverId: 9001,
          operationType: 'send_card_item',
          success: false,
          cardMessageId: '',
          errorMessage: '发送失败',
          errorCode: 10000,
          rawErrorCode: 'feishu_500',
          batchNo: 'batch-20260324-01',
          createdAt: '2026-03-24T10:01:00',
        },
        {
          receiverId: 9002,
          operationType: 'send_card_item',
          success: false,
          cardMessageId: '',
          errorMessage: '发送失败',
          errorCode: 10000,
          rawErrorCode: 'feishu_500',
          batchNo: 'batch-20260324-01',
          createdAt: '2026-03-24T10:01:10',
        },
        {
          receiverId: 9003,
          operationType: 'send_card_item',
          success: true,
          cardMessageId: 'msg_001',
          errorMessage: '',
          errorCode: null,
          rawErrorCode: null,
          batchNo: 'batch-20260324-01',
          createdAt: '2026-03-24T10:01:20',
        },
      ],
    })
    batchRetrySendCards.mockResolvedValue({
      totalCount: 2,
      successCount: 2,
      failedCount: 0,
      batchNo: 'batch-20260324-02',
      success: true,
      items: [
        { receiverId: 9001, success: true, receiveStatus: 'sent', cardMessageId: 'msg_101', errorMessage: null, errorCode: null },
        { receiverId: 9002, success: true, receiveStatus: 'sent', cardMessageId: 'msg_102', errorMessage: null, errorCode: null },
      ],
    })

    const { default: AdminSendCardBatchDetailView } = await import('../AdminSendCardBatchDetailView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: { template: '<div>list</div>' } },
        { path: '/admin/send-card-batches/:batchNo', name: 'admin-send-card-batch-detail', component: AdminSendCardBatchDetailView },
      ],
    })
    router.push({ name: 'admin-send-card-batch-detail', params: { batchNo: 'batch-20260324-01' } })
    await router.isReady()

    const wrapper = mount(AdminSendCardBatchDetailView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="select-send-log-9001"]').setValue(true)
    await wrapper.get('[data-testid="select-send-log-9002"]').setValue(true)
    await wrapper.get('[data-testid="batch-retry-send-card"]').trigger('click')

    expect(batchRetrySendCards).toHaveBeenCalledWith([9001, 9002])
  })

  it('应支持从路由 query 恢复失败日志筛选条件', async () => {
    getSendCardBatchSummary.mockResolvedValue({
      batchNo: 'batch-20260324-01',
      sessionId: 2001,
      totalCount: 120,
      successCount: 118,
      failedCount: 2,
      batchStatus: 'partial_failed',
      latestErrorCode: 10000,
      latestRawErrorCode: 'feishu_500',
      latestErrorMessage: '发送失败',
      startedAt: '2026-03-24T10:00:00',
      finishedAt: '2026-03-24T10:05:00',
    })
    listSendCardBatchLogs.mockResolvedValue({
      total: 0,
      records: [],
    })

    const { default: AdminSendCardBatchDetailView } = await import('../AdminSendCardBatchDetailView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: { template: '<div>list</div>' } },
        { path: '/admin/send-card-batches/:batchNo', name: 'admin-send-card-batch-detail', component: AdminSendCardBatchDetailView },
      ],
    })
    router.push({
      name: 'admin-send-card-batch-detail',
      params: { batchNo: 'batch-20260324-01' },
      query: {
        success: 'false',
        errorCode: '10000',
        rawErrorCode: 'feishu_500',
      },
    })
    await router.isReady()

    mount(AdminSendCardBatchDetailView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(listSendCardBatchLogs).toHaveBeenCalledWith({
      batchNo: 'batch-20260324-01',
      success: false,
      errorCode: 10000,
      rawErrorCode: 'feishu_500',
      createdAtFrom: undefined,
      createdAtTo: undefined,
      pageNo: 1,
      pageSize: 20,
    })
  })
})
