import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const loginAdmin = vi.fn()
const setAdminToken = vi.fn()
const ensureAdminSession = vi.fn()
const getFirstAdminMenuPath = vi.fn()

vi.mock('../../api/adminAuth', () => ({
  loginAdmin,
}))

vi.mock('../../utils/adminAuth', () => ({
  setAdminToken,
  ensureAdminSession,
  getFirstAdminMenuPath,
}))

describe('AdminLoginView', () => {
  beforeEach(() => {
    loginAdmin.mockReset()
    setAdminToken.mockReset()
    ensureAdminSession.mockReset()
    getFirstAdminMenuPath.mockReset()
  })

  it('应支持后台登录并跳转到首个菜单', async () => {
    loginAdmin.mockResolvedValue({
      accessToken: 'token-001',
      tokenType: 'Bearer',
      expiresIn: 7200,
      userInfo: {
        userId: 1,
        username: 'admin',
        nickname: '超级管理员',
        superAdmin: true,
        roleKeys: ['super_admin'],
        permKeys: ['*:*:*'],
      },
    })
    ensureAdminSession.mockResolvedValue(undefined)
    getFirstAdminMenuPath.mockReturnValue('/admin/tasks')

    const { default: AdminLoginView } = await import('../AdminLoginView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/login', name: 'admin-login', component: AdminLoginView },
        { path: '/admin/tasks', name: 'admin-task-center', component: { template: '<div>tasks</div>' } },
      ],
    })
    router.push({ name: 'admin-login', query: { redirect: '/admin/tasks' } })
    await router.isReady()

    const wrapper = mount(AdminLoginView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="admin-username"]').setValue('admin')
    await wrapper.get('[data-testid="admin-password"]').setValue('Admin@123456')
    await wrapper.get('[data-testid="admin-login-submit"]').trigger('click')
    await flushPromises()

    expect(loginAdmin).toHaveBeenCalledWith({
      username: 'admin',
      password: 'Admin@123456',
    })
    expect(setAdminToken).toHaveBeenCalledWith('token-001')
    expect(ensureAdminSession).toHaveBeenCalled()
    expect(router.currentRoute.value.fullPath).toBe('/admin/tasks')
  })

  it('登录失败时应展示错误提示', async () => {
    loginAdmin.mockRejectedValue(new Error('用户名或密码错误'))

    const { default: AdminLoginView } = await import('../AdminLoginView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [{ path: '/admin/login', name: 'admin-login', component: AdminLoginView }],
    })
    router.push({ name: 'admin-login' })
    await router.isReady()

    const wrapper = mount(AdminLoginView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    await wrapper.get('[data-testid="admin-username"]').setValue('admin')
    await wrapper.get('[data-testid="admin-password"]').setValue('wrong')
    await wrapper.get('[data-testid="admin-login-submit"]').trigger('click')
    await flushPromises()

    expect(wrapper.text()).toContain('用户名或密码错误')
  })
})
