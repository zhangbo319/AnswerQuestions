import { requestAdminJson } from './adminRequest'
import type {
  ImportJobBatchRetryResult,
  ImportJobDetail,
  ImportJobErrorExportResult,
  ImportJobErrorItem,
  ImportJobListItem,
  ImportJobSubmitResult,
  PageResponse,
} from '../types/adminImportJob'

export function listImportJobs(payload: {
  keyword?: string
  bankName?: string
  jobStatus?: string
  bankType?: string
  startedAtFrom?: string
  startedAtTo?: string
  pageNo?: number
  pageSize?: number
}) {
  return requestAdminJson<PageResponse<ImportJobListItem>>('/admin/question-bank/import-job/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getImportJobDetail(jobId: number) {
  return requestAdminJson<ImportJobDetail>(`/admin/question-bank/import-job/${jobId}`, {
    method: 'GET',
  })
}

export function retryImportJob(jobId: number) {
  return requestAdminJson<ImportJobSubmitResult>(`/admin/question-bank/import-job/retry/${jobId}`, {
    method: 'POST',
  })
}

export function batchRetryImportJobs(jobIds: number[]) {
  return requestAdminJson<ImportJobBatchRetryResult>('/admin/question-bank/import-job/retry/batch', {
    method: 'POST',
    body: JSON.stringify({ jobIds }),
  })
}

export function listImportJobErrors(payload: {
  jobId: number
  rowNo?: number
  columnName?: string
  pageNo?: number
  pageSize?: number
}) {
  return requestAdminJson<PageResponse<ImportJobErrorItem>>('/admin/question-bank/import-error/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function exportImportJobErrors(jobId: number) {
  return requestAdminJson<ImportJobErrorExportResult>(`/admin/question-bank/import-error/export/${jobId}`, {
    method: 'GET',
  })
}
