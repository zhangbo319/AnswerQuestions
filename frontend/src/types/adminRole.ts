import type { PageResponse } from './adminSession'

export interface AdminRoleListItem {
  id: number
  roleName: string
  roleKey: string
  status: number
  menuCount: number
}

export interface AdminMenuOption {
  id: number
  parentId: number
  menuName: string
  menuType: string
}

export interface AdminRoleDetail {
  id: number
  roleName: string
  roleKey: string
  status: number
  menuIds: number[]
  menuOptions: AdminMenuOption[]
}

export interface AdminRoleSavePayload {
  id: number | null
  roleName: string
  roleKey: string
  status: number
  menuIds: number[]
}

export type AdminRolePageResponse = PageResponse<AdminRoleListItem>
