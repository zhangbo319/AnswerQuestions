<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import ActionFooter from '../components/ActionFooter.vue'
import AdminAsideCard from '../components/AdminAsideCard.vue'
import ExamQuestionBlock from '../components/ExamQuestionBlock.vue'
import ExamQuestionNavigator from '../components/ExamQuestionNavigator.vue'
import StatusBanner from '../components/StatusBanner.vue'
import UserFlowShell from '../components/UserFlowShell.vue'
import { getCurrentSheet, saveAnswer, submitExam } from '../api/exam'
import type { CurrentSheetData, QuestionItem, StartExamData } from '../types/exam'
import {
  clearExamSessionCache,
  readExamSessionCache,
  toExamCache,
  writeExamSessionCache,
} from '../utils/examSession'

const route = useRoute()
const router = useRouter()

const sessionCode = computed(() => String(route.query.sessionCode ?? ''))
const sheetId = computed(() => Number(route.query.sheetId ?? 0))
const examData = ref<StartExamData | CurrentSheetData | null>(null)
const loading = ref(false)
const saving = ref(false)
const submitting = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const networkMessage = ref('')
const recoveryMessage = ref('')
const currentIndex = ref(0)
const countdownSeconds = ref(0)
let timer: number | null = null
let autoSaveTimer: number | null = null
let timeoutHandling = false
let lastAutoSaveAt = 0
let answerVersion = 0
let lastSavedVersion = 0
let pendingAutoSave = false
const isOffline = ref(typeof navigator !== 'undefined' ? !navigator.onLine : false)

const AUTO_SAVE_DELAY_MS = 1000
const AUTO_SAVE_MIN_INTERVAL_MS = 5000

const answerState = reactive<Record<number, string[]>>({})
const hasUnsyncedChanges = computed(() => answerVersion > lastSavedVersion)

const currentQuestion = computed<QuestionItem | null>(() => {
  const questions = examData.value?.questions ?? []
  return questions[currentIndex.value] ?? null
})

function extractExamData(input: unknown): StartExamData | CurrentSheetData | undefined {
  if (!input || typeof input !== 'object') {
    return undefined
  }
  const candidate = input as Record<string, unknown>
  if (typeof candidate.sheetId === 'number' && Array.isArray(candidate.questions)) {
    return candidate as unknown as StartExamData | CurrentSheetData
  }
  const nestedKeys = ['examData', 'state', 'userState', 'current', 'back', 'forward']
  for (const key of nestedKeys) {
    const next = extractExamData(candidate[key])
    if (next) {
      return next
    }
  }
  return undefined
}

function syncAnswerState() {
  Object.keys(answerState).forEach((key) => delete answerState[Number(key)])
  for (const question of examData.value?.questions ?? []) {
    answerState[question.paperQuestionId] = [...(question.userAnswer ?? [])]
  }
}

function applyExamData(data: StartExamData | CurrentSheetData) {
  examData.value = data
  syncAnswerState()
  const cached = readExamSessionCache()
  if (cached?.sheetId === data.sheetId) {
    currentIndex.value = Math.min(cached.currentIndex ?? 0, Math.max((data.questions?.length ?? 1) - 1, 0))
    Object.entries(cached.answers ?? {}).forEach(([key, value]) => {
      answerState[Number(key)] = [...value]
    })
  }
  persistExamCache()
  startCountdown(data)
}

function parseDateTime(value: string | undefined) {
  if (!value) {
    return Number.NaN
  }
  return new Date(value.replace(' ', 'T')).getTime()
}

function stopCountdown() {
  if (timer !== null) {
    window.clearInterval(timer)
    timer = null
  }
}

function stopAutoSave() {
  if (autoSaveTimer !== null) {
    window.clearTimeout(autoSaveTimer)
    autoSaveTimer = null
  }
}

function persistExamCache() {
  if (!examData.value || !sessionCode.value) {
    return
  }
  const answerSnapshot = Object.fromEntries(
    Object.entries(answerState).map(([key, value]) => [Number(key), [...value]]),
  ) as Record<number, string[]>
  writeExamSessionCache(
    toExamCache(sessionCode.value, examData.value, undefined, currentIndex.value, answerSnapshot),
  )
}

function buildAnswersPayload() {
  return (examData.value?.questions ?? []).map((question) => ({
    paperQuestionId: question.paperQuestionId,
    questionType: question.questionType,
    userAnswer: answerState[question.paperQuestionId] ?? [],
  }))
}

async function handleTimeoutSubmit() {
  if (!examData.value || timeoutHandling) {
    return
  }
  timeoutHandling = true
  stopCountdown()
  errorMessage.value = ''
  try {
    await submitExam({
      sheetId: examData.value.sheetId,
      submitType: 'timeout',
    })
    clearExamSessionCache()
    await router.push({
      name: 'exam-result',
      query: { sessionCode: sessionCode.value },
    })
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '超时交卷失败'
  } finally {
    timeoutHandling = false
  }
}

function startCountdown(data: StartExamData | CurrentSheetData) {
  stopCountdown()
  const deadline = parseDateTime(data.deadlineTime)
  const now = 'nowTime' in data ? parseDateTime(data.nowTime) : Date.now()
  if (Number.isNaN(deadline) || Number.isNaN(now)) {
    countdownSeconds.value = 0
    return
  }
  countdownSeconds.value = Math.max(Math.floor((deadline - now) / 1000), 0)
  if (countdownSeconds.value === 0) {
    void handleTimeoutSubmit()
    return
  }
  timer = window.setInterval(() => {
    countdownSeconds.value = Math.max(countdownSeconds.value - 1, 0)
    if (countdownSeconds.value === 0) {
      void handleTimeoutSubmit()
    }
  }, 1000)
}

async function loadExamData() {
  const stateData =
    extractExamData(window.history.state) ??
    extractExamData((router.options.history as unknown as { state?: unknown }).state)
  if (stateData?.sheetId) {
    applyExamData(stateData)
    return
  }

  let nextSessionCode = sessionCode.value
  if (!nextSessionCode || !sheetId.value) {
    const cached = readExamSessionCache()
    if (cached?.sessionCode && cached.sheetId) {
      nextSessionCode = cached.sessionCode
      await router.replace({
        name: 'exam-answer',
        query: {
          sessionCode: cached.sessionCode,
          sheetId: String(cached.sheetId),
        },
      })
    }
  }

  if (!nextSessionCode) {
    await router.replace({ name: 'feishu-entry' })
    return
  }

  loading.value = true
  errorMessage.value = ''
  try {
    const data = await getCurrentSheet(nextSessionCode)
    applyExamData(data)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载答题数据失败'
  } finally {
    loading.value = false
  }
}

function getAnswerValue(question: QuestionItem | null) {
  if (!question) {
    return []
  }
  return answerState[question.paperQuestionId] ?? []
}

function updateSingle(value: string) {
  if (!currentQuestion.value) {
    return
  }
  answerState[currentQuestion.value.paperQuestionId] = value ? [value] : []
  answerVersion += 1
  persistExamCache()
  scheduleAutoSave()
}

function updateMultiple(values: string[]) {
  if (!currentQuestion.value) {
    return
  }
  answerState[currentQuestion.value.paperQuestionId] = values
  answerVersion += 1
  persistExamCache()
  scheduleAutoSave()
}

function updateText(value: string) {
  if (!currentQuestion.value) {
    return
  }
  answerState[currentQuestion.value.paperQuestionId] = value.trim() ? [value] : []
  answerVersion += 1
  persistExamCache()
  scheduleAutoSave()
}

async function performSave(mode: 'manual' | 'auto') {
  if (!examData.value || countdownSeconds.value === 0) {
    return
  }
  if (saving.value) {
    pendingAutoSave = true
    return
  }
  saving.value = true
  if (mode === 'manual') {
    successMessage.value = ''
  }
  errorMessage.value = ''
  const saveVersion = answerVersion
  let saved = false
  try {
    await saveAnswer({
      sheetId: examData.value.sheetId,
      answers: buildAnswersPayload(),
    })
    lastSavedVersion = Math.max(lastSavedVersion, saveVersion)
    if (mode === 'auto') {
      lastAutoSaveAt = Date.now()
    }
    successMessage.value = mode === 'manual' ? '已暂存当前答题内容' : '自动暂存成功'
    saved = true
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '暂存失败'
  } finally {
    saving.value = false
    if (saved && pendingAutoSave && lastSavedVersion < answerVersion && countdownSeconds.value > 0 && !submitting.value) {
      pendingAutoSave = false
      scheduleAutoSave()
    } else if (saved) {
      pendingAutoSave = false
    }
  }
}

function scheduleAutoSave() {
  if (!examData.value || countdownSeconds.value === 0 || submitting.value || isOffline.value) {
    return
  }
  if (saving.value) {
    pendingAutoSave = true
    return
  }
  stopAutoSave()
  const now = Date.now()
  const delay = Math.max(
    AUTO_SAVE_DELAY_MS,
    lastAutoSaveAt > 0 ? AUTO_SAVE_MIN_INTERVAL_MS - (now - lastAutoSaveAt) : 0,
  )
  autoSaveTimer = window.setTimeout(() => {
    void performSave('auto')
  }, delay)
}

async function handleSave() {
  stopAutoSave()
  if (isOffline.value) {
    pendingAutoSave = true
    errorMessage.value = ''
    successMessage.value = '当前网络不可用，已标记为待同步，恢复网络后会自动暂存。'
    return
  }
  await performSave('manual')
}

async function handleSubmit() {
  if (!examData.value || countdownSeconds.value === 0) {
    return
  }
  submitting.value = true
  errorMessage.value = ''
  try {
    await submitExam({
      sheetId: examData.value.sheetId,
      submitType: 'normal',
    })
    clearExamSessionCache()
    await router.push({
      name: 'exam-result',
      query: { sessionCode: sessionCode.value },
    })
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '交卷失败'
  } finally {
    submitting.value = false
  }
}

function handleOffline() {
  isOffline.value = true
  networkMessage.value = '当前网络不稳定，系统会在网络恢复后继续同步你的答题进度。'
}

function handleOnline() {
  const wasOffline = isOffline.value
  isOffline.value = false
  if (wasOffline) {
    networkMessage.value = ''
    recoveryMessage.value = '网络已恢复，系统正在继续同步最新答题内容。'
  }
  if (answerVersion > lastSavedVersion && !saving.value && countdownSeconds.value > 0 && !submitting.value) {
    scheduleAutoSave()
  }
}

function handleBeforeUnload(event: BeforeUnloadEvent) {
  if (!hasUnsyncedChanges.value && !saving.value) {
    return
  }
  event.preventDefault()
  event.returnValue = ''
}

const countdownText = computed(() => {
  const minutes = Math.floor(countdownSeconds.value / 60)
  const seconds = countdownSeconds.value % 60
  return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`
})

onMounted(async () => {
  window.addEventListener('offline', handleOffline)
  window.addEventListener('online', handleOnline)
  window.addEventListener('beforeunload', handleBeforeUnload)
  await loadExamData()
})

onBeforeUnmount(() => {
  stopCountdown()
  stopAutoSave()
  window.removeEventListener('offline', handleOffline)
  window.removeEventListener('online', handleOnline)
  window.removeEventListener('beforeunload', handleBeforeUnload)
})
</script>

<template>
  <UserFlowShell
    eyebrow="Formal Exam"
    title="正式答题"
    :subtitle="examData?.questions?.length ? `当前第 ${currentIndex + 1} / ${examData.questions.length} 题` : '系统正在准备答卷内容'"
    :timer-text="`剩余 ${countdownText}`"
    :identity-title="`sheetId ${examData?.sheetId || sheetId || '-'}`"
    :identity-subtitle="`${examData?.questions.length || 0} 题`"
    :question-no="currentIndex + 1"
    :total-question-count="examData?.questions?.length ?? 0"
  >
    <section class="exam-answer__layout">
      <div class="exam-answer__main">
        <ExamQuestionNavigator
          v-if="examData?.questions?.length"
          :total="examData.questions.length"
          :current-index="currentIndex"
          @select="currentIndex = $event"
        />

        <StatusBanner
          v-if="loading"
          tone="info"
          title="正在加载"
          message="正在同步正式答题数据与剩余倒计时。"
        />
        <StatusBanner
          v-if="networkMessage"
          tone="warning"
          title="网络波动"
          :message="networkMessage"
        />
        <StatusBanner
          v-if="countdownSeconds === 0"
          tone="warning"
          title="作答超时"
          message="当前场次已超时，系统正在为你自动交卷。"
        />
        <StatusBanner
          v-if="successMessage"
          tone="success"
          title="暂存成功"
          :message="successMessage"
        />
        <StatusBanner
          v-if="hasUnsyncedChanges && !networkMessage"
          tone="warning"
          title="存在未同步答案"
          message="当前仍有最新作答尚未同步，离开页面前请确认网络状态或手动暂存。"
        />
        <StatusBanner
          v-if="recoveryMessage"
          tone="success"
          title="网络恢复"
          :message="recoveryMessage"
        />
        <StatusBanner
          v-if="errorMessage"
          tone="error"
          title="操作失败"
          :message="errorMessage"
        />

        <ExamQuestionBlock
          v-if="currentQuestion"
          :question="currentQuestion"
          :selected-single="getAnswerValue(currentQuestion)[0] ?? ''"
          :selected-multiple="getAnswerValue(currentQuestion)"
          :answer-text="getAnswerValue(currentQuestion)[0] ?? ''"
          @update:single="updateSingle"
          @update:multiple="updateMultiple"
          @update:text="updateText"
        />

        <StatusBanner
          v-else-if="!loading"
          tone="warning"
          title="暂无题目"
          message="当前答卷还没有可展示的题目，请返回准入页重新进入。"
        />

        <ActionFooter>
          <button data-testid="save-answer" class="exam-answer__secondary action-skip-btn" :disabled="saving" @click="handleSave">
            {{ saving ? '暂存中...' : '暂存答案' }}
          </button>
          <button
            data-testid="submit-exam"
            class="exam-answer__primary action-next-btn"
            :disabled="submitting || countdownSeconds === 0 || !examData"
            @click="handleSubmit"
          >
            {{ submitting ? '交卷中...' : '提交答卷' }}
          </button>
          <button class="exam-answer__ghost action-skip-btn" type="button" @click="router.push({ name: 'exam-gate', query: { sessionCode } })">
            返回准入页
          </button>
        </ActionFooter>
      </div>

      <aside class="exam-answer__aside">
        <AdminAsideCard
          title="作答说明"
          description="正式答题页会持续维护当前题目、导航状态和剩余倒计时。"
          :items="[
            '支持手动暂存，系统也会按节奏自动暂存。',
            '网络恢复后会继续同步未提交内容。',
            '提交答卷前可通过左侧导航检查各题作答情况。'
          ]"
        />
        <AdminAsideCard title="当前摘要">
          <dl class="exam-answer__aside-metrics">
            <div>
              <dt>当前题号</dt>
              <dd>{{ examData?.questions?.length ? `${currentIndex + 1}/${examData.questions.length}` : '待加载' }}</dd>
            </div>
            <div>
              <dt>同步状态</dt>
              <dd>{{ hasUnsyncedChanges ? '存在未同步答案' : '已同步' }}</dd>
            </div>
            <div>
              <dt>倒计时</dt>
              <dd>{{ countdownText }}</dd>
            </div>
          </dl>
        </AdminAsideCard>
      </aside>
    </section>
  </UserFlowShell>
</template>

<style scoped>
.exam-answer__layout {
  width: min(100%, 72rem);
  display: grid;
  grid-template-columns: minmax(0, 2.15fr) minmax(16rem, 1fr);
  gap: 1rem;
  align-items: start;
}

.exam-answer__main,
.exam-answer__aside {
  display: grid;
  gap: 1rem;
}

.exam-answer__aside-metrics {
  display: grid;
  gap: 0.75rem;
  margin: 0;
}

.exam-answer__aside-metrics div {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.exam-answer__aside-metrics dt {
  color: #909399;
}

.exam-answer__aside-metrics dd {
  margin: 0;
  color: #303133;
  font-weight: 600;
}

.exam-answer__primary,
.exam-answer__secondary,
.exam-answer__ghost {
  border-radius: 4px;
  padding: 0.85rem 1rem;
  font: inherit;
  font-weight: 600;
}

.exam-answer__primary {
  border: 1px solid #409eff;
  color: #fff;
  background: #409eff;
}

.exam-answer__secondary {
  border: 1px solid #dcdfe6;
  color: #606266;
  background: #fff;
}

.exam-answer__ghost {
  border: 1px solid #dcdfe6;
  background: #fff;
  color: #606266;
}

@media (max-width: 960px) {
  .exam-answer__layout {
    grid-template-columns: 1fr;
  }
}
</style>
