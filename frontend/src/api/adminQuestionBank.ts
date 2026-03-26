import { requestAdminJson } from './adminRequest'
import type {
  ApiResponse,
  PageResponse,
  QuestionBankDetail,
  QuestionBankImportTaskSubmitResult,
  QuestionBankListItem,
  QuestionBankQuestionItem,
  QuestionBankQuestionQueryPayload,
  QuestionBankQuestionSavePayload,
  QuestionBankSavePayload,
} from '../types/adminQuestionBank'

export function listAdminQuestionBanks(payload: {
  keyword?: string
  bankType?: string
  pageNo?: number
  pageSize?: number
}) {
  return requestAdminJson<PageResponse<QuestionBankListItem>>('/admin/question-bank/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getAdminQuestionBankDetail(bankId: number) {
  return requestAdminJson<QuestionBankDetail>(`/admin/question-bank/${bankId}`, {
    method: 'GET',
  })
}

export function listAdminQuestionBankQuestions(payload: QuestionBankQuestionQueryPayload) {
  return requestAdminJson<PageResponse<QuestionBankQuestionItem>>('/admin/question-bank/question/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function saveAdminQuestionBank(payload: QuestionBankSavePayload) {
  return requestAdminJson<number>('/admin/question-bank/save', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function saveAdminQuestionBankQuestions(payload: QuestionBankQuestionSavePayload) {
  return requestAdminJson<number>('/admin/question-bank/question/save', {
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
    headers: {
      Authorization: `Bearer ${localStorage.getItem('admin_access_token') ?? ''}`,
    },
  })
  const result = (await response.json()) as ApiResponse<QuestionBankImportTaskSubmitResult>
  if (!response.ok || result.code !== 0) {
    throw new Error(result.msg || '请求失败')
  }
  return result.data
}
