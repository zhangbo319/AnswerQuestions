# UI 全面美化重设计 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 通过修改 base.css 全局变量 + 关键组件，将管理后台和 H5 答题端升级为现代极简蓝白风格，提升按钮层级、选项交互和进度感知。

**Architecture:** 分两层改动：(1) `base.css` 全局 CSS 变量更新 + admin 通配选择器扩展，无需改 View 逻辑即可覆盖所有 admin 页面；(2) 四个 H5 组件（QuestionCard / UserFlowShell / StatusBanner / ActionFooter）的 DOM 结构和 scoped CSS 改动，以及新增 AdminStatusBadge 组件。View 层只需做最小化接入：添加 data 属性和 props。

**Tech Stack:** Vue 3 + TypeScript，Vitest + @vue/test-utils，scoped CSS（无 Element Plus 运行时）

**Spec:** `docs/superpowers/specs/2026-03-26-ui-redesign-design.md`

---

## 文件改动清单

| 文件 | 操作 |
|------|------|
| `frontend/src/styles/base.css` | 修改：CSS 变量值 + 新增 2 个变量 + 按钮层级规则 + 摘要卡片 + Hero 顶条 + H5 按钮类 + 移除 status-banner 通配覆盖 |
| `frontend/src/components/QuestionCard.vue` | 修改：重构选项 DOM（label→div[role]），单选+多选自定义样式 |
| `frontend/src/components/UserFlowShell.vue` | 修改：新增 `questionNo`/`totalQuestionCount` props + 顶部进度条 |
| `frontend/src/components/StatusBanner.vue` | 修改：仅替换 `<style scoped>`，保持 props/模板不变 |
| `frontend/src/components/ActionFooter.vue` | 修改：CSS 改为 flex space-between |
| `frontend/src/components/AdminStatusBadge.vue` | 新建：彩色状态徽标组件 |
| `frontend/src/components/__tests__/AdminStatusBadge.spec.ts` | 新建：AdminStatusBadge 单元测试 |
| `frontend/src/views/AdminPaperDetailView.vue` | 修改：关键按钮加 `data-primary/secondary/ghost` 属性 |
| `frontend/src/views/AdminSessionDetailView.vue` | 修改：同上 |
| `frontend/src/views/AdminPaperListView.vue` | 修改：状态列接入 AdminStatusBadge + 关键按钮属性 |
| `frontend/src/views/AdminSessionListView.vue` | 修改：同上 |
| `frontend/src/views/AdminReportView.vue` | 修改：状态列接入 AdminStatusBadge（如有状态字段） |
| `frontend/src/views/ExamAnswerView.vue` | 修改：UserFlowShell 新增 props；ActionFooter 内按钮加样式类 |
| `frontend/src/views/H5TrialView.vue` | 修改：同上 |

---

## Task 1：base.css — CSS 变量与全局样式更新

**Files:**
- Modify: `frontend/src/styles/base.css:1-57`（`:root` 变量块）
- Modify: `frontend/src/styles/base.css:573-638`（admin 通配规则区域）
- Modify: `frontend/src/styles/base.css:993-1007`（status-banner 通配规则）
- Modify: `frontend/src/styles/base.css`（末尾追加新规则）

### 背景

`base.css` 全局通配选择器（如 `[class*='admin-'] button`）已使用 `!important` 强制覆盖所有 admin 按钮样式，只需在此机制上扩展 `data-secondary` 和 `data-ghost` 属性规则即可。**不引入新变量名**，只更新现有变量值。

- [ ] **Step 1：更新 `:root` 中的现有变量值（base.css 第 14-57 行）**

将以下变量的值更新为（仅列出需要改动的行）：

```css
/* 文字颜色（base.css ~28-30行） */
--text-primary: #0f172a;      /* 原 #1a1f36 */
--text-secondary: #64748b;    /* 原 #606266 */
--text-muted: #94a3b8;        /* 原 #909399 */

/* 边框（base.css ~24行） */
--border: #e2e8f0;            /* 原 #e4e7ed */

/* 圆角（base.css ~33-35行） */
--radius-sm: 8px;             /* 原 6px */
--radius-md: 10px;            /* 原 8px */
--radius-lg: 14px;            /* 原 12px */
```

在 `:root {}` 关闭括号 `}` 之前追加两个新变量（`:root` 块在约第 14-57 行）：

```css
  /* Primary 浅色背景 */
  --primary-light: #eff6ff;
  --primary-border: #bfdbfe;
```

- [ ] **Step 2：在 base.css 第 638 行后（admin 通配规则末尾）追加按钮层级规则**

```css
/* ===== 按钮层级：次操作（data-secondary）===== */
[class*='admin-'] button[data-secondary='true'] {
  background: #fff !important;
  border: 1.5px solid var(--primary) !important;
  color: var(--primary) !important;
  box-shadow: none !important;
}

[class*='admin-'] button[data-secondary='true']:hover {
  background: var(--primary-light) !important;
  color: var(--primary) !important;
}

/* ===== 按钮层级：幽灵（data-ghost）===== */
[class*='admin-'] button[data-ghost='true'] {
  background: transparent !important;
  border: none !important;
  color: var(--text-muted) !important;
  box-shadow: none !important;
  min-height: unset !important;
}

[class*='admin-'] button[data-ghost='true']:hover {
  color: var(--text-secondary) !important;
  background: transparent !important;
}
```

- [ ] **Step 3：在 base.css 末尾追加 `.admin-page__summary-item` 增强规则**

> **策略说明：** 不在原始规则（约第 810-817 行）上做 in-place 编辑，而是在文件末尾追加新规则并使用 `!important`，确保覆盖现有通配选择器中可能出现的同名属性。

在 base.css 末尾追加：

```css
/* ===== 统计摘要卡片增强 ===== */
.admin-page__summary-item {
  background: var(--card-bg) !important;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04) !important;
}

.admin-page__summary-item strong {
  font-size: 22px !important;
  font-weight: 700 !important;
  line-height: 1.2 !important;
}
```

- [ ] **Step 4：精确移除 base.css 中三处 `.status-banner` 通配覆盖**

**第一处（base.css ~993-1007 行）**：从 border-radius/border/background/box-shadow 通配选择器列表中移除 `.status-banner,`。

找到这一段（使用 Edit tool）：
```css
.user-flow-shell__hero,
.user-flow-shell__content,
.status-banner,
.question-card,
```
替换为（删除 `.status-banner,` 这行）：
```css
.user-flow-shell__hero,
.user-flow-shell__content,
.question-card,
```

**第二处（base.css ~1013-1017 行）**：从 `color: var(--primary) !important` 通配选择器列表中移除 `.status-banner__title,`。

找到：
```css
.user-flow-shell__eyebrow,
.status-banner__title,
.stream-panel__label {
  color: var(--primary) !important;
}
```
替换为：
```css
.user-flow-shell__eyebrow,
.stream-panel__label {
  color: var(--primary) !important;
}
```

**第三处（base.css ~1019-1024 行）**：从 `color: var(--text-secondary) !important` 通配选择器列表中移除 `.status-banner__message,`。

找到：
```css
.user-flow-shell__subtitle,
.status-banner__message,
.stream-panel__hint,
.result-view__grid span {
  color: var(--text-secondary) !important;
}
```
替换为：
```css
.user-flow-shell__subtitle,
.stream-panel__hint,
.result-view__grid span {
  color: var(--text-secondary) !important;
}
```

- [ ] **Step 5：在 base.css 末尾追加 Hero 渐变顶条规则**

> 注意：`--primary-gradient` 已在 base.css 第 17 行定义（`linear-gradient(135deg, #2563eb, #7c3aed)`），无需新增。

```css
/* ===== Admin Hero 渐变顶条 ===== */
.admin-page__hero::before {
  content: '';
  display: block;
  width: calc(100% + 40px);
  height: 3px;
  background: var(--primary-gradient);
  margin: -16px -20px 16px;
  border-radius: var(--radius-md) var(--radius-md) 0 0;
}
```

> **风险提示：** `.admin-page__hero` 是 flex 容器，`::before` 会成为 flex item，可能影响布局。实施后需在 dev server 目视验证 AdminPaperDetailView / AdminSessionDetailView 中 Hero 区域不变形。若变形，改用在 `.admin-page__hero` 内 Vue 模板中插入真实 `<div>` 的方案。

- [ ] **Step 6：在 base.css 末尾追加 H5 操作按钮公共样式**

```css
/* ===== H5 答题页操作按钮 ===== */
.action-next-btn {
  padding: 10px 28px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, #2563eb, #4f46e5);
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.35);
  cursor: pointer;
  transition: transform 0.1s;
}

.action-next-btn:hover {
  transform: translateY(-1px);
}

.action-next-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}

.action-skip-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 8px;
  font-size: 13px;
  color: #94a3b8;
  background: transparent;
  cursor: pointer;
}

.action-skip-btn:hover {
  color: #64748b;
}
```

- [ ] **Step 7：运行前端测试确认无样式破坏性问题**

```bash
cd frontend && npm run test
```

期望：全部通过（CSS 变量更新不影响 JS 逻辑测试）

- [ ] **Step 8：提交**

```bash
git add frontend/src/styles/base.css
git commit -m "style: update CSS variables and extend admin button hierarchy in base.css"
```

---

## Task 2：AdminStatusBadge.vue — 状态徽标组件

**Files:**
- Create: `frontend/src/components/AdminStatusBadge.vue`
- Create: `frontend/src/components/__tests__/AdminStatusBadge.spec.ts`

- [ ] **Step 1：新建测试文件**

新建 `frontend/src/components/__tests__/AdminStatusBadge.spec.ts`：

```typescript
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
```

- [ ] **Step 2：运行测试确认失败**

```bash
cd frontend && npx vitest run src/components/__tests__/AdminStatusBadge.spec.ts
```

期望：FAIL（文件不存在）

- [ ] **Step 3：实现 AdminStatusBadge.vue**

新建 `frontend/src/components/AdminStatusBadge.vue`：

```vue
<script setup lang="ts">
defineProps<{
  status: 'draft' | 'published' | 'active' | 'closed' | 'failed' | 'reviewing'
}>()

const labelMap: Record<string, string> = {
  draft: '草稿',
  published: '已发布',
  active: '进行中',
  closed: '已关闭',
  failed: '失败',
  reviewing: '评分中',
}
</script>

<template>
  <span class="status-badge" :data-status="status">
    {{ labelMap[status] }}
  </span>
</template>

<style scoped>
.status-badge {
  font-size: 11px;
  padding: 3px 10px;
  border-radius: 20px;
  font-weight: 600;
  display: inline-block;
  white-space: nowrap;
}

.status-badge[data-status='draft']     { background: #fef9c3; color: #92400e; }
.status-badge[data-status='published'] { background: #dbeafe; color: #1e40af; }
.status-badge[data-status='active']    { background: #dcfce7; color: #15803d; }
.status-badge[data-status='closed']    { background: #f1f5f9; color: #475569; }
.status-badge[data-status='failed']    { background: #fee2e2; color: #b91c1c; }
.status-badge[data-status='reviewing'] { background: #f3e8ff; color: #7e22ce; }
</style>
```

- [ ] **Step 4：运行测试确认通过**

```bash
cd frontend && npx vitest run src/components/__tests__/AdminStatusBadge.spec.ts
```

期望：PASS（2 tests）

- [ ] **Step 5：提交**

```bash
git add frontend/src/components/AdminStatusBadge.vue frontend/src/components/__tests__/AdminStatusBadge.spec.ts
git commit -m "feat: add AdminStatusBadge component with colored pill style"
```

---

## Task 3：QuestionCard.vue — 选项交互重构

**Files:**
- Modify: `frontend/src/components/QuestionCard.vue`

> **背景：** 现有实现用 `<label>` 包裹 `<input type="radio/checkbox">`，原生 input 可见。改为 `<div role="radio/checkbox">` 整行点击，自定义圆形/方形指示器，隐藏原生 input。

- [ ] **Step 1：在 H5TrialView 测试文件中检查现有用例是否涉及选项 DOM 结构**

```bash
cd frontend && grep -n "option\|radio\|checkbox\|label\|input" src/views/__tests__/H5TrialView.spec.ts
```

期望：只看到与业务行为相关的断言（点击按钮、提交等），不存在 `label` 或 `input[type=radio]` 的 DOM 断言。如存在，记录需要同步更新的行号。

- [ ] **Step 2：修改 QuestionCard.vue 模板和脚本部分**

将 `frontend/src/components/QuestionCard.vue` 中 `<div v-if="isChoice" class="question-card__options">` 内的内容替换为：

```vue
<div v-if="isChoice" class="question-card__options" role="group">
  <!-- 单选题 / 判断题 -->
  <template v-if="question?.questionType !== 'multiple'">
    <div
      v-for="option in question?.options ?? []"
      :key="option.key"
      class="question-card__option"
      :class="{ 'question-card__option--selected': singleValue === option.key }"
      role="radio"
      :aria-checked="singleValue === option.key"
      tabindex="0"
      @click="emit('update:singleValue', option.key)"
      @keydown.space.prevent="emit('update:singleValue', option.key)"
      @keydown.enter.prevent="emit('update:singleValue', option.key)"
    >
      <div class="question-card__option-indicator">
        <div v-if="singleValue === option.key" class="question-card__option-dot" />
      </div>
      <span class="question-card__option-key">{{ option.key }}</span>
      <span class="question-card__option-text">{{ option.text }}</span>
    </div>
  </template>

  <!-- 多选题 -->
  <template v-else>
    <div
      v-for="option in question?.options ?? []"
      :key="option.key"
      class="question-card__option question-card__option--checkbox"
      :class="{ 'question-card__option--selected': multipleValue.includes(option.key) }"
      role="checkbox"
      :aria-checked="multipleValue.includes(option.key)"
      tabindex="0"
      @click="toggleMultiple(option.key, !multipleValue.includes(option.key))"
      @keydown.space.prevent="toggleMultiple(option.key, !multipleValue.includes(option.key))"
    >
      <div class="question-card__option-indicator">
        <span v-if="multipleValue.includes(option.key)" class="question-card__option-check">✓</span>
      </div>
      <span class="question-card__option-key">{{ option.key }}</span>
      <span class="question-card__option-text">{{ option.text }}</span>
    </div>
  </template>
</div>
```

- [ ] **Step 3：替换 QuestionCard.vue 的 `<style scoped>`**

将 `.question-card__options` 之后的所有选项相关样式（`.question-card__option`、`.question-card__option input`、`.question-card__option-key`、`.question-card__option-text`）替换为：

```css
.question-card__options {
  display: grid;
  gap: 0.8rem;
}

.question-card__option {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 11px 14px;
  border: 1.5px solid #e2e8f0;
  border-radius: 8px;
  background: #fff;
  cursor: pointer;
  transition: border-color 0.15s, background 0.15s;
  user-select: none;
}

.question-card__option:focus-visible {
  outline: 2px solid #2563eb;
  outline-offset: 2px;
}

.question-card__option--selected {
  border: 2px solid #2563eb;
  background: #eff6ff;
}

/* === Radio 指示器（默认圆形） === */
.question-card__option-indicator {
  width: 20px;
  height: 20px;
  border: 2px solid #cbd5e1;
  border-radius: 50%;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.question-card__option--selected .question-card__option-indicator {
  border-color: #2563eb;
  background: #2563eb;
}

.question-card__option-dot {
  width: 8px;
  height: 8px;
  background: #fff;
  border-radius: 50%;
}

/* === Checkbox 指示器（方形） === */
.question-card__option--checkbox .question-card__option-indicator {
  border-radius: 4px;
}

.question-card__option-check {
  font-size: 13px;
  font-weight: 700;
  color: #fff;
  line-height: 1;
}

/* === 文字 === */
.question-card__option-key {
  font-weight: 700;
  font-size: 13px;
  color: #64748b;
  flex-shrink: 0;
}

.question-card__option--selected .question-card__option-key {
  color: #1d4ed8;
}

.question-card__option-text {
  font-size: 13px;
  color: #374151;
  line-height: 1.5;
}

.question-card__option--selected .question-card__option-text {
  color: #1d4ed8;
  font-weight: 500;
}
```

> **注意：** 保留 `.question-card`、`.question-card__header`、`.question-card__badge`、`.question-card__score`、`.question-card__textarea` 的现有样式不变。

- [ ] **Step 4：运行测试（H5TrialView 和 ExamAnswerView 涉及 QuestionCard 的用例）**

```bash
cd frontend && npm run test
```

期望：全部通过。若有关于 `label` 或 `input[type=radio]` 的断言失败，将其更新为 `div[role='radio']` 或 `div[role='checkbox']`。

- [ ] **Step 5：提交**

```bash
git add frontend/src/components/QuestionCard.vue
git commit -m "feat: redesign QuestionCard option interaction with custom radio/checkbox indicators"
```

---

## Task 4：UserFlowShell.vue — 进度条

**Files:**
- Modify: `frontend/src/components/UserFlowShell.vue`

> **背景：** 保留所有现有 props（eyebrow/title/subtitle/timerText/identityTitle/identitySubtitle）不变，新增两个可选 props（questionNo/totalQuestionCount），在 `<main>` 最顶部插入 3px 渐变进度条。现有 7 个调用方不传新 props 时进度条宽度为 0（不显示）。

- [ ] **Step 1：修改 UserFlowShell.vue 的 script setup**

在 `defineProps<{...}>()` 中追加两个可选 props（不改动现有 props）：

```typescript
defineProps<{
  eyebrow: string
  title: string
  subtitle?: string
  timerText?: string
  identityTitle?: string
  identitySubtitle?: string
  questionNo?: number
  totalQuestionCount?: number
}>()

const progressPercent = computed(() =>
  props.totalQuestionCount && props.totalQuestionCount > 0
    ? Math.min(100, Math.round(((props.questionNo ?? 0) / props.totalQuestionCount) * 100))
    : 0
)
```

> 需要在文件顶部加 `import { computed } from 'vue'`（如尚未引入）并将 `defineProps` 结果赋值给 `const props = defineProps<...>()`。

- [ ] **Step 2：在模板中插入进度条 div**

在 `<main class="user-flow-shell">` 开头（`<section class="user-flow-shell__hero">` 之前）插入：

```vue
<div class="user-flow-shell__progress-track" aria-hidden="true">
  <div
    class="user-flow-shell__progress-bar"
    :style="{ width: progressPercent + '%' }"
  />
</div>
```

- [ ] **Step 3：在 `<style scoped>` 中追加进度条样式**

> **注意：此处与规格文档存在有意偏差。** 规格文档定义 `margin: 0`，但那会让进度条内缩于父级 padding 内。这里改为 `margin: -1.25rem -1.25rem 0` 使进度条撑满整个卡片宽度（抵消父级 `padding: 1.25rem`），与设计稿"3px 顶边通栏"效果一致。实施后需目视确认进度条贴左右边缘。

```css
.user-flow-shell__progress-track {
  height: 3px;
  background: #e2e8f0;
  margin: -1.25rem -1.25rem 0;  /* 抵消父级 padding，使进度条撑满卡片宽度 */
}

.user-flow-shell__progress-bar {
  height: 3px;
  background: linear-gradient(90deg, #2563eb, #7c3aed);
  transition: width 0.3s ease;
}
```

- [ ] **Step 4：运行测试**

```bash
cd frontend && npm run test
```

期望：全部通过（新增 props 是可选的，现有调用方不受影响）

- [ ] **Step 5：提交**

```bash
git add frontend/src/components/UserFlowShell.vue
git commit -m "feat: add progress bar to UserFlowShell with questionNo/totalQuestionCount props"
```

---

## Task 5：StatusBanner.vue — 左色条样式

**Files:**
- Modify: `frontend/src/components/StatusBanner.vue`（仅 `<style scoped>`）

> **背景：** `tone` prop 和模板逻辑完全保持不变，只替换 scoped CSS。已在 Task 1 中从 base.css 通配规则中移除了 `status-banner__title` 和 `status-banner__message` 的颜色覆盖，所以 scoped 样式现在可以正常生效。

- [ ] **Step 1：替换 StatusBanner.vue 的 `<style scoped>` 整块内容**

```css
.status-banner {
  display: flex;
  gap: 10px;
  align-items: flex-start;
  padding: 10px 14px;
  border-radius: 0 8px 8px 0;
  border: 1px solid #e2e8f0;
  border-left-width: 4px;
  background: #fff;
}

.status-banner[data-tone='info'] {
  border-color: #bfdbfe;
  border-left-color: #3b82f6;
  background: #eff6ff;
}

.status-banner[data-tone='success'] {
  border-color: #bbf7d0;
  border-left-color: #22c55e;
  background: #f0fdf4;
}

.status-banner[data-tone='warning'] {
  border-color: #fde68a;
  border-left-color: #f59e0b;
  background: #fffbeb;
}

.status-banner[data-tone='error'] {
  border-color: #fecaca;
  border-left-color: #ef4444;
  background: #fef2f2;
}

.status-banner__title {
  font-size: 12px;
  font-weight: 700;
  color: inherit;
}

.status-banner[data-tone='info']    .status-banner__title { color: #1e40af; }
.status-banner[data-tone='success'] .status-banner__title { color: #15803d; }
.status-banner[data-tone='warning'] .status-banner__title { color: #92400e; }
.status-banner[data-tone='error']   .status-banner__title { color: #b91c1c; }

.status-banner__message {
  font-size: 12px;
  margin-top: 1px;
  line-height: 1.65;
  color: #374151;
}

.status-banner__extra {
  display: flex;
  gap: 0.65rem;
  flex-wrap: wrap;
  margin-top: 4px;
}
```

- [ ] **Step 2：运行测试**

```bash
cd frontend && npm run test
```

期望：全部通过（仅 CSS 改动，无行为变化）

- [ ] **Step 3：提交**

```bash
git add frontend/src/components/StatusBanner.vue
git commit -m "style: redesign StatusBanner with left color bar per tone"
```

---

## Task 6：ActionFooter.vue — 布局更新

**Files:**
- Modify: `frontend/src/components/ActionFooter.vue`（仅 `<style scoped>`）

> **背景：** ActionFooter 保持纯 slot 架构，只改 CSS 布局为 flex space-between，配合 Task 1 中添加的 `.action-next-btn`/`.action-skip-btn` 全局类。

- [ ] **Step 1：替换 ActionFooter.vue 的 `<style scoped>`**

```css
.action-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  background: #fff;
  border-top: 1px solid #e2e8f0;
  border-radius: 0 0 10px 10px;
}
```

- [ ] **Step 2：运行测试**

```bash
cd frontend && npm run test
```

期望：全部通过

- [ ] **Step 3：提交**

```bash
git add frontend/src/components/ActionFooter.vue
git commit -m "style: change ActionFooter to flex space-between layout"
```

---

## Task 7：Admin View 层 — 按钮属性 + AdminStatusBadge 接入

**Files:**
- Modify: `frontend/src/views/AdminPaperDetailView.vue`
- Modify: `frontend/src/views/AdminSessionDetailView.vue`
- Modify: `frontend/src/views/AdminPaperListView.vue`
- Modify: `frontend/src/views/AdminSessionListView.vue`

> **背景：** base.css 通配规则响应 `data-primary="true"`/`data-secondary="true"`/`data-ghost="true"` 属性。需要在各 View 中识别主/次/幽灵操作并加上对应属性。AdminStatusBadge 替换现有状态文字显示。

- [ ] **Step 1：更新 AdminPaperDetailView.vue**

已确认的按钮（通过 grep 核对，约第 533-540 行）：

- `data-testid="paper-publish"`（发布试卷）→ 主操作，添加 `data-primary="true"`
- `data-testid="paper-publish-check"`（发布校验）→ 次操作，添加 `data-secondary="true"`
- `data-testid="paper-copy-version"`（复制版本）→ 次操作，添加 `data-secondary="true"`

例：
```vue
<!-- 改前 -->
<button data-testid="paper-publish" type="button" class="admin-paper-detail__button" @click="runPublish">
  发布试卷
</button>
<!-- 改后 -->
<button data-testid="paper-publish" data-primary="true" type="button" class="admin-paper-detail__button" @click="runPublish">
  发布试卷
</button>
```

- [ ] **Step 2：更新 AdminSessionDetailView.vue**

已确认的按钮（通过 grep 核对，约第 222-247 行）：

- `data-testid="publish-session"`（发布场次）→ 主操作，添加 `data-primary="true"`
- `data-testid="publish-check-session"`（发布校验）→ 次操作，添加 `data-secondary="true"`
- `data-testid="close-session"`（关闭场次）→ 幽灵，添加 `data-ghost="true"`

- [ ] **Step 3：更新 AdminPaperListView.vue — 状态徽标**

在文件顶部导入 AdminStatusBadge：
```typescript
import AdminStatusBadge from '../components/AdminStatusBadge.vue'
```

**已确认字段名：** 试卷列表中状态字段为 `item.publishStatus`（不是 `item.status`），约第 142 行为：
```html
<div><span>状态</span><strong>{{ item.publishStatus === 'draft' ? '草稿' : item.publishStatus === 'published' ? '已发布' : '已停用' }}</strong></div>
```

**枚举值说明：** `item.publishStatus` 的已知值为 `'draft'`（草稿）、`'published'`（已发布），以及其他值显示为"已停用"。AdminStatusBadge 无 `'disabled'` 枚举，用 `'closed'` 作映射。

将该行替换为：
```vue
<div><span>状态</span>
  <AdminStatusBadge
    :status="item.publishStatus === 'draft' ? 'draft' : item.publishStatus === 'published' ? 'published' : 'closed'"
  />
</div>
```

- [ ] **Step 4：更新 AdminSessionListView.vue — 状态徽标**

在文件顶部导入 AdminStatusBadge：
```typescript
import AdminStatusBadge from '../components/AdminStatusBadge.vue'
```

**已确认字段名：** 场次列表中状态字段为 `item.status`（约第 145 行），值为 `'draft'`/`'published'`/`'running'`/`'closed'`。

**枚举值映射：** `'running'` → AdminStatusBadge 的 `'active'`（进行中）。

将约第 145 行的状态 `<strong>` 替换为：
```vue
<AdminStatusBadge
  :status="item.status === 'running' ? 'active' : (item.status as 'draft' | 'published' | 'closed')"
/>
```

> **TypeScript 注意：** 模板中的 `as` 类型断言需要 `item.status` 已是窄类型。实施前请检查 `frontend/src/types/adminSession.ts` 中 `status` 字段的声明类型。若为 `string`，改为在 `<script setup>` 中定义一个 computed helper 函数处理映射，避免模板内 `as` 语法报错。

- [ ] **Step 5：检查并更新 AdminReportView.vue（如有状态字段）**

```bash
grep -n "status\|sessionStatus" frontend/src/views/AdminReportView.vue | head -10
```

如果有状态文字显示，同步替换为 `<AdminStatusBadge :status="..." />`，并在文件顶部导入组件。如无状态列，跳过此步骤。

- [ ] **Step 6：运行测试**

```bash
cd frontend && npm run test
```

期望：全部通过。若有测试断言状态文字（如 `expect(wrapper.text()).toContain('进行中')`），AdminStatusBadge 仍会输出该文字，应保持通过。

- [ ] **Step 7：提交**

```bash
git add frontend/src/views/AdminPaperDetailView.vue \
        frontend/src/views/AdminSessionDetailView.vue \
        frontend/src/views/AdminPaperListView.vue \
        frontend/src/views/AdminSessionListView.vue \
        frontend/src/views/AdminReportView.vue
git commit -m "feat: integrate button hierarchy and AdminStatusBadge into admin views"
```

---

## Task 8：H5 View 层 — 进度 Props + 操作按钮类

**Files:**
- Modify: `frontend/src/views/ExamAnswerView.vue`
- Modify: `frontend/src/views/H5TrialView.vue`

### ExamAnswerView.vue

已知现有用法（第 397-401 行）：
```vue
<UserFlowShell
  eyebrow="Formal Exam"
  :title="..."
  :subtitle="examData?.questions?.length ? `当前第 ${currentIndex + 1} / ${examData.questions.length} 题` : '...'"
  :timer-text="`剩余 ${countdownText}`"
```

- [ ] **Step 1：为 ExamAnswerView 的 UserFlowShell 追加新 props**

在 `<UserFlowShell` 属性列表中追加两行（现有属性不变）：

```vue
:question-no="currentIndex + 1"
:total-question-count="examData?.questions?.length ?? 0"
```

- [ ] **Step 2：更新 ExamAnswerView 的 ActionFooter 按钮类**

找到 ActionFooter 内的按钮（第 475-490 行），在现有 class 上追加样式类：

- "提交答卷"主按钮（`exam-answer__primary`）：追加 `action-next-btn`
  ```vue
  class="exam-answer__primary action-next-btn"
  ```
- "暂存答案"按钮（`exam-answer__secondary`）：追加 `action-skip-btn`
  ```vue
  class="exam-answer__secondary action-skip-btn"
  ```
- "返回准入页"按钮（`exam-answer__ghost`）：追加 `action-skip-btn`
  ```vue
  class="exam-answer__ghost action-skip-btn"
  ```

### H5TrialView.vue

已知 question 对象中有 `questionNo` 和 `totalQuestionCount` 字段（第 139-140 行读入数据）。

- [ ] **Step 3：为 H5TrialView 的 UserFlowShell 追加新 props**

在 `<UserFlowShell` 属性列表中追加：

```vue
:question-no="question?.questionNo"
:total-question-count="question?.totalQuestionCount"
```

- [ ] **Step 4：更新 H5TrialView 的 ActionFooter 按钮类**

找到第 518-547 行的 ActionFooter，更新按钮 class：

- "提交本题"（`trial-view__primary`）：追加 `action-next-btn`
- "确认进入下一题"（`trial-view__secondary`）：追加 `action-next-btn`
- "返回入口"（`trial-view__ghost`）：追加 `action-skip-btn`
- "重试当前题"（`trial-view__ghost`）：追加 `action-skip-btn`

找到第 561-568 行的第二个 ActionFooter，更新按钮 class：

- "查看当前结果"（`trial-view__secondary`）：追加 `action-next-btn`
  ```vue
  class="trial-view__secondary action-next-btn"
  ```
- "退出并重新开始"（`trial-view__ghost`）：追加 `action-skip-btn`
  ```vue
  class="trial-view__ghost action-skip-btn"
  ```

- [ ] **Step 5：运行全量测试**

```bash
cd frontend && npm run test
```

期望：全部通过。若有 ExamAnswerView 或 H5TrialView 的测试失败，检查是否因为 data-testid 按钮的 class 变化导致，class 追加不影响 data-testid 选择器。

- [ ] **Step 6：提交**

```bash
git add frontend/src/views/ExamAnswerView.vue frontend/src/views/H5TrialView.vue
git commit -m "feat: wire progress props and action button classes in H5 views"
```

---

## 最终验证

- [ ] 启动开发服务：`cd frontend && npm run dev`
- [ ] 目视验证 Admin 后台：
  - AdminPaperDetailView：主操作按钮蓝色实心，次操作蓝色描边，返回幽灵
  - AdminPaperListView / AdminSessionListView：状态列显示彩色 pill 徽标
- [ ] 目视验证 H5 答题端（ExamAnswerView / H5TrialView）：
  - 顶部 3px 渐变进度条随题号更新
  - QuestionCard 单选项点击后整行高亮蓝色，圆形指示器填充
  - QuestionCard 多选题方形指示器显示白色勾
  - StatusBanner 四种 tone 左色条正确显示
  - ActionFooter 底部主按钮蓝色渐变，跳过/次要透明
- [ ] `cd frontend && npm run test` 全量通过
