import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { describe, expect, it } from 'vitest'

import App from '../App.vue'

describe('App 管理后台导航壳', () => {
  it('进入管理端路由时应展示统一导航', async () => {
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/', name: 'entry', component: { template: '<div>entry</div>' } },
        { path: '/admin/tasks', name: 'admin-task-center', component: { template: '<div>tasks</div>' } },
        { path: '/admin/sessions', name: 'admin-session-list', component: { template: '<div>sessions</div>' } },
        { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: { template: '<div>batches</div>' } },
        { path: '/admin/papers', name: 'admin-paper-list', component: { template: '<div>papers</div>' } },
        { path: '/admin/question-banks', name: 'admin-question-bank-list', component: { template: '<div>banks</div>' } },
        { path: '/admin/import-jobs', name: 'admin-import-job-list', component: { template: '<div>imports</div>' } },
        { path: '/admin/reports/:sessionId', name: 'admin-report', component: { template: '<div>report</div>' } },
        { path: '/admin/reviews/:sessionId', name: 'admin-review-list', component: { template: '<div>reviews</div>' } },
        { path: '/admin/export-jobs', name: 'admin-export-job-list', component: { template: '<div>exports</div>' } },
      ],
    })
    router.push({ name: 'admin-session-list' })
    await router.isReady()

    const wrapper = mount(App, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(wrapper.text()).toContain('管理后台')
    expect(wrapper.text()).toContain('任务中心')
    expect(wrapper.text()).toContain('场次')
    expect(wrapper.text()).toContain('发卡批次')
    expect(wrapper.text()).toContain('试卷')
    expect(wrapper.text()).toContain('题库')
    expect(wrapper.text()).toContain('导入任务')
    expect(wrapper.text()).toContain('报表')
    expect(wrapper.text()).toContain('评分')
    expect(wrapper.text()).toContain('导出任务')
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

    expect(wrapper.text()).not.toContain('管理后台')
  })
})
