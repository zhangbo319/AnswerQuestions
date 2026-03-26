import type {
  ApiResponse,
  PageResponse,
  PaperDetail,
  PaperCopyVersionResult,
  PaperListItem,
  PaperPublishCheckResult,
  PaperPublishHistoryListItem,
  PaperPublishResult,
  PaperSavePayload,
} from '../types/adminPaper'

async function requestJson<T>(url: string, init?: RequestInit): Promise<T> {
  const response = await fetch(url, init)
  const payload = (await response.json()) as ApiResponse<T>
  if (!response.ok || payload.code !== 0) {
    throw new Error(payload.msg || '请求失败')
  }
  return payload.data
}

export function listAdminPapers(payload: {
  keyword?: string
  paperMode?: string
  publishStatus?: string
  pageNo: number
  pageSize: number
}) {
  return requestJson<PageResponse<PaperListItem>>('/admin/paper/list', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function getAdminPaperDetail(paperId: number) {
  return requestJson<PaperDetail>(`/admin/paper/${paperId}`)
}

export function getAdminPaperPublishHistories(paperId: number) {
  return requestJson<PaperPublishHistoryListItem[]>(`/admin/paper/publish-history/${paperId}`)
}

export function saveAdminPaper(payload: PaperSavePayload) {
  return requestJson<number>('/admin/paper/save', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function publishCheckAdminPaper(payload: { paperId: number }) {
  return requestJson<PaperPublishCheckResult>('/admin/paper/publish-check', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function publishAdminPaper(payload: { paperId: number }) {
  return requestJson<PaperPublishResult>('/admin/paper/publish', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function copyAdminPaperVersion(payload: { sourcePaperId: number }) {
  return requestJson<PaperCopyVersionResult>('/admin/paper/copy-version', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}
