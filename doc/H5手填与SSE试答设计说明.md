# H5 手填入口与 SSE 逐题试答设计说明

## 1. 目标

在现有试卷/场次体系上新增一条无需飞书登录的 H5 答题入口，支持用户在开始前手填姓名和手机号，并以 SSE 流式逐题交互的方式完成试答或正式考试。

## 2. 已确认口径

- 复用现有 `exam_paper / exam_session / answer_sheet / answer_item` 体系。
- 同一场次内，飞书接收人入口与 H5 手填入口可并存。
- H5 手填入口既可用于正式考试，也可用于问卷/试答模式。
- 用户在开始答题前一次性填写并锁定 `姓名 + 手机号`。
- H5 入口限制规则：同一手机号当天不可重复答同一场次。
- 这条限制仅对 H5 手填入口生效，不影响飞书入口。
- H5 试答模式继续遵守当前场次的倒计时、超时交卷、题目随机顺序和选项随机顺序。
- 题目交互方式保持题型原样：
  - 单选/多选/判断使用选项交互
  - 填空/问答使用文本输入
- 用户提交当前题后，系统立即展示 `正确答案 + 解析 + 本题得分`，用户确认后再进入下一题。
- 场次需要两个独立开关：
  - `enable_h5_entry`
  - `enable_sse_trial_mode`

## 3. 方案选择

采用方案 A：在现有答题模型基础上最小扩展 H5 身份链和逐题 SSE 接口。

不采用单独新建一套试答模型的方案，避免重复建设题目、判分、报表和超时逻辑。

## 4. 数据设计

### 4.1 场次扩展

在 `exam_session` 增加：

- `enable_h5_entry`
- `enable_sse_trial_mode`

### 4.2 答卷扩展

在 `answer_sheet` 增加：

- `entry_type`：`feishu/h5`
- `h5_name`
- `h5_mobile`
- `interactive_mode`
- `current_question_index`

其中：

- 飞书入口仍使用 `user_id`
- H5 入口允许 `user_id` 为空，通过 `h5_mobile` 标识当前作答者

## 5. 接口设计

保留现有飞书答题接口不动，新增 H5/SSE 接口：

- `POST /app/h5/session/{sessionCode}/start`
  - 提交 `name/mobile`
  - 校验场次开关和手机号当天限答
  - 创建或恢复 H5 答卷
- `GET /app/h5/session/{sessionCode}/stream?sheetId=...`
  - SSE 流式输出当前题
- `POST /app/h5/answer/submit-current`
  - 提交当前题答案
  - 以 SSE 方式返回本题正确答案、解析、本题得分、是否还有下一题
- `POST /app/h5/answer/confirm-next`
  - 用户确认后推进到下一题
- `GET /app/h5/result/{sessionCode}?sheetId=...`
  - 返回 H5 入口结果页数据

## 6. SSE 事件模型

建议的最小事件集：

- `question_meta`
- `question_chunk`
- `question_option`
- `answer_meta`
- `correct_answer_chunk`
- `analysis_chunk`
- `score_chunk`

SSE 仅负责展示流，写操作仍通过普通 POST 接口完成。

## 7. 风险

- 现有 `answer_sheet` 强绑定飞书用户，需要兼容 H5 身份而不破坏现有链路。
- `session + user` 唯一约束与 H5 手机号当天限答必须共存。
- 报表与后台查询后续需要区分 `entry_type=feishu/h5`。

## 8. 开发顺序

1. 先做后端第一阶段：H5 开关、H5 身份字段、H5 开始答题、手机号当天限答。
2. 再做后端第二阶段：SSE 流式出题、当前题提交反馈、确认下一题、H5 结果页。
3. 后端闭环稳定后，再开始 H5 前端页面开发。
4. 前端采用前后端分离方案，新增独立 Vue 模块，通过代理访问后端 `/app/**` 接口。
