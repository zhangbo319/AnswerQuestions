# H5 手填入口与 SSE 逐题试答 Implementation Plan

> **For agentic workers:** REQUIRED: Use superpowers:subagent-driven-development (if subagents available) or superpowers:executing-plans to implement this plan. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 在现有试卷/场次体系上新增 H5 手填入口和 SSE 逐题试答后端闭环，并为后续 H5 前端开发提供稳定接口。

**Architecture:** 保持飞书正式答题链路不变，新增 H5 身份链与逐题交互接口；复用现有场次、题目、答卷和判分逻辑，仅在 `exam_session` 与 `answer_sheet` 做最小扩展。

**Tech Stack:** Spring Boot、MyBatis-Plus、MySQL、JUnit 5、MockMvc、SSE

---

## Chunk 1: 文档与模型扩展

### Task 1: 补设计与统一计划

**Files:**
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`
- Modify: `doc/系统设计与开发说明.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Create: `doc/H5手填与SSE试答设计说明.md`
- Create: `doc/H5手填与SSE试答实施计划.md`

- [x] 记录 H5 手填入口与 SSE 逐题试答的业务口径
- [x] 回填统一开发计划和模块进度

### Task 2: 扩展数据模型

**Files:**
- Modify: `schema.sql`
- Modify: `src/main/java/com/zhangbo/exam/domain/session/entity/ExamSessionEntity.java`
- Modify: `src/main/java/com/zhangbo/exam/domain/answer/entity/AnswerSheetEntity.java`

- [x] **Step 1: 先写失败测试**
- [x] **Step 2: 扩展 `exam_session` 增加 H5 与 SSE 开关字段**
- [x] **Step 3: 扩展 `answer_sheet` 增加 H5 身份与交互字段**
- [x] **Step 4: 跑定向测试确认通过**

## Chunk 2: H5 手填准入与开始答题

### Task 3: H5 开始答题接口

**Files:**
- Create: `src/main/java/com/zhangbo/exam/app/dto/H5StartAnswerDto.java`
- Create: `src/main/java/com/zhangbo/exam/app/vo/H5StartAnswerVo.java`
- Modify: `src/main/java/com/zhangbo/exam/app/controller/AppAnswerController.java`
- Modify: `src/main/java/com/zhangbo/exam/app/service/AnswerService.java`
- Modify: `src/main/java/com/zhangbo/exam/app/service/AnswerServiceImpl.java`
- Test: `src/test/java/com/zhangbo/exam/app/service/AnswerServiceImplTests.java`
- Test: `src/test/java/com/zhangbo/exam/app/AppAnswerControllerTests.java`

- [x] **Step 1: 写失败测试**
- [x] **Step 2: 新增 `POST /app/h5/session/{sessionCode}/start`**
- [x] **Step 3: 校验 `enable_h5_entry`**
- [x] **Step 4: 校验姓名/手机号必填**
- [x] **Step 5: 创建 H5 答卷并锁定 `name/mobile`**
- [x] **Step 6: 跑定向测试确认通过**

### Task 4: H5 手机号当天限答

**Files:**
- Modify: `src/main/java/com/zhangbo/exam/app/service/AnswerServiceImpl.java`
- Modify: `src/main/java/com/zhangbo/exam/common/enums/ErrorCodeEnum.java`
- Test: `src/test/java/com/zhangbo/exam/app/service/AnswerServiceImplTests.java`

- [x] **Step 1: 写失败测试**
- [x] **Step 2: 新增 H5 当天重复作答校验**
- [x] **Step 3: 只对 `entry_type=h5` 生效**
- [x] **Step 4: 跑定向测试确认通过**

## Chunk 3: SSE 逐题试答

### Task 5: 流式出题接口

**Files:**
- Create: `src/main/java/com/zhangbo/exam/app/vo/H5InteractiveQuestionVo.java`
- Modify: `src/main/java/com/zhangbo/exam/app/controller/AppAnswerController.java`
- Modify: `src/main/java/com/zhangbo/exam/app/service/AnswerService.java`
- Modify: `src/main/java/com/zhangbo/exam/app/service/AnswerServiceImpl.java`
- Test: `src/test/java/com/zhangbo/exam/app/AppAnswerControllerTests.java`
- Test: `src/test/java/com/zhangbo/exam/app/service/AnswerServiceImplTests.java`

- [x] **Step 1: 写失败测试**
- [x] **Step 2: 新增 SSE 当前题流式接口**
- [x] **Step 3: 接入当前题序号与随机顺序快照**
- [x] **Step 4: 跑定向测试确认通过**

### Task 6: 当前题提交反馈与下一题推进

**Files:**
- Create: `src/main/java/com/zhangbo/exam/app/dto/H5SubmitCurrentAnswerDto.java`
- Create: `src/main/java/com/zhangbo/exam/app/dto/H5ConfirmNextDto.java`
- Create: `src/main/java/com/zhangbo/exam/app/vo/H5SubmitCurrentAnswerVo.java`
- Modify: `src/main/java/com/zhangbo/exam/app/controller/AppAnswerController.java`
- Modify: `src/main/java/com/zhangbo/exam/app/service/AnswerService.java`
- Modify: `src/main/java/com/zhangbo/exam/app/service/AnswerServiceImpl.java`
- Test: `src/test/java/com/zhangbo/exam/app/service/AnswerServiceImplTests.java`
- Test: `src/test/java/com/zhangbo/exam/app/AppAnswerControllerTests.java`

- [x] **Step 1: 写失败测试**
- [x] **Step 2: 提交当前题并立即返回正确答案/解析/本题得分**
- [x] **Step 3: 新增确认下一题推进接口**
- [x] **Step 4: 跑定向测试确认通过**

## Chunk 4: H5 结果页与收口

### Task 7: H5 结果页

**Files:**
- Create: `src/main/java/com/zhangbo/exam/app/vo/H5AnswerResultVo.java`
- Modify: `src/main/java/com/zhangbo/exam/app/controller/AppAnswerController.java`
- Modify: `src/main/java/com/zhangbo/exam/app/service/AnswerService.java`
- Modify: `src/main/java/com/zhangbo/exam/app/service/AnswerServiceImpl.java`
- Test: `src/test/java/com/zhangbo/exam/app/service/AnswerServiceImplTests.java`
- Test: `src/test/java/com/zhangbo/exam/app/AppAnswerControllerTests.java`

- [x] **Step 1: 写失败测试**
- [x] **Step 2: 新增 H5 结果页接口**
- [x] **Step 3: 跑定向测试确认通过**

### Task 8: 全量验证与文档回填

**Files:**
- Modify: `doc/开发计划-需求落档与第三阶段细化.md`
- Modify: `doc/按模块拆分的开发进度表.md`
- Modify: `doc/系统设计与开发说明.md`

- [x] **Step 1: 跑 fresh 全量测试**
  Run: `./mvnw -q test`
  Expected: PASS
- [x] **Step 2: 回填文档中的改动与校验结果**
- [x] **Step 3: 将本轮相关文件加入 Git 暂存区**

## Chunk 5: 前后端分离 Vue 模块

### Task 9: 新增独立前端模块

**Files:**
- Create: `frontend/`
- Modify: `doc/H5手填与SSE试答设计说明.md`
- Modify: `doc/H5手填与SSE试答实施计划.md`

- [x] **Step 1: 切换为前后端分离方案**
- [x] **Step 2: 新增 Vue 前端模块并对接现有 H5/SSE 接口**
- [x] **Step 3: 执行前端构建验证**
- [x] **Step 4: 执行后端全量测试并回填文档**

## Chunk 6: H5 前端可恢复与异常态收口

### Task 10: 补齐 H5 前端恢复态与测试基础设施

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

- [x] **Step 1: 建立 Vitest + Vue Test Utils 最小测试基础设施**
- [x] **Step 2: 先写失败测试覆盖继续试答、超时跳结果页、结果页缓存恢复**
- [x] **Step 3: 实现本地缓存工具与页面恢复逻辑**
- [x] **Step 4: 执行前端测试、前端构建和后端全量验证**
