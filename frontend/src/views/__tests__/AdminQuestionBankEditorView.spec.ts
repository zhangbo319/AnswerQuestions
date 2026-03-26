import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const getAdminQuestionBankDetail = vi.fn()
const saveAdminQuestionBank = vi.fn()

vi.mock('../../api/adminQuestionBank', () => ({
  getAdminQuestionBankDetail,
  saveAdminQuestionBank,
}))

describe('AdminQuestionBankEditorView', () => {
  beforeEach(() => {
    getAdminQuestionBankDetail.mockReset()
    saveAdminQuestionBank.mockReset()
  })

  it('应支持创建题库', async () => {
    getAdminQuestionBankDetail.mockResolvedValue({
      id: 0,
      bankName: '',
      bankType: 'exam',
      sourceType: 'manual',
      status: 1,
      questions: [],
    })
    saveAdminQuestionBank.mockResolvedValue(2001)

    const { default: AdminQuestionBankEditorView } = await import('../AdminQuestionBankEditorView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/question-banks', name: 'admin-question-bank-list', component: { template: '<div>list</div>' } },
        { path: '/admin/question-banks/new', name: 'admin-question-bank-create', component: AdminQuestionBankEditorView },
        { path: '/admin/question-banks/:bankId', name: 'admin-question-bank-detail', component: { template: '<div>detail</div>' } },
      ],
    })
    router.push({ name: 'admin-question-bank-create' })
    await router.isReady()

    const wrapper = mount(AdminQuestionBankEditorView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="bank-name"]').setValue('四月题库')
    await wrapper.get('[data-testid="bank-type"]').setValue('exam')
    await wrapper.get('[data-testid="bank-source-type"]').setValue('manual')
    await wrapper.get('[data-testid="bank-status"]').setValue('1')
    await wrapper.get('[data-testid="save-bank"]').trigger('click')
    await flushPromises()

    expect(saveAdminQuestionBank).toHaveBeenCalledWith({
      id: null,
      bankName: '四月题库',
      bankType: 'exam',
      sourceType: 'manual',
      status: 1,
    })
  })
})
