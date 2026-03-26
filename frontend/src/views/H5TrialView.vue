<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import ActionFooter from '../components/ActionFooter.vue'
import AdminAsideCard from '../components/AdminAsideCard.vue'
import FeedbackPanel from '../components/FeedbackPanel.vue'
import QuestionCard from '../components/QuestionCard.vue'
import StatusBanner from '../components/StatusBanner.vue'
import TypewriterPanel from '../components/TypewriterPanel.vue'
import UserFlowShell from '../components/UserFlowShell.vue'
import { useTypingQueue } from '../composables/useTypingQueue'
import {
  TYPEWRITER_STEM_SPEED,
  TYPEWRITER_OPTION_SPEED,
  TYPEWRITER_ANSWER_SPEED,
  TYPEWRITER_ANALYSIS_SPEED,
} from '../constants/typewriter'
import { confirmNext, streamCurrentQuestion, submitCurrentAnswer } from '../api/h5'
import type {
  AnswerMeta,
  InteractiveFeedback,
  InteractiveQuestion,
  QuestionMeta,
  QuestionOption,
  SseEvent,
} from '../types/h5'
import { clearH5EntryCache, readH5EntryCache } from '../utils/h5Entry'

const route = useRoute()
const router = useRouter()

const sessionCode = computed(() => String(route.query.sessionCode ?? ''))
const sheetId = computed(() => Number(route.query.sheetId ?? 0))
const entryCache = ref<{ sessionCode?: string; name?: string; mobile?: string } | null>(null)

const question = ref<InteractiveQuestion | null>(null)
const feedback = ref<InteractiveFeedback | null>(null)
const loadingQuestion = ref(false)
const submitting = ref(false)
const movingNext = ref(false)
const errorMessage = ref('')
const recoveryMessage = ref('')
const networkMessage = ref('')
const countdown = ref(0)
const streamStatus = ref<'idle' | 'connecting' | 'streaming' | 'failed'>('idle')
let timer: number | null = null
let timeoutRedirecting = false
const MAX_STREAM_RETRY = 3
const STREAM_RETRY_DELAY_MS = 1000
const isOffline = ref(typeof navigator !== 'undefined' ? !navigator.onLine : false)
const retryAfterReconnect = ref(false)
const pendingSubmitAfterReconnect = ref(false)
const pendingNextAfterReconnect = ref(false)

const singleValue = ref('')
const multipleValue = ref<string[]>([])
const textValue = ref('')

const streamState = reactive({
  questionText: '',
  answerText: '',
  analysisText: '',
})

const stemDisplay = ref('')
const optionDisplays = ref<string[]>([])
const optionDone = ref<boolean[]>([])
const answerDisplay = ref('')
const analysisDisplay = ref('')
const cursorDone = reactive({ stem: false, answer: false, analysis: false })

const queue = useTypingQueue()

const canSubmit = computed(() => {
  if (!question.value || submitting.value || !!feedback.value || countdown.value === 0) {
    return false
  }
  if (question.value.questionType === 'multiple') {
    return multipleValue.value.length > 0
  }
  if (['single', 'judge'].includes(question.value.questionType)) {
    return !!singleValue.value
  }
  return textValue.value.trim().length > 0
})

const streamStatusMessage = computed(() => {
  if (streamStatus.value === 'connecting') {
    return '正在建立题目流，请稍候。'
  }
  if (streamStatus.value === 'failed') {
    return '题目流已中断，你可以重试当前题或返回入口重新建立会话。'
  }
  if (streamStatus.value === 'streaming') {
    return '题目与解析会像对话一样逐段输出。'
  }
  return ''
})

function resetDraft() {
  singleValue.value = ''
  multipleValue.value = []
  textValue.value = ''
  feedback.value = null
  streamState.questionText = ''
  streamState.answerText = ''
  streamState.analysisText = ''
}

function startCountdown(seconds: number) {
  countdown.value = Math.max(seconds, 0)
  if (timer !== null) {
    window.clearInterval(timer)
  }
  timer = window.setInterval(() => {
    countdown.value = Math.max(countdown.value - 1, 0)
    if (countdown.value === 0 && timer !== null) {
      window.clearInterval(timer)
      timer = null
      void redirectToResult()
    }
  }, 1000)
}

function stopCountdown() {
  if (timer !== null) {
    window.clearInterval(timer)
    timer = null
  }
}

function applyQuestionMeta(data: QuestionMeta) {
  queue.flush()
  stemDisplay.value = ''
  optionDisplays.value = []
  optionDone.value = []
  cursorDone.stem = false
  cursorDone.answer = false
  cursorDone.analysis = false
  question.value = {
    sheetId: data.sheetId,
    paperQuestionId: data.paperQuestionId,
    questionNo: data.questionNo,
    totalQuestionCount: data.totalQuestionCount,
    questionType: data.questionType,
    score: data.score,
    remainingSeconds: data.remainingSeconds,
    stem: '',
    options: [],
  }
  startCountdown(data.remainingSeconds)
}

async function redirectToResult() {
  if (!question.value || timeoutRedirecting) {
    return
  }
  timeoutRedirecting = true
  await router.push({
    name: 'result',
    query: {
      sessionCode: sessionCode.value,
      sheetId: String(question.value.sheetId),
    },
  })
}

async function backToEntry(clear = false) {
  if (clear) {
    clearH5EntryCache()
  }
  await router.push({
    name: 'entry',
    query: {
      sessionCode: entryCache.value?.sessionCode ?? sessionCode.value,
      name: entryCache.value?.name,
      mobile: clear ? '' : entryCache.value?.mobile,
    },
  })
}

async function loadQuestion() {
  if (loadingQuestion.value) {
    return
  }
  let nextSessionCode = sessionCode.value
  let nextSheetId = sheetId.value
  if (!nextSessionCode || !nextSheetId) {
    const cached = readH5EntryCache()
    if (cached?.sessionCode && cached.sheetId) {
      nextSessionCode = cached.sessionCode
      nextSheetId = cached.sheetId
      await router.replace({
        name: 'trial',
        query: {
          sessionCode: cached.sessionCode,
          sheetId: String(cached.sheetId),
        },
      })
    }
  }
  if (!nextSessionCode || !nextSheetId) {
    await router.replace({ name: 'entry' })
    return
  }

  loadingQuestion.value = true
  streamStatus.value = 'connecting'
  errorMessage.value = ''
  recoveryMessage.value = ''
  resetDraft()

  for (let attempt = 0; attempt <= MAX_STREAM_RETRY; attempt += 1) {
    try {
      await streamCurrentQuestion(nextSessionCode, nextSheetId, (event: SseEvent) => {
        if (event.event === 'question_meta') {
          applyQuestionMeta(event.data as QuestionMeta)
          streamStatus.value = 'streaming'
          return
        }
        if (event.event === 'question_chunk') {
          streamState.questionText += String(event.data)
          if (question.value) {
            question.value.stem = streamState.questionText
          }
          return
        }
        if (event.event === 'question_option' && question.value) {
          question.value.options.push(event.data as QuestionOption)
        }
      })
      if (attempt > 0 || retryAfterReconnect.value) {
        errorMessage.value = ''
        recoveryMessage.value = '题目流已自动恢复，你可以继续当前题作答。'
      }
      retryAfterReconnect.value = false
      // 题目流完成，入队打字机任务
      queue.enqueue({
        text: streamState.questionText,
        speedMs: TYPEWRITER_STEM_SPEED,
        onChar: (c) => {
          stemDisplay.value += c
        },
        onDone: () => {
          cursorDone.stem = true
        },
      })
      question.value?.options.forEach((opt, i) => {
        optionDisplays.value.push('')
        optionDone.value.push(false)
        queue.enqueue({
          text: opt.key + '  ' + opt.text,
          speedMs: TYPEWRITER_OPTION_SPEED,
          onChar: (c) => {
            optionDisplays.value[i] += c
          },
          onDone: () => {
            optionDone.value[i] = true
          },
        })
      })
      loadingQuestion.value = false
      return
    } catch (error) {
      if (attempt >= MAX_STREAM_RETRY) {
        streamStatus.value = 'failed'
        errorMessage.value = error instanceof Error ? error.message : '加载题目失败'
        loadingQuestion.value = false
        return
      }
      streamStatus.value = 'connecting'
      errorMessage.value = `题目流已中断，系统正在尝试第 ${attempt + 1} 次自动恢复。`
      resetDraft()
      await new Promise((resolve) => window.setTimeout(resolve, STREAM_RETRY_DELAY_MS * (attempt + 1)))
    }
  }
}

async function handleRetryQuestionStream() {
  recoveryMessage.value = ''
  await loadQuestion()
}

function handleOffline() {
  isOffline.value = true
  networkMessage.value = '当前网络已断开，系统会在网络恢复后继续尝试同步当前题。'
}

function handleOnline() {
  const wasOffline = isOffline.value
  isOffline.value = false
  if (wasOffline) {
    networkMessage.value = ''
    if (!pendingSubmitAfterReconnect.value && !pendingNextAfterReconnect.value) {
      recoveryMessage.value = '网络已恢复，系统会继续保持当前题的同步状态。'
    }
  }
  void (async () => {
    if (pendingSubmitAfterReconnect.value && !submitting.value) {
      pendingSubmitAfterReconnect.value = false
      await handleSubmit()
      return
    }
    if (pendingNextAfterReconnect.value && !movingNext.value && feedback.value) {
      pendingNextAfterReconnect.value = false
      await handleNext()
      return
    }
    if (streamStatus.value === 'failed' && !loadingQuestion.value) {
      retryAfterReconnect.value = true
      await loadQuestion()
    }
  })()
}

function buildUserAnswer() {
  if (!question.value) {
    return []
  }
  if (question.value.questionType === 'multiple') {
    return multipleValue.value
  }
  if (['single', 'judge'].includes(question.value.questionType)) {
    return singleValue.value ? [singleValue.value] : []
  }
  return textValue.value.trim() ? [textValue.value.trim()] : []
}

async function handleSubmit() {
  if (isOffline.value) {
    pendingSubmitAfterReconnect.value = true
    errorMessage.value = ''
    recoveryMessage.value = '当前网络不可用，恢复后将自动继续提交本题。'
    return
  }
  if (!question.value) {
    return
  }
  submitting.value = true
  errorMessage.value = ''
  feedback.value = null
  streamState.answerText = ''
  streamState.analysisText = ''
  try {
    const nextFeedback: InteractiveFeedback = {
      sheetId: question.value.sheetId,
      paperQuestionId: question.value.paperQuestionId,
      correctAnswers: [],
      analysis: '',
      score: 0,
      hasNextQuestion: false,
      manualReviewRequired: false,
    }
    await submitCurrentAnswer(
      {
        sessionCode: sessionCode.value,
        sheetId: question.value.sheetId,
        paperQuestionId: question.value.paperQuestionId,
        questionType: question.value.questionType,
        userAnswer: buildUserAnswer(),
      },
      (event: SseEvent) => {
        if (event.event === 'answer_meta') {
          const meta = event.data as AnswerMeta
          nextFeedback.sheetId = meta.sheetId
          nextFeedback.paperQuestionId = meta.paperQuestionId
          nextFeedback.hasNextQuestion = meta.hasNextQuestion
          nextFeedback.manualReviewRequired = meta.manualReviewRequired
          return
        }
        if (event.event === 'correct_answer_chunk') {
          nextFeedback.correctAnswers.push(String(event.data))
          streamState.answerText = nextFeedback.correctAnswers.join(' / ')
          return
        }
        if (event.event === 'analysis_chunk') {
          streamState.analysisText += String(event.data)
          nextFeedback.analysis = streamState.analysisText
          return
        }
        if (event.event === 'score_chunk') {
          nextFeedback.score = Number(event.data)
        }
      },
    )
    feedback.value = nextFeedback
    // 提交反馈完成，入队答案和解析打字机任务
    answerDisplay.value = ''
    analysisDisplay.value = ''
    cursorDone.answer = false
    cursorDone.analysis = false
    queue.enqueue({
      text: streamState.answerText,
      speedMs: TYPEWRITER_ANSWER_SPEED,
      onChar: (c) => {
        answerDisplay.value += c
      },
      onDone: () => {
        cursorDone.answer = true
      },
    })
    queue.enqueue({
      text: streamState.analysisText,
      speedMs: TYPEWRITER_ANALYSIS_SPEED,
      onChar: (c) => {
        analysisDisplay.value += c
      },
      onDone: () => {
        cursorDone.analysis = true
      },
    })
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '提交答案失败'
  } finally {
    submitting.value = false
  }
}

async function handleNext() {
  if (isOffline.value) {
    pendingNextAfterReconnect.value = true
    errorMessage.value = ''
    recoveryMessage.value = '当前网络不可用，恢复后将自动继续进入下一题。'
    return
  }
  if (!question.value) {
    return
  }
  movingNext.value = true
  errorMessage.value = ''
  try {
    const data = await confirmNext({
      sessionCode: sessionCode.value,
      sheetId: question.value.sheetId,
    })
    if (data.finished || !data.hasNextQuestion) {
      stopCountdown()
      await router.push({
        name: 'result',
        query: {
          sessionCode: sessionCode.value,
          sheetId: String(question.value.sheetId),
        },
      })
      return
    }
    await loadQuestion()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '进入下一题失败，请重试'
  } finally {
    movingNext.value = false
  }
}

const countdownText = computed(() => {
  const minutes = Math.floor(countdown.value / 60)
  const seconds = countdown.value % 60
  return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`
})

onMounted(async () => {
  const cached = readH5EntryCache()
  entryCache.value = cached
    ? { sessionCode: cached.sessionCode, name: cached.name, mobile: cached.mobile }
    : null
  window.addEventListener('offline', handleOffline)
  window.addEventListener('online', handleOnline)
  await loadQuestion()
})

onBeforeUnmount(() => {
  queue.flush()
  stopCountdown()
  window.removeEventListener('offline', handleOffline)
  window.removeEventListener('online', handleOnline)
})
</script>

<template>
  <UserFlowShell
    eyebrow="SSE 逐题试答"
    :title="entryCache?.name || '匿名答题者'"
    :subtitle="question ? `第 ${question.questionNo} / ${question.totalQuestionCount} 题 · ${question.questionType}` : '正在准备当前题目'"
    :timer-text="`剩余 ${countdownText}`"
    :identity-title="entryCache?.mobile || '未记录手机号'"
    identity-subtitle="H5 手填入口"
  >
    <section class="trial-view__layout">
      <div class="trial-view__main">
        <StatusBanner
          v-if="networkMessage"
          tone="warning"
          title="网络波动"
          :message="networkMessage"
        />

        <StatusBanner
          v-if="streamStatusMessage"
          :tone="streamStatus === 'failed' ? 'error' : 'info'"
          title="流式状态"
          :message="streamStatusMessage"
        />

        <StatusBanner
          v-if="countdown === 0"
          tone="warning"
          title="作答超时"
          message="当前场次已超时，系统正在为你结束本次作答。"
        />

        <StatusBanner
          v-if="errorMessage"
          tone="error"
          title="操作失败"
          :message="errorMessage"
        />
        <StatusBanner
          v-if="recoveryMessage"
          tone="success"
          title="已自动恢复"
          :message="recoveryMessage"
        />

        <TypewriterPanel label="题目" :text="stemDisplay" tone="question" :done="cursorDone.stem" />

        <QuestionCard
          :question="question"
          :single-value="singleValue"
          :multiple-value="multipleValue"
          :text-value="textValue"
          :option-displays="optionDisplays"
          @update:single-value="singleValue = $event"
          @update:multiple-value="multipleValue = $event"
          @update:text-value="textValue = $event"
        />

        <ActionFooter>
          <button
            data-testid="submit-current-answer"
            class="trial-view__primary"
            :disabled="!canSubmit"
            @click="handleSubmit"
          >
            {{ submitting ? '正在提交...' : '提交本题' }}
          </button>
          <button
            data-testid="confirm-next-question"
            class="trial-view__secondary"
            :disabled="!feedback || movingNext"
            @click="handleNext"
          >
            {{ movingNext ? '切换中...' : '确认进入下一题' }}
          </button>
          <button class="trial-view__ghost" type="button" @click="backToEntry(false)">
            返回入口
          </button>
          <button
            v-if="streamStatus === 'failed'"
            data-testid="retry-question-stream"
            class="trial-view__ghost"
            type="button"
            @click="handleRetryQuestionStream"
          >
            重试当前题
          </button>
        </ActionFooter>

        <TypewriterPanel label="正确答案" :text="answerDisplay" tone="answer" :done="cursorDone.answer" />
        <TypewriterPanel label="解析" :text="analysisDisplay" tone="answer" :done="cursorDone.analysis" />

        <FeedbackPanel :feedback="feedback" />

        <StatusBanner
          v-if="loadingQuestion"
          tone="info"
          title="正在建立题目流"
          message="请稍候，系统正在同步当前题的题干、选项和倒计时。"
        />

        <ActionFooter v-if="feedback">
          <button class="trial-view__secondary" type="button" @click="redirectToResult">
            查看当前结果
          </button>
          <button class="trial-view__ghost" type="button" @click="backToEntry(true)">
            退出并重新开始
          </button>
        </ActionFooter>
      </div>

      <aside class="trial-view__aside">
        <AdminAsideCard
          title="试答说明"
          description="当前页面会按题逐步输出内容，你确认当前题后才会进入下一题。"
          :items="[
            '支持单选、多选、判断、填空和问答题。',
            '网络恢复后会自动继续当前题同步。',
            '提交后会即时显示正确答案、解析和本题得分。'
          ]"
        />
        <AdminAsideCard title="当前摘要">
          <dl class="trial-view__aside-metrics">
            <div>
              <dt>当前题号</dt>
              <dd>{{ question ? `${question.questionNo}/${question.totalQuestionCount}` : '待加载' }}</dd>
            </div>
            <div>
              <dt>题型</dt>
              <dd>{{ question?.questionType || '待加载' }}</dd>
            </div>
            <div>
              <dt>反馈状态</dt>
              <dd>{{ feedback ? '已生成反馈' : '待提交本题' }}</dd>
            </div>
          </dl>
        </AdminAsideCard>
      </aside>
    </section>
  </UserFlowShell>
</template>

<style scoped>
.trial-view__layout {
  width: min(100%, 72rem);
  display: grid;
  grid-template-columns: minmax(0, 2.1fr) minmax(16rem, 1fr);
  gap: 1rem;
  align-items: start;
}

.trial-view__main,
.trial-view__aside {
  display: grid;
  gap: 1rem;
}

.trial-view__aside-metrics {
  display: grid;
  gap: 0.75rem;
  margin: 0;
}

.trial-view__aside-metrics div {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.trial-view__aside-metrics dt {
  color: #909399;
}

.trial-view__aside-metrics dd {
  margin: 0;
  color: #303133;
  font-weight: 600;
}

.trial-view__primary,
.trial-view__secondary,
.trial-view__ghost {
  border-radius: 4px;
  padding: 0.85rem 1rem;
  font: inherit;
  font-weight: 600;
}

.trial-view__primary {
  border: 1px solid #409eff;
  color: #fff;
  background: #409eff;
}

.trial-view__secondary {
  border: 1px solid #dcdfe6;
  color: #606266;
  background: #fff;
}

.trial-view__ghost {
  border: 1px solid #dcdfe6;
  color: #606266;
  background: #fff;
}

.trial-view__primary:disabled,
.trial-view__secondary:disabled {
  opacity: 0.55;
}

@media (max-width: 960px) {
  .trial-view__layout {
    grid-template-columns: 1fr;
  }
}
</style>
