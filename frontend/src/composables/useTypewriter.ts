import { ref } from 'vue'
import type { Ref } from 'vue'

interface TypewriterHandle {
  type(text: string, onChar: (char: string) => void, onDone?: () => void): Promise<void>
  cancel(): void
  isTyping: Ref<boolean>
}

export function useTypewriter(speedMs = 25): TypewriterHandle {
  const isTyping = ref(false)
  let cancelled = false

  async function type(
    text: string,
    onChar: (char: string) => void,
    onDone?: () => void,
  ): Promise<void> {
    isTyping.value = true
    cancelled = false

    if (speedMs === 0) {
      // 快速路径：同步 for 循环，无 setTimeout，无额外 Promise
      for (const char of text) {
        onChar(char)
      }
      onDone?.()
      isTyping.value = false
      return
    }

    // 标准路径：setTimeout 链驱动
    for (const char of text) {
      if (cancelled) {
        isTyping.value = false
        return
      }
      await new Promise<void>((resolve) => setTimeout(resolve, speedMs))
      if (cancelled) {
        isTyping.value = false
        return
      }
      onChar(char)
    }
    onDone?.()
    isTyping.value = false
  }

  function cancel() {
    cancelled = true
  }

  return { type, cancel, isTyping }
}
