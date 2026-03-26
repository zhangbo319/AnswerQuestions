import { requestAdminJson } from './adminRequest'
import type {
  PageResponse,
  ReviewDetail,
  ReviewHistoryItem,
  ReviewListItem,
  ReviewQuestionDetail,
  ReviewReopenResult,
  ReviewScoreResult,
} from '../types/adminReview'

export function listReviewTasks(payload: {
  sessionId: number
  reviewStatus?: string
  keyword?: string
  entryType?: string
  pageNo: number
  pageSize: number
}) {
  return requestAdminJson<PageResponse<ReviewListItem>>('/admin/review/list', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function getReviewDetail(sheetId: number) {
  return requestAdminJson<ReviewDetail>(`/admin/review/detail/${sheetId}`)
}

export function getReviewQuestions(payload: { sheetId: number; pageNo: number; pageSize: number }) {
  return requestAdminJson<PageResponse<ReviewQuestionDetail>>('/admin/review/question/list', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function getReviewHistory(payload: { answerItemId: number; pageNo: number; pageSize: number }) {
  return requestAdminJson<PageResponse<ReviewHistoryItem>>('/admin/review/history', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function scoreReviewQuestion(payload: {
  answerItemId: number
  reviewerId: number
  score: number
  commentText: string
  reviewRound: number
  effectiveFlag: boolean
}) {
  return requestAdminJson<ReviewScoreResult>('/admin/review/score', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function reopenReviewQuestion(payload: {
  answerItemId: number
  reason: string
}) {
  return requestAdminJson<ReviewReopenResult>('/admin/review/reopen', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}
