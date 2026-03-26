import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const listReportExportJobs = vi.fn()
const retryReportExportJob = vi.fn()
const cancelReportExportJob = vi.fn()
const batchRetryReportExportJobs = vi.fn()
const batchCancelReportExportJobs = vi.fn()

vi.mock('../../api/adminExportJob', () => ({
  listReportExportJobs,
  retryReportExportJob,
  cancelReportExportJob,
  batchRetryReportExportJobs,
  batchCancelReportExportJobs,
}))

describe('AdminExportJobListView', () => {
  beforeEach(() => {
    listReportExportJobs.mockReset()
    retryReportExportJob.mockReset()
    cancelReportExportJob.mockReset()
    batchRetryReportExportJobs.mockReset()
    batchCancelReportExportJobs.mockReset()
  })

  it('应加载导出任务列表并支持取消处理中的任务', async () => {
    listReportExportJobs.mockResolvedValue({
      total: 2,
      records: [
        {
          jobId: 7001,
          sessionId: 2001,
          exportType: 'summary',
          jobStatus: 'processing',
          fileUrl: '',
          createdBy: 0,
          createdAt: '2026-03-24T10:00:00',
          finishedAt: null,
        },
        {
          jobId: 7002,
          sessionId: 2001,
          exportType: 'summary',
          jobStatus: 'failed',
          fileUrl: '',
          createdBy: 0,
          createdAt: '2026-03-24T10:02:00',
          finishedAt: '2026-03-24T10:03:00',
        },
      ],
    })
    cancelReportExportJob.mockResolvedValue({
      jobId: 7001,
      jobStatus: 'cancelled',
    })
    retryReportExportJob.mockResolvedValue({
      jobId: 7003,
      jobStatus: 'processing',
    })

    const { default: AdminExportJobListView } = await import('../AdminExportJobListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>sessions</div>' } },
        { path: '/admin/reports/:sessionId', name: 'admin-report', component: { template: '<div>report</div>' } },
        { path: '/admin/export-jobs', name: 'admin-export-job-list', component: AdminExportJobListView },
        { path: '/admin/export-jobs/:jobId', name: 'admin-export-job-detail', component: { template: '<div>detail</div>' } },
      ],
    })
    router.push({ name: 'admin-export-job-list', query: { sessionId: '2001' } })
    await router.isReady()

    const wrapper = mount(AdminExportJobListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(listReportExportJobs).toHaveBeenCalledWith({
      sessionId: 2001,
      exportType: undefined,
      jobStatus: undefined,
      createdBy: undefined,
      createdAtFrom: undefined,
      createdAtTo: undefined,
      finishedAtFrom: undefined,
      finishedAtTo: undefined,
      pageNo: 1,
      pageSize: 20,
    })
    expect(wrapper.text()).toContain('7001')
    expect(wrapper.text()).toContain('processing')
    expect(wrapper.text()).toContain('7002')

    await wrapper.get('[data-testid="cancel-job-7001"]').trigger('click')
    expect(cancelReportExportJob).toHaveBeenCalledWith(7001)

    await wrapper.get('[data-testid="retry-job-7002"]').trigger('click')
    expect(retryReportExportJob).toHaveBeenCalledWith(7002)
  })

  it('应从路由 query 恢复导出任务状态筛选', async () => {
    listReportExportJobs.mockResolvedValue({
      total: 0,
      records: [],
    })

    const { default: AdminExportJobListView } = await import('../AdminExportJobListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>sessions</div>' } },
        { path: '/admin/export-jobs', name: 'admin-export-job-list', component: AdminExportJobListView },
      ],
    })
    router.push({ name: 'admin-export-job-list', query: { jobStatus: 'failed' } })
    await router.isReady()

    mount(AdminExportJobListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(listReportExportJobs).toHaveBeenCalledWith({
      sessionId: undefined,
      exportType: undefined,
      jobStatus: 'failed',
      createdBy: undefined,
      createdAtFrom: undefined,
      createdAtTo: undefined,
      finishedAtFrom: undefined,
      finishedAtTo: undefined,
      pageNo: 1,
      pageSize: 20,
    })
  })

  it('应支持更多筛选条件并同步到路由 query', async () => {
    listReportExportJobs.mockResolvedValue({
      total: 0,
      records: [],
    })

    const { default: AdminExportJobListView } = await import('../AdminExportJobListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>sessions</div>' } },
        { path: '/admin/export-jobs', name: 'admin-export-job-list', component: AdminExportJobListView },
      ],
    })
    router.push({ name: 'admin-export-job-list' })
    await router.isReady()

    const wrapper = mount(AdminExportJobListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.find('input[placeholder="createdBy"]').setValue('9')
    const dateInputs = wrapper.findAll('input[type="datetime-local"]')
    await dateInputs[0].setValue('2026-03-25T08:00')
    await dateInputs[1].setValue('2026-03-25T12:00')
    await dateInputs[2].setValue('2026-03-25T13:00')
    await dateInputs[3].setValue('2026-03-25T18:00')
    await wrapper.get('.admin-export-job-list__button').trigger('click')
    await flushPromises()

    expect(listReportExportJobs).toHaveBeenLastCalledWith({
      sessionId: undefined,
      exportType: undefined,
      jobStatus: undefined,
      createdBy: 9,
      createdAtFrom: '2026-03-25T08:00',
      createdAtTo: '2026-03-25T12:00',
      finishedAtFrom: '2026-03-25T13:00',
      finishedAtTo: '2026-03-25T18:00',
      pageNo: 1,
      pageSize: 20,
    })
    expect(router.currentRoute.value.query.createdBy).toBe('9')
    expect(router.currentRoute.value.query.finishedAtTo).toBe('2026-03-25T18:00')
  })

  it('应支持批量取消处理中任务和批量重试失败任务', async () => {
    listReportExportJobs.mockResolvedValue({
      total: 3,
      records: [
        {
          jobId: 7001,
          sessionId: 2001,
          exportType: 'summary',
          jobStatus: 'processing',
          fileUrl: '',
          createdBy: 0,
          createdAt: '2026-03-24T10:00:00',
          finishedAt: null,
        },
        {
          jobId: 7002,
          sessionId: 2001,
          exportType: 'summary',
          jobStatus: 'failed',
          fileUrl: '',
          createdBy: 0,
          createdAt: '2026-03-24T10:02:00',
          finishedAt: '2026-03-24T10:03:00',
        },
        {
          jobId: 7003,
          sessionId: 2001,
          exportType: 'detail',
          jobStatus: 'finished',
          fileUrl: '/tmp/export.xlsx',
          createdBy: 0,
          createdAt: '2026-03-24T10:04:00',
          finishedAt: '2026-03-24T10:05:00',
        },
      ],
    })
    batchCancelReportExportJobs.mockResolvedValue({
      totalCount: 1,
      successCount: 1,
      failedCount: 0,
      items: [{ jobId: 7001, success: true, jobStatus: 'cancelled', errorMessage: null }],
    })
    batchRetryReportExportJobs.mockResolvedValue({
      totalCount: 1,
      successCount: 1,
      failedCount: 0,
      items: [{ jobId: 7002, newJobId: 7102, success: true, jobStatus: 'processing', errorMessage: null }],
    })

    const { default: AdminExportJobListView } = await import('../AdminExportJobListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>sessions</div>' } },
        { path: '/admin/export-jobs', name: 'admin-export-job-list', component: AdminExportJobListView },
        { path: '/admin/export-jobs/:jobId', name: 'admin-export-job-detail', component: { template: '<div>detail</div>' } },
      ],
    })
    router.push({ name: 'admin-export-job-list' })
    await router.isReady()

    const wrapper = mount(AdminExportJobListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="select-job-7001"]').setValue(true)
    await wrapper.get('[data-testid="batch-cancel-jobs"]').trigger('click')
    expect(batchCancelReportExportJobs).toHaveBeenCalledWith([7001])

    await wrapper.get('[data-testid="select-job-7002"]').setValue(true)
    await wrapper.get('[data-testid="batch-retry-jobs"]').trigger('click')
    expect(batchRetryReportExportJobs).toHaveBeenCalledWith([7002])
  })

  it('应支持从列表直接进入导出任务详情与日志页', async () => {
    listReportExportJobs.mockResolvedValue({
      total: 1,
      records: [
        {
          jobId: 7001,
          sessionId: 2001,
          exportType: 'summary',
          jobStatus: 'processing',
          fileUrl: '',
          createdBy: 0,
          createdAt: '2026-03-24T10:00:00',
          finishedAt: null,
        },
      ],
    })

    const { default: AdminExportJobListView } = await import('../AdminExportJobListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>sessions</div>' } },
        { path: '/admin/export-jobs', name: 'admin-export-job-list', component: AdminExportJobListView },
        { path: '/admin/export-jobs/:jobId', name: 'admin-export-job-detail', component: { template: '<div>detail</div>' } },
      ],
    })
    router.push({ name: 'admin-export-job-list' })
    await router.isReady()

    const wrapper = mount(AdminExportJobListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="detail-job-7001"]').trigger('click')
    await flushPromises()
    expect(router.currentRoute.value.name).toBe('admin-export-job-detail')
    expect(router.currentRoute.value.params.jobId).toBe('7001')
  })

  it('应支持快捷切换为只看失败任务并按当前筛选条件批量处理', async () => {
    listReportExportJobs.mockResolvedValue({
      total: 3,
      records: [
        {
          jobId: 7001,
          sessionId: 2001,
          exportType: 'summary',
          jobStatus: 'processing',
          fileUrl: '',
          createdBy: 0,
          createdAt: '2026-03-24T10:00:00',
          finishedAt: null,
        },
        {
          jobId: 7002,
          sessionId: 2001,
          exportType: 'summary',
          jobStatus: 'failed',
          fileUrl: '',
          createdBy: 0,
          createdAt: '2026-03-24T10:02:00',
          finishedAt: '2026-03-24T10:03:00',
        },
        {
          jobId: 7003,
          sessionId: 2001,
          exportType: 'detail',
          jobStatus: 'failed',
          fileUrl: '',
          createdBy: 0,
          createdAt: '2026-03-24T10:04:00',
          finishedAt: '2026-03-24T10:05:00',
        },
      ],
    })
    batchCancelReportExportJobs.mockResolvedValue({
      totalCount: 1,
      successCount: 1,
      failedCount: 0,
      items: [],
    })
    batchRetryReportExportJobs.mockResolvedValue({
      totalCount: 2,
      successCount: 2,
      failedCount: 0,
      items: [],
    })

    const { default: AdminExportJobListView } = await import('../AdminExportJobListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>sessions</div>' } },
        { path: '/admin/export-jobs', name: 'admin-export-job-list', component: AdminExportJobListView },
      ],
    })
    router.push({ name: 'admin-export-job-list' })
    await router.isReady()

    const wrapper = mount(AdminExportJobListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="batch-cancel-filtered-jobs"]').trigger('click')
    expect(batchCancelReportExportJobs).toHaveBeenCalledWith([7001])

    await wrapper.get('[data-testid="only-failed-export-jobs"]').trigger('click')
    await flushPromises()
    expect(listReportExportJobs).toHaveBeenLastCalledWith({
      sessionId: undefined,
      exportType: undefined,
      jobStatus: 'failed',
      createdBy: undefined,
      createdAtFrom: undefined,
      createdAtTo: undefined,
      finishedAtFrom: undefined,
      finishedAtTo: undefined,
      pageNo: 1,
      pageSize: 20,
    })
    expect(router.currentRoute.value.query.jobStatus).toBe('failed')

    await wrapper.get('[data-testid="batch-retry-filtered-jobs"]').trigger('click')
    expect(batchRetryReportExportJobs).toHaveBeenCalledWith([7002, 7003])
  })
})
