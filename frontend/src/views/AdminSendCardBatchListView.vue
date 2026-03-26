<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { listSendCardBatches } from '../api/adminSessionSendCard'
import AdminAsideCard from '../components/AdminAsideCard.vue'
import AdminEmptyState from '../components/AdminEmptyState.vue'
import type { SessionSendCardBatchSummary } from '../types/adminSessionSendCard'
import AdminPagination from '../components/AdminPagination.vue'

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
  pageNo: 1,
  pageSize: 20,
})

const failedBatchCount = computed(() => records.value.filter((item) => item.batchStatus === 'partial_failed').length)
const failedReceiverCount = computed(() => records.value.reduce((sum, item) => sum + item.failedCount, 0))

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
    pageNo: query.pageNo,
    pageSize: query.pageSize,
  }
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

async function applyFailedBatchFilter() {
  query.batchStatus = 'partial_failed'
  query.pageNo = 1
  await loadBatches()
}

function handleQuery() {
  query.pageNo = 1
  loadBatches()
}

function updatePageNo(pageNo: number) {
  query.pageNo = pageNo
  loadBatches()
}

function updatePageSize(pageSize: number) {
  query.pageSize = pageSize
  query.pageNo = 1
  loadBatches()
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
  <main class="admin-send-card-batch-list admin-page">
    <section class="admin-send-card-batch-list__hero admin-page__hero">
      <div>
        <p class="admin-send-card-batch-list__eyebrow admin-page__eyebrow">发卡批次巡检</p>
        <h1>发卡批次</h1>
        <p class="admin-send-card-batch-list__intro admin-page__intro">查看某场次的发卡批次聚合结果与最近失败原因。</p>
      </div>
      <div class="admin-page__hero-actions">
        <router-link class="admin-send-card-batch-list__link" :to="{ name: 'admin-session-list' }">返回场次列表</router-link>
      </div>
    </section>

    <section class="admin-send-card-batch-list__filters">
      <div class="admin-page__filters-grid">
        <label><span>场次 ID</span><input v-model="query.sessionId" placeholder="请输入场次ID" /></label>
        <label><span>批次号</span><input v-model="query.batchNo" placeholder="请输入批次号" /></label>
        <label>
          <span>批次状态</span>
          <select v-model="query.batchStatus">
            <option value="">全部</option>
            <option value="success">成功</option>
            <option value="partial_failed">部分失败</option>
          </select>
        </label>
        <label><span>错误码</span><input v-model="query.errorCode" placeholder="请输入错误码" /></label>
        <label><span>原始错误码</span><input v-model="query.rawErrorCode" placeholder="请输入原始错误码" /></label>
        <label><span>创建时间从</span><input v-model="query.createdAtFrom" type="datetime-local" step="1" /></label>
        <label><span>创建时间到</span><input v-model="query.createdAtTo" type="datetime-local" step="1" /></label>
        <button type="button" class="admin-send-card-batch-list__button" @click="handleQuery">查询</button>
        <button
          data-testid="filter-failed-batches"
          type="button"
          class="admin-send-card-batch-list__button admin-send-card-batch-list__button--warn"
          @click="applyFailedBatchFilter"
        >
          仅看失败批次
        </button>
      </div>
    </section>

    <section class="admin-page__metrics">
      <div class="admin-page__metric"><span>当前批次数</span><strong>{{ total }}</strong></div>
      <div class="admin-page__metric"><span>当前页失败批次</span><strong>{{ failedBatchCount }}</strong></div>
      <div class="admin-page__metric"><span>当前页总失败发送数</span><strong>{{ failedReceiverCount }}</strong></div>
    </section>

    <section class="admin-page__split">
      <section class="admin-send-card-batch-list__panel">
        <header class="admin-send-card-batch-list__panel-header">
          <h2>批次列表</h2>
          <span class="admin-page__panel-note">共 {{ total }} 条</span>
        </header>
        <p v-if="loading" class="admin-send-card-batch-list__tip">正在加载发卡批次...</p>
        <p v-if="errorMessage" class="admin-send-card-batch-list__error">{{ errorMessage }}</p>

        <div v-if="records.length" class="admin-send-card-batch-list__table">
          <div class="admin-page__table-head">
            <span>批次号 / 场次 / 成功失败统计 / 最近错误</span>
            <span>支持按失败批次快速跳转到失败日志</span>
          </div>
          <article v-for="item in records" :key="item.batchNo" class="admin-send-card-batch-list__row admin-page__list-row" @click="goDetail(item.batchNo)">
            <div class="admin-page__list-main">
              <strong>{{ item.batchNo }}</strong>
              <p>session {{ item.sessionId }}</p>
            </div>
            <div><span>状态</span><strong class="admin-page__tag">{{ item.batchStatus === 'success' ? '成功' : '部分失败' }}</strong></div>
            <div><span>成功/失败</span><strong>{{ item.successCount }}/{{ item.failedCount }}</strong></div>
            <div>
              <span>最近错误</span>
              <strong>{{ item.latestRawErrorCode || item.latestErrorCode || '-' }}<template v-if="item.latestErrorMessage"> / {{ item.latestErrorMessage }}</template></strong>
            </div>
            <div class="admin-page__list-actions">
              <button :data-testid="`detail-batch-${item.batchNo}`" type="button" @click.stop="goDetail(item.batchNo)">查看详情</button>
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
          <AdminPagination
            :total="total"
            :page-no="query.pageNo"
            :page-size="query.pageSize"
            :current-size="records.length"
            @update:page-no="updatePageNo"
            @update:page-size="updatePageSize"
          />
        </div>

        <AdminEmptyState v-else-if="!loading" text="当前没有匹配的发卡批次。" />
      </section>

      <aside class="admin-page__side-stack">
        <AdminAsideCard
          title="巡检建议"
          description="发卡批次优先按失败状态和错误码筛选，再进入失败日志定位具体接收人。"
          :items="[
            '失败批次建议先查看最近错误码，再决定是否进入详情重试。',
            '错误码与原始错误码联合筛选适合排查外部渠道异常。',
            '分页容量建议保持中等，便于快速切换不同场次的批次窗口。'
          ]"
        />
        <AdminAsideCard title="当前页概览">
          <dl class="admin-send-card-batch-list__aside-metrics">
            <div><dt>失败批次</dt><dd>{{ failedBatchCount }}</dd></div>
            <div><dt>失败发送数</dt><dd>{{ failedReceiverCount }}</dd></div>
            <div><dt>分页容量</dt><dd>{{ query.pageSize }}</dd></div>
          </dl>
        </AdminAsideCard>
      </aside>
    </section>
  </main>
</template>

<style scoped>
.admin-send-card-batch-list { max-width: 1280px; }
.admin-send-card-batch-list__hero,
.admin-send-card-batch-list__filters,
.admin-send-card-batch-list__panel {
  background: #fff;
  border-radius: 4px;
  padding: 16px 20px;
  box-shadow: none;
  border: 1px solid #ebeef5;
}
.admin-send-card-batch-list__hero { min-height: 96px; }
.admin-send-card-batch-list__eyebrow { margin: 0; letter-spacing: .16em; text-transform: uppercase; color: #2563eb; font-size: .82rem; }
.admin-send-card-batch-list__intro,.admin-send-card-batch-list__tip { color: #64748b; }
.admin-send-card-batch-list__button,.admin-send-card-batch-list__link,.admin-send-card-batch-list__panel button { border-radius: 4px; padding: 8px 14px; font-weight: 600; background: #fff; }
.admin-send-card-batch-list__panel-header { display: flex; justify-content: space-between; align-items: center; }
.admin-send-card-batch-list__row { grid-template-columns: 1.5fr repeat(3, 1fr) auto; }
.admin-send-card-batch-list__button--warn { color: #b45309; }
.admin-send-card-batch-list__error { color: #dc2626; }
.admin-send-card-batch-list__aside-metrics { display: grid; gap: 10px; margin: 0; }
.admin-send-card-batch-list__aside-metrics div { display: flex; justify-content: space-between; gap: 12px; }
.admin-send-card-batch-list__aside-metrics dt { color: #909399; }
.admin-send-card-batch-list__aside-metrics dd { margin: 0; font-weight: 600; color: #303133; }
@media (max-width: 960px) {
  .admin-send-card-batch-list__hero,
  .admin-send-card-batch-list__row,
  .admin-send-card-batch-list__panel-header {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
