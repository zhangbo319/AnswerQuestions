import type {
  AdminSessionActionResult,
  AdminSessionDetail,
  AdminSessionListItem,
  AdminSessionPublishCheckResult,
  AdminSessionReceiverImportResult,
  AdminSessionReceiverListItem,
  AdminSessionSavePayload,
  ApiResponse,
  PageResponse,
} from '../types/adminSession'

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

export function listAdminSessions(payload: {
  keyword?: string
  status?: string
  pageNo?: number
  pageSize?: number
}) {
  return requestJson<PageResponse<AdminSessionListItem>>('/admin/session/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getAdminSessionDetail(sessionId: number) {
  return requestJson<AdminSessionDetail>(`/admin/session/${sessionId}`, {
    method: 'GET',
  })
}

export function saveAdminSession(payload: AdminSessionSavePayload) {
  return requestJson<number>('/admin/session/save', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function closeAdminSession(sessionId: number, reason: string) {
  return requestJson<AdminSessionActionResult>('/admin/session/close', {
    method: 'POST',
    body: JSON.stringify({ sessionId, reason }),
  })
}

export function publishCheckAdminSession(sessionId: number) {
  return requestJson<AdminSessionPublishCheckResult>('/admin/session/publish-check', {
    method: 'POST',
    body: JSON.stringify({ sessionId }),
  })
}

export function publishAdminSession(sessionId: number) {
  return requestJson<AdminSessionActionResult>('/admin/session/publish', {
    method: 'POST',
    body: JSON.stringify({ sessionId }),
  })
}

export function listAdminSessionReceivers(payload: {
  sessionId: number
  keyword?: string
  receiveStatus?: string
  pageNo?: number
  pageSize?: number
}) {
  return requestJson<PageResponse<AdminSessionReceiverListItem>>('/admin/session/receiver/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function importAdminSessionReceivers(payload: {
  sessionId: number
  userIds: number[]
}) {
  return requestJson<AdminSessionReceiverImportResult>('/admin/session/receiver/import', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}
