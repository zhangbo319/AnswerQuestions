import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const getImportJobDetail = vi.fn()
const listImportJobErrors = vi.fn()
const exportImportJobErrors = vi.fn()

vi.mock('../../api/adminImportJob', () => ({
  getImportJobDetail,
  listImportJobErrors,
  exportImportJobErrors,
}))

describe('AdminImportJobDetailView', () => {
  beforeEach(() => {
    getImportJobDetail.mockReset()
    listImportJobErrors.mockReset()
    exportImportJobErrors.mockReset()
  })

  it('应加载导入任务详情和错误明细，并支持导出错误文件', async () => {
    getImportJobDetail.mockResolvedValue({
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
      startedAt: '2026-03-24T10:00:00',
      finishedAt: '2026-03-24T10:03:00',
    })
    listImportJobErrors.mockResolvedValue({
      total: 1,
      records: [
        {
          id: 1,
          jobId: 8101,
          rowNo: 12,
          columnName: 'score',
          errorMessage: '分值必须大于 0',
        },
      ],
    })
    exportImportJobErrors.mockResolvedValue({
      fileName: 'import-errors-8101.csv',
      filePath: '/tmp/import-errors-8101.csv',
      success: true,
    })

    const { default: AdminImportJobDetailView } = await import('../AdminImportJobDetailView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: { template: '<div>list</div>' } },
        { path: '/admin/import-jobs/:jobId', name: 'admin-import-job-detail', component: AdminImportJobDetailView },
      ],
    })
    router.push({ name: 'admin-import-job-detail', params: { jobId: '8101' } })
    await router.isReady()

    const wrapper = mount(AdminImportJobDetailView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(getImportJobDetail).toHaveBeenCalledWith(8101)
    expect(listImportJobErrors).toHaveBeenCalledWith({
      jobId: 8101,
      rowNo: undefined,
      columnName: undefined,
      pageNo: 1,
      pageSize: 20,
    })
    expect(wrapper.text()).toContain('bank-a.xlsx')
    expect(wrapper.text()).toContain('分值必须大于 0')

    await wrapper.get('[data-testid="export-import-errors"]').trigger('click')
    await flushPromises()

    expect(exportImportJobErrors).toHaveBeenCalledWith(8101)
    expect(wrapper.text()).toContain('/tmp/import-errors-8101.csv')
  })
})
