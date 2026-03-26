import { mount } from '@vue/test-utils'
import { describe, expect, it } from 'vitest'
import AdminStatusBadge from '../AdminStatusBadge.vue'

describe('AdminStatusBadge', () => {
  it('应根据 status 渲染对应文字', () => {
    const cases: Array<[string, string]> = [
      ['draft', '草稿'],
      ['published', '已发布'],
      ['active', '进行中'],
      ['closed', '已关闭'],
      ['failed', '失败'],
      ['reviewing', '评分中'],
    ]
    for (const [status, label] of cases) {
      const wrapper = mount(AdminStatusBadge, { props: { status } })
      expect(wrapper.text()).toBe(label)
    }
  })

  it('应在根元素上设置 data-status 属性', () => {
    const wrapper = mount(AdminStatusBadge, { props: { status: 'active' } })
    expect(wrapper.attributes('data-status')).toBe('active')
  })
})
