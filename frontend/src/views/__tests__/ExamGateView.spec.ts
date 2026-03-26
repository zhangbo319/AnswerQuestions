import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { defineComponent } from 'vue'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const accessCheck = vi.fn()
const startExam = vi.fn()
const getCurrentSheet = vi.fn()

vi.mock('../../api/exam', () => ({
  accessCheck,
  startExam,
  getCurrentSheet,
}))

describe('ExamGateView', () => {
  beforeEach(() => {
    accessCheck.mockReset()
    startExam.mockReset()
    getCurrentSheet.mockReset()
  })

  it('needStart=true 时点击开始应跳转到正式答题页', async () => {
    accessCheck.mockResolvedValue({
      allowed: true,
      sessionId: 1,
      paperName: '试卷A',
      paperMode: 'exam',
      receiverStatus: 'not_started',
      sheetStatus: 'not_started',
      needStart: true,
    })
    startExam.mockResolvedValue({
      sheetId: 88,
      startTime: '2026-03-24 10:00:00',
      deadlineTime: '2026-03-24 10:30:00',
      durationMinutes: 30,
      paperMode: 'exam',
      questions: [],
    })

    const { default: ExamGateView } = await import('../ExamGateView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/feishu', name: 'feishu-entry', component: defineComponent({ template: '<div>entry</div>' }) },
        { path: '/gate', name: 'exam-gate', component: ExamGateView },
        { path: '/answer', name: 'exam-answer', component: defineComponent({ template: '<div>answer</div>' }) },
      ],
    })
    router.push({ name: 'exam-gate', query: { sessionCode: 'SESSION-001' } })
    await router.isReady()

    const wrapper = mount(ExamGateView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid=\"start-exam\"]').trigger('click')
    await flushPromises()

    expect(startExam).toHaveBeenCalledWith('SESSION-001')
    expect(router.currentRoute.value.name).toBe('exam-answer')
    expect(router.currentRoute.value.query.sheetId).toBe('88')
  })

  it('needStart=false 时点击继续应跳转到正式答题页', async () => {
    accessCheck.mockResolvedValue({
      allowed: true,
      sessionId: 1,
      paperName: '试卷A',
      paperMode: 'exam',
      receiverStatus: 'answering',
      sheetStatus: 'answering',
      needStart: false,
    })
    getCurrentSheet.mockResolvedValue({
      sheetId: 99,
      sheetStatus: 'answering',
      startTime: '2026-03-24 10:00:00',
      deadlineTime: '2026-03-24 10:30:00',
      nowTime: '2026-03-24 10:10:00',
      questions: [],
    })

    const { default: ExamGateView } = await import('../ExamGateView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/feishu', name: 'feishu-entry', component: defineComponent({ template: '<div>entry</div>' }) },
        { path: '/gate', name: 'exam-gate', component: ExamGateView },
        { path: '/answer', name: 'exam-answer', component: defineComponent({ template: '<div>answer</div>' }) },
      ],
    })
    router.push({ name: 'exam-gate', query: { sessionCode: 'SESSION-001' } })
    await router.isReady()

    const wrapper = mount(ExamGateView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid=\"resume-exam\"]').trigger('click')
    await flushPromises()

    expect(getCurrentSheet).toHaveBeenCalledWith('SESSION-001')
    expect(router.currentRoute.value.name).toBe('exam-answer')
    expect(router.currentRoute.value.query.sheetId).toBe('99')
  })

  it('allowed=false 时应展示不可进入提示且不显示开始按钮', async () => {
    accessCheck.mockResolvedValue({
      allowed: false,
      sessionId: 1,
      paperName: '试卷A',
      paperMode: 'exam',
      receiverStatus: 'rejected',
      sheetStatus: 'not_started',
      needStart: true,
    })

    const { default: ExamGateView } = await import('../ExamGateView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/feishu', name: 'feishu-entry', component: defineComponent({ template: '<div>entry</div>' }) },
        { path: '/gate', name: 'exam-gate', component: ExamGateView },
      ],
    })
    router.push({ name: 'exam-gate', query: { sessionCode: 'SESSION-001' } })
    await router.isReady()

    const wrapper = mount(ExamGateView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(wrapper.text()).toContain('当前账号无权进入该场考试')
    expect(wrapper.find('[data-testid="start-exam"]').exists()).toBe(false)
    expect(wrapper.find('[data-testid="resume-exam"]').exists()).toBe(false)
  })

  it('场次已关闭时应展示关闭态提示', async () => {
    accessCheck.mockResolvedValue({
      allowed: false,
      sessionId: 1,
      paperName: '试卷A',
      paperMode: 'exam',
      receiverStatus: 'closed',
      sheetStatus: 'closed',
      needStart: false,
    })

    const { default: ExamGateView } = await import('../ExamGateView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/feishu', name: 'feishu-entry', component: defineComponent({ template: '<div>entry</div>' }) },
        { path: '/gate', name: 'exam-gate', component: ExamGateView },
      ],
    })
    router.push({ name: 'exam-gate', query: { sessionCode: 'SESSION-002' } })
    await router.isReady()

    const wrapper = mount(ExamGateView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(wrapper.text()).toContain('当前场次已关闭')
  })
})
