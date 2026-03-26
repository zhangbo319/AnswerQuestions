import type {
  AccessCheckData,
  ApiResponse,
  CurrentSheetData,
  ExamResultData,
  FeishuCallbackData,
  FeishuLoginUrlData,
  SaveAnswerPayload,
  StartExamData,
  SubmitExamData,
  SubmitExamPayload,
} from '../types/exam'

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

export function getFeishuLoginUrl(sessionCode: string, redirectUri: string) {
  return requestJson<FeishuLoginUrlData>(
    `/app/auth/feishu/login-url?sessionCode=${encodeURIComponent(sessionCode)}&redirectUri=${encodeURIComponent(redirectUri)}`,
    { method: 'GET' },
  )
}

export function completeFeishuCallback(code: string, state: string) {
  return requestJson<FeishuCallbackData>(
    `/app/auth/feishu/callback?code=${encodeURIComponent(code)}&state=${encodeURIComponent(state)}`,
    { method: 'GET' },
  )
}

export function accessCheck(sessionCode: string) {
  return requestJson<AccessCheckData>(`/app/session/${sessionCode}/access-check`, {
    method: 'GET',
  })
}

export function startExam(sessionCode: string) {
  return requestJson<StartExamData>(`/app/session/${sessionCode}/start`, {
    method: 'POST',
  })
}

export function getCurrentSheet(sessionCode: string) {
  return requestJson<CurrentSheetData>(`/app/sheet/current/${sessionCode}`, {
    method: 'GET',
  })
}

export function saveAnswer(payload: SaveAnswerPayload) {
  return requestJson<number>('/app/answer/save', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function submitExam(payload: SubmitExamPayload) {
  return requestJson<SubmitExamData>('/app/answer/submit', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getExamResult(sessionCode: string) {
  return requestJson<ExamResultData>(`/app/result/${sessionCode}`, {
    method: 'GET',
  })
}
