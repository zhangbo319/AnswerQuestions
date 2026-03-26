export interface ApiResponse<T> {
  code: number
  msg: string
  data: T
}

export interface PageResponse<T> {
  total: number
  records: T[]
}

export interface AdminSessionListItem {
  id: number
  sessionName: string
  sessionCode: string
  status: string
  paperName: string
  manualClosedFlag: number
  enableH5Entry: number
  enableSseTrialMode: number
}

export interface AdminSessionDetail {
  id: number
  paperId: number
  sessionName: string
  sessionCode: string
  status: string
  bgType: string
  bgValue: string
  manualClosedFlag: number
  enableH5Entry: number
  enableSseTrialMode: number
}

export interface AdminSessionReceiverImportResult {
  sessionId: number
  importedCount: number
  totalCount: number
  success: boolean
}

export interface AdminSessionSavePayload {
  id: number | null
  paperId: number
  sessionName: string
  bgType: string
  bgValue: string
  enableH5Entry: number
  enableSseTrialMode: number
}

export interface AdminSessionActionResult {
  sessionId: number
  status: string
  manualClosedFlag: number
  success: boolean
}

export interface AdminSessionPublishCheckResult {
  pass: boolean
  errors: string[]
}

export interface AdminSessionReceiverListItem {
  receiverId: number
  userId: number
  userName: string
  employeeNo: string
  departmentName: string
  receiveStatus: string
  answerStatus: string
  cardMessageId: string
  receiveTime: string
  sendErrorMessage: string
  sendErrorCode: number | null
}
