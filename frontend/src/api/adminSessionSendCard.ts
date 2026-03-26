import type {
  ApiResponse,
  PageResponse,
  SessionSendCardBatchLogItem,
  SessionSendCardBatchRetryResult,
  SessionSendCardBatchSummary,
} from '../types/adminSessionSendCard'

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

export function listSendCardBatches(payload: {
  sessionId?: number
  batchNo?: string
  hasFailed?: boolean
  errorCode?: number
  rawErrorCode?: string
  batchStatus?: string
  pageNo?: number
  pageSize?: number
}) {
  return requestJson<PageResponse<SessionSendCardBatchSummary>>('/admin/session/send-card/batch/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getSendCardBatchSummary(batchNo: string) {
  return requestJson<SessionSendCardBatchSummary>(`/admin/session/send-card/batch-summary/${encodeURIComponent(batchNo)}`, {
    method: 'GET',
  })
}

export function listSendCardBatchLogs(payload: {
  batchNo: string
  success?: boolean
  errorCode?: number
  rawErrorCode?: string
  createdAtFrom?: string
  createdAtTo?: string
  pageNo?: number
  pageSize?: number
}) {
  return requestJson<PageResponse<SessionSendCardBatchLogItem>>('/admin/session/send-card/batch-log/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function batchRetrySendCards(receiverIds: number[]) {
  return requestJson<SessionSendCardBatchRetryResult>('/admin/session/send-card/retry/batch', {
    method: 'POST',
    body: JSON.stringify({ receiverIds }),
  })
}

export function sendAdminSessionCards(payload: {
  sessionId: number
  receiverUserIds: number[]
}) {
  return requestJson<{
    sessionId: number
    sentCount: number
    totalCount: number
    batchNo: string
    success: boolean
  }>('/admin/session/send-card', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}
