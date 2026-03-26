# Admin Visual Redesign + H5 Typewriter Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 引入 CSS token 系统升级管理后台视觉风格，并在 H5 答题端实现 AI Agent 感打字机交互效果。

**Architecture:** CSS 变量作为设计 token 基础，所有视觉颜色通过 `:root` 统一维护；打字机功能通过 `useTypewriter` + `useTypingQueue` 两个 composable 串行驱动，TypewriterPanel 组件负责渲染，H5TrialView 接入并替换原 StreamPanel。

**Tech Stack:** Vue 3 + TypeScript + Vite；Vitest + @vue/test-utils；@element-plus/icons-vue（已安装）

**Spec:** `docs/superpowers/specs/2026-03-26-admin-h5-redesign-design.md`

---

## 文件改动总览

| 文件 | 类型 | 说明 |
|---|---|---|
| `frontend/src/styles/base.css` | 修改 | 引入 `:root` CSS 变量，替换所有硬编码色值 |
| `frontend/src/App.vue` | 修改 | 更新图标导入和 iconMap 映射 |
| `frontend/src/components/AdminPagination.vue` | 修改 | scoped CSS 替换为 CSS 变量引用 |
| `frontend/src/constants/typewriter.ts` | 新增 | 速度常量 |
| `frontend/src/composables/useTypewriter.ts` | 新增 | 打字机核心逻辑 |
| `frontend/src/composables/useTypingQueue.ts` | 新增 | 串行任务队列 |
| `frontend/src/components/TypewriterPanel.vue` | 新增 | 打字机渲染面板 |
| `frontend/src/components/QuestionCard.vue` | 修改 | 新增可选 `optionDisplays` prop |
| `frontend/src/views/H5TrialView.vue` | 修改 | 接入打字机队列，替换 3 处 StreamPanel |
| `frontend/src/composables/__tests__/useTypewriter.spec.ts` | 新增 | 单测 |
| `frontend/src/composables/__tests__/useTypingQueue.spec.ts` | 新增 | 单测 |
| `frontend/src/components/__tests__/TypewriterPanel.spec.ts` | 新增 | 单测 |
| `frontend/src/views/__tests__/H5TrialView.spec.ts` | 修改 | 加 vi.mock + 更新 2 个 await |

---

## Task 1: CSS Token System

**Files:**
- Modify: `frontend/src/styles/base.css`

- [ ] **Step 1: 在 base.css 的 `:root` 块顶部插入 CSS 变量**

在文件第 3 行 `:root {` 块的 `color: #303133;` **之前**插入以下变量（保留现有 font/line-height 等非色值属性不动）：

```css
:root {
  /* 侧边栏 */
  --sidebar-bg: #0f1729;
  --sidebar-text: rgba(255, 255, 255, 0.65);
  --sidebar-text-hover: rgba(255, 255, 255, 0.92);
  --sidebar-active-bg: linear-gradient(90deg, #1d4ed8, #2563eb);
  --sidebar-active-glow: 0 2px 8px rgba(37, 99, 235, 0.4);
  --sidebar-group-label: rgba(255, 255, 255, 0.3);
  --sidebar-hover-bg: rgba(255, 255, 255, 0.07);
  --sidebar-border: rgba(255, 255, 255, 0.08);

  /* 主色 */
  --primary: #2563eb;
  --primary-hover: #1d4ed8;
  --primary-gradient: linear-gradient(135deg, #2563eb, #7c3aed);
  --primary-shadow: 0 2px 6px rgba(37, 99, 235, 0.3);

  /* 内容区 */
  --topbar-bg: #ffffff;
  --content-bg: #f0f2f5;
  --card-bg: #ffffff;
  --border: #e4e7ed;
  --border-light: #f0f2f5;

  /* 文字 */
  --text-primary: #1a1f36;
  --text-secondary: #606266;
  --text-muted: #909399;

  /* 形状 */
  --radius-sm: 6px;
  --radius-md: 8px;
  --radius-lg: 12px;

  /* 阴影 */
  --shadow-card: 0 1px 4px rgba(0, 0, 0, 0.08), 0 4px 16px rgba(0, 0, 0, 0.04);
  --shadow-topbar: 0 1px 4px rgba(0, 0, 0, 0.06);
  --shadow-dropdown: 0 8px 24px rgba(0, 0, 0, 0.12);

  /* 状态色 */
  --success: #22c55e;
  --warning: #f59e0b;
  --danger: #ef4444;
  --info: #3b82f6;
}
```

- [ ] **Step 2: 替换 `.ruoyi-sidebar` 相关硬编码色值**

以下替换均为**就地替换**（在原选择器内替换色值字面量，不增删规则）：

`.ruoyi-sidebar`:
- `background: linear-gradient(180deg, #304156, #263445)` → `background: var(--sidebar-bg)`
- `color: rgba(255, 255, 255, 0.88)` → `color: var(--sidebar-text)`
- `box-shadow: 2px 0 8px rgba(0, 21, 41, 0.08)` → `box-shadow: var(--shadow-card)`

`.ruoyi-sidebar__brand`:
- `border-bottom: 1px solid rgba(255, 255, 255, 0.08)` → `border-bottom: 1px solid var(--sidebar-border)`

`.ruoyi-sidebar__logo`:
- `background: #409eff` → `background: var(--primary)`

`.ruoyi-sidebar__title`:
- `color: #fff` 保留（白色文字不替换）

`.ruoyi-sidebar__subtitle`:
- `color: rgba(255, 255, 255, 0.56)` → `color: var(--sidebar-text)`

`.ruoyi-menu-group__toggle`:
- `color: rgba(255, 255, 255, 0.58)` → `color: var(--sidebar-group-label)`

`.ruoyi-menu-group__icon`:
- `background: rgba(255, 255, 255, 0.08)` → `background: var(--sidebar-hover-bg)`

`.ruoyi-menu-item`:
- `color: rgba(191, 203, 217, 1)` → `color: var(--sidebar-text)`
- `transition: background-color 0.2s ease, color 0.2s ease` → `transition: all 0.18s ease`

`.ruoyi-menu-item:hover` 和 `.ruoyi-menu-item.is-active`:
- `color: #fff` → `color: #fff` (保留)
- `background: rgba(64, 158, 255, 0.16)` → `background: var(--sidebar-hover-bg)`

`.ruoyi-menu-item.is-active` 覆写（将现有 `box-shadow: inset 3px 0 0 #409eff` 改为）:
- 删除 `box-shadow: inset 3px 0 0 #409eff`
- 新增 `background: var(--sidebar-active-bg)`
- 新增 `box-shadow: var(--sidebar-active-glow)`
- 新增 `border-radius: var(--radius-sm)`
- 新增 `margin: 0 4px`

`.ruoyi-menu-item__icon`:
- `background: rgba(255, 255, 255, 0.08)` → `background: var(--sidebar-hover-bg)`

- [ ] **Step 3: 替换 `.ruoyi-topbar` 和 `.ruoyi-tabbar` 相关色值**

`.ruoyi-topbar`:
- `height: 64px` → `height: 56px`
- `background: #fff` → `background: var(--topbar-bg)`
- `border-bottom: 1px solid #e5eaf3` → 删除此行
- `box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08)` → `box-shadow: var(--shadow-topbar)`

`.ruoyi-sidebar-toggle, .ruoyi-refresh-btn`:
- `border: 1px solid #e5eaf3` → `border: 1px solid var(--border)`
- `color: #606266` → `color: var(--text-secondary)`

`.ruoyi-sidebar-toggle:hover, .ruoyi-refresh-btn:hover`:
- `color: #409eff` → `color: var(--primary)`
- `border-color: rgba(64, 158, 255, 0.4)` → `border-color: var(--primary)`
- `background: rgba(64, 158, 255, 0.05)` → `background: var(--sidebar-hover-bg)`

`.ruoyi-breadcrumb`:
- `color: #909399` → `color: var(--text-muted)`

`.ruoyi-breadcrumb__current`:
- `color: #606266` → `color: var(--text-secondary)`

`.ruoyi-topbar__title`:
- `color: #303133` → `color: var(--text-primary)`

`.ruoyi-tabbar`:
- `background: #fff` → `background: var(--border-light)`
- `border-bottom: 1px solid #e5eaf3` → `border-bottom: 1px solid var(--border)`
- `min-height: 44px` → `min-height: 36px`

`.ruoyi-tab`:
- `border: 1px solid #dcdfe6` → `border: 1px solid var(--border)`
- `color: #606266` → `color: var(--text-secondary)`

`.ruoyi-tab:hover, .ruoyi-tab.is-active`:
- `color: #409eff` → `color: var(--primary)`
- `border-color: #c6e2ff` → `border-color: var(--primary)`
- `background: #ecf5ff` → 删除，仅激活 tab：
  - 为 `.ruoyi-tab.is-active` 单独追加：`background: #fff; border-top: 2px solid var(--primary)`

`.ruoyi-tab__close:hover`:
- `color: #409eff` → `color: var(--primary)`
- `background: rgba(64, 158, 255, 0.12)` → `background: rgba(239, 68, 68, 0.1)`（danger hover）

`.ruoyi-tabbar__action-btn`:
- `border: 1px solid #dcdfe6` → `border: 1px solid var(--border)`
- `color: #606266` → `color: var(--text-secondary)`

`.ruoyi-tabbar__action-btn:hover`:
- `color: #409eff` → `color: var(--primary)`
- `border-color: #c6e2ff` → `border-color: var(--primary)`
- `background: #ecf5ff` → `background: var(--sidebar-hover-bg)`

- [ ] **Step 4: 替换 admin-* 全局选择器色值**

`[class*='admin-'][class*='__hero'], ..., [class*='admin-'][class*='__section']`（卡片选择器组）:
- `background: #fff !important` → `background: var(--card-bg) !important`
- `border: 1px solid #ebeef5 !important` → `box-shadow: var(--shadow-card) !important`（删除 border）
- `border-radius: 4px !important` → `border-radius: var(--radius-md) !important`
- `box-shadow: none !important` → 删除此行（上面已改为有值的 shadow）

`[class*='admin-'][class*='__eyebrow']`:
- `color: #409eff !important` → `color: var(--primary) !important`

`[class*='admin-'][class*='__intro']`:
- `color: #606266 !important` → `color: var(--text-secondary) !important`

按钮选择器（含所有 `__button`, `__link`, `__toolbar button` 等）的通用规则:
- `border: 1px solid #dcdfe6 !important` → `border: 1px solid var(--border) !important`
- `background: #fff !important` → `background: var(--card-bg) !important`
- `color: #606266 !important` → `color: var(--text-secondary) !important`
- `border-radius: 4px !important` → `border-radius: var(--radius-sm) !important`
- 新增：`transition: all 0.15s ease`、`font-weight: 500 !important`

按钮 hover 规则:
- `color: #409eff !important` → `color: var(--primary) !important`
- `border-color: #c6e2ff !important` → `border-color: var(--primary) !important`
- `background: #ecf5ff !important` → `background: var(--sidebar-hover-bg) !important`

Primary 按钮 (`.--primary`, `[type='submit']`, `[data-primary='true']`):
- `border-color: #409eff !important; background: #409eff !important` →
  `background: var(--primary-gradient) !important; border: none !important; box-shadow: var(--primary-shadow) !important`

Primary 按钮 hover:
- `background: #66b1ff !important; border-color: #66b1ff !important` →
  `background: var(--primary-gradient) !important; transform: translateY(-1px); box-shadow: 0 4px 12px rgba(37,99,235,0.4) !important`

`[class*='admin-'] input, select, textarea`:
- `border: 1px solid #dcdfe6 !important` → `border: 1px solid var(--border) !important`
- `border-radius: 4px !important` → `border-radius: var(--radius-sm) !important`
- `color: #606266 !important` → `color: var(--text-secondary) !important`

全局 `input:focus, select:focus, textarea:focus`:
- `border-color: #409eff !important` → `border-color: var(--primary) !important`
- `box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.15)` → `box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.15)`

表格/列表行 hover:
- `border-color: #c6e2ff !important` → `border-color: var(--primary) !important`
- `box-shadow: 0 2px 12px 0 rgba(64, 158, 255, 0.12) !important` → `box-shadow: var(--shadow-card) !important`
- `background: #f5faff !important` → `background: var(--sidebar-hover-bg) !important`

`.admin-page__eyebrow`:
- `color: #409eff` → `color: var(--primary)`

`.admin-page__tag`:
- `border: 1px solid #d9ecff` → `border: 1px solid var(--border)`
- `background: #ecf5ff` → `background: var(--sidebar-hover-bg)`
- `color: #409eff` → `color: var(--primary)`

分隔线相关 `border-color: #ebeef5`:
- 全局替换为 `var(--border)`

`#303133` 文字色:
- 全局替换为 `var(--text-primary)`

`#909399` 文字色（muted）:
- 全局替换为 `var(--text-muted)`

`#606266` 文字色（secondary）:
- 全局替换为 `var(--text-secondary)`

User-flow 相关 `.stream-panel__label`, `.user-flow-shell__eyebrow`, `.status-banner__title`:
- `color: #409eff !important` → `color: var(--primary) !important`

- [ ] **Step 5: 验证构建通过**

```bash
cd frontend && npm run build
```
Expected: 无报错，dist 目录生成

- [ ] **Step 6: 运行全量测试确认无回归**

```bash
cd frontend && npm run test
```
Expected: 所有已有测试通过（CSS 改动不影响逻辑测试）

- [ ] **Step 7: Commit**

```bash
git add frontend/src/styles/base.css
git commit -m "feat(admin): introduce CSS token system in base.css

Replace all hardcoded color values with CSS custom properties under :root.
Upgrade sidebar, topbar, tabbar, buttons, and cards to use design tokens.

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 2: App.vue 图标更新

**Files:**
- Modify: `frontend/src/App.vue`

当前 `App.vue` 的 iconMap 使用了旧图标（`Odometer`, `FolderOpened`, `Histogram` 等），需替换为规格指定的图标。

- [ ] **Step 1: 更新 `<script setup>` 中的图标导入**

将第 3–24 行的 `import` 语句替换为以下（保留 `Close, ArrowDown, ArrowRight, Expand, Fold`；`DataAnalysis` 保留给 `log`；其余按规格重新映射）：

```ts
import {
  Close,
  ArrowDown,
  ArrowRight,
  Expand,
  Fold,
  DataAnalysis,
  Monitor,
  Calendar,
  Tickets,
  Document,
  Collection,
  Folder,
  Upload,
  Download,
  TrendCharts,
  EditPen,
  User,
  UserFilled,
  Menu,
} from '@element-plus/icons-vue'
```

- [ ] **Step 2: 更新 `iconMap`**

将第 48–65 行的 `iconMap` 替换为：

```ts
const iconMap = {
  task: Monitor,
  session: Calendar,
  paper: Document,
  bank: Collection,
  category: Folder,
  sendCard: Tickets,
  import: Upload,
  export: Download,
  report: TrendCharts,
  review: EditPen,
  user: User,
  role: UserFilled,
  setting: UserFilled,
  menu: Menu,
  log: DataAnalysis,
  default: Document,
}
```

- [ ] **Step 3: 运行 AppShell 测试确认通过**

```bash
cd frontend && npx vitest run src/__tests__/AppShell.spec.ts
```
Expected: 2 tests pass（测试检查文字内容，不依赖具体图标类型）

- [ ] **Step 4: 构建验证**

```bash
cd frontend && npm run build
```
Expected: 无 TypeScript 错误（新图标名均为 @element-plus/icons-vue 合法导出）

- [ ] **Step 5: Commit**

```bash
git add frontend/src/App.vue
git commit -m "feat(admin): update sidebar icon mapping per design spec

Replace legacy icons with Monitor/Calendar/Collection/TrendCharts/EditPen etc.

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 3: AdminPagination.vue scoped CSS 升级

**Files:**
- Modify: `frontend/src/components/AdminPagination.vue`

仅修改 `<style scoped>` 块，将硬编码色值替换为 CSS 变量引用。

- [ ] **Step 1: 更新 `<style scoped>` 块**

将 `AdminPagination.vue` 中第 61–112 行的 `<style scoped>` 全部替换为：

```css
<style scoped>
.admin-pagination {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.admin-pagination__meta,
.admin-pagination__actions {
  display: flex;
  align-items: center;
  gap: 12px;
  color: var(--text-secondary);
  font-size: 13px;
}

.admin-pagination__meta {
  color: var(--text-muted);
}

.admin-pagination__actions label {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.admin-pagination__actions select,
.admin-pagination__actions button {
  min-height: 32px;
  padding: 6px 12px;
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  background: var(--card-bg);
  color: var(--text-secondary);
  transition: border-color 0.15s ease;
}

.admin-pagination__actions button:hover,
.admin-pagination__actions select:hover {
  border-color: var(--primary);
}

.admin-pagination__actions select:focus {
  border-color: var(--primary);
  outline: none;
}

.admin-pagination__actions span {
  color: var(--primary);
  font-weight: 600;
}

.admin-pagination__actions button:disabled {
  background: var(--border-light);
  color: var(--text-muted);
  border-color: var(--border);
}
</style>
```

- [ ] **Step 2: 构建验证**

```bash
cd frontend && npm run build
```
Expected: 无报错

- [ ] **Step 3: Commit**

```bash
git add frontend/src/components/AdminPagination.vue
git commit -m "feat(admin): upgrade AdminPagination scoped styles to CSS variables

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 4: 速度常量 + useTypewriter composable

**Files:**
- Create: `frontend/src/constants/typewriter.ts`
- Create: `frontend/src/composables/useTypewriter.ts`
- Create: `frontend/src/composables/__tests__/useTypewriter.spec.ts`

- [ ] **Step 1: 创建速度常量文件**

`frontend/src/constants/typewriter.ts`:

```ts
export const TYPEWRITER_STEM_SPEED = 25 // ms/字
export const TYPEWRITER_OPTION_SPEED = 18
export const TYPEWRITER_ANSWER_SPEED = 20
export const TYPEWRITER_ANALYSIS_SPEED = 22
export const TYPEWRITER_TEST_SPEED = 0 // 测试环境：同步，跳过动画
```

- [ ] **Step 2: 写 useTypewriter 的失败测试**

创建 `frontend/src/composables/__tests__/useTypewriter.spec.ts`：

```ts
import { describe, expect, it, vi } from 'vitest'
import { useTypewriter } from '../useTypewriter'

describe('useTypewriter', () => {
  it('speedMs=0 同步路径：onChar 和 onDone 在 type() 返回前同步执行', () => {
    const writer = useTypewriter(0)
    const chars: string[] = []
    let done = false
    writer.type('ABC', (c) => chars.push(c), () => { done = true })
    // Still synchronous before await — chars filled immediately
    expect(chars).toEqual(['A', 'B', 'C'])
    expect(done).toBe(true)
  })

  it('speedMs=0 返回的 Promise 在 await 后 resolve（每任务一个微任务边界）', async () => {
    const writer = useTypewriter(0)
    const chars: string[] = []
    await writer.type('AB', (c) => chars.push(c))
    expect(chars).toEqual(['A', 'B'])
  })

  it('空字符串时立即调用 onDone 不调用 onChar', () => {
    const writer = useTypewriter(0)
    const chars: string[] = []
    let done = false
    writer.type('', (c) => chars.push(c), () => { done = true })
    expect(chars).toEqual([])
    expect(done).toBe(true)
  })

  it('isTyping 在 speedMs>0 打字期间为 true', async () => {
    vi.useFakeTimers()
    const writer = useTypewriter(100)
    expect(writer.isTyping.value).toBe(false)
    const p = writer.type('AB', () => {})
    expect(writer.isTyping.value).toBe(true)
    writer.cancel()
    await vi.advanceTimersByTimeAsync(300)
    await p
    expect(writer.isTyping.value).toBe(false)
    vi.useRealTimers()
  })

  it('cancel() 中止进行中的打字', async () => {
    vi.useFakeTimers()
    const writer = useTypewriter(100)
    const chars: string[] = []
    const p = writer.type('ABCDE', (c) => chars.push(c))
    await vi.advanceTimersByTimeAsync(150) // 第一个字符后
    writer.cancel()
    await vi.advanceTimersByTimeAsync(500)
    await p
    // 至多只有 1 个字符（第一个 timer 触发后 cancel）
    expect(chars.length).toBeLessThanOrEqual(2)
    expect(writer.isTyping.value).toBe(false)
    vi.useRealTimers()
  })

  it('cancel() 在 speedMs=0 时是无操作', () => {
    const writer = useTypewriter(0)
    const chars: string[] = []
    writer.type('AB', (c) => chars.push(c))
    writer.cancel() // no-op after sync complete
    expect(chars).toEqual(['A', 'B'])
  })
})
```

- [ ] **Step 3: 运行测试，确认全部失败**

```bash
cd frontend && npx vitest run src/composables/__tests__/useTypewriter.spec.ts
```
Expected: 文件找不到或全部 FAIL（composable 尚未创建）

- [ ] **Step 4: 实现 useTypewriter.ts**

创建 `frontend/src/composables/useTypewriter.ts`：

```ts
import { ref } from 'vue'
import type { Ref } from 'vue'

interface TypewriterHandle {
  type(text: string, onChar: (char: string) => void, onDone?: () => void): Promise<void>
  cancel(): void
  isTyping: Ref<boolean>
}

export function useTypewriter(speedMs = 25): TypewriterHandle {
  const isTyping = ref(false)
  let cancelled = false

  async function type(
    text: string,
    onChar: (char: string) => void,
    onDone?: () => void,
  ): Promise<void> {
    isTyping.value = true
    cancelled = false

    if (speedMs === 0) {
      // 快速路径：同步 for 循环，无 setTimeout，无额外 Promise
      for (const char of text) {
        onChar(char)
      }
      onDone?.()
      isTyping.value = false
      return
    }

    // 标准路径：setTimeout 链驱动
    for (const char of text) {
      if (cancelled) {
        isTyping.value = false
        return
      }
      await new Promise<void>((resolve) => setTimeout(resolve, speedMs))
      if (cancelled) {
        isTyping.value = false
        return
      }
      onChar(char)
    }
    onDone?.()
    isTyping.value = false
  }

  function cancel() {
    cancelled = true
  }

  return { type, cancel, isTyping }
}
```

- [ ] **Step 5: 运行测试，确认全部通过**

```bash
cd frontend && npx vitest run src/composables/__tests__/useTypewriter.spec.ts
```
Expected: 6 tests pass

- [ ] **Step 6: Commit**

```bash
git add frontend/src/constants/typewriter.ts frontend/src/composables/useTypewriter.ts frontend/src/composables/__tests__/useTypewriter.spec.ts
git commit -m "feat(h5): add useTypewriter composable and speed constants

Callback-driven typewriter with speedMs=0 sync fast path for tests.

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 5: useTypingQueue composable

**Files:**
- Create: `frontend/src/composables/useTypingQueue.ts`
- Create: `frontend/src/composables/__tests__/useTypingQueue.spec.ts`

- [ ] **Step 1: 写失败测试**

创建 `frontend/src/composables/__tests__/useTypingQueue.spec.ts`：

```ts
import { flushPromises } from '@vue/test-utils'
import { describe, expect, it, vi } from 'vitest'
import { useTypingQueue } from '../useTypingQueue'

describe('useTypingQueue', () => {
  it('串行执行队列任务，按顺序调用 onChar', async () => {
    const queue = useTypingQueue()
    const log: string[] = []
    queue.enqueue({ text: 'AB', onChar: (c) => log.push('q1:' + c), speedMs: 0 })
    queue.enqueue({ text: 'C', onChar: (c) => log.push('q2:' + c), speedMs: 0 })
    await flushPromises()
    expect(log).toEqual(['q1:A', 'q1:B', 'q2:C'])
  })

  it('onDone 在任务完成后被调用', async () => {
    const queue = useTypingQueue()
    const done: string[] = []
    queue.enqueue({ text: 'AB', onChar: () => {}, speedMs: 0, onDone: () => done.push('t1') })
    queue.enqueue({ text: 'C', onChar: () => {}, speedMs: 0, onDone: () => done.push('t2') })
    await flushPromises()
    expect(done).toEqual(['t1', 't2'])
  })

  it('flush() 清空待处理队列', async () => {
    vi.useFakeTimers()
    const queue = useTypingQueue()
    const log: string[] = []
    // 第一个任务使用慢速（100ms/字）
    queue.enqueue({ text: 'ABCDE', onChar: (c) => log.push(c), speedMs: 100 })
    queue.enqueue({ text: 'XYZ', onChar: (c) => log.push(c), speedMs: 100 })
    // flush 在第一个字符之前
    queue.flush()
    await vi.advanceTimersByTimeAsync(1000)
    expect(log).toEqual([]) // 无任何字符输出
    vi.useRealTimers()
  })

  it('flush() 后 enqueue 的新任务正常执行', async () => {
    vi.useFakeTimers()
    const queue = useTypingQueue()
    const log: string[] = []
    queue.enqueue({ text: 'OLD', onChar: (c) => log.push('old:' + c), speedMs: 100 })
    queue.flush()
    // 在 flush 后立即入队新任务
    queue.enqueue({ text: 'NEW', onChar: (c) => log.push('new:' + c), speedMs: 0 })
    await flushPromises()
    expect(log.filter((s) => s.startsWith('new:'))).toEqual(['new:N', 'new:E', 'new:W'])
    expect(log.filter((s) => s.startsWith('old:'))).toEqual([])
    vi.useRealTimers()
  })

  it('isRunning 在队列空时为 false，运行时为 true', async () => {
    vi.useFakeTimers()
    const queue = useTypingQueue()
    expect(queue.isRunning.value).toBe(false)
    queue.enqueue({ text: 'AB', onChar: () => {}, speedMs: 100 })
    expect(queue.isRunning.value).toBe(true)
    await vi.advanceTimersByTimeAsync(300)
    await flushPromises()
    expect(queue.isRunning.value).toBe(false)
    vi.useRealTimers()
  })
})
```

- [ ] **Step 2: 运行测试，确认失败**

```bash
cd frontend && npx vitest run src/composables/__tests__/useTypingQueue.spec.ts
```
Expected: 文件找不到或全部 FAIL

- [ ] **Step 3: 实现 useTypingQueue.ts**

创建 `frontend/src/composables/useTypingQueue.ts`：

```ts
import { ref } from 'vue'
import type { Ref } from 'vue'
import { useTypewriter } from './useTypewriter'

export interface TypingTask {
  text: string
  onChar: (char: string) => void
  speedMs?: number
  onDone?: () => void
}

interface TypingQueueHandle {
  enqueue(task: TypingTask): void
  flush(): void
  isRunning: Ref<boolean>
}

export function useTypingQueue(): TypingQueueHandle {
  const pending: TypingTask[] = []
  const isRunning = ref(false)
  let currentWriter: ReturnType<typeof useTypewriter> | null = null
  let generation = 0 // 每次 flush() 时递增，使旧 drain() 自然终止

  async function drain(gen: number): Promise<void> {
    while (pending.length > 0 && gen === generation) {
      const task = pending.shift()!
      const writer = useTypewriter(task.speedMs ?? 25)
      currentWriter = writer
      await writer.type(task.text, task.onChar, task.onDone)
      currentWriter = null
    }
    // 只有当前 generation 的 drain 才能重置 isRunning
    if (gen === generation) {
      isRunning.value = false
    }
  }

  return {
    enqueue(task: TypingTask) {
      pending.push(task)
      if (!isRunning.value) {
        isRunning.value = true
        void drain(generation)
      }
    },
    flush() {
      generation++ // 使进行中的 drain() 自然停止
      pending.splice(0)
      currentWriter?.cancel()
      currentWriter = null
      isRunning.value = false
    },
    isRunning,
  }
}
```

- [ ] **Step 4: 运行测试，确认全部通过**

```bash
cd frontend && npx vitest run src/composables/__tests__/useTypingQueue.spec.ts
```
Expected: 5 tests pass

- [ ] **Step 5: Commit**

```bash
git add frontend/src/composables/useTypingQueue.ts frontend/src/composables/__tests__/useTypingQueue.spec.ts
git commit -m "feat(h5): add useTypingQueue serial task queue composable

Generation-based flush() prevents stale drain() from processing new tasks.

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 6: TypewriterPanel 组件

**Files:**
- Create: `frontend/src/components/TypewriterPanel.vue`
- Create: `frontend/src/components/__tests__/TypewriterPanel.spec.ts`

- [ ] **Step 1: 写失败测试**

创建目录 `frontend/src/components/__tests__/` 并创建 `TypewriterPanel.spec.ts`：

```ts
import { mount } from '@vue/test-utils'
import { describe, expect, it } from 'vitest'

describe('TypewriterPanel', () => {
  it('text 有内容时渲染文字和光标', async () => {
    const { default: TypewriterPanel } = await import('../TypewriterPanel.vue')
    const wrapper = mount(TypewriterPanel, {
      props: { label: '题目', text: 'Hello', tone: 'question', done: false },
    })
    expect(wrapper.text()).toContain('Hello')
    expect(wrapper.find('.typewriter-panel__cursor').exists()).toBe(true)
    expect(wrapper.find('.typewriter-panel__placeholder').exists()).toBe(false)
  })

  it('text 为空时渲染占位符，不渲染光标', async () => {
    const { default: TypewriterPanel } = await import('../TypewriterPanel.vue')
    const wrapper = mount(TypewriterPanel, {
      props: { label: '题目', text: '', done: false },
    })
    expect(wrapper.find('.typewriter-panel__placeholder').exists()).toBe(true)
    expect(wrapper.find('.typewriter-panel__cursor').exists()).toBe(false)
  })

  it('done=true 时光标带 is-done class', async () => {
    const { default: TypewriterPanel } = await import('../TypewriterPanel.vue')
    const wrapper = mount(TypewriterPanel, {
      props: { label: '解析', text: '内容', done: true },
    })
    expect(wrapper.find('.typewriter-panel__cursor').classes()).toContain('is-done')
  })

  it('label 正确渲染', async () => {
    const { default: TypewriterPanel } = await import('../TypewriterPanel.vue')
    const wrapper = mount(TypewriterPanel, {
      props: { label: '正确答案', text: 'A', done: false },
    })
    expect(wrapper.text()).toContain('正确答案')
  })

  it('tone 属性正确设置到 data-tone', async () => {
    const { default: TypewriterPanel } = await import('../TypewriterPanel.vue')
    const wrapper = mount(TypewriterPanel, {
      props: { label: '答案', text: 'X', tone: 'answer', done: false },
    })
    expect(wrapper.find('.typewriter-panel').attributes('data-tone')).toBe('answer')
  })
})
```

- [ ] **Step 2: 运行测试，确认失败**

```bash
cd frontend && npx vitest run src/components/__tests__/TypewriterPanel.spec.ts
```
Expected: 文件找不到或全部 FAIL

- [ ] **Step 3: 实现 TypewriterPanel.vue**

创建 `frontend/src/components/TypewriterPanel.vue`：

```vue
<script setup lang="ts">
defineProps<{
  label: string
  text: string
  tone?: 'question' | 'answer'
  done?: boolean
}>()
</script>

<template>
  <section class="typewriter-panel" :data-tone="tone ?? 'question'">
    <div class="typewriter-panel__label">{{ label }}</div>
    <div class="typewriter-panel__content">
      <template v-if="text.length > 0">
        {{ text }}<span class="typewriter-panel__cursor" :class="{ 'is-done': done }">▋</span>
      </template>
      <span v-else class="typewriter-panel__placeholder">···</span>
    </div>
  </section>
</template>

<style scoped>
.typewriter-panel {
  border-radius: 6px;
  padding: 1rem 1.1rem;
  border: 1px solid #ebeef5;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.typewriter-panel[data-tone='answer'] {
  background: #f5f7fa;
}

.typewriter-panel__label {
  font-size: 0.78rem;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: var(--primary, #2563eb);
  margin-bottom: 0.75rem;
}

.typewriter-panel__content {
  white-space: pre-wrap;
  line-height: 1.75;
  color: #172033;
  min-height: 3rem;
}

.typewriter-panel__placeholder {
  color: var(--text-muted, #909399);
  font-style: italic;
}

.typewriter-panel__cursor {
  display: inline-block;
  color: var(--primary, #2563eb);
  animation: tw-blink 0.8s step-end infinite;
  margin-left: 1px;
}

.typewriter-panel__cursor.is-done {
  opacity: 0;
  transition: opacity 0.4s ease;
  animation: none;
}

@keyframes tw-blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}
</style>
```

- [ ] **Step 4: 运行测试，确认全部通过**

```bash
cd frontend && npx vitest run src/components/__tests__/TypewriterPanel.spec.ts
```
Expected: 5 tests pass

- [ ] **Step 5: Commit**

```bash
git add frontend/src/components/TypewriterPanel.vue frontend/src/components/__tests__/TypewriterPanel.spec.ts
git commit -m "feat(h5): add TypewriterPanel component with blinking cursor and empty state

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 7: QuestionCard.vue — optionDisplays prop

**Files:**
- Modify: `frontend/src/components/QuestionCard.vue`

- [ ] **Step 1: 更新 `<script setup>` 中的 props 定义**

将 `QuestionCard.vue` 第 5–10 行替换为：

```ts
const props = defineProps<{
  question: InteractiveQuestion | null
  singleValue: string
  multipleValue: string[]
  textValue: string
  optionDisplays?: string[] // 可选，默认 []；未传时回退到 option.text
}>()
```

- [ ] **Step 2: 更新模板中的选项文字绑定与淡入 class**

将 `<label>` 渲染选项的部分（第 40–61 行）替换为：

```html
<div v-if="isChoice" class="question-card__options">
  <label
    v-for="(option, i) in question?.options ?? []"
    :key="option.key"
    class="question-card__option"
    :class="{ 'is-visible': (props.optionDisplays?.[i] ?? option.text).length > 0 }"
  >
    <input
      v-if="question?.questionType === 'multiple'"
      type="checkbox"
      :checked="multipleValue.includes(option.key)"
      @change="toggleMultiple(option.key, ($event.target as HTMLInputElement).checked)"
    />
    <input
      v-else
      type="radio"
      name="question-answer"
      :checked="singleValue === option.key"
      @change="emit('update:singleValue', option.key)"
    />
    <span class="question-card__option-key">{{ option.key }}</span>
    <span class="question-card__option-text">
      {{ props.optionDisplays?.[i] !== undefined ? props.optionDisplays[i] : option.text }}
    </span>
  </label>
</div>
```

注意：原来的 `v-for="option in question?.options ?? []"` 需要加上索引 `(option, i)`。

- [ ] **Step 3: 在 `<style scoped>` 末尾添加淡入样式**

在 `.question-card__textarea` 样式后追加：

```css
.question-card__option {
  opacity: 0;
  transform: translateY(4px);
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.question-card__option.is-visible {
  opacity: 1;
  transform: translateY(0);
}
```

**注意：** 这覆盖了原有的 `.question-card__option` 样式。需将原有样式与新增动画样式合并，不是追加两套规则。最终的 `.question-card__option` 规则如下：

```css
.question-card__option {
  display: grid;
  grid-template-columns: auto auto 1fr;
  gap: 0.75rem;
  align-items: start;
  padding: 0.9rem 1rem;
  border-radius: 4px;
  border: 1px solid #ebeef5;
  background: #fafafa;
  opacity: 0;
  transform: translateY(4px);
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.question-card__option.is-visible {
  opacity: 1;
  transform: translateY(0);
}
```

- [ ] **Step 4: 验证现有使用方不受影响**

`optionDisplays` 为可选 prop，未传时 `props.optionDisplays?.[i]` 为 `undefined`，回退到 `option.text`。当 `option.text` 非空时，`is-visible` class 为 true，选项保持可见。运行全量测试验证无回归：

```bash
cd frontend && npm run test
```
Expected: 所有已有测试通过（`optionDisplays` 可选，不影响现有使用方）

- [ ] **Step 5: Commit**

```bash
git add frontend/src/components/QuestionCard.vue
git commit -m "feat(h5): add optional optionDisplays prop to QuestionCard for typewriter fade-in

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## Task 8: H5TrialView 集成打字机队列

**Files:**
- Modify: `frontend/src/views/H5TrialView.vue`
- Modify: `frontend/src/views/__tests__/H5TrialView.spec.ts`

- [ ] **Step 1: 更新测试文件，添加 vi.mock + 修复 2 个 await**

在 `H5TrialView.spec.ts` 已有的 `vi.mock('../../api/h5', ...)` 代码块之后，紧接着插入：

```ts
vi.mock('../../constants/typewriter', () => ({
  TYPEWRITER_STEM_SPEED: 0,
  TYPEWRITER_OPTION_SPEED: 0,
  TYPEWRITER_ANSWER_SPEED: 0,
  TYPEWRITER_ANALYSIS_SPEED: 0,
  TYPEWRITER_TEST_SPEED: 0,
}))
```

> Vitest 会自动提升 `vi.mock()` 到文件顶部，因此放在任何 import 之后均可；推荐紧跟已有 mock 块以保持集中。

同时在文件顶部 import 区补充 `flushPromises` 的导入：

```ts
import { flushPromises, mount } from '@vue/test-utils'
```

（原来是 `import { mount } from '@vue/test-utils'`）

然后找到 **test 3**（`确认下一题失败后应保留反馈并停留在当前题`）中提交按钮 click 之后的 await：

```ts
// 改前：
await wrapper.get('[data-testid="submit-current-answer"]').trigger('click')
await Promise.resolve()
await Promise.resolve()
```

改为：

```ts
// 改后：
await wrapper.get('[data-testid="submit-current-answer"]').trigger('click')
await flushPromises()
```

以及最后的 confirmNext click：

```ts
// 改前：
await wrapper.get('[data-testid="confirm-next-question"]').trigger('click')
await Promise.resolve()
await Promise.resolve()
```

改为：

```ts
// 改后：
await wrapper.get('[data-testid="confirm-next-question"]').trigger('click')
await flushPromises()
```

找到 **test 8**（`离线提交当前题后恢复在线应自动继续提交`）中 online 事件后的 await：

```ts
// 改前：
window.dispatchEvent(new Event('online'))
await Promise.resolve()
await Promise.resolve()
```

改为：

```ts
// 改后：
window.dispatchEvent(new Event('online'))
await flushPromises()
```

- [ ] **Step 2: 运行现有测试，确认在修改 H5TrialView.vue 之前失败**

```bash
cd frontend && npx vitest run src/views/__tests__/H5TrialView.spec.ts
```
Expected: FAIL（`H5TrialView.vue` 此时仍导入 `StreamPanel` 而非 `TypewriterPanel`；`constants/typewriter` 虽已存在但 vue 文件尚未引用；测试中依赖打字机行为的断言将失败）

- [ ] **Step 3: 修改 H5TrialView.vue — 更新 imports**

在 `<script setup>` 部分：

1. 找到行 `import StreamPanel from '../components/StreamPanel.vue'`，删除该行
2. 在原位置添加：

```ts
import TypewriterPanel from '../components/TypewriterPanel.vue'
import { useTypingQueue } from '../composables/useTypingQueue'
import {
  TYPEWRITER_STEM_SPEED,
  TYPEWRITER_OPTION_SPEED,
  TYPEWRITER_ANSWER_SPEED,
  TYPEWRITER_ANALYSIS_SPEED,
} from '../constants/typewriter'
```

- [ ] **Step 4: 添加新响应式变量和 queue**

在 `const streamState = ...` 定义之后，`const canSubmit = ...` 之前，插入：

> 注意：后续步骤的插入操作会使行号偏移；以下步骤均以代码文本为锚点定位，不依赖行号。

```ts
const stemDisplay = ref('')
const optionDisplays = ref<string[]>([])
const optionDone = ref<boolean[]>([])
const answerDisplay = ref('')
const analysisDisplay = ref('')
const cursorDone = reactive({ stem: false, answer: false, analysis: false })

const queue = useTypingQueue()
```

- [ ] **Step 5: 修改 applyQuestionMeta 函数**

在 `applyQuestionMeta` 函数中，找到行 `question.value = {`，在该行**之前**插入：

```ts
queue.flush()
stemDisplay.value = ''
optionDisplays.value = []
optionDone.value = []
cursorDone.stem = false
cursorDone.answer = false
cursorDone.analysis = false
```

- [ ] **Step 6: 在 loadQuestion 成功路径中添加入队逻辑**

在 `loadQuestion()` 函数中，找到行 `retryAfterReconnect.value = false`，在该行之后、紧接的 `loadingQuestion.value = false` 之前，插入：

```ts
// 题目流完成，入队打字机任务
queue.enqueue({
  text: streamState.questionText,
  speedMs: TYPEWRITER_STEM_SPEED,
  onChar: (c) => {
    stemDisplay.value += c
  },
  onDone: () => {
    cursorDone.stem = true
  },
})
question.value?.options.forEach((opt, i) => {
  optionDisplays.value.push('')
  optionDone.value.push(false)
  queue.enqueue({
    text: opt.key + '  ' + opt.text,
    speedMs: TYPEWRITER_OPTION_SPEED,
    onChar: (c) => {
      optionDisplays.value[i] += c
    },
    onDone: () => {
      optionDone.value[i] = true
    },
  })
})
```

- [ ] **Step 7: 在 handleSubmit 中添加答案/解析入队逻辑**

在 `handleSubmit()` 的 `try` 块内，找到行 `feedback.value = nextFeedback`（该行紧接 `} catch` 之前），在该行之后、`} catch` 之前插入（**确保插入在 `try` 块内，而非外部**）：

```ts
// 提交反馈完成，入队答案和解析打字机任务
answerDisplay.value = ''
analysisDisplay.value = ''
cursorDone.answer = false
cursorDone.analysis = false
queue.enqueue({
  text: streamState.answerText,
  speedMs: TYPEWRITER_ANSWER_SPEED,
  onChar: (c) => {
    answerDisplay.value += c
  },
  onDone: () => {
    cursorDone.answer = true
  },
})
queue.enqueue({
  text: streamState.analysisText,
  speedMs: TYPEWRITER_ANALYSIS_SPEED,
  onChar: (c) => {
    analysisDisplay.value += c
  },
  onDone: () => {
    cursorDone.analysis = true
  },
})
```

- [ ] **Step 8: 更新 onBeforeUnmount**

在 `onBeforeUnmount(() => {` 的函数体中，找到第一行 `stopCountdown()`，在其**之前**插入 `queue.flush()` 作为第一条语句：

```ts
onBeforeUnmount(() => {
  queue.flush()          // ← 新增，放在最前
  stopCountdown()
  window.removeEventListener('offline', handleOffline)
  window.removeEventListener('online', handleOnline)
})
```

（仅插入 `queue.flush()` 一行，其余三行保持不变）

- [ ] **Step 9: 更新模板 — 替换 3 处 StreamPanel**

将模板中第一处 `<StreamPanel`（题目，约第 450 行）替换为：

```html
<TypewriterPanel label="题目" :text="stemDisplay" tone="question" :done="cursorDone.stem" />
```

将第二处 `<StreamPanel`（答案，约第 498 行）替换为：

```html
<TypewriterPanel label="正确答案" :text="answerDisplay" tone="answer" :done="cursorDone.answer" />
```

将第三处 `<StreamPanel`（解析，约第 503 行）替换为：

```html
<TypewriterPanel label="解析" :text="analysisDisplay" tone="answer" :done="cursorDone.analysis" />
```

- [ ] **Step 10: 更新 `<QuestionCard>` 传入 optionDisplays**

在 `<QuestionCard>` 标签（约第 457 行）添加 prop：

```html
<QuestionCard
  :question="question"
  :single-value="singleValue"
  :multiple-value="multipleValue"
  :text-value="textValue"
  :option-displays="optionDisplays"
  @update:single-value="singleValue = $event"
  @update:multiple-value="multipleValue = $event"
  @update:text-value="textValue = $event"
/>
```

> **optionDisplays 覆盖说明：** 测试使用 `speedMs=0` mock，`optionDisplays` 会在 `flushPromises()` 后同步填充。测试 3 和测试 8 通过 `await flushPromises()` 等待所有微任务完成，可隐式覆盖选项渲染路径。如某个测试明确检查选项文字，可在 `flushPromises()` 后加断言 `expect(wrapper.text()).toContain(...)` 验证。

- [ ] **Step 11: 运行 H5TrialView 测试，确认全部通过**

```bash
cd frontend && npx vitest run src/views/__tests__/H5TrialView.spec.ts
```
Expected: 8 tests pass

如有某个 test 失败且错误为"找不到文字内容"，检查该 test 是否需要更多 `await flushPromises()` 调用。

- [ ] **Step 12: 全量测试**

```bash
cd frontend && npm run test
```
Expected: 所有测试通过（无回归）

- [ ] **Step 13: 构建验证**

```bash
cd frontend && npm run build
```
Expected: 无 TypeScript 错误，无构建警告

- [ ] **Step 14: Commit**

```bash
git add frontend/src/views/H5TrialView.vue frontend/src/views/__tests__/H5TrialView.spec.ts
git commit -m "feat(h5): integrate typewriter queue in H5TrialView

Replace 3 StreamPanel usages with TypewriterPanel. Stem, options, answer,
and analysis are now typed out character-by-character via useTypingQueue.
Add queue.flush() in onBeforeUnmount to prevent stale timeouts.

Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>"
```

---

## 验收标准

全部实现完成后，检查以下内容：

1. `cd frontend && npm run build` 无报错
2. `cd frontend && npm run test` 全量通过（含 H5TrialView 原有 8 个用例）
3. 浏览器打开管理后台：侧边栏深蓝近黑配色，激活菜单显示蓝紫渐变高亮，图标更新
4. H5 端开始答题：题干逐字打出 → 选项逐条淡入并逐字打出，光标末尾闪烁
5. H5 提交答案后：正确答案和解析逐字打出，光标打完后淡出
6. H5 路由跳转后（browser devtools）无"Cannot set property of undefined"等卸载后 timer 错误
