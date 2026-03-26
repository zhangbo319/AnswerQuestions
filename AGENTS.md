# Repository Guidelines

## Project Structure & Module Organization
- `src/main/java/`：Spring Boot 后端业务代码，按 `admin`、`app`、`domain`、`common` 分层组织。
- `src/test/java/`：后端测试，通常与业务包路径对应，优先补服务层与控制器测试。
- `frontend/`：Vue 3 + Vite 前端模块，`src/views/` 放页面，`src/api/` 放接口封装，`src/types/` 放类型定义，`src/components/` 放复用组件。
- `doc/`：设计文档、开发计划、数据库文档；涉及改动时同步回填。
- `sql/` 与 `schema.sql`：数据库初始化与表结构脚本。

## Build, Test, and Development Commands
- `./mvnw -q test`：执行后端全量测试。
- `./mvnw spring-boot:run`：本地启动后端服务，默认 `8080`。
- `cd frontend && npm run test`：执行前端 Vitest 测试。
- `cd frontend && npm run build`：构建前端产物。
- `cd frontend && npm run dev`：本地启动前端开发服务，默认 `5173`。

## Coding Style & Naming Conventions
- Java 使用 4 空格缩进，类名使用 `PascalCase`，方法和字段使用 `camelCase`。
- Vue 组件文件使用 `PascalCase`，页面组件统一放在 `frontend/src/views/`。
- 文档、计划、说明类文件统一使用中文命名，例如 `开发计划-xxx.md`。
- 优先遵循现有分层和文件边界，不做无关重构。

## Testing Guidelines
- 后端测试基于 JUnit 5 与 Spring Boot Test，测试类命名采用 `*Tests.java`。
- 前端测试基于 Vitest，页面测试放在 `frontend/src/views/__tests__/`，文件名采用 `*.spec.ts`。
- 新功能或缺陷修复优先走“先写失败测试，再补实现”的方式。
- 宣称完成前至少运行相关定向测试；涉及公共能力变更时补跑全量测试。

## Commit & Pull Request Guidelines
- 提交信息建议用中文短句，聚焦单一主题，例如：`修复题库导入中文模板解析`。
- PR 需说明改动目标、影响范围、验证命令和结果；前端样式改动建议附截图。
- 若涉及接口、数据库或配置变更，需同步更新 `doc/` 中对应设计文档与开发计划。

## Security & Configuration Tips
- 本地环境默认使用 MySQL，敏感配置优先放环境变量或本地配置文件，不写死到仓库。
- 飞书真实联调暂未默认启用，相关接入说明见 `doc/飞书真实联调配置与参数获取操作手册.md`。
- 管理后台默认账号用于本地验证，提测或部署前请重置密码并检查权限配置。
