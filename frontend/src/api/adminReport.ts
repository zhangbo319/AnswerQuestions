import { requestAdminJson } from './adminRequest'
import type {
  PageResponse,
  ReportQuestionStat,
  ReportSubjectiveStat,
  ReportSummary,
} from '../types/adminReport'

function buildQuery(query: Record<string, string | undefined>) {
  const search = new URLSearchParams()
  Object.entries(query).forEach(([key, value]) => {
    if (value) {
      search.set(key, value)
    }
  })
  const text = search.toString()
  return text ? `?${text}` : ''
}

export function getReportSummary(sessionId: number, query: Record<string, string | undefined>) {
  return requestAdminJson<ReportSummary>(`/admin/report/summary/${sessionId}${buildQuery(query)}`)
}

export function getQuestionStats(sessionId: number, query: Record<string, string | undefined>) {
  return requestAdminJson<PageResponse<ReportQuestionStat>>(`/admin/report/question-stat/${sessionId}${buildQuery(query)}`)
}

export function getSubjectiveQuestionStats(sessionId: number, query: Record<string, string | undefined>) {
  return requestAdminJson<PageResponse<ReportSubjectiveStat>>(`/admin/report/question-subjective-stat/${sessionId}${buildQuery(query)}`)
}
