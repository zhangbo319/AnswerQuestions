export interface ApiResponse<T> {
  code: number
  msg: string
  data: T
}

export interface H5StartPayload {
  name: string
  mobile: string
}

export interface H5StartData {
  sheetId: number
  name: string
  mobile: string
  startTime: string
  deadlineTime: string
  interactiveMode: boolean
}

export interface QuestionOption {
  key: string
  text: string
}

export interface QuestionMeta {
  sheetId: number
  paperQuestionId: number
  questionNo: number
  totalQuestionCount: number
  questionType: string
  score: number
  remainingSeconds: number
}

export interface InteractiveQuestion {
  sheetId: number
  paperQuestionId: number
  questionNo: number
  totalQuestionCount: number
  questionType: string
  score: number
  remainingSeconds: number
  stem: string
  options: QuestionOption[]
}

export interface H5SubmitCurrentPayload {
  sessionCode: string
  sheetId: number
  paperQuestionId: number
  questionType: string
  userAnswer: string[]
}

export interface AnswerMeta {
  sheetId: number
  paperQuestionId: number
  hasNextQuestion: boolean
  manualReviewRequired: boolean
}

export interface InteractiveFeedback {
  sheetId: number
  paperQuestionId: number
  correctAnswers: string[]
  analysis: string
  score: number
  hasNextQuestion: boolean
  manualReviewRequired: boolean
}

export interface H5ConfirmNextPayload {
  sessionCode: string
  sheetId: number
}

export interface H5ConfirmNextData {
  sheetId: number
  currentQuestionIndex: number
  hasNextQuestion: boolean
  finished: boolean
}

export interface H5ResultData {
  sheetId: number
  name: string
  mobile: string
  sheetStatus: string
  objectiveScore: number
  subjectiveScore: number
  finalScore: number
  reviewPending: boolean
  submitTime: string
}

export interface SseEvent<T = unknown> {
  event: string
  data: T
  raw: string
}
