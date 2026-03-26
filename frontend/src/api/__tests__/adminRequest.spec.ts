import { afterEach, describe, expect, it, vi } from 'vitest'

const clearAdminAuth = vi.fn()
const getAdminToken = vi.fn(() => 'token-001')

vi.mock('../../utils/adminAuth', () => ({
  clearAdminAuth,
  getAdminToken,
}))

describe('requestAdminJson', () => {
  afterEach(() => {
    vi.restoreAllMocks()
    clearAdminAuth.mockReset()
  })

  it('发送 JSON 请求时应自动补齐 Content-Type', async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      status: 200,
      json: async () => ({
        code: 0,
        msg: 'success',
        data: { total: 0, records: [] },
      }),
    })
    vi.stubGlobal('fetch', fetchMock)

    const { requestAdminJson } = await import('../adminRequest')
    await requestAdminJson('/admin/session/list', {
      method: 'POST',
      body: JSON.stringify({ pageNo: 1, pageSize: 20 }),
    })

    const [, init] = fetchMock.mock.calls[0]
    const headers = new Headers(init.headers)
    expect(headers.get('Authorization')).toBe('Bearer token-001')
    expect(headers.get('Content-Type')).toBe('application/json')
  })
})
