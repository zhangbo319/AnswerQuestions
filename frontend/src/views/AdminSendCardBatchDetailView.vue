<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { batchRetrySendCards, getSendCardBatchSummary, listSendCardBatchLogs } from '../api/adminSessionSendCard'
import type { SessionSendCardBatchLogItem, SessionSendCardBatchSummary } from '../types/adminSessionSendCard'

const route = useRoute()
const loading = ref(false)
const errorMessage = ref('')
const detail = ref<SessionSendCardBatchSummary | null>(null)
const logs = ref<SessionSendCardBatchLogItem[]>([])
const total = ref(0)
const selectedReceiverIds = ref<number[]>([])

function buildLogPayload() {
  return {
    batchNo: String(route.params.batchNo ?? ''),
    success: route.query.success === 'true' ? true : route.query.success === 'false' ? false : undefined,
    errorCode: route.query.errorCode ? Number(route.query.errorCode) : undefined,
    rawErrorCode: route.query.rawErrorCode ? String(route.query.rawErrorCode) : undefined,
    createdAtFrom: route.query.createdAtFrom ? String(route.query.createdAtFrom) : undefined,
    createdAtTo: route.query.createdAtTo ? String(route.query.createdAtTo) : undefined,
    pageNo: 1,
    pageSize: 20,
  }
}

const selectedFailedReceiverIds = computed(() =>
  logs.value.filter((item) => selectedReceiverIds.value.includes(item.receiverId) && !item.success).map((item) => item.receiverId),
)

async function loadDetail() {
  const batchNo = String(route.params.batchNo ?? '')
  if (!batchNo) {
    errorMessage.value = '缺少发卡批次号'
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    const [detailData, logData] = await Promise.all([
      getSendCardBatchSummary(batchNo),
      listSendCardBatchLogs(buildLogPayload()),
    ])
    detail.value = detailData
    logs.value = logData.records
    total.value = logData.total
    selectedReceiverIds.value = selectedReceiverIds.value.filter((receiverId) =>
      logs.value.some((item) => item.receiverId === receiverId),
    )
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载发卡批次详情失败'
  } finally {
    loading.value = false
  }
}

function toggleSelection(receiverId: number, checked: boolean) {
  if (checked) {
    selectedReceiverIds.value = Array.from(new Set([...selectedReceiverIds.value, receiverId]))
    return
  }
  selectedReceiverIds.value = selectedReceiverIds.value.filter((item) => item !== receiverId)
}

async function batchRetrySelected() {
  if (!selectedFailedReceiverIds.value.length) return
  const receiverIds = [...selectedFailedReceiverIds.value]
  await batchRetrySendCards(receiverIds)
  selectedReceiverIds.value = selectedReceiverIds.value.filter((receiverId) => !receiverIds.includes(receiverId))
  await loadDetail()
}

onMounted(loadDetail)
</script>

<template>
  <main class="admin-send-card-batch-detail">
    <section class="admin-send-card-batch-detail__hero">
      <div>
        <p class="admin-send-card-batch-detail__eyebrow">Admin Send Card Batch Detail</p>
        <h1>{{ detail?.batchNo || '发卡批次详情' }}</h1>
        <p class="admin-send-card-batch-detail__sub">sessionId：{{ detail?.sessionId || '-' }}</p>
      </div>
      <router-link class="admin-send-card-batch-detail__link" :to="{ name: 'admin-send-card-batch-list' }">
        返回批次列表
      </router-link>
    </section>

    <section v-if="detail" class="admin-send-card-batch-detail__meta">
      <div><span>批次状态</span><strong>{{ detail.batchStatus }}</strong></div>
      <div><span>总数</span><strong>{{ detail.totalCount }}</strong></div>
      <div><span>成功</span><strong>{{ detail.successCount }}</strong></div>
      <div><span>失败</span><strong>{{ detail.failedCount }}</strong></div>
      <div><span>最近错误码</span><strong>{{ detail.latestRawErrorCode || detail.latestErrorCode || '-' }}</strong></div>
      <div><span>最近错误</span><strong>{{ detail.latestErrorMessage || '-' }}</strong></div>
    </section>

    <p v-if="loading" class="admin-send-card-batch-detail__tip">正在加载发卡批次详情...</p>
    <p v-if="errorMessage" class="admin-send-card-batch-detail__error">{{ errorMessage }}</p>

    <section class="admin-send-card-batch-detail__panel">
      <header class="admin-send-card-batch-detail__panel-header">
        <h2>逐条发卡日志</h2>
        <div class="admin-send-card-batch-detail__toolbar">
          <span>共 {{ total }} 条</span>
          <button
            data-testid="batch-retry-send-card"
            type="button"
            class="admin-send-card-batch-detail__button"
            :disabled="!selectedFailedReceiverIds.length"
            @click="batchRetrySelected"
          >
            批量重试失败记录
          </button>
        </div>
      </header>

      <div v-if="logs.length" class="admin-send-card-batch-detail__table">
        <article v-for="item in logs" :key="`${item.receiverId}-${item.createdAt}`" class="admin-send-card-batch-detail__row">
          <label class="admin-send-card-batch-detail__select">
            <input
              :data-testid="`select-send-log-${item.receiverId}`"
              type="checkbox"
              :checked="selectedReceiverIds.includes(item.receiverId)"
              :disabled="item.success"
              @change="toggleSelection(item.receiverId, ($event.target as HTMLInputElement).checked)"
            />
          </label>
          <div><span>接收人</span><strong>{{ item.receiverId }}</strong></div>
          <div><span>动作</span><strong>{{ item.operationType }}</strong></div>
          <div><span>结果</span><strong>{{ item.success ? 'success' : 'failed' }}</strong></div>
          <div><span>原始错误码</span><strong>{{ item.rawErrorCode || '-' }}</strong></div>
          <div><span>错误信息</span><strong>{{ item.errorMessage || '-' }}</strong></div>
        </article>
      </div>

      <p v-else-if="!loading" class="admin-send-card-batch-detail__tip">当前没有逐条发卡日志。</p>
    </section>
  </main>
</template>

<style scoped>
.admin-send-card-batch-detail {
  max-width: 78rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-send-card-batch-detail__hero,
.admin-send-card-batch-detail__meta,
.admin-send-card-batch-detail__panel {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-send-card-batch-detail__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-send-card-batch-detail__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-send-card-batch-detail__sub {
  color: #64748b;
}

.admin-send-card-batch-detail__link {
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-send-card-batch-detail__button {
  border-radius: 999px;
  padding: 0.75rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-send-card-batch-detail__meta {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-send-card-batch-detail__meta div,
.admin-send-card-batch-detail__row {
  border-radius: 1rem;
  background: rgba(248, 250, 252, 0.96);
}

.admin-send-card-batch-detail__meta div {
  padding: 0.95rem;
  display: grid;
  gap: 0.35rem;
}

.admin-send-card-batch-detail__panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.admin-send-card-batch-detail__toolbar {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.admin-send-card-batch-detail__table {
  display: grid;
  gap: 0.75rem;
}

.admin-send-card-batch-detail__row {
  display: grid;
  grid-template-columns: auto repeat(5, minmax(0, 1fr));
  gap: 0.75rem;
  padding: 1rem;
}

.admin-send-card-batch-detail__select {
  display: flex;
  align-items: center;
  justify-content: center;
}

.admin-send-card-batch-detail__select input {
  width: 1rem;
  height: 1rem;
}

.admin-send-card-batch-detail__tip,
.admin-send-card-batch-detail__row span,
.admin-send-card-batch-detail__meta span {
  color: #64748b;
  margin: 0;
}

.admin-send-card-batch-detail__error {
  color: #dc2626;
}

@media (max-width: 960px) {
  .admin-send-card-batch-detail__hero,
  .admin-send-card-batch-detail__meta,
  .admin-send-card-batch-detail__row {
    grid-template-columns: 1fr;
    display: grid;
  }

  .admin-send-card-batch-detail__panel-header,
  .admin-send-card-batch-detail__toolbar {
    display: grid;
    gap: 0.75rem;
  }
}
</style>
