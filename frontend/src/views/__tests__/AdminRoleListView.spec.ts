import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const getAdminRoleDetail = vi.fn()
const listAdminRoles = vi.fn()
const saveAdminRole = vi.fn()
const listAdminMenus = vi.fn()

vi.mock('../../api/adminRole', () => ({
  getAdminRoleDetail,
  listAdminRoles,
  saveAdminRole,
}))

vi.mock('../../api/adminMenu', () => ({
  listAdminMenus,
}))

describe('AdminRoleListView', () => {
  beforeEach(() => {
    getAdminRoleDetail.mockReset()
    listAdminRoles.mockReset()
    saveAdminRole.mockReset()
    listAdminMenus.mockReset()
  })

  it('应加载角色列表并支持新建角色', async () => {
    listAdminRoles.mockResolvedValue({
      total: 1,
      records: [
        {
          id: 1,
          roleName: '超级管理员',
          roleKey: 'super_admin',
          status: 1,
          menuCount: 8,
        },
      ],
    })
    saveAdminRole.mockResolvedValue(2)
    listAdminMenus.mockResolvedValue([
      {
        id: 10,
        parentId: 0,
        menuName: '阅卷管理',
        menuType: 'menu',
        routePath: '/admin/reviews',
        componentPath: 'AdminReviewListView',
        permKey: 'review:list',
        icon: 'review',
        visible: 1,
        status: 1,
        sortNo: 1,
        children: [],
      },
    ])

    const { default: AdminRoleListView } = await import('../AdminRoleListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [{ path: '/admin/system/roles', name: 'admin-role-list', component: AdminRoleListView }],
    })
    router.push({ name: 'admin-role-list' })
    await router.isReady()

    const wrapper = mount(AdminRoleListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(listAdminRoles).toHaveBeenCalledWith({
      keyword: undefined,
      status: undefined,
      pageNo: 1,
      pageSize: 20,
    })
    expect(wrapper.text()).toContain('super_admin')

    await wrapper.get('[data-testid="create-role"]').trigger('click')
    await wrapper.get('[data-testid="role-name"]').setValue('阅卷员')
    await wrapper.get('[data-testid="role-key"]').setValue('reviewer')
    await wrapper.get('[data-testid="save-role"]').trigger('click')
    await flushPromises()

    expect(saveAdminRole).toHaveBeenCalledWith({
      id: null,
      roleName: '阅卷员',
      roleKey: 'reviewer',
      status: 1,
      menuIds: [],
    })
  })
})
