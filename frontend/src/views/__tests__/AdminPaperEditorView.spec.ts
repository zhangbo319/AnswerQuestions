import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const getAdminPaperDetail = vi.fn()
const saveAdminPaper = vi.fn()

vi.mock('../../api/adminPaper', () => ({
  getAdminPaperDetail,
  saveAdminPaper,
}))

describe('AdminPaperEditorView', () => {
  beforeEach(() => {
    getAdminPaperDetail.mockReset()
    saveAdminPaper.mockReset()
  })

  it('应支持创建试卷', async () => {
    saveAdminPaper.mockResolvedValue(1001)

    const { default: AdminPaperEditorView } = await import('../AdminPaperEditorView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/papers', name: 'admin-paper-list', component: { template: '<div>list</div>' } },
        { path: '/admin/papers/new', name: 'admin-paper-create', component: AdminPaperEditorView },
        { path: '/admin/papers/:paperId', name: 'admin-paper-detail', component: { template: '<div>detail</div>' } },
      ],
    })
    router.push({ name: 'admin-paper-create' })
    await router.isReady()

    const wrapper = mount(AdminPaperEditorView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="paper-name"]').setValue('四月试卷')
    await wrapper.get('[data-testid="paper-mode"]').setValue('exam')
    await wrapper.get('[data-testid="paper-duration"]').setValue('45')
    await wrapper.get('[data-testid="paper-total-score"]').setValue('100')
    await wrapper.get('[data-testid="paper-pass-score"]').setValue('60')
    await wrapper.get('[data-testid="save-paper"]').trigger('click')
    await flushPromises()

    expect(saveAdminPaper).toHaveBeenCalledWith({
      id: null,
      paperName: '四月试卷',
      paperMode: 'exam',
      durationMinutes: 45,
      totalScore: 100,
      passScore: 60,
    })
  })
})
