<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import ActionFooter from '../components/ActionFooter.vue'
import AdminAsideCard from '../components/AdminAsideCard.vue'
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
    <section class="entry-view__layout">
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

      <aside class="entry-view__aside">
        <AdminAsideCard
          title="试答说明"
          description="H5 入口适合非飞书验证场景，填写身份后会直接进入逐题作答。"
          :items="[
            '当前场次需要开启 H5 入口与逐题试答模式。',
            '同一手机号当天不可重复答同一场次。',
            '提交每道题后会立即返回正确答案、解析与本题得分。'
          ]"
        />
        <AdminAsideCard
          v-if="resumeEntry"
          title="本地恢复"
          :items="[
            `场次：${resumeEntry.sessionCode}`,
            `姓名：${resumeEntry.name}`,
            `手机号：${resumeEntry.mobile}`
          ]"
        />
      </aside>
    </section>
  </UserFlowShell>
</template>

<style scoped>
.entry-view__layout {
  width: min(100%, 58rem);
  display: grid;
  grid-template-columns: minmax(0, 1fr) 18rem;
  gap: 1rem;
}

.entry-view__card {
  display: grid;
  gap: 1rem;
  padding: 1.2rem;
  border-radius: 4px;
  background: #fff;
  border: 1px solid #e4e7ed;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
}

.entry-view__aside {
  display: grid;
  align-content: start;
  gap: 1rem;
}

.entry-view__resume-button,
.entry-view__ghost-button,
.entry-view__button {
  border-radius: 4px;
  padding: 0.85rem 1rem;
  font: inherit;
}

.entry-view__resume-button,
.entry-view__button {
  border: 1px solid #409eff;
  color: #fff;
  font-weight: 600;
  background: #409eff;
}

.entry-view__ghost-button {
  border: 1px solid #dcdfe6;
  color: #606266;
  background: #fff;
}

.entry-view__field {
  display: grid;
  gap: 0.5rem;
  color: #303133;
}

.entry-view__field span {
  font-size: 0.88rem;
  color: #909399;
}

.entry-view__field input {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 0.85rem 1rem;
  font: inherit;
}

.entry-view__button:disabled {
  opacity: 0.7;
}

@media (max-width: 960px) {
  .entry-view__layout {
    grid-template-columns: 1fr;
  }
}
</style>
