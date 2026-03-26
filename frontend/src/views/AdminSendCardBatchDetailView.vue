<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { batchRetrySendCards, getSendCardBatchSummary, listSendCardBatchLogs } from '../api/adminSessionSendCard'
import type { SessionSendCardBatchLogItem, SessionSendCardBatchSummary } from '../types/adminSessionSendCard'
import AdminPagination from '../components/AdminPagination.vue'
import AdminAsideCard from '../components/AdminAsideCard.vue'
import AdminEmptyState from '../components/AdminEmptyState.vue'

const route = useRoute()
const loading = ref(false)
const errorMessage = ref('')
const detail = ref<SessionSendCardBatchSummary | null>(null)
const logs = ref<SessionSendCardBatchLogItem[]>([])
const total = ref(0)
const selectedReceiverIds = ref<number[]>([])
const query = reactive({
  pageNo: route.query.pageNo ? Number(route.query.pageNo) : 1,
  pageSize: route.query.pageSize ? Number(route.query.pageSize) : 20,
})

function buildLogPayload() {
  return {
    batchNo: String(route.params.batchNo ?? ''),
    success: route.query.success === 'true' ? true : route.query.success === 'false' ? false : undefined,
    errorCode: route.query.errorCode ? Number(route.query.errorCode) : undefined,
    rawErrorCode: route.query.rawErrorCode ? String(route.query.rawErrorCode) : undefined,
    createdAtFrom: route.query.createdAtFrom ? String(route.query.createdAtFrom) : undefined,
    createdAtTo: route.query.createdAtTo ? String(route.query.createdAtTo) : undefined,
    pageNo: query.pageNo,
    pageSize: query.pageSize,
  }
}

const selectedFailedReceiverIds = computed(() =>
  logs.value.filter((item) => selectedReceiverIds.value.includes(item.receiverId) && !item.success).map((item) => item.receiverId),
)
const formatBatchStatus = (batchStatus?: string | null) => batchStatus === 'success' ? '成功' : batchStatus === 'partial_failed' ? '部分失败' : (batchStatus || '-')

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

function updatePageNo(pageNo: number) {
  query.pageNo = pageNo
  loadDetail()
}

function updatePageSize(pageSize: number) {
  query.pageSize = pageSize
  query.pageNo = 1
  loadDetail()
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
  <main class="admin-send-card-batch-detail admin-page">
    <section class="admin-send-card-batch-detail__hero admin-page__hero">
      <div>
        <p class="admin-send-card-batch-detail__eyebrow admin-page__eyebrow">发卡批次详情</p>
        <h1>{{ detail?.batchNo || '发卡批次详情' }}</h1>
        <p class="admin-send-card-batch-detail__sub admin-page__sub">sessionId：{{ detail?.sessionId || '-' }}</p>
      </div>
      <div class="admin-page__hero-actions">
        <router-link class="admin-send-card-batch-detail__link" :to="{ name: 'admin-send-card-batch-list' }">
          返回批次列表
        </router-link>
      </div>
    </section>

    <section v-if="detail" class="admin-send-card-batch-detail__meta admin-page__summary">
      <div class="admin-page__summary-item"><span>批次状态</span><strong>{{ formatBatchStatus(detail.batchStatus) }}</strong></div>
      <div class="admin-page__summary-item"><span>总数</span><strong>{{ detail.totalCount }}</strong></div>
      <div class="admin-page__summary-item"><span>成功</span><strong>{{ detail.successCount }}</strong></div>
      <div class="admin-page__summary-item"><span>失败</span><strong>{{ detail.failedCount }}</strong></div>
      <div class="admin-page__summary-item"><span>最近错误码</span><strong>{{ detail.latestRawErrorCode || detail.latestErrorCode || '-' }}</strong></div>
      <div class="admin-page__summary-item"><span>最近错误</span><strong>{{ detail.latestErrorMessage || '-' }}</strong></div>
    </section>

    <p v-if="loading" class="admin-send-card-batch-detail__tip">正在加载发卡批次详情...</p>
    <p v-if="errorMessage" class="admin-send-card-batch-detail__error">{{ errorMessage }}</p>

    <section class="admin-page__split">
      <section class="admin-send-card-batch-detail__panel">
        <header class="admin-send-card-batch-detail__panel-header">
          <div>
            <h2>逐条发卡日志</h2>
            <p class="admin-page__panel-note">共 {{ total }} 条，可直接筛查失败记录并批量重试。</p>
          </div>
          <div class="admin-send-card-batch-detail__toolbar admin-page__panel-actions">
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
          <article
            v-for="item in logs"
            :key="`${item.receiverId}-${item.createdAt}`"
            class="admin-send-card-batch-detail__row admin-page__list-row"
          >
            <label class="admin-send-card-batch-detail__select">
              <input
                :data-testid="`select-send-log-${item.receiverId}`"
                type="checkbox"
                :checked="selectedReceiverIds.includes(item.receiverId)"
                :disabled="item.success"
                @change="toggleSelection(item.receiverId, ($event.target as HTMLInputElement).checked)"
              />
            </label>
            <div class="admin-page__list-main">
              <strong>接收人 {{ item.receiverId }} · {{ item.operationType }}</strong>
              <p>{{ item.errorMessage || '发送成功，无错误信息。' }}</p>
            </div>
            <div class="admin-page__list-actions">
              <span class="admin-page__tag">{{ item.success ? '成功' : '失败' }}</span>
              <span class="admin-page__tag">{{ item.rawErrorCode || '-' }}</span>
              <span class="admin-page__tag">{{ item.createdAt }}</span>
            </div>
          </article>
          <AdminPagination
            :total="total"
            :page-no="query.pageNo"
            :page-size="query.pageSize"
            :current-size="logs.length"
            @update:page-no="updatePageNo"
            @update:page-size="updatePageSize"
          />
        </div>

        <AdminEmptyState v-else-if="!loading" text="当前没有逐条发卡日志。" />
      </section>

      <aside class="admin-page__side-stack">
        <AdminAsideCard
          title="排查建议"
          description="批次详情适合结合失败记录、原始错误码和时间排序快速定位异常接收人。"
          :items="[
            '失败记录可先筛选错误码，再批量重试当前选中接收人。',
            '连续失败时建议优先查看失败日志，而不是直接重复重试。',
            '若当前批次失败率异常升高，请回看批次列表中的最近错误摘要。'
          ]"
        />
        <AdminAsideCard v-if="detail" title="当前摘要">
          <dl class="admin-send-card-batch-detail__aside-metrics">
            <div><dt>失败记录</dt><dd>{{ detail.failedCount }}</dd></div>
            <div><dt>已选失败</dt><dd>{{ selectedFailedReceiverIds.length }}</dd></div>
            <div><dt>日志总数</dt><dd>{{ total }}</dd></div>
          </dl>
        </AdminAsideCard>
      </aside>
    </section>
  </main>
</template>

<style scoped>
.admin-send-card-batch-detail {
  max-width: 1360px;
}

.admin-send-card-batch-detail__panel {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 20px;
}

.admin-send-card-batch-detail__link {
  min-height: 32px;
  padding: 8px 15px;
  border-radius: 4px;
  font-weight: 500;
  border: 1px solid #dcdfe6;
  background: #fff;
  color: #606266;
}

.admin-send-card-batch-detail__button {
  min-height: 32px;
  padding: 8px 15px;
  border-radius: 4px;
  font-weight: 500;
  border: 1px solid #409eff;
  background: #409eff;
  color: #fff;
}

.admin-send-card-batch-detail__panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding-bottom: 14px;
  border-bottom: 1px solid #ebeef5;
}

.admin-send-card-batch-detail__toolbar {
  display: flex;
  align-items: center;
  gap: 8px;
}

.admin-send-card-batch-detail__table {
  display: grid;
  gap: 12px;
  margin-top: 16px;
}

.admin-send-card-batch-detail__row {
  grid-template-columns: auto minmax(0, 1fr) auto;
  align-items: center;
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

.admin-send-card-batch-detail__error {
  color: #dc2626;
}

.admin-send-card-batch-detail__aside-metrics {
  display: grid;
  gap: 10px;
  margin: 0;
}

.admin-send-card-batch-detail__aside-metrics div {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.admin-send-card-batch-detail__aside-metrics dt {
  color: #909399;
}

.admin-send-card-batch-detail__aside-metrics dd {
  margin: 0;
  font-weight: 600;
  color: #303133;
}

@media (max-width: 960px) {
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
