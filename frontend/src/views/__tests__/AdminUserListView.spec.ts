import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const getAdminUserDetail = vi.fn()
const listAdminUsers = vi.fn()
const saveAdminUser = vi.fn()
const listAdminRoles = vi.fn()

vi.mock('../../api/adminUser', () => ({
  getAdminUserDetail,
  listAdminUsers,
  saveAdminUser,
}))

vi.mock('../../api/adminRole', () => ({
  listAdminRoles,
}))

describe('AdminUserListView', () => {
  beforeEach(() => {
    getAdminUserDetail.mockReset()
    listAdminUsers.mockReset()
    saveAdminUser.mockReset()
    listAdminRoles.mockReset()
  })

  it('应加载用户列表并支持新建用户', async () => {
    listAdminUsers.mockResolvedValue({
      total: 1,
      records: [
        {
          id: 1,
          username: 'admin',
          nickname: '超级管理员',
          status: 1,
          superAdmin: 1,
          roleNames: ['超级管理员'],
        },
      ],
    })
    saveAdminUser.mockResolvedValue(2)
    listAdminRoles.mockResolvedValue({
      total: 1,
      records: [{ id: 11, roleName: '编辑人员', roleKey: 'editor', status: 1, menuCount: 3 }],
    })

    const { default: AdminUserListView } = await import('../AdminUserListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [{ path: '/admin/system/users', name: 'admin-user-list', component: AdminUserListView }],
    })
    router.push({ name: 'admin-user-list' })
    await router.isReady()

    const wrapper = mount(AdminUserListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(listAdminUsers).toHaveBeenCalledWith({
      keyword: undefined,
      status: undefined,
      pageNo: 1,
      pageSize: 20,
    })
    expect(wrapper.text()).toContain('超级管理员')

    await wrapper.get('[data-testid="create-user"]').trigger('click')
    await wrapper.get('[data-testid="user-username"]').setValue('editor')
    await wrapper.get('[data-testid="user-nickname"]').setValue('编辑人员')
    await wrapper.get('[data-testid="user-password"]').setValue('Editor@123456')
    await wrapper.get('[data-testid="save-user"]').trigger('click')
    await flushPromises()

    expect(saveAdminUser).toHaveBeenCalledWith({
      id: null,
      username: 'editor',
      nickname: '编辑人员',
      password: 'Editor@123456',
      status: 1,
      superAdmin: 0,
      roleIds: [],
    })
  })
})
