<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import ActionFooter from '../components/ActionFooter.vue'
import StatusBanner from '../components/StatusBanner.vue'
import UserFlowShell from '../components/UserFlowShell.vue'
import { accessCheck, getCurrentSheet, startExam } from '../api/exam'
import type { AccessCheckData, CurrentSheetData, StartExamData } from '../types/exam'
import { toExamCache, writeExamSessionCache } from '../utils/examSession'

const route = useRoute()
const router = useRouter()

const sessionCode = computed(() => String(route.query.sessionCode ?? ''))
const accessData = ref<AccessCheckData | null>(null)
const loading = ref(false)
const errorMessage = ref('')

const gateBanner = computed(() => {
  if (!accessData.value) {
    return null
  }
  if (accessData.value.allowed) {
    return {
      tone: 'success' as const,
      title: '准入通过',
      message: accessData.value.needStart
        ? '当前账号已通过准入检查，可以开始正式答题。'
        : '已检测到未完成答卷，可以继续作答。',
    }
  }
  if (accessData.value.receiverStatus === 'closed' || accessData.value.sheetStatus === 'closed') {
    return {
      tone: 'warning' as const,
      title: '场次已关闭',
      message: '当前场次已关闭，无法再开始或继续正式作答。',
    }
  }
  return {
    tone: 'error' as const,
    title: '准入拒绝',
    message: '当前账号无权进入该场考试，请联系管理员确认准入范围。',
  }
})

async function loadAccess() {
  if (!sessionCode.value) {
    await router.replace({ name: 'feishu-entry' })
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    accessData.value = await accessCheck(sessionCode.value)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '准入检查失败'
  } finally {
    loading.value = false
  }
}

async function goAnswer(data: StartExamData | CurrentSheetData) {
  writeExamSessionCache(toExamCache(sessionCode.value, data, accessData.value?.paperName))
  await router.push({
    name: 'exam-answer',
    query: {
      sessionCode: sessionCode.value,
      sheetId: String(data.sheetId),
    },
  })
}

async function handleStart() {
  if (!sessionCode.value) {
    return
  }
  const data = await startExam(sessionCode.value)
  await goAnswer(data)
}

async function handleResume() {
  if (!sessionCode.value) {
    return
  }
  const data = await getCurrentSheet(sessionCode.value)
  await goAnswer(data)
}

onMounted(loadAccess)
</script>

<template>
  <UserFlowShell
    eyebrow="Feishu Access Check"
    :title="accessData?.paperName || '正式答题准入检查'"
    :subtitle="`场次编码：${sessionCode || '未提供'}`"
  >
    <section class="exam-gate__card">
      <div v-if="accessData" class="exam-gate__meta">
        <div><span>试卷模式</span><strong>{{ accessData.paperMode }}</strong></div>
        <div><span>接收状态</span><strong>{{ accessData.receiverStatus }}</strong></div>
        <div><span>答卷状态</span><strong>{{ accessData.sheetStatus }}</strong></div>
      </div>

      <StatusBanner
        v-if="gateBanner"
        :tone="gateBanner.tone"
        :title="gateBanner.title"
        :message="gateBanner.message"
      />
      <StatusBanner
        v-if="loading"
        tone="info"
        title="正在检查"
        message="系统正在校验当前账号对该场次的准入资格。"
      />
      <StatusBanner
        v-if="errorMessage"
        tone="error"
        title="检查失败"
        :message="errorMessage"
      />

      <ActionFooter>
        <button
          v-if="accessData?.allowed && accessData.needStart"
          data-testid="start-exam"
          class="exam-gate__primary"
          type="button"
          @click="handleStart"
        >
          开始正式答题
        </button>
        <button
          v-if="accessData?.allowed && !accessData.needStart"
          data-testid="resume-exam"
          class="exam-gate__primary"
          type="button"
          @click="handleResume"
        >
          继续正式答题
        </button>
        <button class="exam-gate__secondary" type="button" @click="router.push({ name: 'feishu-entry' })">
          返回登录入口
        </button>
      </ActionFooter>
    </section>
  </UserFlowShell>
</template>

<style scoped>
.exam-gate__card {
  width: min(100%, 34rem);
  display: grid;
  gap: 1rem;
  padding: 1.4rem;
  border-radius: 1.8rem;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.12);
}

.exam-gate__meta {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 0.75rem;
}

.exam-gate__meta div {
  display: grid;
  gap: 0.3rem;
  padding: 0.8rem;
  border-radius: 1rem;
  background: rgba(241, 245, 249, 0.95);
}

.exam-gate__meta span {
  color: #64748b;
  font-size: 0.84rem;
}

.exam-gate__primary,
.exam-gate__secondary {
  text-align: center;
  border-radius: 999px;
  padding: 0.95rem 1rem;
  font-weight: 700;
}

.exam-gate__primary {
  border: 0;
  color: #eff6ff;
  background: linear-gradient(135deg, #2563eb, #38bdf8);
}

.exam-gate__secondary {
  border: 0;
  background: rgba(241, 245, 249, 0.92);
}

@media (max-width: 640px) {
  .exam-gate__meta {
    grid-template-columns: 1fr;
  }
}
</style>
