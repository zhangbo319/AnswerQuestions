export interface ApiResponse<T> {
  code: number
  msg: string
  data: T
}

export interface PageResponse<T> {
  total: number
  records: T[]
}

export interface ImportJobListItem {
  jobId: number
  fileName: string
  fileType: string
  bankType: string
  jobStatus: string
  totalRows: number
  successRows: number
  failedRows: number
  bankId: number | null
  bankName: string | null
  retryCount: number
  retryFromJobId: number | null
}

export interface ImportJobDetail extends ImportJobListItem {
  startedAt: string | null
  finishedAt: string | null
}

export interface ImportJobErrorItem {
  id: number
  jobId: number
  rowNo: number
  columnName: string
  errorMessage: string
}

export interface ImportJobSubmitResult {
  jobId: number
  jobStatus: string
}

export interface ImportJobBatchRetryItem {
  sourceJobId: number
  newJobId: number | null
  success: boolean
  jobStatus: string | null
  errorMessage: string | null
}

export interface ImportJobBatchRetryResult {
  totalCount: number
  submittedCount: number
  failedCount: number
  items: ImportJobBatchRetryItem[]
}

export interface ImportJobErrorExportResult {
  fileName: string
  filePath: string
  success: boolean
}
