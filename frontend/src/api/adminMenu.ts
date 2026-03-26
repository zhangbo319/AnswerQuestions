import { requestAdminJson } from './adminRequest'
import type { AdminMenuDetail, AdminMenuListItem, AdminMenuSavePayload } from '../types/adminMenu'

export function listAdminMenus(payload: {
  keyword?: string
  status?: number
  menuType?: string
}) {
  return requestAdminJson<AdminMenuListItem[]>('/admin/system/menu/list', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getAdminMenuDetail(menuId: number) {
  return requestAdminJson<AdminMenuDetail>(`/admin/system/menu/${menuId}`, {
    method: 'GET',
  })
}

export function saveAdminMenu(payload: AdminMenuSavePayload) {
  return requestAdminJson<number>('/admin/system/menu/save', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}
