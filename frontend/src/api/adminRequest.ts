import { clearAdminAuth, getAdminToken } from '../utils/adminAuth'

interface ApiResponse<T> {
  code: number
  msg: string
  data: T
}

export async function requestAdminJson<T>(url: string, init?: RequestInit): Promise<T> {
  const headers = new Headers(init?.headers)
  const token = getAdminToken()
  if (token) {
    headers.set('Authorization', `Bearer ${token}`)
  }
  if (init?.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json')
  }

  const response = await fetch(url, {
    ...init,
    headers,
  })
  const payload = (await response.json()) as ApiResponse<T>

  if (response.status === 401 || payload.code === 11003 || payload.code === 11004) {
    clearAdminAuth()
  }
  if (!response.ok || payload.code !== 0) {
    throw new Error(payload.msg || '请求失败')
  }
  return payload.data
}

export async function requestAdminForm<T>(url: string, formData: FormData, init?: RequestInit): Promise<T> {
  const headers = new Headers(init?.headers)
  const token = getAdminToken()
  if (token) {
    headers.set('Authorization', `Bearer ${token}`)
  }

  const response = await fetch(url, {
    ...init,
    method: init?.method ?? 'POST',
    headers,
    body: formData,
  })
  const payload = (await response.json()) as ApiResponse<T>

  if (response.status === 401 || payload.code === 11003 || payload.code === 11004) {
    clearAdminAuth()
  }
  if (!response.ok || payload.code !== 0) {
    throw new Error(payload.msg || '请求失败')
  }
  return payload.data
}
