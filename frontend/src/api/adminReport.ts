import type {
  ApiResponse,
  ReportQuestionStat,
  ReportSubjectiveStat,
  ReportSummary,
} from '../types/adminReport'

async function requestJson<T>(url: string): Promise<T> {
  const response = await fetch(url, { method: 'GET' })
  const payload = (await response.json()) as ApiResponse<T>
  if (!response.ok || payload.code !== 0) {
    throw new Error(payload.msg || '请求失败')
  }
  return payload.data
}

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
  return requestJson<ReportSummary>(`/admin/report/summary/${sessionId}${buildQuery(query)}`)
}

export function getQuestionStats(sessionId: number, query: Record<string, string | undefined>) {
  return requestJson<ReportQuestionStat[]>(`/admin/report/question-stat/${sessionId}${buildQuery(query)}`)
}

export function getSubjectiveQuestionStats(sessionId: number, query: Record<string, string | undefined>) {
  return requestJson<ReportSubjectiveStat[]>(`/admin/report/question-subjective-stat/${sessionId}${buildQuery(query)}`)
}
