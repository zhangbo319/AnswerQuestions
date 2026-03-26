import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const listImportJobs = vi.fn()
const retryImportJob = vi.fn()
const batchRetryImportJobs = vi.fn()

vi.mock('../../api/adminImportJob', () => ({
  listImportJobs,
  retryImportJob,
  batchRetryImportJobs,
}))

describe('AdminImportJobListView', () => {
  beforeEach(() => {
    listImportJobs.mockReset()
    retryImportJob.mockReset()
    batchRetryImportJobs.mockReset()
  })

  it('应加载导入任务列表并支持重试失败任务', async () => {
    listImportJobs.mockResolvedValue({
      total: 2,
      records: [
        {
          jobId: 8101,
          fileName: 'bank-a.xlsx',
          fileType: 'xlsx',
          bankType: 'exam',
          jobStatus: 'failed',
          totalRows: 20,
          successRows: 12,
          failedRows: 8,
          bankId: 2001,
          bankName: '三月题库',
          retryCount: 1,
          retryFromJobId: null,
        },
        {
          jobId: 8102,
          fileName: 'bank-b.csv',
          fileType: 'csv',
          bankType: 'questionnaire',
          jobStatus: 'finished',
          totalRows: 10,
          successRows: 10,
          failedRows: 0,
          bankId: 2002,
          bankName: '问卷题库',
          retryCount: 0,
          retryFromJobId: null,
        },
      ],
    })
    retryImportJob.mockResolvedValue({
      jobId: 9101,
      jobStatus: 'processing',
    })

    const { default: AdminImportJobListView } = await import('../AdminImportJobListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/question-banks', name: 'admin-question-bank-list', component: { template: '<div>question-banks</div>' } },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: AdminImportJobListView },
        { path: '/admin/import-jobs/:jobId', name: 'admin-import-job-detail', component: { template: '<div>detail</div>' } },
      ],
    })
    router.push({ name: 'admin-import-job-list' })
    await router.isReady()

    const wrapper = mount(AdminImportJobListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(listImportJobs).toHaveBeenCalledWith({
      keyword: undefined,
      bankName: undefined,
      jobStatus: undefined,
      bankType: undefined,
      startedAtFrom: undefined,
      startedAtTo: undefined,
      pageNo: 1,
      pageSize: 20,
    })
    expect(wrapper.text()).toContain('bank-a.xlsx')
    expect(wrapper.text()).toContain('三月题库')
    expect(wrapper.text()).toContain('questionnaire')

    await wrapper.get('[data-testid="retry-import-job-8101"]').trigger('click')
    expect(retryImportJob).toHaveBeenCalledWith(8101)
  })

  it('应从路由 query 恢复任务状态筛选', async () => {
    listImportJobs.mockResolvedValue({
      total: 0,
      records: [],
    })

    const { default: AdminImportJobListView } = await import('../AdminImportJobListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/question-banks', name: 'admin-question-bank-list', component: { template: '<div>question-banks</div>' } },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: AdminImportJobListView },
      ],
    })
    router.push({ name: 'admin-import-job-list', query: { jobStatus: 'failed' } })
    await router.isReady()

    mount(AdminImportJobListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(listImportJobs).toHaveBeenCalledWith({
      keyword: undefined,
      bankName: undefined,
      jobStatus: 'failed',
      bankType: undefined,
      startedAtFrom: undefined,
      startedAtTo: undefined,
      pageNo: 1,
      pageSize: 20,
    })
  })

  it('应支持时间范围筛选并回填到路由 query', async () => {
    listImportJobs.mockResolvedValue({
      total: 0,
      records: [],
    })

    const { default: AdminImportJobListView } = await import('../AdminImportJobListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/question-banks', name: 'admin-question-bank-list', component: { template: '<div>question-banks</div>' } },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: AdminImportJobListView },
      ],
    })
    router.push({ name: 'admin-import-job-list' })
    await router.isReady()

    const wrapper = mount(AdminImportJobListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('input[type="datetime-local"]').setValue('2026-03-25T09:00')
    await wrapper.findAll('input[type="datetime-local"]')[1].setValue('2026-03-25T18:00')
    await wrapper.get('.admin-import-job-list__button').trigger('click')
    await flushPromises()

    expect(listImportJobs).toHaveBeenLastCalledWith({
      keyword: undefined,
      bankName: undefined,
      jobStatus: undefined,
      bankType: undefined,
      startedAtFrom: '2026-03-25T09:00',
      startedAtTo: '2026-03-25T18:00',
      pageNo: 1,
      pageSize: 20,
    })
    expect(router.currentRoute.value.query.startedAtFrom).toBe('2026-03-25T09:00')
    expect(router.currentRoute.value.query.startedAtTo).toBe('2026-03-25T18:00')
  })

  it('应支持批量重试失败导入任务', async () => {
    listImportJobs.mockResolvedValue({
      total: 3,
      records: [
        {
          jobId: 8101,
          fileName: 'bank-a.xlsx',
          fileType: 'xlsx',
          bankType: 'exam',
          jobStatus: 'failed',
          totalRows: 20,
          successRows: 12,
          failedRows: 8,
          bankId: 2001,
          bankName: '三月题库',
          retryCount: 1,
          retryFromJobId: null,
        },
        {
          jobId: 8102,
          fileName: 'bank-b.xlsx',
          fileType: 'xlsx',
          bankType: 'exam',
          jobStatus: 'failed',
          totalRows: 15,
          successRows: 9,
          failedRows: 6,
          bankId: 2002,
          bankName: '四月题库',
          retryCount: 0,
          retryFromJobId: null,
        },
        {
          jobId: 8103,
          fileName: 'bank-c.csv',
          fileType: 'csv',
          bankType: 'questionnaire',
          jobStatus: 'finished',
          totalRows: 10,
          successRows: 10,
          failedRows: 0,
          bankId: 2003,
          bankName: '问卷题库',
          retryCount: 0,
          retryFromJobId: null,
        },
      ],
    })
    batchRetryImportJobs.mockResolvedValue({
      totalCount: 2,
      submittedCount: 2,
      failedCount: 0,
      items: [
        { sourceJobId: 8101, newJobId: 9101, success: true, jobStatus: 'processing', errorMessage: null },
        { sourceJobId: 8102, newJobId: 9102, success: true, jobStatus: 'processing', errorMessage: null },
      ],
    })

    const { default: AdminImportJobListView } = await import('../AdminImportJobListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/question-banks', name: 'admin-question-bank-list', component: { template: '<div>question-banks</div>' } },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: AdminImportJobListView },
        { path: '/admin/import-jobs/:jobId', name: 'admin-import-job-detail', component: { template: '<div>detail</div>' } },
      ],
    })
    router.push({ name: 'admin-import-job-list' })
    await router.isReady()

    const wrapper = mount(AdminImportJobListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="select-import-job-8101"]').setValue(true)
    await wrapper.get('[data-testid="select-import-job-8102"]').setValue(true)
    await wrapper.get('[data-testid="batch-retry-import-jobs"]').trigger('click')

    expect(batchRetryImportJobs).toHaveBeenCalledWith([8101, 8102])
  })

  it('应支持从列表直接进入错误明细页', async () => {
    listImportJobs.mockResolvedValue({
      total: 1,
      records: [
        {
          jobId: 8101,
          fileName: 'bank-a.xlsx',
          fileType: 'xlsx',
          bankType: 'exam',
          jobStatus: 'failed',
          totalRows: 20,
          successRows: 12,
          failedRows: 8,
          bankId: 2001,
          bankName: '三月题库',
          retryCount: 1,
          retryFromJobId: null,
        },
      ],
    })

    const { default: AdminImportJobListView } = await import('../AdminImportJobListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/question-banks', name: 'admin-question-bank-list', component: { template: '<div>question-banks</div>' } },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: AdminImportJobListView },
        { path: '/admin/import-jobs/:jobId', name: 'admin-import-job-detail', component: { template: '<div>detail</div>' } },
      ],
    })
    router.push({ name: 'admin-import-job-list' })
    await router.isReady()

    const wrapper = mount(AdminImportJobListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="detail-import-job-8101"]').trigger('click')
    await flushPromises()
    expect(router.currentRoute.value.name).toBe('admin-import-job-detail')
    expect(router.currentRoute.value.params.jobId).toBe('8101')
  })

  it('应支持快捷切换为只看失败任务并按当前筛选条件批量重试', async () => {
    listImportJobs.mockResolvedValue({
      total: 2,
      records: [
        {
          jobId: 8101,
          fileName: 'bank-a.xlsx',
          fileType: 'xlsx',
          bankType: 'exam',
          jobStatus: 'failed',
          totalRows: 20,
          successRows: 12,
          failedRows: 8,
          bankId: 2001,
          bankName: '三月题库',
          retryCount: 1,
          retryFromJobId: null,
        },
        {
          jobId: 8102,
          fileName: 'bank-b.xlsx',
          fileType: 'xlsx',
          bankType: 'exam',
          jobStatus: 'failed',
          totalRows: 18,
          successRows: 10,
          failedRows: 8,
          bankId: 2002,
          bankName: '四月题库',
          retryCount: 0,
          retryFromJobId: null,
        },
      ],
    })
    batchRetryImportJobs.mockResolvedValue({
      totalCount: 2,
      submittedCount: 2,
      failedCount: 0,
      items: [],
    })

    const { default: AdminImportJobListView } = await import('../AdminImportJobListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/question-banks', name: 'admin-question-bank-list', component: { template: '<div>question-banks</div>' } },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: AdminImportJobListView },
      ],
    })
    router.push({ name: 'admin-import-job-list' })
    await router.isReady()

    const wrapper = mount(AdminImportJobListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="only-failed-import-jobs"]').trigger('click')
    await flushPromises()

    expect(listImportJobs).toHaveBeenLastCalledWith({
      keyword: undefined,
      bankName: undefined,
      jobStatus: 'failed',
      bankType: undefined,
      startedAtFrom: undefined,
      startedAtTo: undefined,
      pageNo: 1,
      pageSize: 20,
    })
    expect(router.currentRoute.value.query.jobStatus).toBe('failed')

    await wrapper.get('[data-testid="batch-retry-filtered-import-jobs"]').trigger('click')
    expect(batchRetryImportJobs).toHaveBeenCalledWith([8101, 8102])
  })
})
