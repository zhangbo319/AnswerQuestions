<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { listSendCardBatches } from '../api/adminSessionSendCard'
import type { SessionSendCardBatchSummary } from '../types/adminSessionSendCard'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const errorMessage = ref('')
const total = ref(0)
const records = ref<SessionSendCardBatchSummary[]>([])
const query = reactive({
  sessionId: route.query.sessionId ? String(route.query.sessionId) : '',
  batchNo: route.query.batchNo ? String(route.query.batchNo) : '',
  batchStatus: route.query.batchStatus ? String(route.query.batchStatus) : '',
  errorCode: route.query.errorCode ? String(route.query.errorCode) : '',
  rawErrorCode: route.query.rawErrorCode ? String(route.query.rawErrorCode) : '',
  createdAtFrom: route.query.createdAtFrom ? String(route.query.createdAtFrom) : '',
  createdAtTo: route.query.createdAtTo ? String(route.query.createdAtTo) : '',
})

function buildPayload() {
  return {
    sessionId: query.sessionId ? Number(query.sessionId) : undefined,
    batchNo: query.batchNo.trim() || undefined,
    hasFailed: undefined,
    errorCode: query.errorCode ? Number(query.errorCode) : undefined,
    rawErrorCode: query.rawErrorCode.trim() || undefined,
    batchStatus: query.batchStatus || undefined,
    createdAtFrom: query.createdAtFrom || undefined,
    createdAtTo: query.createdAtTo || undefined,
    pageNo: 1,
    pageSize: 20,
  }
}

async function applyFailedBatchFilter() {
  query.batchStatus = 'partial_failed'
  await loadBatches()
}

async function syncRouteQuery() {
  await router.replace({
    name: 'admin-send-card-batch-list',
    query: {
      sessionId: query.sessionId || undefined,
      batchNo: query.batchNo.trim() || undefined,
      batchStatus: query.batchStatus || undefined,
      errorCode: query.errorCode || undefined,
      rawErrorCode: query.rawErrorCode.trim() || undefined,
      createdAtFrom: query.createdAtFrom || undefined,
      createdAtTo: query.createdAtTo || undefined,
    },
  })
}

async function loadBatches() {
  loading.value = true
  errorMessage.value = ''
  try {
    await syncRouteQuery()
    const data = await listSendCardBatches(buildPayload())
    total.value = data.total
    records.value = data.records
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载发卡批次失败'
  } finally {
    loading.value = false
  }
}

async function goDetail(batchNo: string) {
  await router.push({ name: 'admin-send-card-batch-detail', params: { batchNo } })
}

async function goFailedLogs(item: SessionSendCardBatchSummary) {
  await router.push({
    name: 'admin-send-card-batch-detail',
    params: { batchNo: item.batchNo },
    query: {
      success: 'false',
      errorCode: item.latestErrorCode ? String(item.latestErrorCode) : undefined,
      rawErrorCode: item.latestRawErrorCode || undefined,
    },
  })
}

onMounted(loadBatches)
</script>

<template>
  <main class="admin-send-card-batch-list">
    <section class="admin-send-card-batch-list__hero">
      <div>
        <p class="admin-send-card-batch-list__eyebrow">Admin Send Card Batches</p>
        <h1>发卡批次</h1>
        <p class="admin-send-card-batch-list__intro">查看某场次的发卡批次聚合结果与最近失败原因。</p>
      </div>
      <router-link class="admin-send-card-batch-list__link" :to="{ name: 'admin-session-list' }">
        返回场次列表
      </router-link>
    </section>

    <section class="admin-send-card-batch-list__filters">
      <label>
        <span>场次 ID</span>
        <input v-model="query.sessionId" placeholder="sessionId" />
      </label>
      <label>
        <span>批次号</span>
        <input v-model="query.batchNo" placeholder="batchNo" />
      </label>
      <label>
        <span>批次状态</span>
        <select v-model="query.batchStatus">
          <option value="">全部</option>
          <option value="success">success</option>
          <option value="partial_failed">partial_failed</option>
        </select>
      </label>
      <label>
        <span>错误码</span>
        <input v-model="query.errorCode" placeholder="errorCode" />
      </label>
      <label>
        <span>原始错误码</span>
        <input v-model="query.rawErrorCode" placeholder="rawErrorCode" />
      </label>
      <label>
        <span>创建时间从</span>
        <input v-model="query.createdAtFrom" type="datetime-local" />
      </label>
      <label>
        <span>创建时间到</span>
        <input v-model="query.createdAtTo" type="datetime-local" />
      </label>
      <button type="button" class="admin-send-card-batch-list__button" @click="loadBatches">刷新</button>
      <button
        data-testid="filter-failed-batches"
        type="button"
        class="admin-send-card-batch-list__button admin-send-card-batch-list__button--warn"
        @click="applyFailedBatchFilter"
      >
        仅看失败批次
      </button>
    </section>

    <section class="admin-send-card-batch-list__panel">
      <header class="admin-send-card-batch-list__panel-header">
        <h2>批次列表</h2>
        <span>共 {{ total }} 条</span>
      </header>
      <p v-if="loading" class="admin-send-card-batch-list__tip">正在加载发卡批次...</p>
      <p v-if="errorMessage" class="admin-send-card-batch-list__error">{{ errorMessage }}</p>

      <div v-if="records.length" class="admin-send-card-batch-list__table">
        <article
          v-for="item in records"
          :key="item.batchNo"
          class="admin-send-card-batch-list__row"
          @click="goDetail(item.batchNo)"
        >
          <div>
            <strong>{{ item.batchNo }}</strong>
            <p>session {{ item.sessionId }}</p>
          </div>
          <div><span>状态</span><strong>{{ item.batchStatus }}</strong></div>
          <div><span>成功/失败</span><strong>{{ item.successCount }}/{{ item.failedCount }}</strong></div>
          <div>
            <span>最近错误</span>
            <strong>
              {{ item.latestRawErrorCode || item.latestErrorCode || '-' }}
              <template v-if="item.latestErrorMessage"> / {{ item.latestErrorMessage }}</template>
            </strong>
          </div>
          <div class="admin-send-card-batch-list__actions">
            <button
              :data-testid="`detail-batch-${item.batchNo}`"
              type="button"
              @click.stop="goDetail(item.batchNo)"
            >
              查看详情
            </button>
            <button
              v-if="item.batchStatus === 'partial_failed'"
              :data-testid="`failed-logs-batch-${item.batchNo}`"
              type="button"
              @click.stop="goFailedLogs(item)"
            >
              失败日志
            </button>
          </div>
        </article>
      </div>

      <p v-else-if="!loading" class="admin-send-card-batch-list__tip">当前没有匹配的发卡批次。</p>
    </section>
  </main>
</template>

<style scoped>
.admin-send-card-batch-list {
  max-width: 76rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-send-card-batch-list__hero,
.admin-send-card-batch-list__filters,
.admin-send-card-batch-list__panel {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-send-card-batch-list__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-send-card-batch-list__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-send-card-batch-list__intro {
  color: #64748b;
}

.admin-send-card-batch-list__link,
.admin-send-card-batch-list__button {
  border-radius: 999px;
  padding: 0.75rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-send-card-batch-list__filters {
  display: grid;
  grid-template-columns: repeat(8, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-send-card-batch-list__filters label {
  display: grid;
  gap: 0.45rem;
}

.admin-send-card-batch-list__filters input,
.admin-send-card-batch-list__filters select {
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 1rem;
  padding: 0.85rem 0.95rem;
}

.admin-send-card-batch-list__filters span,
.admin-send-card-batch-list__row span {
  color: #64748b;
  font-size: 0.84rem;
}

.admin-send-card-batch-list__panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.admin-send-card-batch-list__table {
  display: grid;
  gap: 0.75rem;
}

.admin-send-card-batch-list__row {
  display: grid;
  grid-template-columns: 1.4fr repeat(3, 1fr) auto;
  gap: 0.75rem;
  padding: 1rem;
  border-radius: 1rem;
  background: rgba(248, 250, 252, 0.96);
  cursor: pointer;
}

.admin-send-card-batch-list__tip,
.admin-send-card-batch-list__row p {
  margin: 0;
  color: #64748b;
}

.admin-send-card-batch-list__actions {
  display: flex;
  gap: 0.6rem;
  align-items: center;
}

.admin-send-card-batch-list__button--warn {
  background: rgba(254, 242, 242, 0.96);
  color: #b91c1c;
}

.admin-send-card-batch-list__error {
  color: #dc2626;
}

.admin-send-card-batch-list__actions button {
  border-radius: 999px;
  padding: 0.7rem 0.95rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

@media (max-width: 960px) {
  .admin-send-card-batch-list__hero,
  .admin-send-card-batch-list__filters,
  .admin-send-card-batch-list__row {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
