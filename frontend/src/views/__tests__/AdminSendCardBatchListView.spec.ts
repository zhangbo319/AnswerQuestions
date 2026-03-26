import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const listSendCardBatches = vi.fn()

vi.mock('../../api/adminSessionSendCard', () => ({
  listSendCardBatches,
}))

describe('AdminSendCardBatchListView', () => {
  beforeEach(() => {
    listSendCardBatches.mockReset()
  })

  it('应加载发卡批次列表并展示批次状态', async () => {
    listSendCardBatches.mockResolvedValue({
      total: 1,
      records: [
        {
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
        },
      ],
    })

    const { default: AdminSendCardBatchListView } = await import('../AdminSendCardBatchListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>sessions</div>' } },
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: AdminSendCardBatchListView },
        { path: '/admin/send-card-batches/:batchNo', name: 'admin-send-card-batch-detail', component: { template: '<div>detail</div>' } },
      ],
    })
    router.push({ name: 'admin-send-card-batch-list', query: { sessionId: '2001' } })
    await router.isReady()

    const wrapper = mount(AdminSendCardBatchListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(listSendCardBatches).toHaveBeenCalledWith({
      sessionId: 2001,
      batchNo: undefined,
      hasFailed: undefined,
      errorCode: undefined,
      rawErrorCode: undefined,
      batchStatus: undefined,
      createdAtFrom: undefined,
      createdAtTo: undefined,
      pageNo: 1,
      pageSize: 20,
    })
    expect(wrapper.text()).toContain('batch-20260324-01')
    expect(wrapper.text()).toContain('partial_failed')
    expect(wrapper.text()).toContain('118/2')
  })

  it('应从路由 query 恢复批次状态筛选', async () => {
    listSendCardBatches.mockResolvedValue({
      total: 0,
      records: [],
    })

    const { default: AdminSendCardBatchListView } = await import('../AdminSendCardBatchListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>sessions</div>' } },
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: AdminSendCardBatchListView },
      ],
    })
    router.push({ name: 'admin-send-card-batch-list', query: { batchStatus: 'partial_failed' } })
    await router.isReady()

    mount(AdminSendCardBatchListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(listSendCardBatches).toHaveBeenCalledWith({
      sessionId: undefined,
      batchNo: undefined,
      hasFailed: undefined,
      errorCode: undefined,
      rawErrorCode: undefined,
      batchStatus: 'partial_failed',
      createdAtFrom: undefined,
      createdAtTo: undefined,
      pageNo: 1,
      pageSize: 20,
    })
  })

  it('应支持更多筛选条件并同步到路由 query', async () => {
    listSendCardBatches.mockResolvedValue({
      total: 0,
      records: [],
    })

    const { default: AdminSendCardBatchListView } = await import('../AdminSendCardBatchListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>sessions</div>' } },
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: AdminSendCardBatchListView },
        { path: '/admin/send-card-batches/:batchNo', name: 'admin-send-card-batch-detail', component: { template: '<div>detail</div>' } },
      ],
    })
    router.push({ name: 'admin-send-card-batch-list' })
    await router.isReady()

    const wrapper = mount(AdminSendCardBatchListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    const inputs = wrapper.findAll('input')
    await inputs[0].setValue('2001')
    await inputs[1].setValue('batch-20260324-01')
    await inputs[2].setValue('10000')
    await inputs[3].setValue('raw-500')
    const dateInputs = wrapper.findAll('input[type="datetime-local"]')
    await dateInputs[0].setValue('2026-03-24T09:00')
    await dateInputs[1].setValue('2026-03-24T18:00')
    await wrapper.get('.admin-send-card-batch-list__button').trigger('click')
    await flushPromises()

    expect(listSendCardBatches).toHaveBeenLastCalledWith({
      sessionId: 2001,
      batchNo: 'batch-20260324-01',
      hasFailed: undefined,
      errorCode: 10000,
      rawErrorCode: 'raw-500',
      batchStatus: undefined,
      createdAtFrom: '2026-03-24T09:00',
      createdAtTo: '2026-03-24T18:00',
      pageNo: 1,
      pageSize: 20,
    })
    expect(router.currentRoute.value.query.errorCode).toBe('10000')
    expect(router.currentRoute.value.query.rawErrorCode).toBe('raw-500')
    expect(router.currentRoute.value.query.createdAtTo).toBe('2026-03-24T18:00')
  })

  it('应支持一键切换为仅看失败批次', async () => {
    listSendCardBatches.mockResolvedValue({
      total: 0,
      records: [],
    })

    const { default: AdminSendCardBatchListView } = await import('../AdminSendCardBatchListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>sessions</div>' } },
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: AdminSendCardBatchListView },
      ],
    })
    router.push({ name: 'admin-send-card-batch-list' })
    await router.isReady()

    const wrapper = mount(AdminSendCardBatchListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="filter-failed-batches"]').trigger('click')
    await flushPromises()

    expect(listSendCardBatches).toHaveBeenLastCalledWith({
      sessionId: undefined,
      batchNo: undefined,
      hasFailed: undefined,
      errorCode: undefined,
      rawErrorCode: undefined,
      batchStatus: 'partial_failed',
      createdAtFrom: undefined,
      createdAtTo: undefined,
      pageNo: 1,
      pageSize: 20,
    })
    expect(router.currentRoute.value.query.batchStatus).toBe('partial_failed')
  })

  it('应支持从列表直接跳转到失败日志筛选视图', async () => {
    listSendCardBatches.mockResolvedValue({
      total: 1,
      records: [
        {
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
        },
      ],
    })

    const { default: AdminSendCardBatchListView } = await import('../AdminSendCardBatchListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>sessions</div>' } },
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: AdminSendCardBatchListView },
        { path: '/admin/send-card-batches/:batchNo', name: 'admin-send-card-batch-detail', component: { template: '<div>detail</div>' } },
      ],
    })
    router.push({ name: 'admin-send-card-batch-list' })
    await router.isReady()

    const wrapper = mount(AdminSendCardBatchListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="failed-logs-batch-batch-20260324-01"]').trigger('click')
    await flushPromises()

    expect(router.currentRoute.value.name).toBe('admin-send-card-batch-detail')
    expect(router.currentRoute.value.params.batchNo).toBe('batch-20260324-01')
    expect(router.currentRoute.value.query.success).toBe('false')
    expect(router.currentRoute.value.query.errorCode).toBe('10000')
    expect(router.currentRoute.value.query.rawErrorCode).toBe('feishu_500')
  })
})
