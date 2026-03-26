<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import ActionFooter from '../components/ActionFooter.vue'
import StatusBanner from '../components/StatusBanner.vue'
import UserFlowShell from '../components/UserFlowShell.vue'
import { getExamResult } from '../api/exam'
import type { ExamResultData } from '../types/exam'
import { clearExamSessionCache, readExamSessionCache } from '../utils/examSession'

const route = useRoute()
const router = useRouter()
const sessionCode = computed(() => String(route.query.sessionCode ?? ''))

const loading = ref(false)
const errorMessage = ref('')
const result = ref<ExamResultData | null>(null)

async function loadResult() {
  let nextSessionCode = sessionCode.value
  if (!nextSessionCode) {
    const cached = readExamSessionCache()
    if (cached?.sessionCode) {
      nextSessionCode = cached.sessionCode
      await router.replace({
        name: 'exam-result',
        query: { sessionCode: cached.sessionCode },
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
    result.value = await getExamResult(nextSessionCode)
    clearExamSessionCache()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载结果失败'
  } finally {
    loading.value = false
  }
}

onMounted(loadResult)
</script>

<template>
  <UserFlowShell
    eyebrow="Formal Exam Result"
    title="正式作答结果"
    :subtitle="result ? `答卷状态：${result.sheetStatus}` : '系统正在读取本次正式作答的最终结果'"
  >
    <section class="exam-result__card">
      <div v-if="result" class="exam-result__score">
        <strong>{{ result.finalScore }}</strong>
        <span>总分</span>
      </div>
      <div v-if="result" class="exam-result__grid">
        <div><span>答卷状态</span><strong>{{ result.sheetStatus }}</strong></div>
        <div><span>客观题</span><strong>{{ result.objectiveScore }}</strong></div>
        <div><span>主观题</span><strong>{{ result.subjectiveScore }}</strong></div>
        <div><span>提交时间</span><strong>{{ result.submitTime || '未提交' }}</strong></div>
      </div>

      <StatusBanner
        v-if="result?.reviewPending"
        tone="warning"
        title="等待人工复核"
        message="当前仍有主观题待人工复核，最终结果可能会继续更新。"
      />
      <StatusBanner
        v-if="loading"
        tone="info"
        title="正在加载结果"
        message="系统正在获取本次正式答题的成绩和状态。"
      />
      <StatusBanner
        v-if="errorMessage"
        tone="error"
        title="结果加载失败"
        :message="errorMessage"
      />

      <ActionFooter>
        <button class="exam-result__primary" type="button" @click="router.push({ name: 'feishu-entry', query: { sessionCode } })">
          返回飞书入口
        </button>
        <button class="exam-result__secondary" type="button" @click="router.push({ name: 'exam-gate', query: { sessionCode } })">
          重新检查准入
        </button>
      </ActionFooter>
    </section>
  </UserFlowShell>
</template>

<style scoped>
.exam-result__card {
  width: min(100%, 32rem);
  display: grid;
  gap: 1rem;
  padding: 1.4rem;
  border-radius: 1.8rem;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.12);
}

.exam-result__score {
  display: grid;
  justify-items: center;
  padding: 1.2rem;
  border-radius: 1.3rem;
  background: linear-gradient(135deg, rgba(239, 246, 255, 0.95), rgba(255, 255, 255, 0.95));
}

.exam-result__score strong {
  font-size: 3rem;
  line-height: 1;
  color: #1d4ed8;
}

.exam-result__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.8rem;
}

.exam-result__grid div {
  display: grid;
  gap: 0.3rem;
  padding: 0.85rem;
  border-radius: 1rem;
  background: rgba(241, 245, 249, 0.94);
}

.exam-result__grid span {
  color: #64748b;
  font-size: 0.84rem;
}

.exam-result__primary,
.exam-result__secondary {
  border-radius: 999px;
  padding: 0.95rem 1rem;
  font-weight: 700;
  font: inherit;
}

.exam-result__primary {
  border: 0;
  color: #eff6ff;
  background: linear-gradient(135deg, #2563eb, #38bdf8);
}

.exam-result__secondary {
  border: 0;
  background: rgba(241, 245, 249, 0.92);
}
</style>
