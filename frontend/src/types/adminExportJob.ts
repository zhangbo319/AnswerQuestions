export interface ApiResponse<T> {
  code: number
  msg: string
  data: T
}

export interface PageResponse<T> {
  total: number
  records: T[]
}

export interface ReportExportJobListItem {
  jobId: number
  sessionId: number
  exportType: string
  jobStatus: string
  fileUrl: string
  createdBy: number
  createdAt: string
  finishedAt: string | null
}

export interface ReportExportJobDetail {
  jobId: number
  sessionId: number
  exportType: string
  fileUrl: string
  jobStatus: string
  createdBy: number
  createdAt: string
  finishedAt: string | null
}

export interface ReportExportJobLogItem {
  logId: number
  jobId: number
  operationType: string
  operatorId: number
  contentJson: string
  createdAt: string
}

export interface ReportExportJobLogQuery {
  jobId: number
  operationType?: string
  createdAtFrom?: string
  createdAtTo?: string
  pageNo?: number
  pageSize?: number
}

export interface ReportExportJobSubmitResult {
  jobId: number
  jobStatus: string
}

export interface ReportExportJobBatchRetryItem {
  sourceJobId: number
  newJobId: number | null
  success: boolean
  jobStatus: string | null
  errorMessage: string | null
}

export interface ReportExportJobBatchRetryResult {
  totalCount: number
  submittedCount: number
  failedCount: number
  items: ReportExportJobBatchRetryItem[]
}

export interface ReportExportJobBatchCancelItem {
  sourceJobId: number
  success: boolean
  jobStatus: string | null
  errorMessage: string | null
}

export interface ReportExportJobBatchCancelResult {
  totalCount: number
  cancelledCount: number
  failedCount: number
  items: ReportExportJobBatchCancelItem[]
}
