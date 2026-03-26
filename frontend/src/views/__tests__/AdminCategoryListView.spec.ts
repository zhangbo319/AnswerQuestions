import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'

const { hasAdminPerm } = vi.hoisted(() => ({
  hasAdminPerm: vi.fn(),
}))

const listAdminCategories = vi.fn()
const saveAdminCategory = vi.fn()

vi.mock('../../api/adminCategory', () => ({
  listAdminCategories,
  saveAdminCategory,
}))

vi.mock('../../utils/adminAuth', () => ({
  hasAdminPerm,
}))

describe('AdminCategoryListView', () => {
  beforeEach(() => {
    hasAdminPerm.mockReset()
    hasAdminPerm.mockReturnValue(true)
    listAdminCategories.mockReset()
    saveAdminCategory.mockReset()
  })

  it('应加载分类列表并支持保存分类', async () => {
    listAdminCategories.mockResolvedValue({
      total: 1,
      records: [
        {
          id: 11,
          code: 'security',
          name: '安全合规',
          sortNo: 1,
          status: 1,
          remark: '考试分类',
        },
      ],
    })
    saveAdminCategory.mockResolvedValue(12)

    const { default: AdminCategoryListView } = await import('../AdminCategoryListView.vue')
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/admin/question-banks', name: 'admin-question-bank-list', component: { template: '<div>banks</div>' } },
        { path: '/admin/categories', name: 'admin-category-list', component: AdminCategoryListView },
      ],
    })
    router.push({ name: 'admin-category-list' })
    await router.isReady()

    const wrapper = mount(AdminCategoryListView, {
      global: { plugins: [router] },
    })
    await flushPromises()

    expect(listAdminCategories).toHaveBeenCalledWith({
      keyword: undefined,
      status: undefined,
      pageNo: 1,
      pageSize: 20,
    })
    expect(wrapper.text()).toContain('安全合规')

    await wrapper.get('[data-testid="create-category"]').trigger('click')
    await flushPromises()

    await wrapper.get('[data-testid="category-code"]').setValue('quality')
    await wrapper.get('[data-testid="category-name"]').setValue('质量规范')
    await wrapper.get('[data-testid="category-sort-no"]').setValue('2')
    await wrapper.get('[data-testid="category-status"]').setValue('1')
    await wrapper.get('[data-testid="category-remark"]').setValue('试卷分类')
    await wrapper.get('[data-testid="save-category"]').trigger('click')
    await flushPromises()

    expect(saveAdminCategory).toHaveBeenCalledWith({
      id: null,
      code: 'quality',
      name: '质量规范',
      sortNo: 2,
      status: 1,
      remark: '试卷分类',
    })
  })
})
