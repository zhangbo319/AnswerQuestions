import type { PageResponse } from './adminSession'

export interface AdminUserListItem {
  id: number
  username: string
  nickname: string
  status: number
  superAdmin: number
  roleNames: string[]
}

export interface AdminRoleOption {
  id: number
  roleName: string
  roleKey: string
}

export interface AdminUserDetail {
  id: number
  username: string
  nickname: string
  status: number
  superAdmin: number
  roleIds: number[]
  roleOptions: AdminRoleOption[]
}

export interface AdminUserSavePayload {
  id: number | null
  username: string
  nickname: string
  password?: string
  status: number
  superAdmin: number
  roleIds: number[]
}

export type AdminUserPageResponse = PageResponse<AdminUserListItem>
