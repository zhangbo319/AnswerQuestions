import { ref } from 'vue'
import type { Ref } from 'vue'
import { useTypewriter } from './useTypewriter'

export interface TypingTask {
  text: string
  onChar: (char: string) => void
  speedMs?: number
  onDone?: () => void
}

interface TypingQueueHandle {
  enqueue(task: TypingTask): void
  flush(): void
  isRunning: Ref<boolean>
}

export function useTypingQueue(): TypingQueueHandle {
  const pending: TypingTask[] = []
  const isRunning = ref(false)
  let currentWriter: ReturnType<typeof useTypewriter> | null = null
  let generation = 0 // 每次 flush() 时递增，使旧 drain() 自然终止

  async function drain(gen: number): Promise<void> {
    while (pending.length > 0 && gen === generation) {
      const task = pending.shift()!
      const writer = useTypewriter(task.speedMs ?? 25)
      currentWriter = writer
      await writer.type(task.text, task.onChar, task.onDone)
      currentWriter = null
    }
    // 只有当前 generation 的 drain 才能重置 isRunning
    if (gen === generation) {
      isRunning.value = false
    }
  }

  return {
    enqueue(task: TypingTask) {
      pending.push(task)
      if (!isRunning.value) {
        isRunning.value = true
        void drain(generation)
      }
    },
    flush() {
      generation++ // 使进行中的 drain() 自然停止
      pending.splice(0)
      currentWriter?.cancel()
      currentWriter = null
      isRunning.value = false
    },
    isRunning,
  }
}
