<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import ActionFooter from '../components/ActionFooter.vue'
import AdminAsideCard from '../components/AdminAsideCard.vue'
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
    <section class="exam-result__layout">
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

      <aside class="exam-result__aside">
        <AdminAsideCard
          title="结果说明"
          description="正式作答结果会在提交后返回，若仍有主观题待复核，以最终复核结果为准。"
          :items="[
            '返回飞书入口后可重新进入正式答题链路。',
            '重新检查准入适合验证同一场次下的身份状态变化。',
            '如结果缺失，请优先检查答卷是否已正常提交。'
          ]"
        />
        <AdminAsideCard
          v-if="result"
          title="本次结果摘要"
          :items="[
            `答卷状态：${result.sheetStatus}`,
            `客观题：${result.objectiveScore}`,
            `主观题：${result.subjectiveScore}`
          ]"
        />
      </aside>
    </section>
  </UserFlowShell>
</template>

<style scoped>
.exam-result__layout {
  width: min(100%, 58rem);
  display: grid;
  grid-template-columns: minmax(0, 1fr) 18rem;
  gap: 1rem;
}

.exam-result__card {
  display: grid;
  gap: 1rem;
  padding: 1.4rem;
  border-radius: 4px;
  background: #fff;
  border: 1px solid #e4e7ed;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
}

.exam-result__aside {
  display: grid;
  align-content: start;
  gap: 1rem;
}

.exam-result__score {
  display: grid;
  justify-items: center;
  padding: 1.2rem;
  border-radius: 4px;
  background: #ecf5ff;
  border: 1px solid #d9ecff;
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
  border-radius: 4px;
  background: #fafafa;
  border: 1px solid #ebeef5;
}

.exam-result__grid span {
  color: #909399;
  font-size: 0.84rem;
}

.exam-result__primary,
.exam-result__secondary {
  border-radius: 4px;
  padding: 0.85rem 1rem;
  font-weight: 600;
  font: inherit;
}

.exam-result__primary {
  border: 1px solid #409eff;
  color: #fff;
  background: #409eff;
}

.exam-result__secondary {
  border: 1px solid #dcdfe6;
  background: #fff;
  color: #606266;
}

@media (max-width: 960px) {
  .exam-result__layout {
    grid-template-columns: 1fr;
  }
}
</style>
