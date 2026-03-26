import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const submitAdminQuestionBankImportTask = vi.fn()

vi.mock('../../api/adminQuestionBank', () => ({
  submitAdminQuestionBankImportTask,
}))

describe('AdminQuestionBankImportView', () => {
  beforeEach(() => {
    submitAdminQuestionBankImportTask.mockReset()
  })

  it('应支持提交异步导入任务', async () => {
    submitAdminQuestionBankImportTask.mockResolvedValue({
      jobId: 9001,
      jobStatus: 'processing',
    })

    const { default: AdminQuestionBankImportView } = await import('../AdminQuestionBankImportView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/question-banks', name: 'admin-question-bank-list', component: { template: '<div>list</div>' } },
        { path: '/admin/import-jobs/:jobId', name: 'admin-import-job-detail', component: { template: '<div>detail</div>' } },
        { path: '/admin/question-banks/import', name: 'admin-question-bank-import', component: AdminQuestionBankImportView },
      ],
    })
    router.push({ name: 'admin-question-bank-import' })
    await router.isReady()

    const wrapper = mount(AdminQuestionBankImportView, {
      global: { plugins: [router] },
    })

    await wrapper.get('[data-testid="import-bank-name"]').setValue('五月题库')
    await wrapper.get('[data-testid="import-bank-type"]').setValue('exam')
    const file = new File(['题型,题干\nsingle,测试题'], 'questions.csv', { type: 'text/csv' })
    const fileInput = wrapper.get('[data-testid="import-file"]')
    Object.defineProperty(fileInput.element, 'files', {
      value: [file],
      configurable: true,
    })
    await fileInput.trigger('change')
    await wrapper.get('[data-testid="submit-import"]').trigger('click')
    await flushPromises()

    expect(submitAdminQuestionBankImportTask).toHaveBeenCalled()
    expect(wrapper.text()).toContain('已提交导入任务 #9001')
  })

  it('应提供题库导入模板下载入口', async () => {
    const { default: AdminQuestionBankImportView } = await import('../AdminQuestionBankImportView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/question-banks', name: 'admin-question-bank-list', component: { template: '<div>list</div>' } },
        { path: '/admin/import-jobs/:jobId', name: 'admin-import-job-detail', component: { template: '<div>detail</div>' } },
        { path: '/admin/question-banks/import', name: 'admin-question-bank-import', component: AdminQuestionBankImportView },
      ],
    })
    router.push({ name: 'admin-question-bank-import' })
    await router.isReady()

    const wrapper = mount(AdminQuestionBankImportView, {
      global: { plugins: [router] },
    })

    const link = wrapper.get('[data-testid="download-template"]')
    expect(link.attributes('href')).toBe('/templates/question-bank-import-template.csv')
    expect(link.attributes('download')).toBe('题库导入模板-示例.csv')
    expect(wrapper.text()).toContain('下载题库导入模板')
  })
})
