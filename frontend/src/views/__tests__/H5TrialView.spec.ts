import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { defineComponent } from 'vue'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const streamCurrentQuestion = vi.fn()
const submitCurrentAnswer = vi.fn()
const confirmNext = vi.fn()

vi.mock('../../api/h5', () => ({
  streamCurrentQuestion,
  submitCurrentAnswer,
  confirmNext,
}))

vi.mock('../../constants/typewriter', () => ({
  TYPEWRITER_STEM_SPEED: 0,
  TYPEWRITER_OPTION_SPEED: 0,
  TYPEWRITER_ANSWER_SPEED: 0,
  TYPEWRITER_ANALYSIS_SPEED: 0,
  TYPEWRITER_TEST_SPEED: 0,
}))

describe('H5TrialView', () => {
  beforeEach(() => {
    sessionStorage.clear()
    streamCurrentQuestion.mockReset()
    submitCurrentAnswer.mockReset()
    confirmNext.mockReset()
    vi.useFakeTimers()
  })

  it('倒计时归零后应自动跳转到结果页', async () => {
    streamCurrentQuestion.mockImplementation(
      async (_sessionCode: string, _sheetId: number, onEvent: (event: unknown) => void) => {
        onEvent({
          event: 'question_meta',
          data: {
            sheetId: 12,
            paperQuestionId: 101,
            questionNo: 1,
            totalQuestionCount: 10,
            questionType: 'single',
            score: 5,
            remainingSeconds: 1,
          },
        })
        onEvent({ event: 'question_chunk', data: '测试题目' })
        onEvent({ event: 'question_option', data: { key: 'A', text: '选项 A' } })
      },
    )

    sessionStorage.setItem(
      'h5-trial-entry',
      JSON.stringify({
        sessionCode: 'SESSION-001',
        sheetId: 12,
        name: '张三',
        mobile: '13800000000',
      }),
    )

    const { default: H5TrialView } = await import('../H5TrialView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/', name: 'entry', component: defineComponent({ template: '<div>entry</div>' }) },
        { path: '/trial', name: 'trial', component: H5TrialView },
        { path: '/result', name: 'result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({ name: 'trial', query: { sessionCode: 'SESSION-001', sheetId: '12' } })
    await router.isReady()

    mount(H5TrialView, {
      global: {
        plugins: [router],
      },
    })

    await Promise.resolve()
    await Promise.resolve()
    await vi.advanceTimersByTimeAsync(1000)

    expect(router.currentRoute.value.name).toBe('result')
    expect(router.currentRoute.value.query.sessionCode).toBe('SESSION-001')
    expect(router.currentRoute.value.query.sheetId).toBe('12')
  })

  it('提交当前题失败后应保留作答并展示重试提示', async () => {
    streamCurrentQuestion.mockImplementation(
      async (_sessionCode: string, _sheetId: number, onEvent: (event: unknown) => void) => {
        onEvent({
          event: 'question_meta',
          data: {
            sheetId: 12,
            paperQuestionId: 101,
            questionNo: 1,
            totalQuestionCount: 10,
            questionType: 'single',
            score: 5,
            remainingSeconds: 120,
          },
        })
        onEvent({ event: 'question_chunk', data: '测试题目' })
        onEvent({ event: 'question_option', data: { key: 'A', text: '选项 A' } })
        onEvent({ event: 'question_option', data: { key: 'B', text: '选项 B' } })
      },
    )
    submitCurrentAnswer.mockRejectedValue(new Error('当前题提交失败，请重试'))

    const { default: H5TrialView } = await import('../H5TrialView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/', name: 'entry', component: defineComponent({ template: '<div>entry</div>' }) },
        { path: '/trial', name: 'trial', component: H5TrialView },
        { path: '/result', name: 'result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({ name: 'trial', query: { sessionCode: 'SESSION-001', sheetId: '12' } })
    await router.isReady()

    const wrapper = mount(H5TrialView, {
      global: {
        plugins: [router],
      },
    })
    await Promise.resolve()
    await Promise.resolve()

    await wrapper.get('input[type="radio"]').setValue(true)
    await wrapper.get('[data-testid="submit-current-answer"]').trigger('click')
    await Promise.resolve()
    await Promise.resolve()

    expect(wrapper.text()).toContain('当前题提交失败，请重试')
    expect((wrapper.get('input[type="radio"]').element as HTMLInputElement).checked).toBe(true)
  })

  it('确认下一题失败后应保留反馈并停留在当前题', async () => {
    streamCurrentQuestion.mockImplementation(
      async (_sessionCode: string, _sheetId: number, onEvent: (event: unknown) => void) => {
        onEvent({
          event: 'question_meta',
          data: {
            sheetId: 12,
            paperQuestionId: 101,
            questionNo: 1,
            totalQuestionCount: 10,
            questionType: 'single',
            score: 5,
            remainingSeconds: 120,
          },
        })
        onEvent({ event: 'question_chunk', data: '测试题目' })
        onEvent({ event: 'question_option', data: { key: 'A', text: '选项 A' } })
        onEvent({ event: 'question_option', data: { key: 'B', text: '选项 B' } })
      },
    )
    submitCurrentAnswer.mockImplementation(async (_payload: unknown, onEvent: (event: unknown) => void) => {
      onEvent({
        event: 'answer_meta',
        data: {
          sheetId: 12,
          paperQuestionId: 101,
          hasNextQuestion: true,
          manualReviewRequired: false,
        },
      })
      onEvent({ event: 'correct_answer_chunk', data: 'A' })
      onEvent({ event: 'analysis_chunk', data: '解析内容' })
      onEvent({ event: 'score_chunk', data: 5 })
    })
    confirmNext.mockRejectedValue(new Error('进入下一题失败，请重试'))

    const { default: H5TrialView } = await import('../H5TrialView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/', name: 'entry', component: defineComponent({ template: '<div>entry</div>' }) },
        { path: '/trial', name: 'trial', component: H5TrialView },
        { path: '/result', name: 'result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({ name: 'trial', query: { sessionCode: 'SESSION-001', sheetId: '12' } })
    await router.isReady()

    const wrapper = mount(H5TrialView, {
      global: {
        plugins: [router],
      },
    })
    await Promise.resolve()
    await Promise.resolve()

    await wrapper.get('input[type="radio"]').setValue(true)
    await wrapper.get('[data-testid="submit-current-answer"]').trigger('click')
    await flushPromises()
    await wrapper.get('[data-testid="confirm-next-question"]').trigger('click')
    await flushPromises()

    expect(wrapper.text()).toContain('进入下一题失败，请重试')
    expect(wrapper.text()).toContain('解析内容')
    expect(router.currentRoute.value.name).toBe('trial')
  })

  it('题目流首次失败后应自动重连并恢复当前题', async () => {
    streamCurrentQuestion
      .mockRejectedValueOnce(new Error('网络波动'))
      .mockImplementationOnce(
        async (_sessionCode: string, _sheetId: number, onEvent: (event: unknown) => void) => {
          onEvent({
            event: 'question_meta',
            data: {
              sheetId: 12,
              paperQuestionId: 101,
              questionNo: 1,
              totalQuestionCount: 10,
              questionType: 'single',
              score: 5,
              remainingSeconds: 120,
            },
          })
          onEvent({ event: 'question_chunk', data: '自动重连后的题目' })
          onEvent({ event: 'question_option', data: { key: 'A', text: '选项 A' } })
        },
      )

    const { default: H5TrialView } = await import('../H5TrialView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/', name: 'entry', component: defineComponent({ template: '<div>entry</div>' }) },
        { path: '/trial', name: 'trial', component: H5TrialView },
        { path: '/result', name: 'result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({ name: 'trial', query: { sessionCode: 'SESSION-001', sheetId: '12' } })
    await router.isReady()

    const wrapper = mount(H5TrialView, {
      global: {
        plugins: [router],
      },
    })

    await Promise.resolve()
    await vi.advanceTimersByTimeAsync(1000)
    await Promise.resolve()
    await Promise.resolve()

    expect(streamCurrentQuestion).toHaveBeenCalledTimes(2)
    expect(wrapper.text()).toContain('自动重连后的题目')
    expect(wrapper.text()).toContain('已自动恢复')
  })

  it('题目流连续失败后应进行多次自动重连再恢复', async () => {
    streamCurrentQuestion
      .mockRejectedValueOnce(new Error('网络波动1'))
      .mockRejectedValueOnce(new Error('网络波动2'))
      .mockImplementationOnce(
        async (_sessionCode: string, _sheetId: number, onEvent: (event: unknown) => void) => {
          onEvent({
            event: 'question_meta',
            data: {
              sheetId: 12,
              paperQuestionId: 101,
              questionNo: 1,
              totalQuestionCount: 10,
              questionType: 'single',
              score: 5,
              remainingSeconds: 120,
            },
          })
          onEvent({ event: 'question_chunk', data: '第三次恢复后的题目' })
        },
      )

    const { default: H5TrialView } = await import('../H5TrialView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/', name: 'entry', component: defineComponent({ template: '<div>entry</div>' }) },
        { path: '/trial', name: 'trial', component: H5TrialView },
        { path: '/result', name: 'result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({ name: 'trial', query: { sessionCode: 'SESSION-001', sheetId: '12' } })
    await router.isReady()

    const wrapper = mount(H5TrialView, {
      global: {
        plugins: [router],
      },
    })

    await Promise.resolve()
    await vi.advanceTimersByTimeAsync(1000)
    await Promise.resolve()
    await vi.advanceTimersByTimeAsync(2000)
    await Promise.resolve()
    await Promise.resolve()

    expect(streamCurrentQuestion).toHaveBeenCalledTimes(3)
    expect(wrapper.text()).toContain('第三次恢复后的题目')
    expect(wrapper.text()).toContain('已自动恢复')
  })

  it('离线后恢复在线应展示网络恢复提示', async () => {
    streamCurrentQuestion.mockImplementation(
      async (_sessionCode: string, _sheetId: number, onEvent: (event: unknown) => void) => {
        onEvent({
          event: 'question_meta',
          data: {
            sheetId: 12,
            paperQuestionId: 101,
            questionNo: 1,
            totalQuestionCount: 10,
            questionType: 'single',
            score: 5,
            remainingSeconds: 120,
          },
        })
        onEvent({ event: 'question_chunk', data: '测试题目' })
      },
    )

    const { default: H5TrialView } = await import('../H5TrialView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/', name: 'entry', component: defineComponent({ template: '<div>entry</div>' }) },
        { path: '/trial', name: 'trial', component: H5TrialView },
        { path: '/result', name: 'result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({ name: 'trial', query: { sessionCode: 'SESSION-001', sheetId: '12' } })
    await router.isReady()

    const wrapper = mount(H5TrialView, {
      global: { plugins: [router] },
    })
    await Promise.resolve()
    await Promise.resolve()

    window.dispatchEvent(new Event('offline'))
    await Promise.resolve()
    expect(wrapper.text()).toContain('当前网络已断开')

    window.dispatchEvent(new Event('online'))
    await Promise.resolve()
    expect(wrapper.text()).toContain('网络已恢复')
  })

  it('题目流最终失败后应支持手动重试当前题', async () => {
    streamCurrentQuestion
      .mockRejectedValueOnce(new Error('网络波动1'))
      .mockRejectedValueOnce(new Error('网络波动2'))
      .mockRejectedValueOnce(new Error('网络波动3'))
      .mockRejectedValueOnce(new Error('网络波动4'))
      .mockImplementationOnce(
        async (_sessionCode: string, _sheetId: number, onEvent: (event: unknown) => void) => {
          onEvent({
            event: 'question_meta',
            data: {
              sheetId: 12,
              paperQuestionId: 101,
              questionNo: 1,
              totalQuestionCount: 10,
              questionType: 'single',
              score: 5,
              remainingSeconds: 120,
            },
          })
          onEvent({ event: 'question_chunk', data: '手动重试后的题目' })
        },
      )

    const { default: H5TrialView } = await import('../H5TrialView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/', name: 'entry', component: defineComponent({ template: '<div>entry</div>' }) },
        { path: '/trial', name: 'trial', component: H5TrialView },
        { path: '/result', name: 'result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({ name: 'trial', query: { sessionCode: 'SESSION-001', sheetId: '12' } })
    await router.isReady()

    const wrapper = mount(H5TrialView, {
      global: {
        plugins: [router],
      },
    })

    await Promise.resolve()
    await vi.advanceTimersByTimeAsync(1000)
    await Promise.resolve()
    await vi.advanceTimersByTimeAsync(2000)
    await Promise.resolve()
    await vi.advanceTimersByTimeAsync(3000)
    await Promise.resolve()
    await Promise.resolve()

    expect(wrapper.text()).toContain('网络波动4')
    await wrapper.get('[data-testid="retry-question-stream"]').trigger('click')
    await Promise.resolve()
    await Promise.resolve()

    expect(streamCurrentQuestion).toHaveBeenCalledTimes(5)
    expect(wrapper.text()).toContain('手动重试后的题目')
  })

  it('离线提交当前题后恢复在线应自动继续提交', async () => {
    streamCurrentQuestion.mockImplementation(
      async (_sessionCode: string, _sheetId: number, onEvent: (event: unknown) => void) => {
        onEvent({
          event: 'question_meta',
          data: {
            sheetId: 12,
            paperQuestionId: 101,
            questionNo: 1,
            totalQuestionCount: 10,
            questionType: 'single',
            score: 5,
            remainingSeconds: 120,
          },
        })
        onEvent({ event: 'question_chunk', data: '测试题目' })
        onEvent({ event: 'question_option', data: { key: 'A', text: '选项 A' } })
      },
    )
    submitCurrentAnswer.mockImplementation(async (_payload: unknown, onEvent: (event: unknown) => void) => {
      onEvent({
        event: 'answer_meta',
        data: {
          sheetId: 12,
          paperQuestionId: 101,
          hasNextQuestion: true,
          manualReviewRequired: false,
        },
      })
      onEvent({ event: 'correct_answer_chunk', data: 'A' })
      onEvent({ event: 'analysis_chunk', data: '恢复后自动提交成功' })
      onEvent({ event: 'score_chunk', data: 5 })
    })

    const { default: H5TrialView } = await import('../H5TrialView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/', name: 'entry', component: defineComponent({ template: '<div>entry</div>' }) },
        { path: '/trial', name: 'trial', component: H5TrialView },
        { path: '/result', name: 'result', component: defineComponent({ template: '<div>result</div>' }) },
      ],
    })
    router.push({ name: 'trial', query: { sessionCode: 'SESSION-001', sheetId: '12' } })
    await router.isReady()

    const wrapper = mount(H5TrialView, {
      global: { plugins: [router] },
    })
    await Promise.resolve()
    await Promise.resolve()

    window.dispatchEvent(new Event('offline'))
    await Promise.resolve()
    await wrapper.get('input[type="radio"]').setValue(true)
    await wrapper.get('[data-testid="submit-current-answer"]').trigger('click')
    await Promise.resolve()

    expect(wrapper.text()).toContain('恢复后将自动继续提交本题')
    expect(submitCurrentAnswer).not.toHaveBeenCalled()

    window.dispatchEvent(new Event('online'))
    await flushPromises()

    expect(submitCurrentAnswer).toHaveBeenCalledTimes(1)
    expect(wrapper.text()).toContain('恢复后自动提交成功')
  })
})
