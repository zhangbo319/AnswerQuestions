export interface ApiResponse<T> {
  code: number
  msg: string
  data: T
}

export interface PageResponse<T> {
  total: number
  records: T[]
}

export interface SessionSendCardBatchSummary {
  batchNo: string
  sessionId: number
  totalCount: number
  successCount: number
  failedCount: number
  batchStatus: string
  latestErrorCode: number | null
  latestRawErrorCode: string | null
  latestErrorMessage: string | null
  startedAt: string | null
  finishedAt: string | null
}

export interface SessionSendCardBatchLogItem {
  receiverId: number
  operationType: string
  success: boolean
  cardMessageId: string
  errorMessage: string
  errorCode: number | null
  rawErrorCode: string | null
  batchNo: string
  createdAt: string
}

export interface SessionSendCardBatchRetryItem {
  receiverId: number
  success: boolean
  receiveStatus: string
  cardMessageId: string | null
  errorMessage: string | null
  errorCode: number | null
}

export interface SessionSendCardBatchRetryResult {
  totalCount: number
  successCount: number
  failedCount: number
  batchNo: string
  success: boolean
  items: SessionSendCardBatchRetryItem[]
}
