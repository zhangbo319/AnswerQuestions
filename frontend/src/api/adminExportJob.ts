import { requestAdminJson } from './adminRequest'
import type {
  PageResponse,
  ReportExportJobDetail,
  ReportExportJobBatchCancelResult,
  ReportExportJobBatchRetryResult,
  ReportExportJobListItem,
  ReportExportJobLogItem,
  ReportExportJobLogQuery,
  ReportExportJobSubmitResult,
} from '../types/adminExportJob'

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
  return requestAdminJson<PageResponse<ReportExportJobListItem>>('/admin/report/export-job/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getReportExportJobDetail(jobId: number) {
  return requestAdminJson<ReportExportJobDetail>(`/admin/report/export-job/${jobId}`, {
    method: 'GET',
  })
}

export function listReportExportJobLogs(jobId: number) {
  return requestAdminJson<ReportExportJobLogItem[]>(`/admin/report/export-job/logs/${jobId}`, {
    method: 'GET',
  })
}

export function listReportExportJobLogsByQuery(payload: ReportExportJobLogQuery) {
  return requestAdminJson<PageResponse<ReportExportJobLogItem>>('/admin/report/export-job/log/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function retryReportExportJob(jobId: number) {
  return requestAdminJson<ReportExportJobSubmitResult>(`/admin/report/export-job/retry/${jobId}`, {
    method: 'POST',
  })
}

export function cancelReportExportJob(jobId: number) {
  return requestAdminJson<ReportExportJobSubmitResult>(`/admin/report/export-job/cancel/${jobId}`, {
    method: 'POST',
  })
}

export function batchRetryReportExportJobs(jobIds: number[]) {
  return requestAdminJson<ReportExportJobBatchRetryResult>('/admin/report/export-job/retry/batch', {
    method: 'POST',
    body: JSON.stringify({ jobIds }),
  })
}

export function batchCancelReportExportJobs(jobIds: number[]) {
  return requestAdminJson<ReportExportJobBatchCancelResult>('/admin/report/export-job/cancel/batch', {
    method: 'POST',
    body: JSON.stringify({ jobIds }),
  })
}
