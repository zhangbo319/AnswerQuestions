import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { defineComponent } from 'vue'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const saveAnswer = vi.fn()
const submitExam = vi.fn()
const getCurrentSheet = vi.fn()

vi.mock('../../api/exam', () => ({
  saveAnswer,
  submitExam,
  getCurrentSheet,
}))

describe('ExamAnswerView', () => {
  beforeEach(() => {
    saveAnswer.mockReset()
    submitExam.mockReset()
    getCurrentSheet.mockReset()
    sessionStorage.clear()
    vi.useRealTimers()
  })

  it('点击暂存应调用保存接口', async () => {
    saveAnswer.mockResolvedValue(1)
    getCurrentSheet.mockResolvedValue({
      sheetId: 77,
      sheetStatus: 'answering',
      startTime: '2026-03-24 10:00:00',
      deadlineTime: '2026-03-24 10:30:00',
      nowTime: '2026-03-24 10:01:00',
      questions: [
        {
          paperQuestionId: 1,
          questionType: 'single',
          sortNo: 1,
          stem: '测试题',
          score: 5,
          required: true,
          options: [
            { key: 'A', text: '选项A' },
            { key: 'B', text: '选项B' },
          ],
          userAnswer: [],
        },
      ],
    })

    const { default: ExamAnswerView } = await import('../ExamAnswerView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/answer', name: 'exam-answer', component: ExamAnswerView },
        { path: '/result', name: 'exam-result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({
      name: 'exam-answer',
      query: {
        sessionCode: 'SESSION-001',
        sheetId: '77',
      },
      state: {
        examData: {
          sheetId: 77,
          sheetStatus: 'answering',
          startTime: '2026-03-24 10:00:00',
          deadlineTime: '2026-03-24 10:30:00',
          nowTime: '2026-03-24 10:01:00',
          questions: [
            {
              paperQuestionId: 1,
              questionType: 'single',
              sortNo: 1,
              stem: '测试题',
              score: 5,
              required: true,
              options: [
                { key: 'A', text: '选项A' },
                { key: 'B', text: '选项B' },
              ],
              userAnswer: [],
            },
          ],
        },
      },
    })
    await router.isReady()

    const wrapper = mount(ExamAnswerView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('input[type=\"radio\"]').setValue(true)
    await wrapper.get('[data-testid=\"save-answer\"]').trigger('click')
    await flushPromises()

    expect(saveAnswer).toHaveBeenCalled()
  })

  it('点击交卷应跳转到结果页', async () => {
    submitExam.mockResolvedValue({
      sheetId: 77,
      sheetStatus: 'submitted',
      objectiveScore: 88,
      subjectiveScore: 0,
      finalScore: 88,
      passFlag: true,
      reviewPending: false,
    })
    getCurrentSheet.mockResolvedValue({
      sheetId: 77,
      sheetStatus: 'answering',
      startTime: '2026-03-24 10:00:00',
      deadlineTime: '2026-03-24 10:30:00',
      nowTime: '2026-03-24 10:01:00',
      questions: [],
    })

    const { default: ExamAnswerView } = await import('../ExamAnswerView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/answer', name: 'exam-answer', component: ExamAnswerView },
        { path: '/result', name: 'exam-result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({
      name: 'exam-answer',
      query: {
        sessionCode: 'SESSION-001',
        sheetId: '77',
      },
      state: {
        examData: {
          sheetId: 77,
          sheetStatus: 'answering',
          startTime: '2026-03-24 10:00:00',
          deadlineTime: '2026-03-24 10:30:00',
          nowTime: '2026-03-24 10:01:00',
          questions: [],
        },
      },
    })
    await router.isReady()

    const wrapper = mount(ExamAnswerView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid=\"submit-exam\"]').trigger('click')
    await flushPromises()

    expect(submitExam).toHaveBeenCalledWith({ sheetId: 77, submitType: 'normal' })
    expect(router.currentRoute.value.name).toBe('exam-result')
  })

  it('倒计时归零后应自动按超时交卷并跳转结果页', async () => {
    vi.useFakeTimers()
    submitExam.mockResolvedValue({
      sheetId: 77,
      sheetStatus: 'timeout',
      objectiveScore: 60,
      subjectiveScore: 0,
      finalScore: 60,
      passFlag: false,
      reviewPending: false,
    })
    getCurrentSheet.mockResolvedValue({
      sheetId: 77,
      sheetStatus: 'answering',
      startTime: '2026-03-24 10:00:00',
      deadlineTime: '2026-03-24 10:00:01',
      nowTime: '2026-03-24 10:00:00',
      questions: [],
    })

    const { default: ExamAnswerView } = await import('../ExamAnswerView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/feishu', name: 'feishu-entry', component: defineComponent({ template: '<div>entry</div>' }) },
        { path: '/answer', name: 'exam-answer', component: ExamAnswerView },
        { path: '/result', name: 'exam-result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({
      name: 'exam-answer',
      query: {
        sessionCode: 'SESSION-001',
        sheetId: '77',
      },
      state: {
        examData: {
          sheetId: 77,
          sheetStatus: 'answering',
          startTime: '2026-03-24 10:00:00',
          deadlineTime: '2026-03-24 10:00:01',
          nowTime: '2026-03-24 10:00:00',
          questions: [],
        },
      },
    })
    await router.isReady()

    mount(ExamAnswerView, {
      global: { plugins: [router] },
    })
    await flushPromises()
    await vi.advanceTimersByTimeAsync(1000)
    await flushPromises()

    expect(submitExam).toHaveBeenCalledWith({ sheetId: 77, submitType: 'timeout' })
    expect(router.currentRoute.value.name).toBe('exam-result')
  })

  it('暂存失败时应展示错误提示并保留当前作答', async () => {
    saveAnswer.mockRejectedValue(new Error('暂存失败，请重试'))

    const { default: ExamAnswerView } = await import('../ExamAnswerView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/answer', name: 'exam-answer', component: ExamAnswerView },
        { path: '/result', name: 'exam-result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({
      name: 'exam-answer',
      query: {
        sessionCode: 'SESSION-001',
        sheetId: '77',
      },
      state: {
        examData: {
          sheetId: 77,
          sheetStatus: 'answering',
          startTime: '2026-03-24 10:00:00',
          deadlineTime: '2026-03-24 10:30:00',
          nowTime: '2026-03-24 10:01:00',
          questions: [
            {
              paperQuestionId: 1,
              questionType: 'single',
              sortNo: 1,
              stem: '测试题',
              score: 5,
              required: true,
              options: [
                { key: 'A', text: '选项A' },
                { key: 'B', text: '选项B' },
              ],
              userAnswer: [],
            },
          ],
        },
      },
    })
    await router.isReady()

    const wrapper = mount(ExamAnswerView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('input[type="radio"]').setValue(true)
    await wrapper.get('[data-testid="save-answer"]').trigger('click')
    await flushPromises()

    expect(wrapper.text()).toContain('暂存失败，请重试')
    expect((wrapper.get('input[type="radio"]').element as HTMLInputElement).checked).toBe(true)
  })

  it('作答变更后应自动暂存当前答卷', async () => {
    vi.useFakeTimers()
    saveAnswer.mockResolvedValue(1)

    const { default: ExamAnswerView } = await import('../ExamAnswerView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/answer', name: 'exam-answer', component: ExamAnswerView },
        { path: '/result', name: 'exam-result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({
      name: 'exam-answer',
      query: {
        sessionCode: 'SESSION-001',
        sheetId: '77',
      },
      state: {
        examData: {
          sheetId: 77,
          sheetStatus: 'answering',
          startTime: '2026-03-24 10:00:00',
          deadlineTime: '2026-03-24 10:30:00',
          nowTime: '2026-03-24 10:01:00',
          questions: [
            {
              paperQuestionId: 1,
              questionType: 'single',
              sortNo: 1,
              stem: '测试题',
              score: 5,
              required: true,
              options: [
                { key: 'A', text: '选项A' },
                { key: 'B', text: '选项B' },
              ],
              userAnswer: [],
            },
          ],
        },
      },
    })
    await router.isReady()

    const wrapper = mount(ExamAnswerView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('input[type="radio"]').setValue(true)
    await vi.advanceTimersByTimeAsync(1200)
    await flushPromises()

    expect(saveAnswer).toHaveBeenCalledTimes(1)
    expect(saveAnswer).toHaveBeenCalledWith({
      sheetId: 77,
      answers: [
        {
          paperQuestionId: 1,
          questionType: 'single',
          userAnswer: ['A'],
        },
      ],
    })
    expect(wrapper.text()).toContain('自动暂存成功')
  })

  it('自动暂存应遵守最小频控间隔，连续变更不应高频触发保存', async () => {
    vi.useFakeTimers()
    saveAnswer.mockResolvedValue(1)

    const { default: ExamAnswerView } = await import('../ExamAnswerView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/answer', name: 'exam-answer', component: ExamAnswerView },
        { path: '/result', name: 'exam-result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({
      name: 'exam-answer',
      query: {
        sessionCode: 'SESSION-001',
        sheetId: '77',
      },
      state: {
        examData: {
          sheetId: 77,
          sheetStatus: 'answering',
          startTime: '2026-03-24 10:00:00',
          deadlineTime: '2026-03-24 10:30:00',
          nowTime: '2026-03-24 10:01:00',
          questions: [
            {
              paperQuestionId: 1,
              questionType: 'single',
              sortNo: 1,
              stem: '测试题',
              score: 5,
              required: true,
              options: [
                { key: 'A', text: '选项A' },
                { key: 'B', text: '选项B' },
              ],
              userAnswer: [],
            },
          ],
        },
      },
    })
    await router.isReady()

    const wrapper = mount(ExamAnswerView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    const radios = wrapper.findAll('input[type="radio"]')
    await radios[0].setValue(true)
    await vi.advanceTimersByTimeAsync(1200)
    await flushPromises()
    expect(saveAnswer).toHaveBeenCalledTimes(1)

    await radios[1].setValue(true)
    await vi.advanceTimersByTimeAsync(1200)
    await flushPromises()
    expect(saveAnswer).toHaveBeenCalledTimes(1)

    await vi.advanceTimersByTimeAsync(4000)
    await flushPromises()
    expect(saveAnswer).toHaveBeenCalledTimes(2)
  })

  it('自动暂存进行中继续作答时应在当前保存完成后补一次最新保存', async () => {
    vi.useFakeTimers()
    let resolveFirstSave: ((value: void | PromiseLike<void>) => void) | undefined
    saveAnswer
      .mockImplementationOnce(() => new Promise<void>((resolve) => {
        resolveFirstSave = resolve
      }))
      .mockResolvedValueOnce(1)

    const { default: ExamAnswerView } = await import('../ExamAnswerView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/answer', name: 'exam-answer', component: ExamAnswerView },
        { path: '/result', name: 'exam-result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({
      name: 'exam-answer',
      query: {
        sessionCode: 'SESSION-001',
        sheetId: '77',
      },
      state: {
        examData: {
          sheetId: 77,
          sheetStatus: 'answering',
          startTime: '2026-03-24 10:00:00',
          deadlineTime: '2026-03-24 10:30:00',
          nowTime: '2026-03-24 10:01:00',
          questions: [
            {
              paperQuestionId: 1,
              questionType: 'single',
              sortNo: 1,
              stem: '测试题',
              score: 5,
              required: true,
              options: [
                { key: 'A', text: '选项A' },
                { key: 'B', text: '选项B' },
              ],
              userAnswer: [],
            },
          ],
        },
      },
    })
    await router.isReady()

    const wrapper = mount(ExamAnswerView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    const radios = wrapper.findAll('input[type="radio"]')
    await radios[0].setValue(true)
    await vi.advanceTimersByTimeAsync(1200)
    await flushPromises()
    expect(saveAnswer).toHaveBeenCalledTimes(1)

    await radios[1].setValue(true)
    await flushPromises()
    expect(saveAnswer).toHaveBeenCalledTimes(1)

    if (resolveFirstSave) {
      resolveFirstSave(undefined)
    }
    await flushPromises()
    await vi.advanceTimersByTimeAsync(5000)
    await flushPromises()

    expect(saveAnswer).toHaveBeenCalledTimes(2)
    expect(saveAnswer).toHaveBeenLastCalledWith({
      sheetId: 77,
      answers: [
        {
          paperQuestionId: 1,
          questionType: 'single',
          userAnswer: ['B'],
        },
      ],
    })
  })

  it('离线后恢复在线且存在未同步答案时应自动续存', async () => {
    vi.useFakeTimers()
    saveAnswer.mockResolvedValue(1)

    const { default: ExamAnswerView } = await import('../ExamAnswerView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/answer', name: 'exam-answer', component: ExamAnswerView },
        { path: '/result', name: 'exam-result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({
      name: 'exam-answer',
      query: {
        sessionCode: 'SESSION-001',
        sheetId: '77',
      },
      state: {
        examData: {
          sheetId: 77,
          sheetStatus: 'answering',
          startTime: '2026-03-24 10:00:00',
          deadlineTime: '2026-03-24 10:30:00',
          nowTime: '2026-03-24 10:01:00',
          questions: [
            {
              paperQuestionId: 1,
              questionType: 'single',
              sortNo: 1,
              stem: '测试题',
              score: 5,
              required: true,
              options: [
                { key: 'A', text: '选项A' },
                { key: 'B', text: '选项B' },
              ],
              userAnswer: [],
            },
          ],
        },
      },
    })
    await router.isReady()

    const wrapper = mount(ExamAnswerView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    window.dispatchEvent(new Event('offline'))
    await flushPromises()
    expect(wrapper.text()).toContain('当前网络不稳定')

    await wrapper.get('input[type="radio"]').setValue(true)
    window.dispatchEvent(new Event('online'))
    await vi.advanceTimersByTimeAsync(5000)
    await flushPromises()

    expect(wrapper.text()).toContain('网络已恢复')
    expect(saveAnswer).toHaveBeenCalled()
  })

  it('手动暂存遇到离线时应提示待同步并在恢复在线后自动续存', async () => {
    vi.useFakeTimers()
    saveAnswer.mockResolvedValue(1)

    const { default: ExamAnswerView } = await import('../ExamAnswerView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/answer', name: 'exam-answer', component: ExamAnswerView },
        { path: '/result', name: 'exam-result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({
      name: 'exam-answer',
      query: {
        sessionCode: 'SESSION-001',
        sheetId: '77',
      },
      state: {
        examData: {
          sheetId: 77,
          sheetStatus: 'answering',
          startTime: '2026-03-24 10:00:00',
          deadlineTime: '2026-03-24 10:30:00',
          nowTime: '2026-03-24 10:01:00',
          questions: [
            {
              paperQuestionId: 1,
              questionType: 'single',
              sortNo: 1,
              stem: '测试题',
              score: 5,
              required: true,
              options: [
                { key: 'A', text: '选项A' },
                { key: 'B', text: '选项B' },
              ],
              userAnswer: [],
            },
          ],
        },
      },
    })
    await router.isReady()

    const wrapper = mount(ExamAnswerView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('input[type="radio"]').setValue(true)
    window.dispatchEvent(new Event('offline'))
    await flushPromises()

    await wrapper.get('[data-testid="save-answer"]').trigger('click')
    await flushPromises()

    expect(wrapper.text()).toContain('已标记为待同步')
    expect(saveAnswer).not.toHaveBeenCalled()

    window.dispatchEvent(new Event('online'))
    await vi.advanceTimersByTimeAsync(5000)
    await flushPromises()

    expect(saveAnswer).toHaveBeenCalledTimes(1)
    expect(wrapper.text()).toContain('网络已恢复')
  })

  it('存在未同步答案时离开页面应触发离开保护', async () => {
    const { default: ExamAnswerView } = await import('../ExamAnswerView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/answer', name: 'exam-answer', component: ExamAnswerView },
        { path: '/result', name: 'exam-result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({
      name: 'exam-answer',
      query: {
        sessionCode: 'SESSION-001',
        sheetId: '77',
      },
      state: {
        examData: {
          sheetId: 77,
          sheetStatus: 'answering',
          startTime: '2026-03-24 10:00:00',
          deadlineTime: '2026-03-24 10:30:00',
          nowTime: '2026-03-24 10:01:00',
          questions: [
            {
              paperQuestionId: 1,
              questionType: 'single',
              sortNo: 1,
              stem: '测试题',
              score: 5,
              required: true,
              options: [
                { key: 'A', text: '选项A' },
                { key: 'B', text: '选项B' },
              ],
              userAnswer: [],
            },
          ],
        },
      },
    })
    await router.isReady()

    const wrapper = mount(ExamAnswerView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('input[type="radio"]').setValue(true)
    await flushPromises()

    const event = new Event('beforeunload', { cancelable: true })
    Object.defineProperty(event, 'returnValue', {
      configurable: true,
      writable: true,
      value: '',
    })

    window.dispatchEvent(event)

    expect((event as unknown as { returnValue?: string }).returnValue).toBe('')
  })
})
