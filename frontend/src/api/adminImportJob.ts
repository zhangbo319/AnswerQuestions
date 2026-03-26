import type {
  ApiResponse,
  ImportJobBatchRetryResult,
  ImportJobDetail,
  ImportJobErrorExportResult,
  ImportJobErrorItem,
  ImportJobListItem,
  ImportJobSubmitResult,
  PageResponse,
} from '../types/adminImportJob'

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
  return requestJson<PageResponse<ImportJobListItem>>('/admin/question-bank/import-job/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getImportJobDetail(jobId: number) {
  return requestJson<ImportJobDetail>(`/admin/question-bank/import-job/${jobId}`, {
    method: 'GET',
  })
}

export function retryImportJob(jobId: number) {
  return requestJson<ImportJobSubmitResult>(`/admin/question-bank/import-job/retry/${jobId}`, {
    method: 'POST',
  })
}

export function batchRetryImportJobs(jobIds: number[]) {
  return requestJson<ImportJobBatchRetryResult>('/admin/question-bank/import-job/retry/batch', {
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
  return requestJson<PageResponse<ImportJobErrorItem>>('/admin/question-bank/import-error/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function exportImportJobErrors(jobId: number) {
  return requestJson<ImportJobErrorExportResult>(`/admin/question-bank/import-error/export/${jobId}`, {
    method: 'GET',
  })
}
