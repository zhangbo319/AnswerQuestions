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

在 `:root` 中引入以下变量。现有 `base.css` 中所有硬编码色值（包括带 `!important` 的规则）均**就地替换**为变量引用，不是叠加——即在原有规则内把色值字面量改为 `var(--xxx)`，选择器名称（`.ruoyi-sidebar`、`.ruoyi-menu-item`、`.ruoyi-topbar`、`.ruoyi-tabbar`、`[class*='admin-']` 等）**保持不变**。不存在新旧规则并存的情况。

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

### 2.5 按钮（`base.css` 全局）

现有 `base.css` 中 `[class*='admin-'] button` 以及 `button[class*='--primary']` 等选择器的规则全部改写为使用 CSS 变量（原有 `!important` 保留）：

| 类型 | 样式 |
|---|---|
| Primary（`[data-primary='true']`、`[type='submit']`、`[class*='--primary']`） | `background: var(--primary-gradient) !important`，`border: none`，`box-shadow: var(--primary-shadow)`，hover `translateY(-1px)` + shadow 加深 |
| Default（其余 `[class*='admin-'] button`） | 白底 + `var(--border)` 描边，hover 字色变 `var(--primary)`，border 色变 `var(--primary)` |
| Danger（`[class*='--danger']`） | `background: linear-gradient(135deg, #ef4444, #dc2626)`，hover 同 primary |
| 所有按钮 | `border-radius: var(--radius-sm)`，`transition: all 0.15s ease`，`font-weight: 500`，`min-height: 34px` |

### 2.6 卡片与内容区（`base.css` 全局）

- 内容区背景 `var(--content-bg)`，padding `20px 24px`
- 卡片（`[class*='admin-'][class*='__panel']`、`[class*='admin-'][class*='__card']`、`[class*='admin-'][class*='__section']` 等）：`background: var(--card-bg) !important`，`box-shadow: var(--shadow-card) !important`，`border-radius: var(--radius-md) !important`，移除 border 改用阴影
- 列表表头行：`background: #fafbff`，`font-weight: 500`，`color: var(--text-primary)`

### 2.7 分页组件（`AdminPagination.vue`）

现有标记结构：`.admin-pagination` 包含 `.admin-pagination__meta`（统计文字）和 `.admin-pagination__actions`（按钮区）。按钮区包含 `<button>上一页</button>`、`<span>第 N / M 页</span>`、`<button>下一页</button>` 以及 `<select>` 每页条数。

`AdminPagination.vue` 使用 `<style scoped>`，硬编码色值在 scoped 块内。改动方式：**直接修改该组件的 `<style scoped>` 块**，将其中的硬编码色值替换为 CSS 变量引用，不依赖全局 CSS 覆盖：

- 上一页 / 下一页按钮 scoped 样式：`border-radius: var(--radius-sm)`，尺寸 `32px × 32px`，hover 边框色 `var(--primary)`
- 当前页数 `<span>` scoped 样式：`color: var(--primary); font-weight: 600`
- `<select>` scoped 样式：`border: 1px solid var(--border)`，`border-radius: var(--radius-sm)`，focus 时 border 变 `var(--primary)`

---

## 三、H5 打字机交互设计

### 3.1 新增文件

```
frontend/src/composables/useTypewriter.ts
frontend/src/composables/useTypingQueue.ts
frontend/src/components/TypewriterPanel.vue
frontend/src/constants/typewriter.ts        (新目录 constants/)
```

### 3.2 `useTypewriter.ts` — 最终接口

`useTypewriter` 不维护 `displayedText` ref，改为回调驱动，调用方自行维护显示变量：

```ts
interface TypewriterHandle {
  type(text: string, onChar: (char: string) => void, onDone?: () => void): Promise<void>
  cancel(): void    // 取消进行中的打字，静默 resolve 当前 Promise
  isTyping: Ref<boolean>
}

function useTypewriter(speedMs = 25): TypewriterHandle
```

**实现要点：**
- 内部用 `setTimeout` 链驱动，每次 `onChar(char)` 后等待 `speedMs` ms 再处理下一个字符
- `cancel()` 设置内部取消 flag；下一个 setTimeout 回调检查 flag 后停止，`Promise` 静默 resolve
- **`speedMs === 0` 快速路径：** 用同步 `for` 循环逐字调用 `onChar`，调用 `onDone`，然后 `return`（不经过 `setTimeout`，无打字 timer）。`type()` 为 `async` 函数，caller await 时仍有一个微任务边界（async 函数固有的 Promise 包装），但**无额外 setTimeout / queueMicrotask**。`cancel()` 在 `speedMs === 0` 时是无操作（打字已同步完成）

### 3.3 `useTypingQueue.ts` — 最终接口

```ts
interface TypingTask {
  text: string
  onChar: (char: string) => void   // 每打一个字符回调一次
  speedMs?: number                  // 未提供时使用 useTypewriter 默认值
  onDone?: () => void
}

interface TypingQueueHandle {
  enqueue(task: TypingTask): void
  flush(): void            // 清空队列 + 取消当前打字任务（不清空调用方的显示变量）
  isRunning: Ref<boolean>
}

function useTypingQueue(): TypingQueueHandle
```

- 内部维护 `tasks: TypingTask[]`，串行执行（当前任务 Promise resolve 后取下一个）
- `flush()` 清空 `tasks` 并对当前任务调用 `cancel()`
- 调用方在 `flush()` 后负责显式重置自己的显示变量（见 3.5）

### 3.4 `TypewriterPanel.vue`

Props: `label: string`，`text: string`，`tone?: 'question' | 'answer'`，`done?: boolean`（默认 `false`）

```html
<section class="typewriter-panel" :data-tone="tone ?? 'question'">
  <div class="typewriter-panel__label">{{ label }}</div>
  <div class="typewriter-panel__content">
    <template v-if="text.length > 0">{{ text }}<span class="typewriter-panel__cursor" :class="{ 'is-done': done }">▋</span></template>
    <span v-else class="typewriter-panel__placeholder">···</span>
  </div>
</section>
```

- 光标：`animation: blink 0.8s step-end infinite`，`done` 为 true 时 `opacity: 0; transition: opacity 0.4s`（淡出）
- 空态占位符 `···`：`color: var(--text-muted); font-style: italic`，`text` 有内容后自动消失
- 样式继承 `StreamPanel` 的白卡风格，`white-space: pre-wrap`

### 3.5 `H5TrialView.vue` 改动

**新增响应式变量：**
```ts
const stemDisplay     = ref('')
const optionDisplays  = ref<string[]>([])   // index i = 第 i 个选项已打出的文字
const optionDone      = ref<boolean[]>([])  // index i = 第 i 个选项是否打字完成
const answerDisplay   = ref('')
const analysisDisplay = ref('')
const cursorDone      = reactive({ stem: false, answer: false, analysis: false })

const queue = useTypingQueue()
```

**队列触发时机：** "SSE stream 结束"即 `await streamCurrentQuestion(...)` 正常返回后（现有代码在 for-retry 循环中 await 此调用，return 即为 complete 信号）。入队代码放在 `await streamCurrentQuestion(...)` 语句之后、同一 try 块内。

**收题流程：**

```ts
// 1. question_meta 到来时
function applyQuestionMeta(meta: QuestionMeta) {
  queue.flush()
  stemDisplay.value = ''
  optionDisplays.value = []
  optionDone.value = []
  cursorDone.stem = false
  // ... 其余现有初始化逻辑不变
}

// 2. await streamCurrentQuestion(...) 正常返回后
queue.enqueue({
  text: streamState.questionText,
  onChar: (c) => { stemDisplay.value += c },
  onDone: () => { cursorDone.stem = true },
})
question.value?.options.forEach((opt, i) => {
  optionDisplays.value.push('')
  optionDone.value.push(false)
  queue.enqueue({
    text: opt.key + '  ' + opt.text,
    speedMs: TYPEWRITER_OPTION_SPEED,
    onChar: (c) => { optionDisplays.value[i] += c },
    onDone: () => { optionDone.value[i] = true },
  })
})
```

**提交后反馈流程（`await submitCurrentAnswer(...)` 返回后）：**

```ts
// answerText 来源：submitCurrentAnswer SSE 回调中累积到 streamState.answerText
// analysisText 来源：submitCurrentAnswer SSE 回调中累积到 streamState.analysisText
answerDisplay.value = ''
analysisDisplay.value = ''
cursorDone.answer = false
cursorDone.analysis = false

queue.enqueue({
  text: streamState.answerText,
  speedMs: TYPEWRITER_ANSWER_SPEED,
  onChar: (c) => { answerDisplay.value += c },
  onDone: () => { cursorDone.answer = true },
})
queue.enqueue({
  text: streamState.analysisText,
  speedMs: TYPEWRITER_ANALYSIS_SPEED,
  onChar: (c) => { analysisDisplay.value += c },
  onDone: () => { cursorDone.analysis = true },
})
```

**三处 StreamPanel 全部替换为 TypewriterPanel：**
```html
<!-- 题干（原 streamState.questionText 的 StreamPanel） -->
<TypewriterPanel label="题目" :text="stemDisplay" tone="question" :done="cursorDone.stem" />

<!-- 答案（原 streamState.answerText 的 StreamPanel） -->
<TypewriterPanel label="正确答案" :text="answerDisplay" tone="answer" :done="cursorDone.answer" />

<!-- 解析（原 streamState.analysisText 的 StreamPanel） -->
<TypewriterPanel label="解析" :text="analysisDisplay" tone="answer" :done="cursorDone.analysis" />
```

`StreamPanel.vue` 组件本身保留（其他场景可复用），仅在 H5TrialView 中不再引用。

**组件卸载清理：**

```ts
onBeforeUnmount(() => {
  queue.flush()                 // 取消进行中的打字，防止卸载后 setTimeout 继续触发
  stopCountdown()               // 现有逻辑不变
  window.removeEventListener(/* 现有键盘/事件监听 */)  // 现有逻辑保留不删
})
```

> `removeEventListener` 调用与现有 `H5TrialView` 中的清理逻辑一致保留，不因引入打字机而删除。

**`question.value.stem` 的处理：** 现有代码在 `question_chunk` 回调中持续执行 `question.value.stem = streamState.questionText`，这条赋值**保留不动**（QuestionCard 的 badge 和 score header 依赖 `question` prop，需要 question 对象存在）。`stemDisplay` 仅用于 TypewriterPanel 的显示层，两者并行无冲突。

**hint prop 处理：** 原 `StreamPanel` 支持 `hint` prop（用于 H5TrialView 中的提示文字）。`TypewriterPanel` 不支持 `hint`，对应的 hint 传递在 H5TrialView 中删除。此为有意决策——打字机面板的"标题 + 内容"结构已足够，独立 hint 增加复杂度但无必要。

**answerText / analysisText 来源：** `streamState.answerText` 和 `streamState.analysisText` 由 `submitCurrentAnswer` 的 SSE 回调逐块拼接（每个 chunk 追加到字符串末尾）。`await submitCurrentAnswer(...)` 返回后这两个字符串已完整，打字机入队时传入完整字符串，逐字打出。

**onChar 闭包 race 条件（已知限制）：** 若 `flush()` 在打字进行中被调用，当前字符的 `onChar` 回调可能在 `flush()` 返回后仍触发一次（race window：一个 setTimeout tick）。调用方在 `flush()` 后立即重置显示变量，该多余字符会被覆盖，对显示层无实际影响。此为已知限制，不额外处理。

**`QuestionCard` 改动（prop 为可选，默认 `[]`）：**

```ts
// Props 新增
const props = defineProps<{
  question: InteractiveQuestion | null
  singleValue: string
  multipleValue: string[]
  textValue: string
  optionDisplays?: string[]   // 可选，默认 []；未传时回退到 option.text
}>()
```

- 选项文字：`optionDisplays?.[i] !== undefined ? optionDisplays[i] : option.text`
- 选项 `label` 加 `:class="{ 'is-visible': (optionDisplays?.[i] ?? option.text).length > 0 }"` 控制淡入（`opacity: 0→1`，`transform: translateY(4px)→0`，`transition: 0.2s ease`）
- `optionDisplays` 默认 `[]` 时，现有所有其他 `QuestionCard` 使用方（如 `ExamAnswerView`）无需改动，直接退回到 `option.text` 渲染

**速度常量（`frontend/src/constants/typewriter.ts`）：**
```ts
export const TYPEWRITER_STEM_SPEED     = 25   // ms/字
export const TYPEWRITER_OPTION_SPEED   = 18
export const TYPEWRITER_ANSWER_SPEED   = 20
export const TYPEWRITER_ANALYSIS_SPEED = 22
export const TYPEWRITER_TEST_SPEED     = 0    // 测试环境：同步写入，跳过动画
```

---

## 四、文件改动范围

| 文件 | 改动类型 |
|---|---|
| `frontend/src/styles/base.css` | 重写：引入 CSS 变量，替换所有硬编码色值（含 !important），升级按钮/卡片全局样式 |
| `frontend/src/App.vue` | 升级侧边栏（颜色/图标/激活态）、topbar（高度/用户区）、标签栏 |
| `frontend/src/components/AdminPagination.vue` | 按钮和 select 样式升级为 CSS 变量 |
| `frontend/src/composables/useTypewriter.ts` | 新增 |
| `frontend/src/composables/useTypingQueue.ts` | 新增 |
| `frontend/src/components/TypewriterPanel.vue` | 新增 |
| `frontend/src/constants/typewriter.ts` | 新增（新目录 `constants/`） |
| `frontend/src/views/H5TrialView.vue` | 接入打字机队列，三处 StreamPanel 替换为 TypewriterPanel，`onBeforeUnmount` 加 `queue.flush()` |
| `frontend/src/components/QuestionCard.vue` | 新增可选 prop `optionDisplays?: string[]`，选项文字绑定打字机输出，加淡入 class |

---

## 五、不在本次范围内

- 后端 SSE 逻辑不改动
- H5EntryView / ExamGateView / ExamAnswerView 不动（非本次范围）
- Admin 各具体业务页面（列表/详情/编辑）不单独改动，依赖全局 CSS 变量自动生效
- 不引入新的 CSS 框架或组件库

---

## 六、测试策略

### H5TrialView.spec.ts 的打字机适配

现有 8 个测试用例断言渲染文字（如 `'解析内容'`、`'自动重连后的题目'`）。引入打字机后文字不再瞬时出现，需适配：

**方案：** 在 `H5TrialView.spec.ts` 顶部用 `vi.mock` 将 `constants/typewriter` 所有速度常量替换为 `0`（**局部 mock，不放入 `setup.ts`，避免污染其他测试文件**）：

```ts
// src/views/__tests__/H5TrialView.spec.ts（顶部，vi.hoisted 前或后均可）
vi.mock('../../constants/typewriter', () => ({
  TYPEWRITER_STEM_SPEED: 0,
  TYPEWRITER_OPTION_SPEED: 0,
  TYPEWRITER_ANSWER_SPEED: 0,
  TYPEWRITER_ANALYSIS_SPEED: 0,
  TYPEWRITER_TEST_SPEED: 0,
}))
```

`useTypewriter` 当 `speedMs === 0` 时走快速路径（`for` 循环逐字调用 `onChar`，无 `setTimeout`），`type()` 为 `async` 函数，每个任务有一个微任务边界（async 固有 Promise 包装），但无 timer 延迟。

`useTypingQueue` 在 `speedMs === 0` 时每个任务在一个微任务边界后完成，全队列仅需 N 个微任务边界（N = 任务数）。

- 测试中使用 `await flushPromises()` 的用例：足够（`flushPromises` 清空全部 pending 微任务，包括 N 层 async/await 链）
- 重试测试中使用 `vi.advanceTimersByTimeAsync` 的用例：断言 SSE 重试逻辑，不断言 `stemDisplay` / `optionDisplays`，与打字机队列无交叉，无需额外处理

**结论：** 现有测试无需修改断言逻辑，只需在 `H5TrialView.spec.ts` 中加局部 `vi.mock` 即可。

---

## 七、验证方式

1. `npm run build` 无报错
2. 管理后台登录后，侧边栏显示新配色和图标，激活菜单有渐变高亮
3. H5 入口开始答题，题干逐字出现，选项逐条淡入并逐字打出，光标在末尾闪烁
4. 提交答案后，正确答案和解析逐字出现，光标在打完后淡出
5. 路由跳转后不再有残留 setTimeout 触发
6. `npm run test` 全量前端测试通过（包括 H5TrialView.spec.ts 原有 8 个用例）
