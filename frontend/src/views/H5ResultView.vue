<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import ActionFooter from '../components/ActionFooter.vue'
import StatusBanner from '../components/StatusBanner.vue'
import UserFlowShell from '../components/UserFlowShell.vue'
import { getH5Result } from '../api/h5'
import type { H5ResultData } from '../types/h5'
import { clearH5EntryCache, readH5EntryCache } from '../utils/h5Entry'

const route = useRoute()
const router = useRouter()

const sessionCode = computed(() => String(route.query.sessionCode ?? ''))
const sheetId = computed(() => Number(route.query.sheetId ?? 0))
const loading = ref(false)
const errorMessage = ref('')
const result = ref<H5ResultData | null>(null)

async function loadResult() {
  let nextSessionCode = sessionCode.value
  let nextSheetId = sheetId.value
  if (!nextSessionCode || !nextSheetId) {
    const cached = readH5EntryCache()
    if (cached?.sessionCode && cached.sheetId) {
      nextSessionCode = cached.sessionCode
      nextSheetId = cached.sheetId
      await router.replace({
        name: 'result',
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
  loading.value = true
  errorMessage.value = ''
  try {
    result.value = await getH5Result(nextSessionCode, nextSheetId)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载结果失败'
  } finally {
    loading.value = false
  }
}

async function backToEntry(clear = false) {
  if (clear) {
    clearH5EntryCache()
  }
  await router.push({
    name: 'entry',
    query: {
      sessionCode: sessionCode.value,
    },
  })
}

onMounted(loadResult)
</script>

<template>
  <UserFlowShell
    eyebrow="试答结果"
    :title="result?.name || '答题结果'"
    :subtitle="result?.mobile || 'H5 入口'"
  >
    <section class="result-view__card">
      <div v-if="result" class="result-view__score">
        <strong>{{ result.finalScore }}</strong>
        <span>总分</span>
      </div>

      <div v-if="result" class="result-view__grid">
        <div>
          <span>客观题</span>
          <strong>{{ result.objectiveScore }}</strong>
        </div>
        <div>
          <span>主观题</span>
          <strong>{{ result.subjectiveScore }}</strong>
        </div>
        <div>
          <span>答卷状态</span>
          <strong>{{ result.sheetStatus }}</strong>
        </div>
        <div>
          <span>提交时间</span>
          <strong>{{ result.submitTime || '未提交' }}</strong>
        </div>
      </div>

      <StatusBanner
        v-if="result?.reviewPending"
        tone="warning"
        title="等待人工复核"
        message="当前仍有主观题待人工复核，最终分数可能还会更新。"
      />
      <StatusBanner
        v-if="loading"
        tone="info"
        title="正在加载"
        message="系统正在读取本次试答结果。"
      />
      <StatusBanner
        v-if="errorMessage"
        tone="error"
        title="结果加载失败"
        :message="errorMessage"
      />

      <ActionFooter>
        <button
          data-testid="back-to-h5-entry"
          class="result-view__button"
          type="button"
          @click="backToEntry(false)"
        >
          返回入口
        </button>
        <button class="result-view__ghost" type="button" @click="backToEntry(true)">
          清空记录后重来
        </button>
      </ActionFooter>
    </section>
  </UserFlowShell>
</template>

<style scoped>
.result-view__card {
  width: min(100%, 32rem);
  display: grid;
  gap: 1rem;
  padding: 1.4rem;
  border-radius: 2rem;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.12);
}

.result-view__score {
  display: grid;
  justify-items: center;
  padding: 1.2rem;
  border-radius: 1.4rem;
  background: linear-gradient(135deg, rgba(255, 247, 237, 0.95), rgba(255, 255, 255, 0.95));
}

.result-view__score strong {
  font-size: 3.2rem;
  line-height: 1;
  color: #c2410c;
}

.result-view__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.8rem;
}

.result-view__grid div {
  border-radius: 1rem;
  padding: 0.9rem;
  background: rgba(241, 245, 249, 0.88);
  display: grid;
  gap: 0.3rem;
}

.result-view__grid span {
  color: #64748b;
  font-size: 0.84rem;
}

.result-view__grid strong {
  color: #172033;
}

.result-view__button,
.result-view__ghost {
  border-radius: 999px;
  padding: 0.95rem 1rem;
  font: inherit;
  font-weight: 700;
}

.result-view__button {
  border: 0;
  color: #fff7ed;
  background: linear-gradient(135deg, #ea580c, #fb7185);
}

.result-view__ghost {
  border: 1px solid rgba(148, 163, 184, 0.26);
  background: rgba(255, 255, 255, 0.88);
}
</style>
