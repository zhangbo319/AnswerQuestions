export interface ApiResponse<T> {
  code: number
  msg: string
  data: T
}

export interface PageResponse<T> {
  total: number
  records: T[]
}

export interface QuestionBankListItem {
  id: number
  bankName: string
  bankType: string
  sourceType: string
  status: number
}

export interface QuestionBankSavePayload {
  id: number | null
  bankName: string
  bankType: string
  sourceType: string
  status: number
}

export interface QuestionBankQuestionOption {
  optionKey: string
  optionText: string
  sortNo: number
}

export interface QuestionBankQuestionItem {
  id: number
  questionType: string
  stem: string
  correctAnswer: string
  analysis: string
  score: number
  categoryId: number | null
  requiredFlag: number
  sortNo: number
  options: QuestionBankQuestionOption[]
}

export interface QuestionBankDetail {
  id: number
  bankName: string
  bankType: string
  sourceType: string
  status: number
  questions: QuestionBankQuestionItem[]
}

export interface QuestionBankQuestionQueryPayload {
  bankId: number
  pageNo?: number
  pageSize?: number
}

export interface QuestionBankQuestionSavePayload {
  bankId: number
  questions: Array<{
    questionType: string
    stem: string
    correctAnswer: string
    analysis: string
    score: number
    categoryId: number | null
    requiredFlag: number
    sortNo: number
    options: Array<{
      optionKey: string
      optionText: string
      sortNo: number
    }>
  }>
}

export interface QuestionBankImportTaskSubmitResult {
  jobId: number
  jobStatus: string
}
