import type {
  ApiResponse,
  PageResponse,
  QuestionBankDetail,
  QuestionBankImportTaskSubmitResult,
  QuestionBankListItem,
  QuestionBankQuestionSavePayload,
  QuestionBankSavePayload,
} from '../types/adminQuestionBank'

async function requestJson<T>(url: string, init: RequestInit): Promise<T> {
  const response = await fetch(url, {
    ...init,
    headers: {
      'Content-Type': 'application/json',
      ...(init.headers ?? {}),
    },
  })

  const payload = (await response.json()) as ApiResponse<T>
  if (!response.ok || payload.code !== 0) {
    throw new Error(payload.msg || '请求失败')
  }
  return payload.data
}

export function listAdminQuestionBanks(payload: {
  keyword?: string
  bankType?: string
  pageNo?: number
  pageSize?: number
}) {
  return requestJson<PageResponse<QuestionBankListItem>>('/admin/question-bank/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getAdminQuestionBankDetail(bankId: number) {
  return requestJson<QuestionBankDetail>(`/admin/question-bank/${bankId}`, {
    method: 'GET',
  })
}

export function saveAdminQuestionBank(payload: QuestionBankSavePayload) {
  return requestJson<number>('/admin/question-bank/save', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function saveAdminQuestionBankQuestions(payload: QuestionBankQuestionSavePayload) {
  return requestJson<number>('/admin/question-bank/question/save', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export async function submitAdminQuestionBankImportTask(payload: {
  bankName: string
  bankType: string
  file: File
}) {
  const formData = new FormData()
  formData.append('bankName', payload.bankName)
  formData.append('bankType', payload.bankType)
  formData.append('file', payload.file)

  const response = await fetch('/admin/question-bank/import-async', {
    method: 'POST',
    body: formData,
  })
  const result = (await response.json()) as ApiResponse<QuestionBankImportTaskSubmitResult>
  if (!response.ok || result.code !== 0) {
    throw new Error(result.msg || '请求失败')
  }
  return result.data
}
