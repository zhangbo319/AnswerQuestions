export interface ApiResponse<T> {
  code: number
  msg: string
  data: T
}

export interface PageResponse<T> {
  total: number
  records: T[]
}

export interface ReportSummary {
  sessionId: number
  paperName: string
  receiverCount: number
  submittedCount: number
  passCount: number
  failCount: number
  highestScore: number
  lowestScore: number
  avgScore: number
}

export interface ReportQuestionStat {
  paperQuestionId: number
  questionType: string
  correctRate: number
  wrongRate: number
  optionDistribution: Record<string, number>
}

export interface ReportSubjectiveStat {
  paperQuestionId: number
  questionType: string
  reviewedCount: number
  pendingCount: number
  avgScore: number
  highestScore: number
  lowestScore: number
}
