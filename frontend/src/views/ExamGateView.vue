<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import ActionFooter from '../components/ActionFooter.vue'
import AdminAsideCard from '../components/AdminAsideCard.vue'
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
    <section class="exam-gate__layout">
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

      <aside class="exam-gate__aside">
        <AdminAsideCard
          title="准入说明"
          description="正式答题链路会先校验当前身份是否在场次准入范围内，再决定是新开答卷还是继续作答。"
          :items="[
            '准入通过后可直接开始或继续正式答题。',
            '若场次关闭或接收状态异常，将无法进入正式答题页。',
            '返回登录入口后可重新触发一次准入校验。'
          ]"
        />
      </aside>
    </section>
  </UserFlowShell>
</template>

<style scoped>
.exam-gate__layout {
  width: min(100%, 58rem);
  display: grid;
  grid-template-columns: minmax(0, 1fr) 18rem;
  gap: 1rem;
}

.exam-gate__card {
  display: grid;
  gap: 1rem;
  padding: 1.4rem;
  border-radius: 4px;
  background: #fff;
  border: 1px solid #e4e7ed;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
}

.exam-gate__aside {
  display: grid;
  align-content: start;
  gap: 1rem;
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
  border-radius: 4px;
  background: #fafafa;
  border: 1px solid #ebeef5;
}

.exam-gate__meta span {
  color: #909399;
  font-size: 0.84rem;
}

.exam-gate__primary,
.exam-gate__secondary {
  text-align: center;
  border-radius: 4px;
  padding: 0.85rem 1rem;
  font-weight: 600;
}

.exam-gate__primary {
  border: 1px solid #409eff;
  color: #fff;
  background: #409eff;
}

.exam-gate__secondary {
  border: 1px solid #dcdfe6;
  background: #fff;
  color: #606266;
}

@media (max-width: 640px) {
  .exam-gate__layout {
    grid-template-columns: 1fr;
  }

  .exam-gate__meta {
    grid-template-columns: 1fr;
  }
}
</style>
