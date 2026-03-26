<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import ActionFooter from '../components/ActionFooter.vue'
import StatusBanner from '../components/StatusBanner.vue'
import UserFlowShell from '../components/UserFlowShell.vue'
import { startH5Trial } from '../api/h5'
import {
  clearH5EntryCache,
  readH5EntryCache,
  writeH5EntryCache,
  type H5EntryCache,
} from '../utils/h5Entry'

const router = useRouter()
const form = reactive({
  sessionCode: '',
  name: '',
  mobile: '',
})
const loading = ref(false)
const errorMessage = ref('')
const resumeEntry = ref<H5EntryCache | null>(readH5EntryCache())

onMounted(() => {
  const routeQuery = router.currentRoute.value.query
  form.sessionCode = String(routeQuery.sessionCode ?? resumeEntry.value?.sessionCode ?? '')
  form.name = String(routeQuery.name ?? resumeEntry.value?.name ?? '')
  form.mobile = String(routeQuery.mobile ?? resumeEntry.value?.mobile ?? '')
})

async function handleStart() {
  if (!form.sessionCode.trim() || !form.name.trim() || !form.mobile.trim()) {
    errorMessage.value = '请完整填写场次编码、姓名和手机号'
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await startH5Trial(form.sessionCode.trim(), {
      name: form.name.trim(),
      mobile: form.mobile.trim(),
    })
    if (!data.interactiveMode) {
      errorMessage.value = '当前场次未开启 SSE 逐题试答模式'
      return
    }
    const nextEntry = {
      sessionCode: form.sessionCode.trim(),
      sheetId: data.sheetId,
      name: data.name,
      mobile: data.mobile,
      deadlineTime: data.deadlineTime,
    }
    writeH5EntryCache(nextEntry)
    resumeEntry.value = nextEntry
    await router.push({
      name: 'trial',
      query: {
        sessionCode: form.sessionCode.trim(),
        sheetId: String(data.sheetId),
      },
    })
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '开始答题失败'
  } finally {
    loading.value = false
  }
}

async function handleResume() {
  if (!resumeEntry.value) {
    return
  }
  await router.push({
    name: 'trial',
    query: {
      sessionCode: resumeEntry.value.sessionCode,
      sheetId: String(resumeEntry.value.sheetId),
    },
  })
}

function handleClearResume() {
  clearH5EntryCache()
  resumeEntry.value = null
}
</script>

<template>
  <UserFlowShell
    eyebrow="AnswerQuestions H5 Trial"
    title="逐题流式试答"
    subtitle="先填写身份，再按一题一答的方式完成试答；每题提交后会立即返回正确答案、解析与得分。"
  >
    <section class="entry-view__card">
      <StatusBanner
        v-if="resumeEntry"
        tone="info"
        title="继续上次试答"
        message="检测到本地还有未完成的 H5 试答记录。若要更换身份，请先清除记录。"
      >
        <button
          data-testid="resume-trial"
          class="entry-view__resume-button"
          type="button"
          @click="handleResume"
        >
          继续上次试答
        </button>
        <button
          data-testid="clear-resume"
          class="entry-view__ghost-button"
          type="button"
          @click="handleClearResume"
        >
          清除记录
        </button>
      </StatusBanner>

      <StatusBanner
        v-if="errorMessage"
        tone="error"
        title="开始失败"
        :message="errorMessage"
      />

      <label class="entry-view__field">
        <span>场次编码</span>
        <input v-model="form.sessionCode" placeholder="请输入 sessionCode" />
      </label>
      <label class="entry-view__field">
        <span>姓名</span>
        <input v-model="form.name" placeholder="请输入姓名" />
      </label>
      <label class="entry-view__field">
        <span>手机号</span>
        <input v-model="form.mobile" placeholder="请输入手机号" />
      </label>

      <ActionFooter>
        <button
          data-testid="start-trial"
          class="entry-view__button"
          :disabled="loading"
          @click="handleStart"
        >
          {{ loading ? '正在建立试答会话...' : '开始试答' }}
        </button>
        <button class="entry-view__ghost-button" type="button" @click="handleClearResume">
          清空本地记录
        </button>
      </ActionFooter>
    </section>
  </UserFlowShell>
</template>

<style scoped>
.entry-view__card {
  width: min(100%, 32rem);
  display: grid;
  gap: 1rem;
  padding: 1.2rem;
  border-radius: 1.8rem;
  background: rgba(255, 255, 255, 0.86);
  border: 1px solid rgba(148, 163, 184, 0.18);
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.12);
  backdrop-filter: blur(14px);
}

.entry-view__resume-button,
.entry-view__ghost-button,
.entry-view__button {
  border-radius: 999px;
  padding: 0.95rem 1rem;
  font: inherit;
}

.entry-view__resume-button,
.entry-view__button {
  border: 0;
  color: #fff7ed;
  font-weight: 700;
  background: linear-gradient(135deg, #ea580c, #fb7185);
}

.entry-view__ghost-button {
  border: 1px solid rgba(148, 163, 184, 0.26);
  color: #172033;
  background: rgba(255, 255, 255, 0.88);
}

.entry-view__field {
  display: grid;
  gap: 0.5rem;
  color: #172033;
}

.entry-view__field span {
  font-size: 0.88rem;
  color: #64748b;
}

.entry-view__field input {
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 1rem;
  padding: 0.95rem 1rem;
  font: inherit;
}

.entry-view__button:disabled {
  opacity: 0.7;
}
</style>
