# UI 全面美化重设计规格文档

**日期：** 2026-03-26
**状态：** 待实施
**风格方向：** 现代极简（方案 A）
**改动深度：** 组件 + 全局提升（方案 B）

---

## 目标

在不修改各个 View 文件主体逻辑的前提下，通过修改 `base.css` 全局变量 + 有限的关键组件改动，将管理后台和 H5 答题端的视觉层次从"平淡灰色"提升到"现代极简蓝白"风格，增强可用性和专业感。

---

## 改动范围

### 全局（base.css）
统一色彩系统、按钮层级、卡片阴影、圆角等 CSS 变量，覆盖所有 admin 页面。

### 管理后台（Admin）
- 按钮层级系统（4 个文件有按钮的视图自动继承）
- 状态徽标系统（AdminPaperListView、AdminSessionListView 等）
- 统计摘要卡片（AdminReportView 等）
- 页头区域（Hero 组件）

### H5 答题端
- `QuestionCard.vue`：选项交互状态
- `UserFlowShell.vue`：顶部进度条 + 信息层级
- `StatusBanner.vue`：左色条样式
- `ActionFooter.vue`（或 UserFlowShell 中的按钮区）：底部操作按钮

---

## 设计规格

### 一、色彩系统（base.css 变量）

```css
:root {
  /* 主色 */
  --color-primary: #2563eb;
  --color-primary-dark: #1d4ed8;
  --color-primary-light: #eff6ff;
  --color-primary-border: #bfdbfe;

  /* 文字 */
  --color-text-primary: #0f172a;
  --color-text-secondary: #64748b;
  --color-text-muted: #94a3b8;

  /* 边框 / 背景 */
  --color-border: #e2e8f0;
  --color-bg-page: #f8fafc;
  --color-bg-card: #ffffff;

  /* 阴影 */
  --shadow-card: 0 1px 3px rgba(0,0,0,0.06);
  --shadow-button: 0 1px 4px rgba(37,99,235,0.3);

  /* 圆角 */
  --radius-card: 10px;
  --radius-button: 6px;
  --radius-badge: 20px;

  /* 进度条渐变 */
  --gradient-progress: linear-gradient(90deg, #2563eb, #7c3aed);
}
```

### 二、按钮层级系统

Admin 后台所有按钮统一分为四级，通过 CSS class 区分：

| 级别 | Class | 样式 | 用途示例 |
|------|-------|------|----------|
| 主操作 | `.btn-primary` | 蓝色实心，带阴影 | 发布试卷、保存 |
| 次操作 | `.btn-secondary` | 蓝色描边，白底 | 发布校验、编辑 |
| 普通 | `.btn-default` | 灰色描边，白底 | 复制版本、查看 |
| 幽灵 | `.btn-ghost` | 透明，无边框 | 返回列表 |

**按钮样式规格：**
```css
.btn-primary {
  padding: 7px 16px;
  border: none;
  border-radius: var(--radius-button);
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  background: var(--color-primary);
  box-shadow: var(--shadow-button);
  cursor: pointer;
}

.btn-secondary {
  padding: 7px 14px;
  border: 1.5px solid var(--color-primary);
  border-radius: var(--radius-button);
  font-size: 13px;
  font-weight: 500;
  color: var(--color-primary);
  background: #fff;
  cursor: pointer;
}

.btn-default {
  padding: 7px 14px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-button);
  font-size: 13px;
  color: #374151;
  background: #fff;
  cursor: pointer;
}

.btn-ghost {
  padding: 7px 14px;
  border: none;
  border-radius: var(--radius-button);
  font-size: 13px;
  color: var(--color-text-muted);
  background: transparent;
  cursor: pointer;
}
```

### 三、状态徽标系统

统一的 `.status-badge` 组件，通过修饰类指定颜色：

| 状态 | Class | 颜色 |
|------|-------|------|
| 草稿 | `.status-badge--draft` | 黄底深棕字 `#fef9c3 / #92400e` |
| 已发布 | `.status-badge--published` | 蓝底深蓝字 `#dbeafe / #1e40af` |
| 进行中 | `.status-badge--active` | 绿底深绿字 `#dcfce7 / #15803d` |
| 已关闭 | `.status-badge--closed` | 灰底灰字 `#f1f5f9 / #475569` |
| 失败 | `.status-badge--failed` | 红底深红字 `#fee2e2 / #b91c1c` |
| 评分中 | `.status-badge--reviewing` | 紫底深紫字 `#f3e8ff / #7e22ce` |

**徽标样式：**
```css
.status-badge {
  font-size: 11px;
  padding: 3px 10px;
  border-radius: var(--radius-badge);
  font-weight: 600;
  display: inline-block;
}
```

### 四、统计摘要卡片

白底卡片，带轻阴影，数字字号放大并着色强调：

```css
.stat-card {
  padding: 12px;
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.stat-card__label {
  font-size: 11px;
  color: var(--color-text-muted);
}

.stat-card__value {
  font-size: 22px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-top: 4px;
  line-height: 1.2;
}
```

### 五、页头区域（Hero）

顶部 3px 渐变色条 + 更大标题层级：

```css
.admin-hero {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-card);
  overflow: hidden;
  box-shadow: var(--shadow-card);
}

.admin-hero::before {
  content: '';
  display: block;
  height: 3px;
  background: var(--gradient-progress);
}

.admin-hero__eyebrow {
  font-size: 11px;
  color: var(--color-primary);
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.1em;
}

.admin-hero__title {
  font-size: 22px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-top: 4px;
  line-height: 1.2;
}

.admin-hero__desc {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-top: 4px;
}
```

---

## H5 答题端改动规格

### 六、QuestionCard（选项交互）

**改动：** 移除原生 `input[type=radio]` / `input[type=checkbox]` 的显示，改为自定义样式的整行可点击区域。

**选中态：**
- 边框：`2px solid var(--color-primary)`
- 背景：`var(--color-primary-light)`（`#eff6ff`）
- 左侧圆形指示器：蓝色实心圆 + 白色小圆点（radio）；蓝色实心方块 + 白色勾（checkbox）

**未选态：**
- 边框：`1.5px solid var(--color-border)`
- 背景：`#fff`
- 左侧圆形指示器：灰色空心圆

**实现要点：**
```vue
<!-- 隐藏原生 input -->
<input type="radio" style="display:none" ... />

<!-- 自定义整行容器 -->
<div
  class="question-option"
  :class="{ 'question-option--selected': singleValue === option.key }"
  @click="emit('update:singleValue', option.key)"
>
  <!-- 自定义圆形指示器 -->
  <div class="question-option__indicator">
    <div v-if="singleValue === option.key" class="question-option__indicator-dot" />
  </div>
  <span class="question-option__key">{{ option.key }}</span>
  <span class="question-option__text">{{ option.text }}</span>
</div>
```

**CSS：**
```css
.question-option {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 11px 14px;
  border: 1.5px solid var(--color-border);
  border-radius: 8px;
  background: #fff;
  cursor: pointer;
  transition: border-color 0.15s, background 0.15s;
}

.question-option--selected {
  border: 2px solid var(--color-primary);
  background: var(--color-primary-light);
}

.question-option__indicator {
  width: 20px;
  height: 20px;
  border: 2px solid #cbd5e1;
  border-radius: 50%;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.question-option--selected .question-option__indicator {
  border-color: var(--color-primary);
  background: var(--color-primary);
}

.question-option__indicator-dot {
  width: 8px;
  height: 8px;
  background: #fff;
  border-radius: 50%;
}

.question-option__key {
  font-weight: 700;
  font-size: 13px;
  color: #64748b;
}

.question-option--selected .question-option__key {
  color: var(--color-primary-dark);
}

.question-option__text {
  font-size: 13px;
  color: #374151;
}

.question-option--selected .question-option__text {
  color: var(--color-primary-dark);
  font-weight: 500;
}
```

**多选题（checkbox）：** 指示器改为圆角方块（`border-radius: 4px`），选中时显示白色勾（`✓`）。

### 七、UserFlowShell（顶部进度条）

**改动：**
1. 顶部添加 3px 渐变进度条，宽度由 `(questionNo / totalQuestionCount) * 100%` 计算
2. 倒计时从 badge 样式改为右上角独立数字显示
3. 题目信息层级：category eyebrow → 姓名大标题 → 题号/类型小字

**实现要点（UserFlowShell.vue）：**
```vue
<template>
  <div class="flow-shell">
    <!-- 进度条 -->
    <div class="flow-shell__progress-track">
      <div
        class="flow-shell__progress-bar"
        :style="{ width: progressPercent + '%' }"
      />
    </div>

    <!-- 头部信息 -->
    <div class="flow-shell__header">
      <div class="flow-shell__info">
        <div class="flow-shell__eyebrow">{{ sessionTitle }}</div>
        <div class="flow-shell__name">{{ userName }}</div>
        <div class="flow-shell__subtitle">第 {{ questionNo }} / {{ totalQuestionCount }} 题 · {{ questionTypeLabel }}</div>
      </div>
      <div class="flow-shell__timer">
        <div class="flow-shell__timer-value">{{ formattedTime }}</div>
        <div class="flow-shell__timer-label">剩余时间</div>
      </div>
    </div>

    <!-- 内容区 -->
    <slot />
  </div>
</template>
```

```css
.flow-shell__progress-track {
  height: 3px;
  background: var(--color-border);
}

.flow-shell__progress-bar {
  height: 3px;
  background: var(--gradient-progress);
  transition: width 0.3s ease;
}

.flow-shell__header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 14px 16px;
}

.flow-shell__eyebrow {
  font-size: 10px;
  color: var(--color-primary);
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.08em;
}

.flow-shell__name {
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-top: 2px;
}

.flow-shell__subtitle {
  font-size: 12px;
  color: var(--color-text-secondary);
  margin-top: 2px;
}

.flow-shell__timer {
  text-align: right;
}

.flow-shell__timer-value {
  font-size: 14px;
  font-weight: 700;
  color: var(--color-text-primary);
  font-variant-numeric: tabular-nums;
}

.flow-shell__timer-label {
  font-size: 11px;
  color: var(--color-text-muted);
  margin-top: 2px;
}
```

**computed：**
```typescript
const progressPercent = computed(() =>
  props.totalQuestionCount > 0
    ? Math.round((props.questionNo / props.totalQuestionCount) * 100)
    : 0
)
```

### 八、StatusBanner（状态横幅）

**改动：** 左侧 4px 实色边框 + 对应背景色 + emoji 图标 + 文字颜色强化。

**四种变体：**

| type | 边框色 | 背景色 | 图标 |
|------|--------|--------|------|
| `info` | `#3b82f6` | `#eff6ff` | ℹ️ |
| `error` | `#ef4444` | `#fef2f2` | ⚠️ |
| `warning` | `#f59e0b` | `#fffbeb` | ⚠️ |
| `success` | `#22c55e` | `#f0fdf4` | ✅ |

**CSS：**
```css
.status-banner {
  display: flex;
  gap: 10px;
  align-items: flex-start;
  padding: 10px 14px;
  border-radius: 0 8px 8px 0;
  border-left-width: 4px;
  border-left-style: solid;
}

.status-banner--info {
  border-color: #3b82f6 #bfdbfe #bfdbfe #3b82f6;
  background: #eff6ff;
}
.status-banner--error {
  border-color: #ef4444 #fecaca #fecaca #ef4444;
  background: #fef2f2;
}
.status-banner--warning {
  border-color: #f59e0b #fde68a #fde68a #f59e0b;
  background: #fffbeb;
}
.status-banner--success {
  border-color: #22c55e #bbf7d0 #bbf7d0 #22c55e;
  background: #f0fdf4;
}

.status-banner__title {
  font-size: 12px;
  font-weight: 700;
}

.status-banner__message {
  font-size: 12px;
  margin-top: 1px;
}
```

**Props：**
```typescript
defineProps<{
  type: 'info' | 'error' | 'warning' | 'success'
  title: string
  message: string
}>()
```

### 九、ActionFooter（底部操作按钮）

**改动：** 跳过按钮降权为透明幽灵按钮（左对齐），下一题/提交改为蓝色渐变实心大按钮（右对齐）。

```css
.action-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px;
  background: #fff;
  border-top: 1px solid var(--color-border);
}

.action-footer__skip {
  padding: 8px 16px;
  border: none;
  border-radius: var(--radius-button);
  font-size: 13px;
  color: var(--color-text-muted);
  background: transparent;
  cursor: pointer;
}

.action-footer__next {
  padding: 10px 28px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, var(--color-primary), #4f46e5);
  box-shadow: 0 2px 8px rgba(37,99,235,0.35);
  cursor: pointer;
}

.action-footer__next:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
```

---

## 改动文件清单

| 文件 | 改动类型 | 改动内容 |
|------|----------|----------|
| `frontend/src/styles/base.css` | 修改 | 全局 CSS 变量 + 按钮/徽标/卡片/Hero 通用样式 |
| `frontend/src/components/QuestionCard.vue` | 修改 | 重构选项 DOM 结构，自定义交互样式 |
| `frontend/src/components/UserFlowShell.vue` | 修改 | 添加进度条，重构 header 布局 |
| `frontend/src/components/StatusBanner.vue` | 修改 | 添加 type prop，左色条样式 |
| `frontend/src/components/ActionFooter.vue` | 修改（如存在）或在父组件中调整 | 按钮层级样式 |

---

## 约束与风险

1. **现有测试**：`QuestionCard.vue`、`UserFlowShell.vue`、`StatusBanner.vue` 均有对应前端单元测试，需确保 class/DOM 改动后测试仍通过（或同步更新测试断言）。
2. **UserFlowShell props**：进度条需要 `questionNo` 和 `totalQuestionCount` 两个新 prop，需确认父组件有这两个值可传入。
3. **ActionFooter 组件存在性**：当前 `ActionFooter.vue` 已存在于 `components/` 目录，先读取再改动。
4. **base.css 全局覆盖**：通配选择器覆盖范围广，需在 dev 环境目视验证所有 admin 页面无异常。
5. **StatusBanner type prop**：当前调用方传入的参数可能与新 prop 不一致，需同步更新调用方。

---

## 验证标准

- [ ] `npm run test` 全量前端测试通过（或已同步修改相关测试断言）
- [ ] `npm run dev` 下目视验证 AdminSessionListView、AdminPaperListView 样式正常
- [ ] H5 答题流程（ExamAnswerView）可以正常选题、提交
- [ ] StatusBanner 四种 type 在浏览器中颜色正确
- [ ] 进度条随题目切换正确更新宽度
