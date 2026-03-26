# AnswerQuestions Frontend

## 模块定位

这是当前仓库的独立前端模块，采用前后端分离方案，负责承载 H5 试答与后续用户答题前端页面。

当前技术栈：

- Vue 3
- Vite
- TypeScript
- Vue Router

## 当前已实现

- H5 手填入口页
- SSE 逐题试答页
- H5 结果页

## 启动方式

```bash
npm install
npm run dev
```

默认本地地址：

- `http://localhost:5173`

## 构建方式

```bash
npm run build
```

## 后端代理

开发环境下，`vite.config.ts` 已将 `/app/**` 代理到：

- `http://localhost:8080`

因此本地联调时需要先启动后端服务。
