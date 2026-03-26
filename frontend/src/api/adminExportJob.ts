import type {
  ApiResponse,
  PageResponse,
  ReportExportJobDetail,
  ReportExportJobBatchCancelResult,
  ReportExportJobBatchRetryResult,
  ReportExportJobListItem,
  ReportExportJobLogItem,
  ReportExportJobSubmitResult,
} from '../types/adminExportJob'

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

export function listReportExportJobs(payload: {
  sessionId?: number
  exportType?: string
  jobStatus?: string
  createdBy?: number
  createdAtFrom?: string
  createdAtTo?: string
  finishedAtFrom?: string
  finishedAtTo?: string
  pageNo?: number
  pageSize?: number
}) {
  return requestJson<PageResponse<ReportExportJobListItem>>('/admin/report/export-job/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getReportExportJobDetail(jobId: number) {
  return requestJson<ReportExportJobDetail>(`/admin/report/export-job/${jobId}`, {
    method: 'GET',
  })
}

export function listReportExportJobLogs(jobId: number) {
  return requestJson<ReportExportJobLogItem[]>(`/admin/report/export-job/logs/${jobId}`, {
    method: 'GET',
  })
}

export function retryReportExportJob(jobId: number) {
  return requestJson<ReportExportJobSubmitResult>(`/admin/report/export-job/retry/${jobId}`, {
    method: 'POST',
  })
}

export function cancelReportExportJob(jobId: number) {
  return requestJson<ReportExportJobSubmitResult>(`/admin/report/export-job/cancel/${jobId}`, {
    method: 'POST',
  })
}

export function batchRetryReportExportJobs(jobIds: number[]) {
  return requestJson<ReportExportJobBatchRetryResult>('/admin/report/export-job/retry/batch', {
    method: 'POST',
    body: JSON.stringify({ jobIds }),
  })
}

export function batchCancelReportExportJobs(jobIds: number[]) {
  return requestJson<ReportExportJobBatchCancelResult>('/admin/report/export-job/cancel/batch', {
    method: 'POST',
    body: JSON.stringify({ jobIds }),
  })
}
