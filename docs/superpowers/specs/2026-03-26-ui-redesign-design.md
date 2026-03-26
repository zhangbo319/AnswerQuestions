# UI 全面美化重设计规格文档

**日期：** 2026-03-26
**状态：** 待实施
**风格方向：** 现代极简（方案 A）
**改动深度：** 组件 + 全局提升（方案 B）

---

## 目标

在不修改各个 View 文件主体逻辑的前提下，通过修改 `base.css` 全局变量 + 有限的关键组件改动，将管理后台和 H5 答题端的视觉层次从"平淡灰色"提升到"现代极简蓝白"风格，增强可用性和专业感。

---

## 一、CSS 变量更新策略（base.css）

**关键约束：** 不引入新的 CSS 变量名，只更新 `:root` 中**现有变量**的值，因为 base.css 全局通配选择器大量使用 `var(--primary)`、`var(--text-secondary)` 等现有名称，引入新名称会造成双系统并存。

### 需更新的变量值

```css
/* 现有变量 → 新值（行号参考 base.css:15-56） */

--primary: #2563eb;              /* 保持不变 */
--primary-hover: #1d4ed8;        /* 保持不变 */

/* 文字：微调为更深的深蓝灰系 */
--text-primary: #0f172a;         /* 原 #1a1f36 */
--text-secondary: #64748b;       /* 原 #606266 */
--text-muted: #94a3b8;           /* 原 #909399 */

/* 边框：微调为更柔和的灰 */
--border: #e2e8f0;               /* 原 #e4e7ed */

/* 形状：圆角统一提升 */
--radius-sm: 8px;                /* 原 6px */
--radius-md: 10px;               /* 原 8px */
--radius-lg: 14px;               /* 原 12px */

/* 阴影：保持不变 */
--shadow-card: 0 1px 4px rgba(0,0,0,0.08), 0 4px 16px rgba(0,0,0,0.04);
```

新增两个缺失的变量（追加到 `:root` 末尾）：

```css
/* 新增：primary 浅色背景和边框 */
--primary-light: #eff6ff;
--primary-border: #bfdbfe;
```

---

## 二、按钮层级系统（base.css 通配规则扩展）

### 现有机制说明

base.css 第 580-638 行已有如下机制：

- **普通按钮**（默认）：`[class*='admin-'] button` → 灰色描边，`!important` 强制覆盖
- **主操作按钮**：`[class*='admin-'] button[class*='--primary']` 或 `button[data-primary='true']` → 蓝色渐变，`!important` 强制覆盖

### 新增按钮层级规则

在 base.css 通配规则末尾（第 638 行后）新增：

```css
/* 次操作按钮：data-secondary="true" */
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

/* 幽灵按钮：data-ghost="true" */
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

### View 文件改动说明

- **主操作按钮**（"发布试卷"、"保存"等）：已有 `data-primary='true'` 属性的生效；没有的需在对应 View 文件的关键按钮上加 `data-primary="true"` 属性
- **次操作按钮**（"发布校验"、"编辑"等）：加 `data-secondary="true"` 属性
- **幽灵按钮**（"返回列表"等）：加 `data-ghost="true"` 属性
- **影响的 View 文件**（需添加属性）：`AdminPaperDetailView.vue`、`AdminSessionDetailView.vue`、`AdminPaperListView.vue`、`AdminSessionListView.vue`

---

## 三、状态徽标系统（新增 AdminStatusBadge.vue 组件）

创建 `frontend/src/components/AdminStatusBadge.vue`，供 Admin 视图使用：

```vue
<script setup lang="ts">
defineProps<{
  status: 'draft' | 'published' | 'active' | 'closed' | 'failed' | 'reviewing'
}>()

const labelMap = {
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
}

.status-badge[data-status='draft']     { background: #fef9c3; color: #92400e; }
.status-badge[data-status='published'] { background: #dbeafe; color: #1e40af; }
.status-badge[data-status='active']    { background: #dcfce7; color: #15803d; }
.status-badge[data-status='closed']    { background: #f1f5f9; color: #475569; }
.status-badge[data-status='failed']    { background: #fee2e2; color: #b91c1c; }
.status-badge[data-status='reviewing'] { background: #f3e8ff; color: #7e22ce; }
</style>
```

**调用方更新（替换现有文字状态显示）：**

- `AdminPaperListView.vue`：将状态文字替换为 `<AdminStatusBadge :status="item.status" />`
- `AdminSessionListView.vue`：同上
- `AdminReportView.vue`：同上（如有状态列）

---

## 四、统计摘要卡片（base.css 追加）

在 base.css 末尾追加，增强 `.admin-page__summary-item` 样式（现为 `#fafafa` 底）：

```css
/* 统计摘要卡片增强 */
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

---

## 五、页头区域（base.css 追加）

在 base.css 末尾追加，为 `.admin-page__hero` 加渐变顶条：

```css
/* Hero 顶部渐变色条 */
.admin-page__hero::before {
  content: '';
  display: block;
  width: calc(100% + 40px);       /* 撑满 padding 区域 */
  height: 3px;
  background: var(--primary-gradient);
  margin: -16px -20px 16px;       /* 匹配 base.css 中 __hero padding */
  border-radius: var(--radius-md) var(--radius-md) 0 0;
}
```

> 注意：`.admin-page__hero` 已有 `padding: 16px 20px`（继承自通配规则），上述负边距保证顶条撑满卡片。

---

## 六、QuestionCard（H5 选项交互）

**改动：** 重构选项 DOM，移除原生 `input[type=radio/checkbox]` 的显示，改为自定义样式整行可点击区域。

### 单选题（radio）模板

将 `QuestionCard.vue` 中现有 `<label class="question-card__option">` 替换为：

```vue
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
```

### 多选题（checkbox）模板

```vue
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
```

### CSS（QuestionCard.vue `<style scoped>` 替换）

```css
/* === 选项容器 === */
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

/* === Radio 指示器（默认） === */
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

/* === Checkbox 指示器（通过 --checkbox 修饰类改变形状） === */
.question-card__option--checkbox .question-card__option-indicator {
  border-radius: 4px;         /* 方块 */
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

**保留不变的部分：** `question-card`、`question-card__header`、`question-card__badge`、`question-card__score`、`question-card__textarea` 的样式不变。

---

## 七、UserFlowShell（进度条）

### 改动策略

**保持所有现有 props 不变**（`eyebrow`、`title`、`subtitle`、`timerText`、`identityTitle`、`identitySubtitle`），**新增两个 props**：

```typescript
defineProps<{
  // 现有 props（不变）
  eyebrow: string
  title: string
  subtitle?: string
  timerText?: string
  identityTitle?: string
  identitySubtitle?: string
  // 新增
  questionNo?: number         // 当前题号（1-based）
  totalQuestionCount?: number // 总题数
}>()
```

### 进度条实现

在 `<main class="user-flow-shell">` 的**最顶部**插入进度条：

```vue
<div class="user-flow-shell__progress-track" aria-hidden="true">
  <div
    class="user-flow-shell__progress-bar"
    :style="{ width: progressPercent + '%' }"
  />
</div>
```

```typescript
const progressPercent = computed(() =>
  props.totalQuestionCount && props.totalQuestionCount > 0
    ? Math.min(100, Math.round(((props.questionNo ?? 0) / props.totalQuestionCount) * 100))
    : 0
)
```

### 新增 CSS

```css
.user-flow-shell__progress-track {
  height: 3px;
  background: #e2e8f0;
  margin: 0;
}

.user-flow-shell__progress-bar {
  height: 3px;
  background: linear-gradient(90deg, #2563eb, #7c3aed);
  transition: width 0.3s ease;
}
```

### 调用方更新

7 个调用 `UserFlowShell` 的 View 文件需传入新 props（现有 props 不变，只新增）：
- `ExamAnswerView.vue`：传 `:question-no="currentIndex + 1"` `:total-question-count="examData?.questions?.length ?? 0"`
- `H5TrialView.vue`：同理
- 其余 5 个（`H5EntryView`、`H5ResultView`、`ExamGateView`、`FeishuEntryView`、`ExamResultView`）：无分题进度场景，无需传新 props（不传则进度条宽度为 0 不显示）

---

## 八、StatusBanner（左色条样式）

**关键决策：保持 `tone` prop 名称不变**（7 个 View 文件共 22 处使用 `tone=`，重命名代价过大且无实质收益），只改视觉样式。

### 改动

仅修改 `StatusBanner.vue` 的 `<style scoped>` 部分（props 和模板逻辑不变）：

```css
/* 替换整个 style scoped */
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

同时，在 `base.css` 中移除对 `.status-banner` 的现有覆盖（第 995-1007 行的 `.status-banner` 出现在通配规则中），以避免 `!important` 冲突。具体：将 base.css 第 993-1007 行的 `.status-banner` 从通配选择器列表中移除。

---

## 九、ActionFooter（底部按钮布局）

**关键决策：ActionFooter 保持纯 slot 架构**，只更新 CSS 布局，使得父组件传入的按钮呈现"左右分布"。

### 改动（ActionFooter.vue `<style scoped>` 替换）

```css
.action-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px;
  background: #fff;
  border-top: 1px solid #e2e8f0;
  gap: 12px;
}
```

### 调用方按钮样式

在使用 ActionFooter 的父组件（`ExamAnswerView.vue`、`H5TrialView.vue` 等）中，将按钮改为：

- **跳过/次要按钮**：`class="action-skip-btn"`，样式通过父组件 `<style scoped>` 或 base.css 追加
- **下一题/主按钮**：`class="action-next-btn"`，同上

在 base.css 末尾追加（作用于 H5 页面，与 admin 通配选择器不冲突）：

```css
/* H5 答题底部操作按钮 */
.action-skip-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 8px;
  font-size: 13px;
  color: #94a3b8;
  background: transparent;
  cursor: pointer;
}

.action-next-btn {
  padding: 10px 28px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, #2563eb, #4f46e5);
  box-shadow: 0 2px 8px rgba(37,99,235,0.35);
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
```

---

## 改动文件清单

| 文件 | 改动类型 | 改动内容 |
|------|----------|----------|
| `frontend/src/styles/base.css` | 修改 | 更新现有变量值 + 新增 2 个变量 + 按钮层级规则 + 摘要卡片 + Hero 顶条 + H5 按钮 + 移除 status-banner 通配覆盖 |
| `frontend/src/components/QuestionCard.vue` | 修改 | 重构选项 DOM 结构（单选+多选），自定义交互样式 |
| `frontend/src/components/UserFlowShell.vue` | 修改 | 新增 `questionNo`/`totalQuestionCount` props，顶部插入进度条 |
| `frontend/src/components/StatusBanner.vue` | 修改 | 仅替换 `<style scoped>`，保持 props/模板不变 |
| `frontend/src/components/ActionFooter.vue` | 修改 | 替换 CSS 为 flex space-between 布局 |
| `frontend/src/components/AdminStatusBadge.vue` | 新建 | 状态徽标组件 |
| `frontend/src/views/AdminPaperListView.vue` | 修改 | 状态列用 `AdminStatusBadge`；关键按钮加 `data-primary/secondary/ghost` 属性 |
| `frontend/src/views/AdminSessionListView.vue` | 修改 | 同上 |
| `frontend/src/views/AdminPaperDetailView.vue` | 修改 | 关键按钮加属性 |
| `frontend/src/views/AdminSessionDetailView.vue` | 修改 | 关键按钮加属性 |
| `frontend/src/views/ExamAnswerView.vue` | 修改 | 传 `questionNo`/`totalQuestionCount` props；底部按钮加 class |
| `frontend/src/views/H5TrialView.vue` | 修改 | 同上 |

---

## 约束与风险

1. **`status-banner` 通配覆盖移除**：base.css 第 993-1007 行含 `border-radius: 6px !important` 等覆盖。移除后 StatusBanner 样式完全由组件自身 scoped CSS 控制，这是期望结果，但需目视验证所有 tone 变体。

2. **前端单元测试**：`QuestionCard.vue` 现有测试可能断言 `label.question-card__option` 或 `input[type=radio]`，重构后 DOM 结构变化，需同步更新测试（用 `div[role=radio]` 代替 `input`）。`UserFlowShell` 测试若断言特定 DOM 结构，新增进度条 div 可能需要更新。

3. **ActionFooter 调用方**：当前 ExamAnswerView、H5TrialView 等文件中的 ActionFooter slot 内按钮样式，需确认改 class 后不影响既有功能（如按钮 disabled 状态、click handler 等）。

4. **Hero `::before` 伪元素**：`.admin-page__hero` 当前是 `flex` 布局，伪元素在 flex 容器中表现为 flex item。需验证 `::before` 不会破坏现有的 justify-content/align-items 布局，可能需要改用 wrapper div 方案。

5. **进度条 prop 传入**：ExamAnswerView 中需确认当前 questions 列表和题号 index 的变量名，文档中使用的是 `currentQuestionIndex` 和 `questions.length`，实际变量名需读取 ExamAnswerView 确认。

---

## 验证标准

- [ ] `cd frontend && npm run test` 全量前端测试通过（含已更新的 QuestionCard 和 UserFlowShell 测试）
- [ ] AdminPaperDetailView 中"发布试卷"按钮呈现蓝色实心 + 阴影，"返回列表"呈现透明幽灵样式
- [ ] AdminPaperListView 中状态列显示彩色 pill 徽标（草稿=黄，进行中=绿）
- [ ] H5 答题页（ExamAnswerView）单选题选项点击后整行高亮蓝色，多选题方块指示器勾选正确
- [ ] StatusBanner 四种 tone（info/success/warning/error）在浏览器中显示左色条 + 对应背景色
- [ ] 进度条随 questionNo 变化更新宽度（可在 ExamAnswerView 切题时目视验证）
- [ ] ActionFooter 底部"下一题"渐变蓝色按钮，"跳过此题"透明灰色文字
- [ ] 响应式：移动端（< 640px）上述改动无布局错乱
