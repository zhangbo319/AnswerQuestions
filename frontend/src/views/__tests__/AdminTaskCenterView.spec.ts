import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const { hasAdminPerm } = vi.hoisted(() => ({
  hasAdminPerm: vi.fn(),
}))

const listImportJobs = vi.fn()
const listSendCardBatches = vi.fn()
const listReportExportJobs = vi.fn()
const batchRetryImportJobs = vi.fn()
const batchRetryReportExportJobs = vi.fn()
const listSendCardBatchLogs = vi.fn()
const batchRetrySendCards = vi.fn()

vi.mock('../../api/adminImportJob', () => ({
  listImportJobs,
  batchRetryImportJobs,
}))

vi.mock('../../api/adminSessionSendCard', () => ({
  listSendCardBatches,
  listSendCardBatchLogs,
  batchRetrySendCards,
}))

vi.mock('../../api/adminExportJob', () => ({
  listReportExportJobs,
  batchRetryReportExportJobs,
}))

vi.mock('../../utils/adminAuth', () => ({
  hasAdminPerm,
}))

describe('AdminTaskCenterView', () => {
  beforeEach(() => {
    hasAdminPerm.mockReset()
    hasAdminPerm.mockReturnValue(true)
    listImportJobs.mockReset()
    listSendCardBatches.mockReset()
    listReportExportJobs.mockReset()
    batchRetryImportJobs.mockReset()
    batchRetryReportExportJobs.mockReset()
    listSendCardBatchLogs.mockReset()
    batchRetrySendCards.mockReset()
  })

  it('应加载三类任务摘要并展示快速入口', async () => {
    listImportJobs.mockResolvedValue({
      total: 5,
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
    listSendCardBatches.mockResolvedValue({
      total: 4,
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
      ],
    })

    const { default: AdminTaskCenterView } = await import('../AdminTaskCenterView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/tasks', name: 'admin-task-center', component: AdminTaskCenterView },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: { template: '<div>imports</div>' } },
        { path: '/admin/import-jobs/:jobId', name: 'admin-import-job-detail', component: { template: '<div>import-detail</div>' } },
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: { template: '<div>batches</div>' } },
        { path: '/admin/send-card-batches/:batchNo', name: 'admin-send-card-batch-detail', component: { template: '<div>batch-detail</div>' } },
        { path: '/admin/export-jobs', name: 'admin-export-job-list', component: { template: '<div>exports</div>' } },
        { path: '/admin/export-jobs/:jobId', name: 'admin-export-job-detail', component: { template: '<div>export-detail</div>' } },
      ],
    })
    router.push({ name: 'admin-task-center' })
    await router.isReady()

    const wrapper = mount(AdminTaskCenterView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(listImportJobs).toHaveBeenCalledWith({
      pageNo: 1,
      pageSize: 3,
      jobStatus: undefined,
      keyword: undefined,
      bankName: undefined,
      bankType: undefined,
    })
    expect(listSendCardBatches).toHaveBeenCalledWith({
      pageNo: 1,
      pageSize: 3,
      sessionId: undefined,
      batchNo: undefined,
      hasFailed: undefined,
      errorCode: undefined,
      rawErrorCode: undefined,
      batchStatus: undefined,
    })
    expect(listReportExportJobs).toHaveBeenCalledWith({
      pageNo: 1,
      pageSize: 3,
      sessionId: undefined,
      exportType: undefined,
      jobStatus: undefined,
    })

    expect(wrapper.text()).toContain('任务中心')
    expect(wrapper.text()).toContain('三月题库')
    expect(wrapper.text()).toContain('batch-20260324-01')
    expect(wrapper.text()).toContain('summary')
    expect(wrapper.text()).toContain('查看全部导入任务')
    expect(wrapper.text()).toContain('查看全部发卡批次')
    expect(wrapper.text()).toContain('查看全部导出任务')
    expect(wrapper.text()).toContain('失败导入')
    expect(wrapper.text()).toContain('失败发卡')
    expect(wrapper.text()).toContain('失败导出')

    const failedImportLink = wrapper.get('[data-testid="task-center-failed-import-link"]')
    expect(failedImportLink.attributes('href')).toContain('/admin/import-jobs')
    expect(failedImportLink.attributes('href')).toContain('jobStatus=failed')

    const failedBatchLink = wrapper.get('[data-testid="task-center-failed-batch-link"]')
    expect(failedBatchLink.attributes('href')).toContain('/admin/send-card-batches')
    expect(failedBatchLink.attributes('href')).toContain('batchStatus=partial_failed')

    const failedExportLink = wrapper.get('[data-testid="task-center-failed-export-link"]')
    expect(failedExportLink.attributes('href')).toContain('/admin/export-jobs')
    expect(failedExportLink.attributes('href')).toContain('jobStatus=failed')
  })

  it('无任务处理权限时不应展示重试按钮', async () => {
    hasAdminPerm.mockReturnValue(false)
    listImportJobs.mockResolvedValue({ total: 0, records: [] })
    listSendCardBatches.mockResolvedValue({ total: 0, records: [] })
    listReportExportJobs.mockResolvedValue({ total: 0, records: [] })

    const { default: AdminTaskCenterView } = await import('../AdminTaskCenterView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/tasks', name: 'admin-task-center', component: AdminTaskCenterView },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: { template: '<div>imports</div>' } },
        { path: '/admin/import-jobs/:jobId', name: 'admin-import-job-detail', component: { template: '<div>import-detail</div>' } },
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: { template: '<div>batches</div>' } },
        { path: '/admin/send-card-batches/:batchNo', name: 'admin-send-card-batch-detail', component: { template: '<div>batch-detail</div>' } },
        { path: '/admin/export-jobs', name: 'admin-export-job-list', component: { template: '<div>exports</div>' } },
        { path: '/admin/export-jobs/:jobId', name: 'admin-export-job-detail', component: { template: '<div>export-detail</div>' } },
      ],
    })
    router.push({ name: 'admin-task-center' })
    await router.isReady()

    const wrapper = mount(AdminTaskCenterView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(wrapper.find('[data-testid="task-center-retry-all"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="task-center-retry-imports"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="task-center-retry-send-cards"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="task-center-retry-exports"]').exists()).toBe(false)
  })

  it('应支持在任务中心直接处理最近失败任务', async () => {
    listImportJobs.mockImplementation(async (payload) => {
      if (payload.jobStatus === 'failed') {
        return {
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
        }
      }
      return {
        total: 5,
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
      }
    })
    listSendCardBatches.mockImplementation(async (payload) => {
      if (payload.batchStatus === 'partial_failed') {
        return {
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
        }
      }
      return {
        total: 4,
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
      }
    })
    listReportExportJobs.mockImplementation(async (payload) => {
      if (payload.jobStatus === 'failed') {
        return {
          total: 2,
          records: [
            {
              jobId: 7001,
              sessionId: 2001,
              exportType: 'summary',
              jobStatus: 'failed',
              fileUrl: '',
              createdBy: 0,
              createdAt: '2026-03-24T10:00:00',
              finishedAt: null,
            },
            {
              jobId: 7002,
              sessionId: 2001,
              exportType: 'detail',
              jobStatus: 'failed',
              fileUrl: '',
              createdBy: 0,
              createdAt: '2026-03-24T10:10:00',
              finishedAt: null,
            },
          ],
        }
      }
      return {
        total: 3,
        records: [
          {
            jobId: 7001,
            sessionId: 2001,
            exportType: 'summary',
            jobStatus: 'failed',
            fileUrl: '',
            createdBy: 0,
            createdAt: '2026-03-24T10:00:00',
            finishedAt: null,
          },
        ],
      }
    })
    batchRetryImportJobs.mockResolvedValue({
      totalCount: 2,
      submittedCount: 2,
      failedCount: 0,
      items: [],
    })
    batchRetryReportExportJobs.mockResolvedValue({
      totalCount: 2,
      submittedCount: 2,
      failedCount: 0,
      items: [],
    })
    listSendCardBatchLogs.mockResolvedValue({
      total: 2,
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
      ],
    })
    batchRetrySendCards.mockResolvedValue({
      totalCount: 2,
      successCount: 2,
      failedCount: 0,
      batchNo: 'batch-20260324-02',
      success: true,
      items: [],
    })

    const { default: AdminTaskCenterView } = await import('../AdminTaskCenterView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/tasks', name: 'admin-task-center', component: AdminTaskCenterView },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: { template: '<div>imports</div>' } },
        { path: '/admin/import-jobs/:jobId', name: 'admin-import-job-detail', component: { template: '<div>import-detail</div>' } },
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: { template: '<div>batches</div>' } },
        { path: '/admin/send-card-batches/:batchNo', name: 'admin-send-card-batch-detail', component: { template: '<div>batch-detail</div>' } },
        { path: '/admin/export-jobs', name: 'admin-export-job-list', component: { template: '<div>exports</div>' } },
        { path: '/admin/export-jobs/:jobId', name: 'admin-export-job-detail', component: { template: '<div>export-detail</div>' } },
      ],
    })
    router.push({ name: 'admin-task-center' })
    await router.isReady()

    const wrapper = mount(AdminTaskCenterView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="task-center-retry-imports"]').trigger('click')
    expect(batchRetryImportJobs).toHaveBeenCalledWith([8101, 8102])
    expect(wrapper.text()).toContain('最近失败导入已提交 2 条重试')

    await wrapper.get('[data-testid="task-center-retry-exports"]').trigger('click')
    expect(batchRetryReportExportJobs).toHaveBeenCalledWith([7001, 7002])
    expect(wrapper.text()).toContain('最近失败导出已提交 2 条重试')

    await wrapper.get('[data-testid="task-center-retry-send-cards"]').trigger('click')
    expect(listSendCardBatchLogs).toHaveBeenCalledWith({
      batchNo: 'batch-20260324-01',
      success: false,
      errorCode: undefined,
      rawErrorCode: undefined,
      createdAtFrom: undefined,
      createdAtTo: undefined,
      pageNo: 1,
      pageSize: 100,
    })
    expect(batchRetrySendCards).toHaveBeenCalledWith([9001, 9002])
    expect(wrapper.text()).toContain('最近失败发卡已提交 2 条重试')

    expect(wrapper.get('[data-testid="task-center-import-detail-8101"]').attributes('href')).toContain('/admin/import-jobs/8101')
    expect(wrapper.get('[data-testid="task-center-batch-detail-batch-20260324-01"]').attributes('href')).toContain(
      '/admin/send-card-batches/batch-20260324-01',
    )
    expect(wrapper.get('[data-testid="task-center-export-detail-7001"]').attributes('href')).toContain('/admin/export-jobs/7001')
  })

  it('应支持在任务中心一键处理全部异常任务并回显汇总结果', async () => {
    listImportJobs.mockImplementation(async (payload) => {
      if (payload.jobStatus === 'failed') {
        return {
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
        }
      }
      return { total: 0, records: [] }
    })
    listSendCardBatches.mockImplementation(async (payload) => {
      if (payload.batchStatus === 'partial_failed') {
        return {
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
        }
      }
      return { total: 0, records: [] }
    })
    listReportExportJobs.mockImplementation(async (payload) => {
      if (payload.jobStatus === 'failed') {
        return {
          total: 2,
          records: [
            {
              jobId: 7001,
              sessionId: 2001,
              exportType: 'summary',
              jobStatus: 'failed',
              fileUrl: '',
              createdBy: 0,
              createdAt: '2026-03-24T10:00:00',
              finishedAt: null,
            },
            {
              jobId: 7002,
              sessionId: 2001,
              exportType: 'detail',
              jobStatus: 'failed',
              fileUrl: '',
              createdBy: 0,
              createdAt: '2026-03-24T10:10:00',
              finishedAt: null,
            },
          ],
        }
      }
      return { total: 0, records: [] }
    })
    listSendCardBatchLogs.mockResolvedValue({
      total: 2,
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
      ],
    })
    batchRetryImportJobs.mockResolvedValue({
      totalCount: 2,
      submittedCount: 2,
      failedCount: 0,
      items: [],
    })
    batchRetryReportExportJobs.mockResolvedValue({
      totalCount: 2,
      submittedCount: 2,
      failedCount: 0,
      items: [],
    })
    batchRetrySendCards.mockResolvedValue({
      totalCount: 2,
      successCount: 2,
      failedCount: 0,
      batchNo: 'batch-20260324-02',
      success: true,
      items: [],
    })

    const { default: AdminTaskCenterView } = await import('../AdminTaskCenterView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/tasks', name: 'admin-task-center', component: AdminTaskCenterView },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: { template: '<div>imports</div>' } },
        { path: '/admin/import-jobs/:jobId', name: 'admin-import-job-detail', component: { template: '<div>import-detail</div>' } },
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: { template: '<div>batches</div>' } },
        {
          path: '/admin/send-card-batches/:batchNo',
          name: 'admin-send-card-batch-detail',
          component: { template: '<div>batch-detail</div>' },
        },
        { path: '/admin/export-jobs', name: 'admin-export-job-list', component: { template: '<div>exports</div>' } },
        { path: '/admin/export-jobs/:jobId', name: 'admin-export-job-detail', component: { template: '<div>export-detail</div>' } },
      ],
    })
    router.push({ name: 'admin-task-center' })
    await router.isReady()

    const wrapper = mount(AdminTaskCenterView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="task-center-retry-all"]').trigger('click')
    await flushPromises()

    expect(batchRetryImportJobs).toHaveBeenCalledWith([8101, 8102])
    expect(batchRetryReportExportJobs).toHaveBeenCalledWith([7001, 7002])
    expect(batchRetrySendCards).toHaveBeenCalledWith([9001, 9002])
    expect(wrapper.text()).toContain('异常任务处理结果')
    expect(wrapper.text()).toContain('导入 2')
    expect(wrapper.text()).toContain('导出 2')
    expect(wrapper.text()).toContain('发卡 2')
  })

  it('应展示三类任务的异常率概览', async () => {
    listImportJobs.mockImplementation(async (payload) => {
      if (payload.jobStatus === 'failed') {
        return { total: 2, records: [] }
      }
      return { total: 5, records: [] }
    })
    listSendCardBatches.mockImplementation(async (payload) => {
      if (payload.batchStatus === 'partial_failed') {
        return { total: 1, records: [] }
      }
      return { total: 4, records: [] }
    })
    listReportExportJobs.mockImplementation(async (payload) => {
      if (payload.jobStatus === 'failed') {
        return { total: 3, records: [] }
      }
      return { total: 6, records: [] }
    })

    const { default: AdminTaskCenterView } = await import('../AdminTaskCenterView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/tasks', name: 'admin-task-center', component: AdminTaskCenterView },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: { template: '<div>imports</div>' } },
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: { template: '<div>batches</div>' } },
        { path: '/admin/export-jobs', name: 'admin-export-job-list', component: { template: '<div>exports</div>' } },
      ],
    })
    router.push({ name: 'admin-task-center' })
    await router.isReady()

    const wrapper = mount(AdminTaskCenterView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(wrapper.text()).toContain('异常率概览')
    expect(wrapper.text()).toContain('导入异常率')
    expect(wrapper.text()).toContain('40%')
    expect(wrapper.text()).toContain('发卡异常率')
    expect(wrapper.text()).toContain('25%')
    expect(wrapper.text()).toContain('导出异常率')
    expect(wrapper.text()).toContain('50%')
  })

  it('应支持从任务中心直达失败筛选页和失败详情页', async () => {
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
    listReportExportJobs.mockResolvedValue({
      total: 1,
      records: [
        {
          jobId: 7001,
          sessionId: 2001,
          exportType: 'summary',
          jobStatus: 'failed',
          fileUrl: '',
          createdBy: 0,
          createdAt: '2026-03-24T10:00:00',
          finishedAt: null,
        },
      ],
    })

    const { default: AdminTaskCenterView } = await import('../AdminTaskCenterView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/tasks', name: 'admin-task-center', component: AdminTaskCenterView },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: { template: '<div>imports</div>' } },
        { path: '/admin/import-jobs/:jobId', name: 'admin-import-job-detail', component: { template: '<div>import-detail</div>' } },
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: { template: '<div>batches</div>' } },
        { path: '/admin/send-card-batches/:batchNo', name: 'admin-send-card-batch-detail', component: { template: '<div>batch-detail</div>' } },
        { path: '/admin/export-jobs', name: 'admin-export-job-list', component: { template: '<div>exports</div>' } },
        { path: '/admin/export-jobs/:jobId', name: 'admin-export-job-detail', component: { template: '<div>export-detail</div>' } },
      ],
    })
    router.push({ name: 'admin-task-center' })
    await router.isReady()

    const wrapper = mount(AdminTaskCenterView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(wrapper.get('[data-testid="task-center-failed-import-link"]').attributes('href')).toContain('jobStatus=failed')
    expect(wrapper.get('[data-testid="task-center-failed-batch-link"]').attributes('href')).toContain('batchStatus=partial_failed')
    expect(wrapper.get('[data-testid="task-center-failed-export-link"]').attributes('href')).toContain('jobStatus=failed')
    expect(wrapper.get('[data-testid="task-center-import-detail-8101"]').attributes('href')).toContain('/admin/import-jobs/8101')
    expect(wrapper.get('[data-testid="task-center-export-detail-7001"]').attributes('href')).toContain('/admin/export-jobs/7001')
  })
})
