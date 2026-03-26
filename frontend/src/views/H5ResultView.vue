<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import ActionFooter from '../components/ActionFooter.vue'
import AdminAsideCard from '../components/AdminAsideCard.vue'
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
    <section class="result-view__layout">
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

      <aside class="result-view__aside">
        <AdminAsideCard
          title="结果说明"
          description="试答结果会区分客观题、主观题与最终分，若仍在人工复核阶段，以最终复核结果为准。"
          :items="[
            '清空记录后重来会移除本地试答缓存。',
            '返回入口后可继续查看同一场次的试答说明。',
            '若结果缺失，请优先检查场次编码和答卷是否已提交。'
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
.result-view__layout {
  width: min(100%, 58rem);
  display: grid;
  grid-template-columns: minmax(0, 1fr) 18rem;
  gap: 1rem;
}

.result-view__card {
  display: grid;
  gap: 1rem;
  padding: 1.4rem;
  border-radius: 4px;
  background: #fff;
  border: 1px solid #e4e7ed;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
}

.result-view__aside {
  display: grid;
  align-content: start;
  gap: 1rem;
}

.result-view__score {
  display: grid;
  justify-items: center;
  padding: 1.2rem;
  border-radius: 4px;
  background: #ecf5ff;
  border: 1px solid #d9ecff;
}

.result-view__score strong {
  font-size: 3.2rem;
  line-height: 1;
  color: #409eff;
}

.result-view__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.8rem;
}

.result-view__grid div {
  border-radius: 4px;
  padding: 0.9rem;
  background: #fafafa;
  border: 1px solid #ebeef5;
  display: grid;
  gap: 0.3rem;
}

.result-view__grid span {
  color: #909399;
  font-size: 0.84rem;
}

.result-view__grid strong {
  color: #303133;
}

.result-view__button,
.result-view__ghost {
  border-radius: 4px;
  padding: 0.85rem 1rem;
  font: inherit;
  font-weight: 600;
}

.result-view__button {
  border: 1px solid #409eff;
  color: #fff;
  background: #409eff;
}

.result-view__ghost {
  border: 1px solid #dcdfe6;
  background: #fff;
  color: #606266;
}

@media (max-width: 960px) {
  .result-view__layout {
    grid-template-columns: 1fr;
  }
}
</style>
