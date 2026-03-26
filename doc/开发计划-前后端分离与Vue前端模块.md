# 前后端分离与 Vue 前端模块 Implementation Plan

> **For agentic workers:** REQUIRED: Use superpowers:subagent-driven-development (if subagents available) or superpowers:executing-plans to implement this plan. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 在当前仓库中新增一个独立的 Vue 前端模块，基于现有 H5/SSE 后端接口实现可演示、可构建的答题前端最小闭环。

**Architecture:** 保持现有 Spring Boot 后端不承担静态页面分发职责，新增 `frontend/` 作为独立 Vite 工程，通过开发代理访问 `/app/**` 后端接口。前端优先实现 H5 手填入口、流式逐题答题、即时反馈与结果页四段流程。

**Tech Stack:** Vue 3、Vite、TypeScript、Vue Router、原生 Fetch、SSE

**当前状态：** 进行中，前端主流程、后台权限骨架和高频管理页已闭环；已新增根目录贡献指南 `AGENTS.md`，本轮继续收口报表页、评分详情页的低频长列表分页与统一后台骨架。

**最近校验：**
- `cd frontend && npm run test`：通过，34 个测试文件、98 个测试全部通过
- `cd frontend && npm run build`：通过，最新构建产物为 `dist/assets/index-BuZ8rCwI.css`、`dist/assets/index-BUuKsN2A.js`
- `./mvnw -q test`：通过
- `AGENTS.md`：已新增仓库贡献指南，覆盖目录结构、构建命令、测试规范与提交流程

---

## Chunk 1: 计划与方向切换

### Task 1: 回填文档并清理静态资源方向

**Files:**
- Modify: `doc/H5手填与SSE试答设计说明.md`
- Modify: `doc/H5手填与SSE试答实施计划.md`
- Modify: `doc/系统设计与开发说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`
- Modify: `src/test/java/com/zhangbo/exam/AnswerQuestionsApplicationTests.java`
- Delete: `src/main/resources/static/h5/index.html`
- Delete: `src/main/resources/static/h5/app.css`
- Delete: `src/main/resources/static/h5/app.js`

- [x] **Step 1: 记录前后端分离与 Vue 模块决策**
- [x] **Step 2: 将 H5 静态资源方案标记为废弃**
- [x] **Step 3: 删除后端静态资源文件**
- [x] **Step 4: 移除后端静态资源测试**

## Chunk 2: 前端模块初始化

### Task 2: 创建 Vue 工程骨架

**Files:**
- Create: `frontend/package.json`
- Create: `frontend/tsconfig.json`
- Create: `frontend/tsconfig.node.json`
- Create: `frontend/vite.config.ts`
- Create: `frontend/index.html`
- Create: `frontend/src/main.ts`
- Create: `frontend/src/App.vue`
- Create: `frontend/src/router/index.ts`
- Create: `frontend/src/styles/base.css`

- [x] **Step 1: 先写失败验证，确认前端模块尚不存在**
- [x] **Step 2: 新增 Vue 3 + Vite + TypeScript 工程骨架**
- [x] **Step 3: 配置开发代理转发到后端 `/app/**`**
- [x] **Step 4: 跑前端依赖安装与构建验证**

## Chunk 3: H5 试答前端最小闭环

### Task 3: H5 手填入口与答题流程页面

**Files:**
- Create: `frontend/src/views/H5EntryView.vue`
- Create: `frontend/src/views/H5TrialView.vue`
- Create: `frontend/src/views/H5ResultView.vue`
- Create: `frontend/src/components/QuestionCard.vue`
- Create: `frontend/src/components/FeedbackPanel.vue`
- Create: `frontend/src/components/StreamPanel.vue`
- Create: `frontend/src/api/h5.ts`
- Create: `frontend/src/types/h5.ts`
- Create: `frontend/src/utils/sse.ts`

- [x] **Step 1: 先写失败验证，确认关键组件或入口不存在**
- [x] **Step 2: 实现手填姓名/手机号并开始答题**
- [x] **Step 3: 实现逐题展示与按题型交互作答**
- [x] **Step 4: 接入 SSE 流式题目展示与反馈展示**
- [x] **Step 5: 实现确认下一题与结果页**
- [x] **Step 6: 跑前端构建验证**

## Chunk 4: 联调与收口

### Task 4: 联调说明与最终验证

**Files:**
- Modify: `doc/H5手填与SSE试答实施计划.md`
- Modify: `doc/系统设计与开发说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`
- Modify: `doc/开发计划-前后端分离与Vue前端模块.md`

- [x] **Step 1: 执行前端构建验证**
  Run: `cd frontend && npm run build`
  Expected: PASS
- [x] **Step 2: 执行后端 fresh 全量测试**
  Run: `./mvnw -q test`
  Expected: PASS
- [x] **Step 3: 回填文档中的改动、状态与验证结果**
- [x] **Step 4: 将本轮相关文件加入 Git 暂存区**

## Chunk 5: H5 前端可恢复与异常态收口

### Task 5: 补齐前端测试基础设施与关键交互

**Files:**
- Modify: `frontend/package.json`
- Create: `frontend/vitest.config.ts`
- Create: `frontend/src/test/setup.ts`
- Create: `frontend/src/utils/h5Entry.ts`
- Create: `frontend/src/views/__tests__/H5EntryView.spec.ts`
- Create: `frontend/src/views/__tests__/H5TrialView.spec.ts`
- Create: `frontend/src/views/__tests__/H5ResultView.spec.ts`
- Modify: `frontend/src/views/H5EntryView.vue`
- Modify: `frontend/src/views/H5TrialView.vue`
- Modify: `frontend/src/views/H5ResultView.vue`
- Modify: `frontend/src/router/index.ts`

- [x] **Step 1: 增加 Vitest + Vue Test Utils 测试基础设施**
- [x] **Step 2: 先写失败测试，覆盖继续上次试答、超时自动跳结果页、无效结果页参数兜底**
- [x] **Step 3: 实现入口页恢复引导、试答页超时态与结果页兜底**
- [x] **Step 4: 跑前端测试与构建验证**
- [x] **Step 5: 回填文档与状态**

## Chunk 6: 飞书正式答题前端最小闭环

### Task 6: 补齐正式作答前端页面与联调链路

**Files:**
- Modify: `frontend/src/router/index.ts`
- Create: `frontend/src/api/exam.ts`
- Create: `frontend/src/types/exam.ts`
- Create: `frontend/src/views/FeishuEntryView.vue`
- Create: `frontend/src/views/FeishuCallbackView.vue`
- Create: `frontend/src/views/ExamGateView.vue`
- Create: `frontend/src/views/ExamAnswerView.vue`
- Create: `frontend/src/views/ExamResultView.vue`
- Create: `frontend/src/components/ExamQuestionBlock.vue`
- Create: `frontend/src/components/ExamQuestionNavigator.vue`
- Create: `frontend/src/utils/examSession.ts`
- Create: `frontend/src/views/__tests__/FeishuCallbackView.spec.ts`
- Create: `frontend/src/views/__tests__/ExamGateView.spec.ts`
- Create: `frontend/src/views/__tests__/ExamAnswerView.spec.ts`

- [x] **Step 1: 先写失败测试，覆盖回调中转、准入页开始/继续、正式答题保存提交**
- [x] **Step 2: 实现飞书登录入口与回调页**
- [x] **Step 3: 实现准入页、开始答题与继续答题**
- [x] **Step 4: 实现正式答题页与结果页**
- [x] **Step 5: 跑前端测试、前端构建与后端全量验证**
- [x] **Step 6: 回填文档与状态**

## Chunk 7: 正式答题前端异常态与超时态收口

### Task 7: 补齐无权限态、倒计时与超时自动结束

**Files:**
- Modify: `frontend/src/views/ExamGateView.vue`
- Modify: `frontend/src/views/ExamAnswerView.vue`
- Modify: `frontend/src/views/__tests__/ExamGateView.spec.ts`
- Modify: `frontend/src/views/__tests__/ExamAnswerView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖准入拒绝与超时自动交卷**
- [x] **Step 2: 实现准入拒绝提示与无入口按钮态**
- [x] **Step 3: 实现正式答题倒计时与超时自动交卷**
- [x] **Step 4: 跑前端定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填文档与状态**

## Chunk 8: 管理后台前端场次模块第一版

### Task 8: 新增场次列表与场次详情页

**Files:**
- Modify: `frontend/src/router/index.ts`
- Create: `frontend/src/api/adminSession.ts`
- Create: `frontend/src/types/adminSession.ts`
- Create: `frontend/src/views/AdminSessionListView.vue`
- Create: `frontend/src/views/AdminSessionDetailView.vue`
- Create: `frontend/src/views/__tests__/AdminSessionListView.spec.ts`
- Create: `frontend/src/views/__tests__/AdminSessionDetailView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖场次列表与详情/接收人渲染**
- [x] **Step 2: 实现场次列表页、详情页与接收人列表联调**
- [x] **Step 3: 跑管理后台前端定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 4: 回填文档与状态**

## Chunk 9: 管理后台前端报表总览页

### Task 9: 新增报表总览与题目统计页面

**Files:**
- Modify: `frontend/src/router/index.ts`
- Modify: `frontend/src/views/AdminSessionDetailView.vue`
- Create: `frontend/src/api/adminReport.ts`
- Create: `frontend/src/types/adminReport.ts`
- Create: `frontend/src/views/AdminReportView.vue`
- Create: `frontend/src/views/__tests__/AdminReportView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖报表总览页的汇总统计与题目统计渲染**
- [x] **Step 2: 实现报表总览页，接入汇总统计、客观题统计与主观题统计接口**
- [x] **Step 3: 在场次详情页增加“查看报表总览”跳转入口**
- [x] **Step 4: 跑报表页定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填文档与状态**

## Chunk 10: 管理后台前端评分模块第一版

### Task 10: 新增评分列表与评分详情页

**Files:**
- Modify: `frontend/src/router/index.ts`
- Modify: `frontend/src/views/AdminSessionDetailView.vue`
- Create: `frontend/src/api/adminReview.ts`
- Create: `frontend/src/types/adminReview.ts`
- Create: `frontend/src/views/AdminReviewListView.vue`
- Create: `frontend/src/views/AdminReviewDetailView.vue`
- Create: `frontend/src/views/__tests__/AdminReviewListView.spec.ts`
- Create: `frontend/src/views/__tests__/AdminReviewDetailView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖评分列表加载与评分详情交互**
- [x] **Step 2: 实现评分列表页，接入 `/admin/review/list`**
- [x] **Step 3: 实现评分详情页，接入详情、历史、打分与复评接口**
- [x] **Step 4: 跑评分页定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填文档与状态**

## Chunk 11: 后台壳风格继续对齐 account 工程

### Task 11: 统一侧栏图标与分组菜单样式

**Files:**
- Modify: `frontend/package.json`
- Modify: `frontend/src/App.vue`
- Modify: `doc/开发计划-前后端分离与Vue前端模块.md`

- [x] **Step 1: 对比 `account/web/admin/src/layouts/AdminLayout.vue` 的侧栏结构与图标样式**
- [x] **Step 2: 将字母图标替换为矢量小图标，并统一分组头/二级菜单项激活态**
- [x] **Step 3: 跑前端测试与构建验证**

## Chunk 11: 后台中文化、查询交互与场次背景配置收口

### Task 11: 统一中文下拉、查询按钮、时间组件与题库模板

**Files:**
- Modify: `frontend/src/App.vue`
- Modify: `frontend/src/views/AdminSessionEditorView.vue`
- Modify: `frontend/src/views/AdminSessionDetailView.vue`
- Modify: `frontend/src/views/AdminCategoryListView.vue`
- Modify: `frontend/src/views/AdminQuestionBankImportView.vue`
- Modify: `frontend/src/views/AdminImportJobListView.vue`
- Modify: `frontend/src/views/AdminExportJobListView.vue`
- Modify: `frontend/src/views/AdminSendCardBatchListView.vue`
- Modify: `frontend/src/views/AdminReportView.vue`
- Modify: `frontend/public/templates/question-bank-import-template.csv`
- Modify: `src/main/java/com/zhangbo/exam/domain/question/service/QuestionBankServiceImpl.java`
- Modify: `src/main/java/com/zhangbo/exam/domain/report/service/ReportServiceImpl.java`

- [x] **Step 1: 统一高频下拉展示文案为中文**
- [x] **Step 2: 修复菜单页统计与场次编辑页测试阻塞**
- [x] **Step 3: 任务中心拆分为概览指标区、快捷处理区和分组任务区**
- [x] **Step 4: 导入详情、导出详情、发卡详情列表接入分页组件**
- [x] **Step 5: 场次详情接收人、题库详情题目、试卷详情规则/题目/发布历史补齐分页**
- [x] **Step 2: 将列表页刷新/筛选按钮统一为查询**
- [x] **Step 3: 将时间筛选控件统一为日期时间选择组件**
- [x] **Step 4: 为场次编辑页补颜色选择与图片上传**
- [x] **Step 5: 为字典分类页补弹窗新建**
- [x] **Step 6: 为题库导入页补中文模板与示例题数据**
- [x] **Step 7: 修复报表时间解析和导入任务空条件查询导致的系统异常**

## 当前进展补记

- 已完成：管理后台左侧导航壳已改成更接近 RuoYi 的深蓝侧栏 + 白色头部样式，并支持一级菜单折叠、二级菜单展示具体功能入口。
- 已完成：右侧业务页面已通过统一全局样式收口到更接近 RuoYi 的视觉风格，列表、筛选、详情、表单、表格、按钮统一为浅灰背景、白色卡片、4px 圆角、蓝色主按钮体系。
- 已完成：后台列表页与详情页的共性版式继续标准化，补齐了筛选栏、工具栏、面板头、信息块、行 hover、高亮反馈等统一规则，使右侧页面更接近 RuoYi 的后台布局语言。
- 已完成：H5/正式答题端的共享组件样式已同步调整为与后台一致的蓝白风格，去掉原有深色卡片、毛玻璃与橙色强调风格。
- 已完成：参考 `/Users/zhangbo/work/INKE/code/account/web/admin` 的后台布局进一步收口侧栏与顶栏样式，二级菜单背景、图标块、激活态和品牌区已整体向该工程靠拢。
- 已完成：后台高频页面的英文辅助抬头文案已清零，统一替换为中文业务语义抬头。
- 已完成：修复后台用户管理、角色管理分页总数为 `0` 但列表有数据的显示问题，后端分页总数会在分页插件未回填 `total` 时回退到当前页数据量。

## Chunk 12: 后台运行问题修复与导航收口

### Task 12: 修复系统管理 404、列表系统异常与左侧导航样式

**Files:**
- Modify: `frontend/src/api/adminRequest.ts`
- Modify: `frontend/vite.config.ts`
- Modify: `frontend/src/utils/adminAuth.ts`
- Modify: `frontend/src/App.vue`
- Create: `frontend/src/api/__tests__/adminRequest.spec.ts`

- [x] **Step 1: 排查任务中心与多列表页“系统异常”根因**
- [x] **Step 2: 修复 JSON 请求默认未带 `Content-Type` 导致的 `@RequestBody` 异常**
- [x] **Step 3: 修复 `/admin/system/user|role|menu/**` 未代理导致的 404**
- [x] **Step 4: 修复分类字典动态菜单仍落到占位页的问题**
- [x] **Step 5: 优化左侧二级菜单深色背景、图标块和激活态**
- [x] **Step 6: 重启前端服务并完成真实页面回归验证**
- 已完成：H5 入口页、H5 结果页、正式准入页、正式结果页、正式答题页底部操作区与任务中心页已完成页面级精修，视觉已不再只依赖全局覆盖。
- 已完成：题库导入页新增模板下载入口，模板文件位于 `frontend/public/templates/question-bank-import-template.csv`，内置单选、多选、判断、填空四类示例题数据，帮助用户理解导入格式。
- 已完成：`H5TrialView` 已补齐多次自动重连与递增退避等待，题目流连续失败后仍会继续自动恢复，并在恢复成功后统一提示。
- 已完成：`ExamAnswerView` 已补齐自动暂存最小频控，避免连续输入时以过高频率触发保存接口。
- 已完成：`H5TrialView` 已补齐题目流最终失败后的“重试当前题”入口，便于弱网场景手动恢复。
- 已完成：`ExamAnswerView` 已补齐“保存进行中继续作答”的排队补偿，当前一轮保存完成后会继续同步最新答案。
- 已完成：导入任务页、导出任务页、发卡批次页已从旧的卡片堆叠布局替换为统一的若依式列表页结构，补齐了头部摘要区、筛选栏、统计指标区、表头说明区和分页信息区。
- 已完成：报表页、评分列表页已替换为统一的统计页结构，汇总卡、统计面板、统计口径说明和列表版式均已与后台统一风格对齐。
- 已完成：用户管理、角色管理、菜单管理、分类字典页已替换为统一的系统管理页结构，列表区与编辑区均已改为更接近若依的白底面板、小圆角、蓝色主按钮风格。
- 已完成：后台高频下拉、状态展示、导入模板文件名与报表导出工作表标题已进一步中文化，降低业务使用门槛。
- 已完成：场次编辑页在背景类型为颜色时改为颜色选择面板，背景类型为图片时支持本地上传图片并预览。
- 已完成：列表页查询按钮统一为“查询”，时间筛选统一使用原生日期时间选择组件，支持直接选择日期与时间。
- 已完成：分类字典页“新建分类”已切换为弹窗新增方式，避免右侧编辑区长期占用列表空间。
- 已完成：报表页客观题统计和主观题统计已接入统一分页组件，避免长列表整页铺开。
- 已完成：评分详情页已切换到统一 `admin-page` 骨架，题目侧栏和评分历史都已接入统一分页组件。

## Chunk 43: 高频后台页结构级若依化替换

### Task 43: 统一任务页、统计页与系统管理页结构

**Files:**
- Modify: `frontend/src/styles/base.css`
- Modify: `frontend/src/views/AdminImportJobListView.vue`
- Modify: `frontend/src/views/AdminExportJobListView.vue`
- Modify: `frontend/src/views/AdminSendCardBatchListView.vue`
- Modify: `frontend/src/views/AdminReportView.vue`
- Modify: `frontend/src/views/AdminReviewListView.vue`
- Modify: `frontend/src/views/AdminUserListView.vue`
- Modify: `frontend/src/views/AdminRoleListView.vue`
- Modify: `frontend/src/views/AdminMenuListView.vue`
- Modify: `frontend/src/views/AdminCategoryListView.vue`

- [x] **Step 1: 扩展统一后台骨架样式，补齐筛选栅格、指标卡、列表行、编辑区通用类**
- [x] **Step 2: 将导入任务页、导出任务页、发卡批次页替换为若依式列表页结构**
- [x] **Step 3: 将报表页、评分列表页替换为若依式统计/列表结构**
- [x] **Step 4: 将用户/角色/菜单/分类字典页替换为若依式系统管理结构**
- [x] **Step 5: 执行高频页定向测试与前端全量测试**
- [x] **Step 6: 执行前端 fresh 构建并回填产物信息**
  Run: `cd frontend && npm run build`
  Result:
  - `dist/assets/index-DAZYXDMn.css`
  - `dist/assets/index-LqY6vCGX.js`
  - `dist/assets/AdminImportJobListView-CGwMmZIp.css`
  - `dist/assets/AdminExportJobListView-Dcbq3-e6.css`
  - `dist/assets/AdminSendCardBatchListView-B5X0DqRq.css`
  - `dist/assets/AdminReviewListView-C0BuJ5Rz.css`
  - `dist/assets/AdminUserListView-DvppZ8DS.css`
  - `dist/assets/AdminRoleListView-B89cpJrA.css`
  - `dist/assets/AdminMenuListView-CXpsWj25.css`
- 已执行：`cd frontend && npm run test -- --run src/views/__tests__/H5TrialView.spec.ts src/views/__tests__/ExamAnswerView.spec.ts`
  - H5 多次自动重连与正式答题自动暂存频控相关定向测试通过

## Chunk 44: 低频详情页分页与版式继续收口

### Task 44: 为报表页与评分详情页补齐统一分页和后台骨架

**Files:**
- Modify: `frontend/src/views/AdminReportView.vue`
- Modify: `frontend/src/views/AdminReviewDetailView.vue`
- Modify: `frontend/src/views/__tests__/AdminReportView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminReviewDetailView.spec.ts`

- [x] **Step 1: 先写失败测试，覆盖报表统计分页与评分详情题目/历史分页**
- [x] **Step 2: 为客观题统计和主观题统计接入统一分页组件**
- [x] **Step 3: 为评分详情题目列表和评分历史接入统一分页组件，并切换到统一后台骨架**
- [x] **Step 4: 执行定向测试验证红绿转换**
- [x] **Step 5: 执行前端全量测试与 fresh 构建，并回填最新结果**
  Run:
  - `cd frontend && npm run test`
  - `cd frontend && npm run build`
  Result:
  - `34` 个测试文件、`98` 个测试全部通过
  - `dist/assets/index-BuZ8rCwI.css`
  - `dist/assets/index-BUuKsN2A.js`

## Chunk 11: 管理后台前端试卷模块第一版

### Task 11: 新增试卷列表与试卷详情页

**Files:**
- Modify: `frontend/src/router/index.ts`
- Modify: `frontend/src/views/AdminSessionListView.vue`
- Create: `frontend/src/api/adminPaper.ts`
- Create: `frontend/src/types/adminPaper.ts`
- Create: `frontend/src/views/AdminPaperListView.vue`
- Create: `frontend/src/views/AdminPaperDetailView.vue`
- Create: `frontend/src/views/__tests__/AdminPaperListView.spec.ts`
- Create: `frontend/src/views/__tests__/AdminPaperDetailView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖试卷列表与试卷详情渲染**
- [x] **Step 2: 实现试卷列表页、详情页与场次页跳转入口**
- [x] **Step 3: 跑试卷页定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 4: 回填文档与状态**

## Chunk 12: 管理后台前端题库模块第一版

### Task 12: 新增题库列表与题库详情页

**Files:**
- Modify: `frontend/src/router/index.ts`
- Modify: `frontend/src/views/AdminPaperListView.vue`
- Create: `frontend/src/api/adminQuestionBank.ts`
- Create: `frontend/src/types/adminQuestionBank.ts`
- Create: `frontend/src/views/AdminQuestionBankListView.vue`
- Create: `frontend/src/views/AdminQuestionBankDetailView.vue`
- Create: `frontend/src/views/__tests__/AdminQuestionBankListView.spec.ts`
- Create: `frontend/src/views/__tests__/AdminQuestionBankDetailView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminPaperListView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminSessionListView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖题库列表与题库详情渲染**
- [x] **Step 2: 实现题库列表页、详情页与试卷页跳转入口**
- [x] **Step 3: 修复试卷页和场次页新增路由入口带来的测试桩回归**
- [x] **Step 4: 跑题库页定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填文档与状态**

## Chunk 13: 管理后台统一导航壳第一版

### Task 13: 在 App 层增加管理后台统一导航

**Files:**
- Modify: `frontend/src/App.vue`
- Create: `frontend/src/__tests__/AppShell.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖管理端显示导航、答题端不显示导航**
- [x] **Step 2: 实现仅在 `/admin/**` 路由下展示的统一导航壳**
- [x] **Step 3: 跑导航壳定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 4: 回填文档与状态**

## Chunk 25: 后台权限管理页第一版

### Task 25: 新增用户、角色、菜单管理页

**Files:**
- Create: `frontend/src/api/adminUser.ts`
- Create: `frontend/src/api/adminRole.ts`
- Create: `frontend/src/api/adminMenu.ts`
- Create: `frontend/src/types/adminUser.ts`
- Create: `frontend/src/types/adminRole.ts`
- Create: `frontend/src/types/adminMenu.ts`
- Create: `frontend/src/views/AdminUserListView.vue`
- Create: `frontend/src/views/AdminRoleListView.vue`
- Create: `frontend/src/views/AdminMenuListView.vue`
- Create: `frontend/src/views/__tests__/AdminUserListView.spec.ts`
- Create: `frontend/src/views/__tests__/AdminRoleListView.spec.ts`
- Create: `frontend/src/views/__tests__/AdminMenuListView.spec.ts`
- Modify: `frontend/src/utils/adminAuth.ts`
- Modify: `frontend/src/router/index.ts`

- [x] **Step 1: 先写失败测试，覆盖用户/角色/菜单页面不存在的红灯场景**
- [x] **Step 2: 实现用户管理页，支持列表、筛选、新建、编辑与角色分配**
- [x] **Step 3: 实现角色管理页，支持列表、筛选、新建、编辑与菜单分配**
- [x] **Step 4: 实现菜单管理页，支持菜单树查询、筛选、新建与编辑**
- [x] **Step 5: 将动态菜单映射与隐藏路由从占位页切换为真实页面**
- [x] **Step 6: 执行前端定向测试、前端全量测试、前端构建与后端全量验证**

## Chunk 14: 管理后台前端导出任务模块第一版

### Task 14: 新增导出任务列表与详情页

**Files:**
- Modify: `frontend/src/App.vue`
- Modify: `frontend/src/router/index.ts`
- Create: `frontend/src/api/adminExportJob.ts`
- Create: `frontend/src/types/adminExportJob.ts`
- Create: `frontend/src/views/AdminExportJobListView.vue`
- Create: `frontend/src/views/AdminExportJobDetailView.vue`
- Create: `frontend/src/views/__tests__/AdminExportJobListView.spec.ts`
- Create: `frontend/src/views/__tests__/AdminExportJobDetailView.spec.ts`
- Modify: `frontend/src/__tests__/AppShell.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖导出任务列表、详情页和后台导航入口**
- [x] **Step 2: 实现导出任务列表页、详情页与重试/取消最小交互**
- [x] **Step 3: 将导出任务入口挂到统一后台导航中**
- [x] **Step 4: 跑导出任务页定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填文档与状态**

## Chunk 15: 管理后台前端题库导入任务模块第一版

### Task 15: 新增导入任务列表与详情页

**Files:**
- Modify: `frontend/src/App.vue`
- Modify: `frontend/src/router/index.ts`
- Modify: `frontend/src/views/AdminQuestionBankListView.vue`
- Modify: `frontend/src/views/AdminQuestionBankDetailView.vue`
- Create: `frontend/src/api/adminImportJob.ts`
- Create: `frontend/src/types/adminImportJob.ts`
- Create: `frontend/src/views/AdminImportJobListView.vue`
- Create: `frontend/src/views/AdminImportJobDetailView.vue`
- Create: `frontend/src/views/__tests__/AdminImportJobListView.spec.ts`
- Create: `frontend/src/views/__tests__/AdminImportJobDetailView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminQuestionBankListView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminQuestionBankDetailView.spec.ts`
- Modify: `frontend/src/__tests__/AppShell.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖导入任务列表、详情页与入口跳转**
- [x] **Step 2: 实现导入任务列表页、详情页与错误明细展示**
- [x] **Step 3: 在题库页和统一导航中增加导入任务入口**
- [x] **Step 4: 跑导入任务页定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填文档与状态**

## Chunk 16: 管理后台前端发卡批次模块第一版

### Task 16: 新增发卡批次列表与详情页

**Files:**
- Modify: `frontend/src/App.vue`
- Modify: `frontend/src/router/index.ts`
- Modify: `frontend/src/views/AdminSessionDetailView.vue`
- Create: `frontend/src/api/adminSessionSendCard.ts`
- Create: `frontend/src/types/adminSessionSendCard.ts`
- Create: `frontend/src/views/AdminSendCardBatchListView.vue`
- Create: `frontend/src/views/AdminSendCardBatchDetailView.vue`
- Create: `frontend/src/views/__tests__/AdminSendCardBatchListView.spec.ts`
- Create: `frontend/src/views/__tests__/AdminSendCardBatchDetailView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminSessionDetailView.spec.ts`
- Modify: `frontend/src/__tests__/AppShell.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖发卡批次列表、详情页与场次页跳转入口**
- [x] **Step 2: 实现发卡批次列表页、详情页与批次逐条日志展示**
- [x] **Step 3: 在场次详情页和统一导航中增加发卡批次入口**
- [x] **Step 4: 跑发卡批次页定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填文档与状态**

## Chunk 17: 管理后台统一任务中心页第一版

### Task 17: 新增统一任务中心页

**Files:**
- Modify: `frontend/src/App.vue`
- Modify: `frontend/src/router/index.ts`
- Create: `frontend/src/views/AdminTaskCenterView.vue`
- Create: `frontend/src/views/__tests__/AdminTaskCenterView.spec.ts`
- Modify: `frontend/src/__tests__/AppShell.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖任务中心页渲染与后台导航入口**
- [x] **Step 2: 实现统一任务中心页，汇总导入任务、发卡批次和导出任务最近记录**
- [x] **Step 3: 在统一后台导航中增加“任务中心”入口**
- [x] **Step 4: 跑任务中心页定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填文档与状态**

## Chunk 18: 管理后台统一任务中心页增强

### Task 18: 新增失败统计卡片与任务页快速过滤入口

**Files:**
- Modify: `frontend/src/views/AdminTaskCenterView.vue`
- Modify: `frontend/src/views/AdminImportJobListView.vue`
- Modify: `frontend/src/views/AdminSendCardBatchListView.vue`
- Modify: `frontend/src/views/AdminExportJobListView.vue`
- Modify: `frontend/src/views/__tests__/AdminTaskCenterView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminImportJobListView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminSendCardBatchListView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminExportJobListView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖失败统计卡片与列表页 query 恢复筛选**
- [x] **Step 2: 实现任务中心失败导入/失败发卡/失败导出卡片与快速跳转**
- [x] **Step 3: 让导入任务、发卡批次、导出任务列表页支持从 query 恢复最小筛选**
- [x] **Step 4: 跑任务中心增强定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填文档与状态**

## Chunk 19: 管理后台导出任务批量操作增强

### Task 19: 新增导出任务多选与批量取消/批量重试

**Files:**
- Modify: `frontend/src/api/adminExportJob.ts`
- Modify: `frontend/src/types/adminExportJob.ts`
- Modify: `frontend/src/views/AdminExportJobListView.vue`
- Modify: `frontend/src/views/__tests__/AdminExportJobListView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖多选、批量取消和批量重试**
- [x] **Step 2: 对接后端批量取消/批量重试接口并补齐前端返回类型**
- [x] **Step 3: 实现导出任务列表多选与状态约束下的批量操作**
- [x] **Step 4: 跑导出任务页定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填文档与状态**

## Chunk 20: 管理后台导入任务批量操作增强

### Task 20: 新增导入任务多选与批量重试

**Files:**
- Modify: `frontend/src/api/adminImportJob.ts`
- Modify: `frontend/src/types/adminImportJob.ts`
- Modify: `frontend/src/views/AdminImportJobListView.vue`
- Modify: `frontend/src/views/__tests__/AdminImportJobListView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖多选与批量重试**
- [x] **Step 2: 对接后端批量重试接口并补齐前端返回类型**
- [x] **Step 3: 实现导入任务列表多选与失败任务批量重试**
- [x] **Step 4: 跑导入任务页定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填文档与状态**

## Chunk 21: 管理后台发卡批次批量重试增强

### Task 21: 在发卡批次详情页支持失败记录批量重试

**Files:**
- Modify: `frontend/src/api/adminSessionSendCard.ts`
- Modify: `frontend/src/types/adminSessionSendCard.ts`
- Modify: `frontend/src/views/AdminSendCardBatchDetailView.vue`
- Modify: `frontend/src/views/__tests__/AdminSendCardBatchDetailView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖批次详情页多选与批量重试**
- [x] **Step 2: 对接后端批量重试接口并补齐前端返回类型**
- [x] **Step 3: 实现批次详情页失败记录多选与批量重试**
- [x] **Step 4: 跑发卡批次页定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填文档与状态**

## Chunk 22: 统一任务中心异常任务一键处理增强

### Task 22: 在任务中心直接处理最近失败的导入、导出和发卡任务

**Files:**
- Modify: `frontend/src/views/AdminTaskCenterView.vue`
- Modify: `frontend/src/views/__tests__/AdminTaskCenterView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖任务中心统一处理入口**
- [x] **Step 2: 复用现有批量接口实现最近失败导入/导出/发卡的一键处理**
- [x] **Step 3: 跑任务中心定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 4: 回填文档与状态**

## Chunk 23: 统一任务中心最近失败明细与处理回显增强

### Task 23: 让任务中心直接展示最近失败明细并回显处理结果

**Files:**
- Modify: `frontend/src/views/AdminTaskCenterView.vue`
- Modify: `frontend/src/views/__tests__/AdminTaskCenterView.spec.ts`
- Modify: `doc/开发计划-前后端分离与Vue前端模块.md`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖任务中心处理结果摘要与最近失败详情跳转**
- [x] **Step 2: 实现最近失败导入、发卡批次、导出任务的明细列表与详情入口**
- [x] **Step 3: 实现一键处理后的结果提示回显**
- [x] **Step 4: 跑任务中心定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填文档与状态**

## Chunk 24: 场次 H5 配置与发布闭环增强

### Task 24: 让后台可以直接配置并发布 H5/SSE 场次

**Files:**
- Modify: `src/main/java/com/zhangbo/exam/admin/dto/SessionSaveDto.java`
- Modify: `src/main/java/com/zhangbo/exam/admin/vo/SessionListItemVo.java`
- Modify: `src/main/java/com/zhangbo/exam/admin/vo/SessionDetailVo.java`
- Modify: `src/main/java/com/zhangbo/exam/domain/session/service/SessionServiceImpl.java`
- Modify: `src/test/java/com/zhangbo/exam/domain/session/service/SessionPublishCheckServiceTests.java`
- Modify: `src/test/java/com/zhangbo/exam/domain/session/service/SessionServiceImplTests.java`
- Modify: `src/test/java/com/zhangbo/exam/admin/AdminSessionControllerTests.java`
- Modify: `src/test/java/com/zhangbo/exam/admin/AdminSessionQueryControllerTests.java`
- Modify: `frontend/src/api/adminSession.ts`
- Modify: `frontend/src/types/adminSession.ts`
- Create: `frontend/src/views/AdminSessionEditorView.vue`
- Modify: `frontend/src/views/AdminSessionListView.vue`
- Modify: `frontend/src/views/AdminSessionDetailView.vue`
- Modify: `frontend/src/router/index.ts`
- Create: `frontend/src/views/__tests__/AdminSessionEditorView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminSessionListView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminSessionDetailView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`
- Create: `doc/闭环优先级与执行顺序.md`

- [x] **Step 1: 先写失败测试，覆盖 H5 场次发布校验、场次编辑页和详情页发布动作**
- [x] **Step 2: 打通后端 H5/SSE 场次字段的保存、列表、详情和发布校验**
- [x] **Step 3: 新增场次编辑页，并在列表/详情页补齐 H5 状态展示与发布动作**
- [ ] **Step 4: 跑场次定向测试、前端全量测试、前端构建与后端全量验证**
- [ ] **Step 5: 回填文档与状态**

## Chunk 25: 统一任务中心全部异常任务处理增强

### Task 25: 在任务中心统一处理全部异常任务并回显汇总结果

**Files:**
- Modify: `frontend/src/views/AdminTaskCenterView.vue`
- Modify: `frontend/src/views/__tests__/AdminTaskCenterView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖任务中心一键处理全部异常任务与结果汇总回显**
- [x] **Step 2: 实现统一处理按钮、待处理异常任务卡片和跨任务批量重试逻辑**
- [x] **Step 3: 跑任务中心定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 4: 回填文档与状态**

## Chunk 26: 题库前端可操作闭环

### Task 26: 打通题库新建、导入与详情改题操作流

**Files:**
- Modify: `frontend/src/api/adminQuestionBank.ts`
- Modify: `frontend/src/types/adminQuestionBank.ts`
- Modify: `frontend/src/router/index.ts`
- Modify: `frontend/src/views/AdminQuestionBankListView.vue`
- Modify: `frontend/src/views/AdminQuestionBankDetailView.vue`
- Create: `frontend/src/views/AdminQuestionBankEditorView.vue`
- Create: `frontend/src/views/AdminQuestionBankImportView.vue`
- Modify: `frontend/src/views/__tests__/AdminQuestionBankListView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminQuestionBankDetailView.spec.ts`
- Create: `frontend/src/views/__tests__/AdminQuestionBankEditorView.spec.ts`
- Create: `frontend/src/views/__tests__/AdminQuestionBankImportView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖题库列表入口、题库详情改题、新建题库和异步导入题库**
- [x] **Step 2: 实现题库列表的新建/导入入口与题库编辑页**
- [x] **Step 3: 实现题库详情页新增题目、整批保存题目和导入跳转**
- [x] **Step 4: 实现题库异步导入页并打通任务详情跳转**
- [x] **Step 5: 跑题库前端定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 6: 回填文档与状态**

## Chunk 27: 试卷前端可操作闭环

### Task 27: 打通试卷新建、编辑、发布校验、发布与复制版本操作流

**Files:**
- Modify: `frontend/src/api/adminPaper.ts`
- Modify: `frontend/src/types/adminPaper.ts`
- Modify: `frontend/src/router/index.ts`
- Modify: `frontend/src/views/AdminPaperListView.vue`
- Modify: `frontend/src/views/AdminPaperDetailView.vue`
- Create: `frontend/src/views/AdminPaperEditorView.vue`
- Modify: `frontend/src/views/__tests__/AdminPaperListView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminPaperDetailView.spec.ts`
- Create: `frontend/src/views/__tests__/AdminPaperEditorView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖试卷列表入口、试卷新建编辑、发布校验、发布和复制版本**
- [x] **Step 2: 实现试卷列表的新建入口与试卷编辑页**
- [x] **Step 3: 实现试卷详情页的编辑、发布校验、发布和复制版本操作流**
- [x] **Step 4: 跑试卷前端定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填文档与状态**

## Chunk 28: 场次前端可操作闭环

### Task 28: 打通场次编辑、关闭、接收人导入与发卡操作流

**Files:**
- Modify: `frontend/src/api/adminSession.ts`
- Modify: `frontend/src/api/adminSessionSendCard.ts`
- Modify: `frontend/src/types/adminSession.ts`
- Modify: `frontend/src/router/index.ts`
- Modify: `frontend/src/views/AdminSessionDetailView.vue`
- Modify: `frontend/src/views/AdminSessionEditorView.vue`
- Modify: `frontend/src/views/__tests__/AdminSessionDetailView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminSessionEditorView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖场次编辑页加载已有场次、详情页关闭场次、导入接收人和发送卡片**
- [x] **Step 2: 实现场次编辑页的编辑模式和详情页的关闭/导入/发卡动作**
- [x] **Step 3: 跑场次前端定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 4: 回填文档与状态**

## Chunk 29: 用户答题前端终版收口

### Task 29: 统一收口 H5 试答与飞书正式答题两条用户链路

**Files:**
- Create: `frontend/src/components/UserFlowShell.vue`
- Create: `frontend/src/components/StatusBanner.vue`
- Create: `frontend/src/components/ActionFooter.vue`
- Modify: `frontend/src/views/H5EntryView.vue`
- Modify: `frontend/src/views/H5TrialView.vue`
- Modify: `frontend/src/views/H5ResultView.vue`
- Modify: `frontend/src/views/FeishuEntryView.vue`
- Modify: `frontend/src/views/ExamGateView.vue`
- Modify: `frontend/src/views/ExamAnswerView.vue`
- Modify: `frontend/src/views/ExamResultView.vue`
- Modify: `frontend/src/views/__tests__/H5EntryView.spec.ts`
- Modify: `frontend/src/views/__tests__/H5TrialView.spec.ts`
- Modify: `frontend/src/views/__tests__/H5ResultView.spec.ts`
- Modify: `frontend/src/views/__tests__/ExamGateView.spec.ts`
- Modify: `frontend/src/views/__tests__/ExamAnswerView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖 H5 与飞书答题链路的终版异常态、恢复态与回跳态**
- [x] **Step 2: 抽统一用户页壳、状态提示和底部操作区**
- [x] **Step 3: 收口 H5 入口页、逐题试答页与结果页**
- [x] **Step 4: 收口飞书入口页、准入页、正式答题页与结果页**
- [x] **Step 5: 跑前端全量测试、前端构建与后端全量验证**
- [x] **Step 6: 回填文档与状态**

## Chunk 31: 发卡批次页筛选增强与任务中心异常率概览

### Task 31: 补齐发卡批次列表更细筛选，并在任务中心补异常率概览

**Files:**
- Modify: `frontend/src/api/adminSessionSendCard.ts`
- Modify: `frontend/src/views/AdminSendCardBatchListView.vue`
- Modify: `frontend/src/views/AdminTaskCenterView.vue`
- Modify: `frontend/src/views/__tests__/AdminSendCardBatchListView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminTaskCenterView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖发卡批次列表更细筛选与任务中心异常率概览**
- [x] **Step 2: 实现发卡批次列表的错误码/原始错误码/时间范围筛选与 query 同步**
- [x] **Step 3: 在任务中心补齐导入/发卡/导出的异常率概览卡片**
- [x] **Step 4: 跑前端定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填文档与状态**

## Chunk 30: 飞书真实联调手册与任务页筛选增强

### Task 30: 补齐飞书联调文档，并收口导入/导出任务页更细筛选与日志联动

**Files:**
- Create: `doc/飞书真实联调配置与参数获取操作手册.md`
- Modify: `doc/系统设计与开发说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`
- Modify: `frontend/src/api/adminImportJob.ts`
- Modify: `frontend/src/types/adminImportJob.ts`
- Modify: `frontend/src/api/adminExportJob.ts`
- Modify: `frontend/src/types/adminExportJob.ts`
- Modify: `frontend/src/views/AdminImportJobListView.vue`
- Modify: `frontend/src/views/AdminExportJobListView.vue`
- Modify: `frontend/src/views/__tests__/AdminImportJobListView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminExportJobListView.spec.ts`

- [x] **Step 1: 新增飞书真实联调配置与参数获取操作手册**
- [x] **Step 2: 补齐导入任务页时间范围筛选与 query 同步**
- [x] **Step 3: 补齐导出任务页创建人/时间范围筛选与 query 同步**
- [x] **Step 4: 在导入/导出任务页补齐详情与日志联动入口**
- [x] **Step 5: 跑前端全量测试、前端构建与后端全量验证**
- [x] **Step 6: 回填文档与状态**

## Chunk 32: 后台权限系统前端骨架接入

### Task 32: 新增后台登录页、JWT 接入、动态菜单与路由守卫

**Files:**
- Create: `frontend/src/api/adminAuth.ts`
- Create: `frontend/src/api/adminRequest.ts`
- Create: `frontend/src/types/adminAuth.ts`
- Create: `frontend/src/utils/adminAuth.ts`
- Create: `frontend/src/views/AdminLoginView.vue`
- Create: `frontend/src/views/AdminPlaceholderView.vue`
- Create: `frontend/src/views/__tests__/AdminLoginView.spec.ts`

## Chunk 33: 用户侧稳定性与报表来源区分

### Task 33: 补齐 H5 自动重连、正式答题自动暂存与报表 `entryType` 筛选

**Files:**
- Modify: `frontend/src/views/H5TrialView.vue`
- Modify: `frontend/src/views/ExamAnswerView.vue`
- Modify: `frontend/src/views/AdminReportView.vue`
- Modify: `frontend/src/views/__tests__/H5TrialView.spec.ts`
- Modify: `frontend/src/views/__tests__/ExamAnswerView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminReportView.spec.ts`
- Modify: `frontend/src/utils/examSession.ts`
- Modify: `frontend/src/types/exam.ts`
- Modify: `src/main/java/com/zhangbo/exam/admin/dto/ReportQueryDto.java`
- Modify: `src/main/java/com/zhangbo/exam/domain/report/service/ReportServiceImpl.java`
- Modify: `src/test/java/com/zhangbo/exam/domain/report/service/ReportServiceImplTests.java`
- Modify: `src/test/java/com/zhangbo/exam/admin/AdminReportControllerTests.java`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`
- Modify: `doc/提测运行未完成功能及阻塞项清单.md`

- [x] **Step 1: 先写失败测试，覆盖 H5 题目流自动重连、正式答题自动暂存和报表来源筛选透传**
- [x] **Step 2: 实现 H5 题目流首次失败自动重连与恢复提示**
- [x] **Step 3: 实现正式答题最小自动暂存与本地恢复快照同步**
- [x] **Step 4: 为报表后端与前端补齐 `entryType=feishu/h5` 筛选与展示**
- [x] **Step 5: 跑前端全量测试、前端构建、报表定向测试与后端全量验证**
- [x] **Step 6: 回填文档与状态**
- Create: `frontend/src/router/__tests__/adminRouter.spec.ts`
- Modify: `frontend/src/App.vue`
- Modify: `frontend/src/router/index.ts`
- Modify: `frontend/src/api/adminPaper.ts`
- Modify: `frontend/src/api/adminQuestionBank.ts`
- Modify: `frontend/src/api/adminSession.ts`
- Modify: `frontend/src/api/adminReview.ts`
- Modify: `frontend/src/api/adminReport.ts`
- Modify: `frontend/src/api/adminImportJob.ts`
- Modify: `frontend/src/api/adminExportJob.ts`
- Modify: `frontend/src/api/adminSessionSendCard.ts`
- Modify: `frontend/src/__tests__/AppShell.spec.ts`
- Modify: `frontend/src/test/setup.ts`
- Modify: `doc/开发计划-后台权限管理系统.md`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖后台登录、后台路由守卫和菜单树驱动导航**
- [x] **Step 2: 新增后台登录页、token 管理与后台请求头注入**
- [x] **Step 3: 接入当前用户、菜单树、动态路由、菜单树驱动导航与占位页兜底**
- [x] **Step 4: 修复前端构建阻断并执行前端测试、前端构建与后端全量验证**
- [x] **Step 5: 回填权限系统计划、前端运行说明与总进度文档**

## Chunk 33: 核心业务页按钮权限第一批接入

### Task 33: 为任务中心、场次、试卷、题库四页补齐按钮级权限显隐

**Files:**
- Modify: `frontend/src/views/AdminTaskCenterView.vue`
- Modify: `frontend/src/views/AdminSessionDetailView.vue`
- Modify: `frontend/src/views/AdminPaperDetailView.vue`
- Modify: `frontend/src/views/AdminQuestionBankDetailView.vue`
- Modify: `frontend/src/views/__tests__/AdminTaskCenterView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminSessionDetailView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminPaperDetailView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminQuestionBankDetailView.spec.ts`
- Modify: `doc/开发计划-后台权限管理系统.md`
- Modify: `doc/后台权限管理系统设计说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖四页无按钮权限时的关键操作隐藏**
- [x] **Step 2: 复用 `hasAdminPerm` 为任务中心、场次详情、试卷详情、题库详情接入按钮级显隐**
- [x] **Step 3: 跑按钮权限前端定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 4: 回填权限系统计划、设计与总进度文档**

## Chunk 34: 发卡批次巡检链路增强

### Task 34: 补齐失败批次快捷过滤与列表到失败日志联动

**Files:**
- Modify: `frontend/src/views/AdminSendCardBatchListView.vue`
- Modify: `frontend/src/views/AdminSendCardBatchDetailView.vue`
- Modify: `frontend/src/views/__tests__/AdminSendCardBatchListView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminSendCardBatchDetailView.spec.ts`
- Modify: `doc/开发计划-前后端分离与Vue前端模块.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖仅看失败批次、从列表直达失败日志和详情页日志筛选恢复**
- [x] **Step 2: 在发卡批次列表页补齐失败批次快捷过滤、最近错误强化展示和失败日志入口**
- [x] **Step 3: 在发卡批次详情页补齐按路由 query 恢复日志筛选**
- [x] **Step 4: 跑发卡批次定向测试、前端全量测试与前端构建验证**
- [x] **Step 5: 回填计划与总进度文档**

## Chunk 35: 试卷前端完整编辑闭环

### Task 35: 在试卷详情页补齐题目、选项与随机规则编辑能力

**Files:**
- Modify: `frontend/src/api/adminPaper.ts`
- Modify: `frontend/src/types/adminPaper.ts`
- Modify: `frontend/src/views/AdminPaperDetailView.vue`
- Modify: `frontend/src/views/__tests__/AdminPaperDetailView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖试卷详情页保存题目快照、题目选项与随机规则**
- [x] **Step 2: 在试卷详情页补齐题目、选项与随机规则的本地编辑与保存动作**
- [x] **Step 3: 修复全量测试与构建暴露的路由、类型问题**
- [x] **Step 4: 跑试卷前端定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填计划与总进度文档**

## Chunk 36: 分类字典前端闭环

### Task 36: 新增分类字典列表与保存页面，并接入题库入口

**Files:**
- Create: `frontend/src/api/adminCategory.ts`
- Create: `frontend/src/types/adminCategory.ts`
- Create: `frontend/src/views/AdminCategoryListView.vue`
- Modify: `frontend/src/views/AdminQuestionBankListView.vue`
- Modify: `frontend/src/views/__tests__/AdminCategoryListView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminQuestionBankListView.spec.ts`
- Modify: `frontend/src/router/index.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖分类字典列表加载与保存，以及题库列表入口**
- [x] **Step 2: 实现分类字典列表、筛选、新建与编辑能力**
- [x] **Step 3: 在题库列表页补齐“分类字典”跳转入口**
- [x] **Step 4: 跑分类字典定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填计划与总进度文档**

## Chunk 37: 场次接收人 Excel 导入前端闭环

### Task 37: 在场次详情页补齐 Excel 文件上传导入能力

**Files:**
- Modify: `frontend/src/api/adminRequest.ts`
- Modify: `frontend/src/api/adminSession.ts`
- Modify: `frontend/src/views/AdminSessionDetailView.vue`
- Modify: `frontend/src/views/__tests__/AdminSessionDetailView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/提测运行未完成功能及阻塞项清单.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖场次详情页选择 Excel 后触发导入并刷新列表**
- [x] **Step 2: 在后台请求层补齐 `FormData` 上传能力，并在场次 API 中新增 Excel 导入方法**
- [x] **Step 3: 在场次详情页补齐文件选择器、“上传 Excel 导入”按钮与成功回显**
- [x] **Step 4: 跑场次详情定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填计划与总进度文档**

## Chunk 38: 用户侧弱网提示与恢复在线续流/续存

### Task 38: 为 H5 试答与正式答题补齐离线提示、恢复在线提示和自动续流/续存

**Files:**
- Modify: `frontend/src/views/H5TrialView.vue`
- Modify: `frontend/src/views/ExamAnswerView.vue`
- Modify: `frontend/src/views/__tests__/H5TrialView.spec.ts`
- Modify: `frontend/src/views/__tests__/ExamAnswerView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/提测运行未完成功能及阻塞项清单.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖 H5 离线后恢复在线提示与正式答题恢复在线自动续存**
- [x] **Step 2: 为 H5 试答页补齐离线提示、恢复在线提示和恢复在线后的自动续流**
- [x] **Step 3: 为正式答题页补齐离线提示、恢复在线提示和恢复在线后的自动续存**
- [x] **Step 4: 跑用户侧定向测试、前端全量测试与前端构建验证**
- [x] **Step 5: 回填计划与总进度文档**

## Chunk 39: 用户侧弱网提交恢复与离开保护

### Task 39: 为 H5 试答补齐离线提交续传，为正式答题补齐离开保护与手动暂存待同步

**Files:**
- Modify: `frontend/src/views/H5TrialView.vue`
- Modify: `frontend/src/views/ExamAnswerView.vue`
- Modify: `frontend/src/views/__tests__/H5TrialView.spec.ts`
- Modify: `frontend/src/views/__tests__/ExamAnswerView.spec.ts`
- Modify: `doc/前端模块运行说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/提测运行未完成功能及阻塞项清单.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖 H5 离线提交自动续传、正式答题离线手动暂存待同步与离开保护**
- [x] **Step 2: 为 H5 试答页补齐离线提交待恢复、恢复在线自动提交与离线进入下一题待恢复**
- [x] **Step 3: 为正式答题页补齐未同步答案提示、离线手动暂存待同步与 `beforeunload` 离开保护**
- [x] **Step 4: 跑用户侧定向测试、前端全量测试、前端构建与后端全量验证**
- [x] **Step 5: 回填计划与总进度文档**

## Chunk 40: 三类任务页失败筛选与一键处理增强

### Task 40: 为导入任务、导出任务和任务中心补齐失败快捷筛选与当前筛选结果一键处理

**Files:**
- Modify: `frontend/src/views/AdminImportJobListView.vue`
- Modify: `frontend/src/views/AdminExportJobListView.vue`
- Modify: `frontend/src/views/AdminTaskCenterView.vue`
- Modify: `frontend/src/views/__tests__/AdminImportJobListView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminExportJobListView.spec.ts`
- Modify: `frontend/src/views/__tests__/AdminTaskCenterView.spec.ts`
- Modify: `doc/开发计划-前后端分离与Vue前端模块.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/提测运行未完成功能及阻塞项清单.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖导入/导出任务页的失败快捷筛选与当前筛选结果一键处理**
- [x] **Step 2: 在导入任务页补齐“只看失败任务”和“按当前筛选重试失败任务”**
- [x] **Step 3: 在导出任务页补齐“只看失败任务”“按当前筛选取消处理中任务”“按当前筛选重试失败任务”**
- [x] **Step 4: 在任务中心补齐失败筛选页与失败详情页的深链跳转验证**
- [x] **Step 5: 跑任务页定向测试、前端全量测试、前端构建与后端全量验证**

## Chunk 41: 评分列表作答来源筛选增强

### Task 41: 为评分列表补齐 `entry_type=feishu/h5` 的后端字段、前端展示与筛选

**Files:**
- Modify: `src/main/java/com/zhangbo/exam/admin/dto/ReviewQueryDto.java`
- Modify: `src/main/java/com/zhangbo/exam/admin/vo/ReviewListItemVo.java`
- Modify: `src/main/java/com/zhangbo/exam/domain/review/service/ReviewServiceImpl.java`
- Modify: `src/test/java/com/zhangbo/exam/admin/AdminReviewControllerTests.java`
- Modify: `src/test/java/com/zhangbo/exam/domain/review/service/ReviewQueryServiceImplTests.java`
- Modify: `frontend/src/api/adminReview.ts`
- Modify: `frontend/src/types/adminReview.ts`
- Modify: `frontend/src/views/AdminReviewListView.vue`
- Modify: `frontend/src/views/__tests__/AdminReviewListView.spec.ts`
- Modify: `doc/开发计划-前后端分离与Vue前端模块.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/提测运行未完成功能及阻塞项清单.md`
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`

- [x] **Step 1: 先写失败测试，覆盖评分列表来源列与 `entryType` 筛选透传**
- [x] **Step 2: 在后端评分列表查询中补齐 `entryType` 字段与最小过滤能力**
- [x] **Step 3: 在前端评分列表页补齐来源列与来源筛选**
- [x] **Step 4: 跑评分列表定向测试、前端全量测试、前端构建与后端全量验证**

## Chunk 42: 后台登录页与典型列表/详情页版式标准化

### Task 42: 把后台登录页、列表页与详情页进一步统一为更接近 RuoYi 的页面结构

**Files:**
- Modify: `frontend/src/App.vue`
- Modify: `frontend/src/styles/base.css`
- Modify: `frontend/src/views/AdminLoginView.vue`
- Modify: `frontend/src/views/AdminSessionListView.vue`
- Modify: `frontend/src/views/AdminPaperListView.vue`
- Modify: `frontend/src/views/AdminQuestionBankListView.vue`
- Modify: `frontend/src/views/AdminSessionDetailView.vue`
- Modify: `frontend/src/views/AdminPaperDetailView.vue`
- Modify: `frontend/src/views/AdminQuestionBankDetailView.vue`
- Modify: `doc/开发计划-前后端分离与Vue前端模块.md`

- [x] **Step 1: 统一后台登录页为更接近 RuoYi 的双栏登录布局**
- [x] **Step 2: 为后台列表页补齐标准表头、分页信息区和统一工具栏版式**
- [x] **Step 3: 为后台详情页补齐标准摘要卡、操作栏和分组面板版式**
- [x] **Step 4: 跑后台壳与典型页面定向测试、前端全量测试和前端构建验证**
- [x] **Step 5: 回填文档与状态**

## Chunk 43: 剩余详情页与编辑页版式标准化

### Task 43: 把导入任务/导出任务/发卡批次详情页与场次/试卷/题库编辑页统一为更接近 RuoYi 的页面结构

**Files:**
- Modify: `frontend/src/views/AdminImportJobDetailView.vue`
- Modify: `frontend/src/views/AdminExportJobDetailView.vue`
- Modify: `frontend/src/views/AdminSendCardBatchDetailView.vue`
- Modify: `frontend/src/views/AdminSessionEditorView.vue`
- Modify: `frontend/src/views/AdminPaperEditorView.vue`
- Modify: `frontend/src/views/AdminQuestionBankEditorView.vue`
- Modify: `doc/开发计划-前后端分离与Vue前端模块.md`

- [x] **Step 1: 把三个详情页统一为摘要卡 + 标准面板头 + 列表行的后台详情结构**
- [x] **Step 2: 把三个编辑页统一为 `admin-page` + 标准编辑表单 + 操作区结构**
- [x] **Step 3: 跑六个页面定向测试验证模板改造无回归**
- [x] **Step 4: 跑前端全量测试与前端构建验证**
- [x] **Step 5: 回填开发计划**
