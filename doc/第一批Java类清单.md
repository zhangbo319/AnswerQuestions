# 第一批 Java 类清单

## 1. 目标

本清单用于指导 Spring Boot 项目初始化后的第一批类创建顺序，优先覆盖基础工程、飞书登录身份闭环和第三阶段答题主链路。

## 2. 基础公共层

### 2.1 启动类

- `com.xxx.exam.ExamApplication`
  - Spring Boot 启动入口

### 2.2 统一返回

- `com.xxx.exam.common.api.ApiResponse<T>`
  - 统一接口返回结构
- `com.xxx.exam.common.api.PageResponse<T>`
  - 分页返回结构

### 2.3 异常处理

- `com.xxx.exam.common.exception.BizException`
  - 业务异常
- `com.xxx.exam.common.handler.GlobalExceptionHandler`
  - 全局异常捕获与统一返回

### 2.4 枚举与常量

- `com.xxx.exam.common.enums.ErrorCodeEnum`
- `com.xxx.exam.common.enums.QuestionTypeEnum`
- `com.xxx.exam.common.enums.PaperModeEnum`
- `com.xxx.exam.common.enums.SessionStatusEnum`
- `com.xxx.exam.common.enums.SheetStatusEnum`
- `com.xxx.exam.common.enums.SubmitTypeEnum`
- `com.xxx.exam.common.enums.ReceiveStatusEnum`
- `com.xxx.exam.common.constant.FeishuConstants`

## 3. 数据实体层

### 3.1 用户与字典

- `FeishuUserEntity`
- `DictCategoryEntity`

### 3.2 场次与答卷

- `ExamSessionEntity`
- `ExamSessionReceiverEntity`
- `ExamPaperEntity`
- `ExamPaperQuestionEntity`
- `ExamPaperQuestionOptionEntity`
- `AnswerSheetEntity`
- `AnswerItemEntity`
- `AnswerAccessLogEntity`

## 4. Mapper 层

- `FeishuUserMapper`
- `DictCategoryMapper`
- `ExamSessionMapper`
- `ExamSessionReceiverMapper`
- `ExamPaperMapper`
- `ExamPaperQuestionMapper`
- `ExamPaperQuestionOptionMapper`
- `AnswerSheetMapper`
- `AnswerItemMapper`
- `AnswerAccessLogMapper`

## 5. Service 层

### 5.1 飞书登录

- `FeishuUserClient`
  - 封装飞书 OAuth 与用户信息获取
- `FeishuAuthService`
- `FeishuAuthServiceImpl`
  - 生成登录地址
  - 处理 OAuth 回调
  - 同步飞书用户信息
  - 建立系统登录态

### 5.2 分类字典

- `CategoryService`
- `CategoryServiceImpl`
  - 分类字典查询、保存、状态控制

### 5.3 答题主链路

- `AnswerService`
- `AnswerServiceImpl`
  - `start`
  - `current`
  - `save`
  - `submit`
  - 客观题自动判分

## 6. Controller 层

### 6.1 管理后台

- `AdminCategoryController`
  - `POST /admin/category/list`
  - `POST /admin/category/save`

### 6.2 答题前端

- `AppAnswerController`
  - `POST /app/session/{sessionCode}/start`
  - `GET /app/sheet/current/{sessionCode}`
  - `POST /app/answer/save`
  - `POST /app/answer/submit`

### 6.3 飞书接口

- `FeishuAuthController`
  - `GET /app/auth/feishu/login-url`
  - `GET /app/auth/feishu/callback`
  - `GET /app/session/{sessionCode}/access-check`

## 7. DTO 与 VO

### 7.1 管理后台 DTO/VO

- `CategoryQueryDto`
- `CategorySaveDto`
- `CategoryListItemVo`

### 7.2 答题前端 DTO/VO

- `AnswerSaveDto`
- `AnswerSubmitDto`
- `StartExamVo`
- `CurrentSheetVo`
- `AnswerSubmitResultVo`
- `AccessCheckVo`

### 7.3 飞书 VO

- `FeishuLoginUrlVo`

## 8. 建类顺序建议

建议按以下顺序创建：

1. `ExamApplication`
2. `ApiResponse`、`PageResponse`
3. `BizException`、`GlobalExceptionHandler`
4. `ErrorCodeEnum` 与核心状态枚举
5. `FeishuUserEntity`、`DictCategoryEntity`
6. `FeishuUserMapper`、`DictCategoryMapper`
7. `AdminCategoryController`、`CategoryService`
8. `FeishuAuthController`、`FeishuUserClient`、`FeishuAuthService`
9. `ExamSessionEntity`、`ExamSessionReceiverEntity`
10. `AnswerSheetEntity`、`AnswerItemEntity`、`AnswerAccessLogEntity`
11. `AnswerService`、`AppAnswerController`

## 9. 第一批完成标准

满足以下条件即可视为第一批 Java 类准备完成：

1. 基础工程能启动
2. 分类字典接口可调用
3. 飞书登录地址可生成
4. 飞书回调后能完成用户同步
5. 接收人资格可校验
6. 答题主链路接口的 Controller、DTO、VO、Service、Entity、Mapper 均已建好骨架
