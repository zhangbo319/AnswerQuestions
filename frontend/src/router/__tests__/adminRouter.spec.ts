import { beforeEach, describe, expect, it, vi } from 'vitest'

const getAdminToken = vi.fn()
const ensureAdminSession = vi.fn()

vi.mock('../../utils/adminAuth', () => ({
  getAdminToken,
  ensureAdminSession,
  authState: {
    menus: [],
    currentUser: null,
    initialized: false,
  },
}))

describe('admin router auth guard', () => {
  beforeEach(() => {
    getAdminToken.mockReset()
    ensureAdminSession.mockReset()
  })

  it('未登录访问后台路由时应跳转到登录页', async () => {
    getAdminToken.mockReturnValue('')

    const { createAppRouter } = await import('../index')
    const router = createAppRouter()

    await router.push('/admin/tasks')

    expect(router.currentRoute.value.name).toBe('admin-login')
    expect(router.currentRoute.value.query.redirect).toBe('/admin/tasks')
  })

  it('已登录访问后台路由时应初始化权限会话', async () => {
    getAdminToken.mockReturnValue('token-001')
    ensureAdminSession.mockResolvedValue(undefined)

    const { createAppRouter } = await import('../index')
    const router = createAppRouter()

    await router.push('/admin/tasks')

    expect(ensureAdminSession).toHaveBeenCalled()
    expect(router.currentRoute.value.fullPath).toBe('/admin/tasks')
  })
})
