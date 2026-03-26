import { requestAdminJson } from './adminRequest'
import type { AdminRoleDetail, AdminRolePageResponse, AdminRoleSavePayload } from '../types/adminRole'

export function listAdminRoles(payload: {
  keyword?: string
  status?: number
  pageNo?: number
  pageSize?: number
}) {
  return requestAdminJson<AdminRolePageResponse>('/admin/system/role/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getAdminRoleDetail(roleId: number) {
  return requestAdminJson<AdminRoleDetail>(`/admin/system/role/${roleId}`, {
    method: 'GET',
  })
}

export function saveAdminRole(payload: AdminRoleSavePayload) {
  return requestAdminJson<number>('/admin/system/role/save', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}
