import { requestAdminForm, requestAdminJson } from './adminRequest'
import type {
  AdminSessionActionResult,
  AdminSessionDetail,
  AdminSessionListItem,
  AdminSessionPublishCheckResult,
  AdminSessionReceiverImportResult,
  AdminSessionReceiverListItem,
  AdminSessionSavePayload,
  PageResponse,
} from '../types/adminSession'

export function listAdminSessions(payload: {
  keyword?: string
  status?: string
  pageNo?: number
  pageSize?: number
}) {
  return requestAdminJson<PageResponse<AdminSessionListItem>>('/admin/session/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getAdminSessionDetail(sessionId: number) {
  return requestAdminJson<AdminSessionDetail>(`/admin/session/${sessionId}`, {
    method: 'GET',
  })
}

export function saveAdminSession(payload: AdminSessionSavePayload) {
  return requestAdminJson<number>('/admin/session/save', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function closeAdminSession(sessionId: number, reason: string) {
  return requestAdminJson<AdminSessionActionResult>('/admin/session/close', {
    method: 'POST',
    body: JSON.stringify({ sessionId, reason }),
  })
}

export function publishCheckAdminSession(sessionId: number) {
  return requestAdminJson<AdminSessionPublishCheckResult>('/admin/session/publish-check', {
    method: 'POST',
    body: JSON.stringify({ sessionId }),
  })
}

export function publishAdminSession(sessionId: number) {
  return requestAdminJson<AdminSessionActionResult>('/admin/session/publish', {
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
  return requestAdminJson<PageResponse<AdminSessionReceiverListItem>>('/admin/session/receiver/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function importAdminSessionReceivers(payload: {
  sessionId: number
  userIds: number[]
}) {
  return requestAdminJson<AdminSessionReceiverImportResult>('/admin/session/receiver/import', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function importAdminSessionReceiversByFile(payload: {
  sessionId: number
  file: File
}) {
  const formData = new FormData()
  formData.append('sessionId', String(payload.sessionId))
  formData.append('file', payload.file)
  return requestAdminForm<AdminSessionReceiverImportResult>('/admin/session/receiver/import', formData)
}
