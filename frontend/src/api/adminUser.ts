import { requestAdminJson } from './adminRequest'
import type { AdminUserDetail, AdminUserPageResponse, AdminUserSavePayload } from '../types/adminUser'

export function listAdminUsers(payload: {
  keyword?: string
  status?: number
  pageNo?: number
  pageSize?: number
}) {
  return requestAdminJson<AdminUserPageResponse>('/admin/system/user/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getAdminUserDetail(userId: number) {
  return requestAdminJson<AdminUserDetail>(`/admin/system/user/${userId}`, {
    method: 'GET',
  })
}

export function saveAdminUser(payload: AdminUserSavePayload) {
  return requestAdminJson<number>('/admin/system/user/save', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}
