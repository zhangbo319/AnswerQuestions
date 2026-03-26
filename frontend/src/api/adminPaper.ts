import { requestAdminJson } from './adminRequest'
import type {
  PageResponse,
  PaperDetail,
  PaperCopyVersionResult,
  PaperListItem,
  PaperPublishCheckResult,
  PaperPublishHistoryQueryPayload,
  PaperPublishHistoryListItem,
  PaperPublishResult,
  PaperQuestionItem,
  PaperQuestionQueryPayload,
  PaperQuestionOptionSavePayload,
  PaperQuestionSavePayload,
  PaperRandomRuleItem,
  PaperRuleQueryPayload,
  PaperRandomRuleSavePayload,
  PaperSavePayload,
} from '../types/adminPaper'

export function listAdminPapers(payload: {
  keyword?: string
  paperMode?: string
  publishStatus?: string
  pageNo: number
  pageSize: number
}) {
  return requestAdminJson<PageResponse<PaperListItem>>('/admin/paper/list', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function getAdminPaperDetail(paperId: number) {
  return requestAdminJson<PaperDetail>(`/admin/paper/${paperId}`)
}

export function getAdminPaperPublishHistories(paperId: number) {
  return requestAdminJson<PaperPublishHistoryListItem[]>(`/admin/paper/publish-history/${paperId}`)
}

export function listAdminPaperQuestions(payload: PaperQuestionQueryPayload) {
  return requestAdminJson<PageResponse<PaperQuestionItem>>('/admin/paper/question/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function listAdminPaperRules(payload: PaperRuleQueryPayload) {
  return requestAdminJson<PageResponse<PaperRandomRuleItem>>('/admin/paper/rule/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function listAdminPaperPublishHistories(payload: PaperPublishHistoryQueryPayload) {
  return requestAdminJson<PageResponse<PaperPublishHistoryListItem>>('/admin/paper/publish-history/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function saveAdminPaper(payload: PaperSavePayload) {
  return requestAdminJson<number>('/admin/paper/save', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function publishCheckAdminPaper(payload: { paperId: number }) {
  return requestAdminJson<PaperPublishCheckResult>('/admin/paper/publish-check', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function publishAdminPaper(payload: { paperId: number }) {
  return requestAdminJson<PaperPublishResult>('/admin/paper/publish', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function copyAdminPaperVersion(payload: { sourcePaperId: number }) {
  return requestAdminJson<PaperCopyVersionResult>('/admin/paper/copy-version', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function saveAdminPaperQuestions(payload: PaperQuestionSavePayload) {
  return requestAdminJson<number>('/admin/paper/question/save', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function saveAdminPaperQuestionOptions(payload: PaperQuestionOptionSavePayload) {
  return requestAdminJson<number>('/admin/paper/question-option/save', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function saveAdminPaperRandomRules(payload: PaperRandomRuleSavePayload) {
  return requestAdminJson<number>('/admin/paper/random-rule/save', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}
