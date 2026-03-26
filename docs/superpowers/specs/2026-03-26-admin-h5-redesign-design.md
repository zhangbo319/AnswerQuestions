# 设计文档：管理后台视觉重塑 + H5 打字机交互

**日期：** 2026-03-26
**范围：** 前端 `frontend/src`，不涉及后端改动
**状态：** 已通过用户审核

---

## 一、背景与目标

### 管理后台

现有 admin shell 已具备 RuoYi 风格骨架（深色侧边栏、topbar、标签栏），但存在以下问题：
- 所有颜色硬编码，无 CSS 变量，难以统一维护
- 侧边栏色调偏旧（`#304156`），激活态用 inset 线条，视觉层次弱
- 按钮缺乏 hover/active 动效，主色梯度感不足
- 卡片与内容区视觉密度过高，阴影层次单薄

**目标：** 引入 CSS token 系统，升级侧边栏、topbar、标签栏、按钮和卡片，实现统一、现代的深蓝近黑侧边栏 + 亮色内容区风格。

### H5 答题端

现有 H5 逐题试答页（`H5TrialView`）直接渲染 SSE 累积文本，选项一次性出现，没有交互感。

**目标：** 在不改动后端 SSE 逻辑的前提下，在前端实现完整 AI Agent 感打字机效果：题干逐字打出 → 选项逐条入场逐字打出 → 提交后答案与解析逐字打出。

---

## 二、管理后台设计

### 2.1 CSS Token 系统（`base.css`）

在 `:root` 中引入以下变量，所有组件和 `App.vue` 中的硬编码色值全部替换为变量引用：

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

### 2.2 侧边栏（`App.vue`）

- **背景：** `var(--sidebar-bg)`
- **Logo 区：** 高度 56px，系统名 + 折叠箭头图标，底部 `1px solid var(--sidebar-border)`
- **分组标题：** `font-size: 11px`，`letter-spacing: 0.12em`，`text-transform: uppercase`，颜色 `var(--sidebar-group-label)`，左 padding `16px`，上 margin `16px`
- **菜单项：** 高度 44px，`padding: 0 16px`，图标（`@element-plus/icons-vue`）16px + 间距 10px + 文字，颜色 `var(--sidebar-text)`，hover 背景 `var(--sidebar-hover-bg)`，`transition: all 0.18s ease`
- **激活态：** 背景 `var(--sidebar-active-bg)`，`box-shadow: var(--sidebar-active-glow)`，图标和文字变 `#fff`，`border-radius: var(--radius-sm)` 内缩 4px margin

**各菜单图标分配（`@element-plus/icons-vue`）：**

| 路由 | 图标 |
|---|---|
| 工作台 / 任务中心 | `Monitor` |
| 场次管理 | `Calendar` |
| 发卡批次 | `Tickets` |
| 试卷管理 | `Document` |
| 题库管理 | `Collection` |
| 分类管理 | `Folder` |
| 导入任务 | `Upload` |
| 导出任务 | `Download` |
| 报表分析 | `TrendCharts` |
| 主观复核 | `EditPen` |
| 用户管理 | `User` |
| 角色管理 | `UserFilled` |
| 菜单管理 | `Menu` |

### 2.3 Topbar（`App.vue`）

- 高度 56px（从 64px 收紧）
- 左侧：折叠/展开图标按钮 + 面包屑（当前一级模块名）
- 右侧：刷新图标、分隔线、用户头像（首字缩写圆形）+ 名字 + 下拉菜单（退出登录）
- `background: var(--topbar-bg)`，`box-shadow: var(--shadow-topbar)`

### 2.4 标签栏（Tab bar，`App.vue`）

- 高度 36px，背景 `var(--border-light)`
- 每个 tab `border-radius: 4px 4px 0 0`，`padding: 0 12px`，最小宽 80px
- 激活态：白色背景，`border-top: 2px solid var(--primary)`，文字 `var(--primary)`
- 关闭 `×` 图标：hover 时 `background: #fee2e2; color: var(--danger)`，`border-radius: 50%`
- 右键菜单：关闭当前 / 关闭其他 / 关闭全部（样式同 dropdown，`var(--shadow-dropdown)`）

### 2.5 按钮（`base.css` 全局 `[class*='admin-'] button`）

| 类型 | 样式 |
|---|---|
| Primary | `background: var(--primary-gradient)`，`border: none`，`box-shadow: var(--primary-shadow)`，hover `translateY(-1px)` + shadow 加深 |
| Default | 白底 + `var(--border)` 描边，hover 字色变 `var(--primary)`，border 色变 `var(--primary)` |
| Danger | `background: linear-gradient(135deg, #ef4444, #dc2626)`，hover 同 primary |
| 所有按钮 | `border-radius: var(--radius-sm)`，`transition: all 0.15s ease`，`font-weight: 500` |

### 2.6 卡片与内容区（`base.css` 全局）

- 内容区背景 `var(--content-bg)`，padding `20px 24px`
- 卡片：`background: var(--card-bg)`，`box-shadow: var(--shadow-card)`，`border-radius: var(--radius-md)`，去掉 border 改用阴影
- 列表表头行：`background: #fafbff`，`font-weight: 500`，`color: var(--text-primary)`
- 分页组件（`AdminPagination.vue`）：页码按钮改为 `border-radius: var(--radius-sm)`，激活页用 `var(--primary)` 背景

---

## 三、H5 打字机交互设计

### 3.1 新增文件

```
frontend/src/composables/useTypewriter.ts
frontend/src/composables/useTypingQueue.ts
frontend/src/components/TypewriterPanel.vue
```

### 3.2 `useTypewriter.ts`

```ts
interface TypewriterHandle {
  displayedText: Ref<string>
  type(text: string): Promise<void>   // 逐字打出，打完 resolve
  clear(): void                        // 立即清空
  cancel(): void                       // 取消进行中的打字
  isTyping: Ref<boolean>
}

function useTypewriter(speedMs = 25): TypewriterHandle
```

- 内部用 `setTimeout` 链驱动，每次 append 一个字符
- `cancel()` 设置内部取消 flag，当前 setTimeout 回调检查 flag 后停止
- 不抛出 Promise rejection，取消时静默 resolve

### 3.3 `useTypingQueue.ts`

```ts
interface TypingTask {
  text: string
  target: Ref<string>     // 写入到哪个 ref
  speedMs?: number
  onDone?: () => void
}

interface TypingQueueHandle {
  enqueue(task: TypingTask): void
  flush(): void           // 清空队列 + 取消当前打字
  isRunning: Ref<boolean>
}

function useTypingQueue(): TypingQueueHandle
```

- 内部维护 `tasks: TypingTask[]`，串行执行
- `flush()` 同时清空队列和取消进行中任务，各 target ref 保持当前已打出的文字（不强制清空，由调用方决定是否 clear）

### 3.4 `TypewriterPanel.vue`

Props: `label: string`，`text: string`（绑定 `displayedText`），`tone?: 'question' | 'answer'`，`done?: boolean`

```html
<section class="typewriter-panel" :data-tone="tone">
  <div class="typewriter-panel__label">{{ label }}</div>
  <div class="typewriter-panel__content">
    {{ text }}<span class="typewriter-panel__cursor" :class="{ 'is-done': done }">▋</span>
  </div>
</section>
```

- 光标：`animation: blink 0.8s step-end infinite`，`done` 为 true 时 `opacity: 0; transition: opacity 0.4s`（淡出）
- 样式继承 `StreamPanel` 的白卡风格，`white-space: pre-wrap`

### 3.5 `H5TrialView.vue` 改动

**新增响应式变量：**
```ts
const stemDisplay    = ref('')
const optionDisplays = ref<string[]>([])   // 每个选项独立 ref
const answerDisplay  = ref('')
const analysisDisplay = ref('')
const cursorDone     = reactive({ stem: false, answer: false, analysis: false })
```

**收题流程（question_meta + question_chunk + question_option 全部收完后触发打字）：**
1. SSE `question_meta` → `queue.flush()`，清空 display refs
2. SSE `question_chunk` → 继续累积到 `streamState.questionText`（不变）
3. SSE `complete`（emitter 结束）→ 将 `questionText` 入队，选项逐条入队
   - `queue.enqueue({ text: questionText, target: stemDisplay, onDone: () => cursorDone.stem = true })`
   - `queue.enqueue({ text: 'A  ' + option[0].text, target: optionDisplays[0] })`
   - …

**QuestionCard 改动：**
- 选项文字从 `option.text` 改为绑定 `optionDisplays[i]`
- 每个选项 `li` 绑定 `:class="{ 'is-visible': optionDisplays[i].length > 0 }"` 控制淡入动效（`transition: opacity 0.2s, transform 0.2s`）

**提交后反馈流程：**
1. SSE `answer_meta` → 清空 answerDisplay / analysisDisplay
2. 所有 answer/analysis chunk 收完后 → 入队打字

**速度常量（`constants/typewriter.ts`）：**
```ts
export const TYPEWRITER_STEM_SPEED   = 25   // ms/字
export const TYPEWRITER_OPTION_SPEED = 18
export const TYPEWRITER_ANSWER_SPEED = 20
export const TYPEWRITER_ANALYSIS_SPEED = 22
```

---

## 四、文件改动范围

| 文件 | 改动类型 |
|---|---|
| `frontend/src/styles/base.css` | 重写：引入 CSS 变量，替换硬编码色值，升级按钮/卡片全局样式 |
| `frontend/src/App.vue` | 升级侧边栏（颜色/图标/激活态）、topbar（高度/用户区）、标签栏 |
| `frontend/src/components/AdminPagination.vue` | 按钮样式升级 |
| `frontend/src/composables/useTypewriter.ts` | 新增 |
| `frontend/src/composables/useTypingQueue.ts` | 新增 |
| `frontend/src/components/TypewriterPanel.vue` | 新增 |
| `frontend/src/views/H5TrialView.vue` | 接入打字机队列，替换 StreamPanel 为 TypewriterPanel |
| `frontend/src/components/QuestionCard.vue` | 选项绑定 displayedText，加淡入 class |

---

## 五、不在本次范围内

- 后端 SSE 逻辑不改动
- H5EntryView / ExamGateView / ExamAnswerView 不动（非本次范围）
- Admin 各具体业务页面（列表/详情/编辑）不单独改动，依赖全局 CSS 变量自动生效
- 不引入新的 CSS 框架或组件库

---

## 六、验证方式

1. `npm run build` 无报错
2. 管理后台登录后，侧边栏显示新配色和图标，激活菜单有渐变高亮
3. H5 入口开始答题，题干逐字出现，选项逐条淡入并逐字打出
4. 提交答案后，正确答案和解析逐字出现
5. `npm run test` 全量前端测试通过
