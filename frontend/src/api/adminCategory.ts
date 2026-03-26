import { requestAdminJson } from './adminRequest'
import type { CategoryListItem, CategoryQueryPayload, CategorySavePayload, PageResponse } from '../types/adminCategory'

export function listAdminCategories(payload: CategoryQueryPayload) {
  return requestAdminJson<PageResponse<CategoryListItem>>('/admin/category/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function saveAdminCategory(payload: CategorySavePayload) {
  return requestAdminJson<number>('/admin/category/save', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}
