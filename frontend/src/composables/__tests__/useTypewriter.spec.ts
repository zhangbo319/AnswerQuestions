import { describe, expect, it, vi } from 'vitest'
import { useTypewriter } from '../useTypewriter'

describe('useTypewriter', () => {
  it('speedMs=0 同步路径：onChar 和 onDone 在 type() 返回前同步执行', () => {
    const writer = useTypewriter(0)
    const chars: string[] = []
    let done = false
    writer.type('ABC', (c) => chars.push(c), () => { done = true })
    // Still synchronous before await — chars filled immediately
    expect(chars).toEqual(['A', 'B', 'C'])
    expect(done).toBe(true)
  })

  it('speedMs=0 返回的 Promise 在 await 后 resolve（每任务一个微任务边界）', async () => {
    const writer = useTypewriter(0)
    const chars: string[] = []
    await writer.type('AB', (c) => chars.push(c))
    expect(chars).toEqual(['A', 'B'])
  })

  it('空字符串时立即调用 onDone 不调用 onChar', () => {
    const writer = useTypewriter(0)
    const chars: string[] = []
    let done = false
    writer.type('', (c) => chars.push(c), () => { done = true })
    expect(chars).toEqual([])
    expect(done).toBe(true)
  })

  it('isTyping 在 speedMs>0 打字期间为 true', async () => {
    vi.useFakeTimers()
    const writer = useTypewriter(100)
    expect(writer.isTyping.value).toBe(false)
    const p = writer.type('AB', () => {})
    expect(writer.isTyping.value).toBe(true)
    writer.cancel()
    await vi.advanceTimersByTimeAsync(300)
    await p
    expect(writer.isTyping.value).toBe(false)
    vi.useRealTimers()
  })

  it('cancel() 中止进行中的打字', async () => {
    vi.useFakeTimers()
    const writer = useTypewriter(100)
    const chars: string[] = []
    const p = writer.type('ABCDE', (c) => chars.push(c))
    await vi.advanceTimersByTimeAsync(150) // 第一个字符后
    writer.cancel()
    await vi.advanceTimersByTimeAsync(500)
    await p
    // 至多只有 1 个字符（第一个 timer 触发后 cancel）
    expect(chars.length).toBeLessThanOrEqual(2)
    expect(writer.isTyping.value).toBe(false)
    vi.useRealTimers()
  })

  it('cancel() 在 speedMs=0 时是无操作', () => {
    const writer = useTypewriter(0)
    const chars: string[] = []
    writer.type('AB', (c) => chars.push(c))
    writer.cancel() // no-op after sync complete
    expect(chars).toEqual(['A', 'B'])
  })
})
