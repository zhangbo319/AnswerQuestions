import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const getAdminMenuDetail = vi.fn()
const listAdminMenus = vi.fn()
const saveAdminMenu = vi.fn()

vi.mock('../../api/adminMenu', () => ({
  getAdminMenuDetail,
  listAdminMenus,
  saveAdminMenu,
}))

describe('AdminMenuListView', () => {
  beforeEach(() => {
    getAdminMenuDetail.mockReset()
    listAdminMenus.mockReset()
    saveAdminMenu.mockReset()
  })

  it('应加载菜单树并支持新建菜单', async () => {
    listAdminMenus.mockResolvedValue([
      {
        id: 1,
        parentId: 0,
        menuName: '系统管理',
        menuType: 'directory',
        routePath: '/admin/system',
        componentPath: '',
        permKey: '',
        icon: 'setting',
        visible: 1,
        status: 1,
        sortNo: 1,
        children: [
          {
            id: 2,
            parentId: 1,
            menuName: '用户管理',
            menuType: 'menu',
            routePath: '/admin/system/users',
            componentPath: 'AdminUserListView',
            permKey: 'system:user:list',
            icon: 'user',
            visible: 1,
            status: 1,
            sortNo: 1,
            children: [],
          },
        ],
      },
    ])
    saveAdminMenu.mockResolvedValue(9)

    const { default: AdminMenuListView } = await import('../AdminMenuListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [{ path: '/admin/system/menus', name: 'admin-menu-list', component: AdminMenuListView }],
    })
    router.push({ name: 'admin-menu-list' })
    await router.isReady()

    const wrapper = mount(AdminMenuListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(listAdminMenus).toHaveBeenCalledWith({
      keyword: undefined,
      status: 1,
      menuType: undefined,
    })
    expect(wrapper.text()).toContain('系统管理')
    expect(wrapper.text()).toContain('用户管理')

    await wrapper.get('[data-testid="create-menu"]').trigger('click')
    await wrapper.get('[data-testid="menu-name"]').setValue('角色管理')
    await wrapper.get('[data-testid="menu-type"]').setValue('menu')
    await wrapper.get('[data-testid="menu-route-path"]').setValue('/admin/system/roles')
    await wrapper.get('[data-testid="menu-component-path"]').setValue('AdminRoleListView')
    await wrapper.get('[data-testid="menu-perm-key"]').setValue('system:role:list')
    await wrapper.get('[data-testid="save-menu"]').trigger('click')
    await flushPromises()

    expect(saveAdminMenu).toHaveBeenCalledWith({
      id: null,
      parentId: 0,
      menuName: '角色管理',
      menuType: 'menu',
      routePath: '/admin/system/roles',
      componentPath: 'AdminRoleListView',
      permKey: 'system:role:list',
      icon: '',
      visible: 1,
      status: 1,
      sortNo: 1,
    })
  })
})
