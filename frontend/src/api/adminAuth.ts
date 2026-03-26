import type { AdminCurrentUser, AdminLoginResult, AdminMenuTree, ApiResponse } from '../types/adminAuth'

async function requestJson<T>(url: string, init?: RequestInit): Promise<T> {
  const response = await fetch(url, init)
  const payload = (await response.json()) as ApiResponse<T>
  if (!response.ok || payload.code !== 0) {
    throw new Error(payload.msg || '请求失败')
  }
  return payload.data
}

export function loginAdmin(payload: { username: string; password: string }) {
  return requestJson<AdminLoginResult>('/admin/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
}

export function getAdminCurrentUser(token: string) {
  return requestJson<AdminCurrentUser>('/admin/auth/me', {
    headers: { Authorization: `Bearer ${token}` },
  })
}

export function getAdminMenus(token: string) {
  return requestJson<AdminMenuTree[]>('/admin/auth/menus', {
    headers: { Authorization: `Bearer ${token}` },
  })
}
