# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Test Commands

### 后端（Spring Boot + Maven）
```bash
./mvnw spring-boot:run                  # 启动后端，默认 8080
./mvnw -q test                          # 全量测试
./mvnw -q test -Dtest=SessionServiceImplTests  # 单测类（替换类名）
./mvnw -q test -Dtest=SessionServiceImplTests#shouldInsertDraftSessionWhenSavingNewSession  # 单测方法
```

### 前端（Vue 3 + Vite）
```bash
cd frontend && npm run dev              # 启动前端开发服务，默认 5173
cd frontend && npm run test             # Vitest 全量测试（vitest run）
cd frontend && npx vitest run src/views/__tests__/AdminSessionListView.spec.ts  # 单测文件
cd frontend && npm run build            # 构建产物
```

## Architecture Overview

### 后端分层

```
com.zhangbo.exam
├── admin/           # 管理后台入口：controller（REST）、dto（请求）、vo（响应）
├── app/             # 用户端入口：controller、dto、vo、service
├── domain/          # 领域层，按实体分包（session、paper、question、review、report、auth、user 等）
│   └── <entity>/
│       ├── entity/  # MyBatis-Plus 实体
│       ├── mapper/  # MyBatis-Plus Mapper
│       └── service/ # 业务逻辑（接口 + Impl）
├── feishu/          # 飞书 OAuth 与消息卡片推送
└── common/          # 通用：ApiResponse、PageResponse、BizException、ErrorCodeEnum、全局异常处理
```

**关键约定：**
- 所有 API 返回 `ApiResponse<T>`，错误通过 `BizException(ErrorCodeEnum)` 抛出，由 `GlobalExceptionHandler` 统一捕获。
- 管理后台权限通过 `AdminPermissionGuard.requirePerm(authorization, "module:action")` 在 Controller 方法头部显式校验（JWT Token，`Bearer ` 前缀）；超管拥有 `*:*:*` 权限可跳过所有校验。
- 分页统一使用 `PageResponse<T>`；MyBatis-Plus 配置了驼峰映射与自增主键。

### 前端分层

```
frontend/src
├── views/           # 页面组件（Admin* / H5* / Exam* / Feishu*）
├── api/             # 各模块接口封装（fetch + Authorization header）
├── types/           # TypeScript 类型定义，与后端 vo/dto 对应
├── components/      # 复用 UI 组件
├── router/          # Vue Router，公开路由 + 需 auth 的管理路由
└── utils/
    ├── adminAuth.ts # 管理后台 Token 存取与菜单权限状态（reactive + localStorage）
    ├── h5Entry.ts   # H5 入口链接生成
    ├── examSession.ts
    └── sse.ts       # SSE 流式答题
```

**关键约定：**
- 前端通过 Vite dev proxy 将 `/app`、`/admin/*` 等路径转发到 `localhost:8080`，无需跨域配置。
- 管理后台路由在 router guard 中懒加载菜单动态路由（`registerAdminMenuRoutes`），路由守卫依赖 `ensureAdminSession`。
- 前端**无 Pinia / Vuex**，全局状态统一通过 `utils/adminAuth.ts` 中的 `authState` reactive 对象管理。
- 前端**无 Element Plus 运行时组件库**，仅引入了 `@element-plus/icons-vue` 图标库；UI 组件均为项目内自定义。

### 核心业务流

1. **考试场次**：`ExamSession`（管理后台创建→发布→关闭） → 接收人名单（`ExamSessionReceiver`） → 飞书卡片推送（`SessionReceiverSendLog`）
2. **答题链路**：飞书 OAuth（`/feishu/callback`）或 H5 入口 → `ExamGate` 验证 → `AnswerSheet` + `AnswerItem` 写入 → SSE 流式出题（H5 模式）
3. **题库 & 试卷**：`QuestionBank` → 题目导入（Excel，`ImportJob` 异步任务） → `ExamPaper`（固定题/随机规则） → `PaperPublishHistory`
4. **报表导出**：`ReportExportJob` 异步任务 → Excel 文件输出
5. **主观题评分**：`AdminReview` → 评分记录（`SubjectiveScoreRecord`） → 支持重开与生效操作

### 测试模式

- **服务层**：`@ExtendWith(MockitoExtension.class)` + `@InjectMocks` + `@Mock`（Mapper 注入），不依赖 Spring 容器，速度快。
- **控制层**：`@WebMvcTest(XxxController.class)` + `@MockBean` 注入 Service 与 `AdminPermissionGuard`，用 `MockMvc` 做 HTTP 断言；`AdminPermissionGuard` 统一用 `doNothing()` mock 跳过权限。
- **前端**：Vitest + `@vue/test-utils`，测试文件在 `src/views/__tests__/*.spec.ts`，setup 文件为 `src/test/setup.ts`。

## Local Setup

数据库：MySQL，库名 `answer_questions`，默认用户名/密码均为 `zhangbo`（见 `application.yml`）。
初始管理员账号：`admin` / `Admin@123456`，首次启动由 `AdminAuthDataInitializer` 自动写入。
飞书真实联调需替换 `application.yml` 中 `feishu.auth` 下的 `app-id` 和 `app-secret`，详见 `doc/飞书真实联调配置与参数获取操作手册.md`。
