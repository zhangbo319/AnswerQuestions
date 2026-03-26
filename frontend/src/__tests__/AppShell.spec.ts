import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

import App from '../App.vue'

const { authState, clearAdminAuth } = vi.hoisted(() => ({
  authState: {
    menus: [] as Array<{
      menuId: number
      menuName: string
      routePath: string
      children: Array<any>
    }>,
    currentUser: null as null | { nickname: string },
    initialized: false,
  },
  clearAdminAuth: vi.fn(),
}))

vi.mock('../utils/adminAuth', () => ({
  authState,
  clearAdminAuth,
}))

describe('App 管理后台导航壳', () => {
  beforeEach(() => {
    authState.menus = []
    authState.currentUser = null
    authState.initialized = false
    clearAdminAuth.mockReset()
  })

  it('进入管理端路由时应展示统一导航', async () => {
    authState.initialized = true
    authState.currentUser = { nickname: '超级管理员' }
    authState.menus = [
      { menuId: 1, menuName: '任务中心', routePath: '/admin/tasks', children: [] },
      { menuId: 2, menuName: '场次管理', routePath: '/admin/sessions', children: [] },
      { menuId: 3, menuName: '试卷管理', routePath: '/admin/papers', children: [] },
    ]

    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/tasks', name: 'admin-task-center', component: { template: '<div>tasks</div>' } },
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>sessions</div>' } },
        { path: '/admin/papers', name: 'admin-paper-list', component: { template: '<div>papers</div>' } },
      ],
    })
    router.push({ name: 'admin-session-list' })
    await router.isReady()

    const wrapper = mount(App, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(wrapper.text()).toContain('智能问答系统')
    expect(wrapper.text()).toContain('工作台')
    expect(wrapper.text()).toContain('场次管理')
    expect(wrapper.text()).toContain('试卷')
    expect(wrapper.text()).toContain('超级管理员')
  })

  it('进入答题端路由时不应展示管理端导航', async () => {
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/', name: 'entry', component: { template: '<div>entry</div>' } },
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>sessions</div>' } },
      ],
    })
    router.push({ name: 'entry' })
    await router.isReady()

    const wrapper = mount(App, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(wrapper.text()).not.toContain('智能问答系统')
  })
})
