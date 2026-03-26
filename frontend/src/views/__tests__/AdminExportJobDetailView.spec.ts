import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const getReportExportJobDetail = vi.fn()
const listReportExportJobLogsByQuery = vi.fn()

vi.mock('../../api/adminExportJob', () => ({
  getReportExportJobDetail,
  listReportExportJobLogsByQuery,
}))

describe('AdminExportJobDetailView', () => {
  beforeEach(() => {
    getReportExportJobDetail.mockReset()
    listReportExportJobLogsByQuery.mockReset()
  })

  it('应加载导出任务详情与操作日志', async () => {
    getReportExportJobDetail.mockResolvedValue({
      jobId: 7001,
      sessionId: 2001,
      exportType: 'summary',
      fileUrl: '/tmp/report-7001.xlsx',
      jobStatus: 'finished',
      createdBy: 0,
      createdAt: '2026-03-24T10:00:00',
      finishedAt: '2026-03-24T10:01:00',
    })
    listReportExportJobLogsByQuery.mockResolvedValue({
      total: 2,
      records: [
        {
          logId: 1,
          jobId: 7001,
          operationType: 'submit',
          operatorId: 0,
          contentJson: '{"jobStatus":"processing"}',
          createdAt: '2026-03-24T10:00:00',
        },
        {
          logId: 2,
          jobId: 7001,
          operationType: 'finish',
          operatorId: 0,
          contentJson: '{"jobStatus":"finished"}',
          createdAt: '2026-03-24T10:01:00',
        },
      ],
    })

    const { default: AdminExportJobDetailView } = await import('../AdminExportJobDetailView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/export-jobs', name: 'admin-export-job-list', component: { template: '<div>list</div>' } },
        { path: '/admin/export-jobs/:jobId', name: 'admin-export-job-detail', component: AdminExportJobDetailView },
      ],
    })
    router.push({ name: 'admin-export-job-detail', params: { jobId: '7001' } })
    await router.isReady()

    const wrapper = mount(AdminExportJobDetailView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(getReportExportJobDetail).toHaveBeenCalledWith(7001)
    expect(listReportExportJobLogsByQuery).toHaveBeenCalledWith({
      jobId: 7001,
      operationType: undefined,
      createdAtFrom: undefined,
      createdAtTo: undefined,
      pageNo: 1,
      pageSize: 20,
    })
    expect(wrapper.text()).toContain('7001')
    expect(wrapper.text()).toContain('/tmp/report-7001.xlsx')
    expect(wrapper.text()).toContain('submit')
    expect(wrapper.text()).toContain('finish')
  })
})
