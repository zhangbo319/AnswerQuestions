import type {
  ApiResponse,
  H5ConfirmNextData,
  H5ConfirmNextPayload,
  H5ResultData,
  H5StartData,
  H5StartPayload,
  H5SubmitCurrentPayload,
  SseEvent,
} from '../types/h5'
import { consumeSse } from '../utils/sse'

async function requestJson<T>(url: string, init: RequestInit): Promise<T> {
  const response = await fetch(url, {
    ...init,
    headers: {
      'Content-Type': 'application/json',
      ...(init.headers ?? {}),
    },
  })

  const payload = (await response.json()) as ApiResponse<T>
  if (!response.ok || payload.code !== 0) {
    throw new Error(payload.msg || '请求失败')
  }
  return payload.data
}

export function startH5Trial(sessionCode: string, payload: H5StartPayload) {
  return requestJson<H5StartData>(`/app/h5/session/${sessionCode}/start`, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function streamCurrentQuestion(
  sessionCode: string,
  sheetId: number,
  onEvent: (event: SseEvent) => void,
) {
  return consumeSse(
    `/app/h5/session/${sessionCode}/stream?sheetId=${sheetId}`,
    { method: 'GET' },
    onEvent,
  )
}

export function submitCurrentAnswer(
  payload: H5SubmitCurrentPayload,
  onEvent: (event: SseEvent) => void,
) {
  return consumeSse(
    '/app/h5/answer/submit-current',
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    },
    onEvent,
  )
}

export function confirmNext(payload: H5ConfirmNextPayload) {
  return requestJson<H5ConfirmNextData>('/app/h5/answer/confirm-next', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getH5Result(sessionCode: string, sheetId: number) {
  return requestJson<H5ResultData>(
    `/app/h5/result/${sessionCode}?sheetId=${sheetId}`,
    { method: 'GET' },
  )
}
