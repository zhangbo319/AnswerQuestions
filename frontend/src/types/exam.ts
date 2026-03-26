export interface ApiResponse<T> {
  code: number
  msg: string
  data: T
}

export interface AccessCheckData {
  allowed: boolean
  sessionId: number
  paperName: string
  paperMode: string
  receiverStatus: string
  sheetStatus: string
  needStart: boolean
}

export interface FeishuLoginUrlData {
  loginUrl: string
  state: string
}

export interface FeishuCallbackData {
  sessionCode: string
  openId: string
  loggedIn: boolean
}

export interface QuestionOption {
  key: string
  text: string
}

export interface QuestionItem {
  paperQuestionId: number
  questionType: string
  sortNo: number
  stem: string
  score: number
  required: boolean
  options: QuestionOption[]
  userAnswer: string[]
}

export interface StartExamData {
  sheetId: number
  startTime: string
  deadlineTime: string
  durationMinutes: number
  paperMode: string
  questions: QuestionItem[]
}

export interface CurrentSheetData {
  sheetId: number
  sheetStatus: string
  startTime: string
  deadlineTime: string
  nowTime: string
  questions: QuestionItem[]
}

export interface SaveAnswerPayload {
  sheetId: number
  answers: Array<{
    paperQuestionId: number
    questionType: string
    userAnswer: string[]
  }>
}

export interface SubmitExamPayload {
  sheetId: number
  submitType: string
}

export interface SubmitExamData {
  sheetId: number
  sheetStatus: string
  objectiveScore: number
  subjectiveScore: number
  finalScore: number
  passFlag: boolean
  reviewPending: boolean
}

export interface ExamResultData {
  sheetId: number
  sheetStatus: string
  objectiveScore: number
  subjectiveScore: number
  finalScore: number
  passFlag: boolean
  reviewPending: boolean
  submitTime: string
}

export interface ExamSessionCache {
  sessionCode: string
  sheetId: number
  paperName?: string
  sheetStatus?: string
  currentIndex?: number
  answers?: Record<number, string[]>
}
