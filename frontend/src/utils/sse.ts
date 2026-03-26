import type { SseEvent } from '../types/h5'

function parsePayload(raw: string): unknown {
  if (!raw) {
    return ''
  }
  try {
    return JSON.parse(raw)
  } catch {
    return raw
  }
}

function parseEventBlock(block: string): SseEvent | null {
  const lines = block
    .split(/\r?\n/)
    .map((line) => line.trimEnd())
    .filter(Boolean)
  if (lines.length === 0) {
    return null
  }

  let event = 'message'
  const dataParts: string[] = []
  for (const line of lines) {
    if (line.startsWith('event:')) {
      event = line.slice(6).trim()
      continue
    }
    if (line.startsWith('data:')) {
      dataParts.push(line.slice(5).trimStart())
    }
  }

  const raw = dataParts.join('\n')
  return { event, data: parsePayload(raw), raw }
}

async function parseErrorMessage(response: Response): Promise<string> {
  const text = await response.text()
  if (!text) {
    return `请求失败：${response.status}`
  }
  try {
    const parsed = JSON.parse(text) as { msg?: string }
    return parsed.msg ?? `请求失败：${response.status}`
  } catch {
    return text
  }
}

export async function consumeSse(
  input: RequestInfo | URL,
  init: RequestInit,
  onEvent: (event: SseEvent) => void,
): Promise<void> {
  const response = await fetch(input, {
    ...init,
    headers: {
      Accept: 'text/event-stream',
      ...(init.headers ?? {}),
    },
  })

  if (!response.ok) {
    throw new Error(await parseErrorMessage(response))
  }
  if (!response.body) {
    throw new Error('流式响应为空')
  }

  const reader = response.body.getReader()
  const decoder = new TextDecoder('utf-8')
  let buffer = ''

  while (true) {
    const { done, value } = await reader.read()
    buffer += decoder.decode(value ?? new Uint8Array(), { stream: !done })

    const blocks = buffer.split(/\r?\n\r?\n/)
    buffer = blocks.pop() ?? ''

    for (const block of blocks) {
      const event = parseEventBlock(block)
      if (event) {
        onEvent(event)
      }
    }

    if (done) {
      if (buffer.trim()) {
        const event = parseEventBlock(buffer)
        if (event) {
          onEvent(event)
        }
      }
      break
    }
  }
}
