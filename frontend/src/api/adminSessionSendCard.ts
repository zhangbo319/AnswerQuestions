import { requestAdminJson } from './adminRequest'
import type {
  PageResponse,
  SessionSendCardBatchLogItem,
  SessionSendCardBatchRetryResult,
  SessionSendCardBatchSummary,
} from '../types/adminSessionSendCard'

export function listSendCardBatches(payload: {
  sessionId?: number
  batchNo?: string
  hasFailed?: boolean
  errorCode?: number
  rawErrorCode?: string
  batchStatus?: string
  createdAtFrom?: string
  createdAtTo?: string
  pageNo?: number
  pageSize?: number
}) {
  return requestAdminJson<PageResponse<SessionSendCardBatchSummary>>('/admin/session/send-card/batch/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getSendCardBatchSummary(batchNo: string) {
  return requestAdminJson<SessionSendCardBatchSummary>(`/admin/session/send-card/batch-summary/${encodeURIComponent(batchNo)}`, {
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
  return requestAdminJson<PageResponse<SessionSendCardBatchLogItem>>('/admin/session/send-card/batch-log/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function batchRetrySendCards(receiverIds: number[]) {
  return requestAdminJson<SessionSendCardBatchRetryResult>('/admin/session/send-card/retry/batch', {
    method: 'POST',
    body: JSON.stringify({ receiverIds }),
  })
}

export function sendAdminSessionCards(payload: {
  sessionId: number
  receiverUserIds: number[]
}) {
  return requestAdminJson<{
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
