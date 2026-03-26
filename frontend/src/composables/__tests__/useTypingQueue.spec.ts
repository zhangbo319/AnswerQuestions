import { flushPromises } from '@vue/test-utils'
import { describe, expect, it, vi } from 'vitest'
import { useTypingQueue } from '../useTypingQueue'

describe('useTypingQueue', () => {
  it('串行执行队列任务，按顺序调用 onChar', async () => {
    const queue = useTypingQueue()
    const log: string[] = []
    queue.enqueue({ text: 'AB', onChar: (c) => log.push('q1:' + c), speedMs: 0 })
    queue.enqueue({ text: 'C', onChar: (c) => log.push('q2:' + c), speedMs: 0 })
    await flushPromises()
    expect(log).toEqual(['q1:A', 'q1:B', 'q2:C'])
  })

  it('onDone 在任务完成后被调用', async () => {
    const queue = useTypingQueue()
    const done: string[] = []
    queue.enqueue({ text: 'AB', onChar: () => {}, speedMs: 0, onDone: () => done.push('t1') })
    queue.enqueue({ text: 'C', onChar: () => {}, speedMs: 0, onDone: () => done.push('t2') })
    await flushPromises()
    expect(done).toEqual(['t1', 't2'])
  })

  it('flush() 清空待处理队列', async () => {
    vi.useFakeTimers()
    const queue = useTypingQueue()
    const log: string[] = []
    // 第一个任务使用慢速（100ms/字）
    queue.enqueue({ text: 'ABCDE', onChar: (c) => log.push(c), speedMs: 100 })
    queue.enqueue({ text: 'XYZ', onChar: (c) => log.push(c), speedMs: 100 })
    // flush 在第一个字符之前
    queue.flush()
    await vi.advanceTimersByTimeAsync(1000)
    expect(log).toEqual([]) // 无任何字符输出
    vi.useRealTimers()
  })

  it('flush() 后 enqueue 的新任务正常执行', async () => {
    vi.useFakeTimers()
    const queue = useTypingQueue()
    const log: string[] = []
    queue.enqueue({ text: 'OLD', onChar: (c) => log.push('old:' + c), speedMs: 100 })
    queue.flush()
    // 在 flush 后立即入队新任务
    queue.enqueue({ text: 'NEW', onChar: (c) => log.push('new:' + c), speedMs: 0 })
    await flushPromises()
    expect(log.filter((s) => s.startsWith('new:'))).toEqual(['new:N', 'new:E', 'new:W'])
    expect(log.filter((s) => s.startsWith('old:'))).toEqual([])
    vi.useRealTimers()
  })

  it('isRunning 在队列空时为 false，运行时为 true', async () => {
    vi.useFakeTimers()
    const queue = useTypingQueue()
    expect(queue.isRunning.value).toBe(false)
    queue.enqueue({ text: 'AB', onChar: () => {}, speedMs: 100 })
    expect(queue.isRunning.value).toBe(true)
    await vi.advanceTimersByTimeAsync(300)
    await flushPromises()
    expect(queue.isRunning.value).toBe(false)
    vi.useRealTimers()
  })
})
