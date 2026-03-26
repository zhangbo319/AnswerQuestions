export interface ApiResponse<T> {
  code: number
  msg: string
  data: T
}

export interface PageResponse<T> {
  total: number
  records: T[]
}

export interface PaperSavePayload {
  id: number | null
  paperName: string
  paperMode: string
  durationMinutes: number
  totalScore: number
  passScore: number
}

export interface PaperListItem {
  id: number
  paperName: string
  paperMode: string
  totalScore: number
  passScore: number
  publishStatus: string
  versionNo: number
  randomSeed: string | null
}

export interface PaperQuestionOption {
  optionKey: string
  optionText: string
  sortNo: number
}

export interface PaperQuestionOptionSavePayload {
  paperId: number
  paperQuestionId: number
  options: PaperQuestionOption[]
}

export interface PaperQuestionItem {
  id: number
  questionType: string
  stem: string
  score: number
  categoryName: string
  requiredFlag: number
  sortNo: number
  options: PaperQuestionOption[]
}

export interface PaperQuestionSaveItem {
  questionType: string
  stem: string
  score: number
  categoryName: string
  requiredFlag: number
  sortNo: number
  options: PaperQuestionOption[]
}

export interface PaperQuestionSavePayload {
  paperId: number
  questions: PaperQuestionSaveItem[]
}

export interface PaperRandomRuleItem {
  id: number
  sourceBankId: number
  questionType: string
  questionCount: number
  expectedScore: number
  sortNo: number
}

export interface PaperRandomRuleSaveItem {
  sourceBankId: number
  questionType: string
  questionCount: number
  expectedScore: number
  sortNo: number
}

export interface PaperRandomRuleSavePayload {
  paperId: number
  rules: PaperRandomRuleSaveItem[]
}

export interface PaperDetail {
  id: number
  paperName: string
  paperMode: string
  durationMinutes: number
  totalScore: number
  passScore: number
  versionNo: number
  publishStatus: string
  randomSeed: string | null
  rules: PaperRandomRuleItem[]
  questions: PaperQuestionItem[]
}

export interface PaperQuestionQueryPayload {
  paperId: number
  pageNo?: number
  pageSize?: number
}

export interface PaperRuleQueryPayload {
  paperId: number
  pageNo?: number
  pageSize?: number
}

export interface PaperPublishHistoryQueryPayload {
  paperId: number
  pageNo?: number
  pageSize?: number
}

export interface PaperPublishHistoryListItem {
  historyId: number
  paperId: number
  versionNo: number
  publishStatus: string
  randomSeed: string | null
  publishTime: string
}

export interface PaperPublishCheckResult {
  pass: boolean
  errors: string[]
}

export interface PaperPublishResult {
  paperId: number
  publishStatus: string
  versionNo: number
  randomSeed: string | null
  success: boolean
}

export interface PaperCopyVersionResult {
  sourcePaperId: number
  newPaperId: number
  versionNo: number
  publishStatus: string
  success: boolean
}
