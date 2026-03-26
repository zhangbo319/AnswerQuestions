export interface ApiResponse<T> {
  code: number
  msg: string
  data: T
}

export interface PageResponse<T> {
  total: number
  records: T[]
}

export interface ReviewListItem {
  sheetId: number
  userId: number
  userName: string
  employeeNo: string
  departmentName: string
  pendingCount: number
  finalScore: number
  sheetStatus: string
  entryType: string
}

export interface ReviewQuestionDetail {
  answerItemId: number
  paperQuestionId: number
  questionType: string
  questionSortNo: number
  stem: string
  userAnswer: string
  manualScore: number
  finalScore: number
  reviewPending: boolean
  latestCommentText: string
  currentReviewRound: number
  historyCount: number
}

export interface ReviewDetail {
  sheetId: number
  userId: number
  userName: string
  employeeNo: string
  departmentName: string
  finalScore: number
  sheetStatus: string
  questions: ReviewQuestionDetail[]
}

export interface ReviewHistoryItem {
  scoreRecordId: number
  reviewerId: number
  reviewerName: string
  score: number
  commentText: string
  reviewRound: number
  effective: boolean
  scoredAt: string
}

export interface ReviewScoreResult {
  answerItemId: number
  scoreRecordId: number
  effectiveScore: number
  sheetStatus: string
  reviewPending: boolean
}

export interface ReviewReopenResult {
  answerItemId: number
  nextReviewRound: number
  sheetStatus: string
  reviewPending: boolean
}
