<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import AdminAsideCard from '../components/AdminAsideCard.vue'
import { batchRetryImportJobs, listImportJobs } from '../api/adminImportJob'
import { batchRetryReportExportJobs, listReportExportJobs } from '../api/adminExportJob'
import { batchRetrySendCards, listSendCardBatchLogs, listSendCardBatches } from '../api/adminSessionSendCard'
import type { ImportJobListItem } from '../types/adminImportJob'
import type { ReportExportJobListItem } from '../types/adminExportJob'
import type { SessionSendCardBatchSummary } from '../types/adminSessionSendCard'
import { hasAdminPerm } from '../utils/adminAuth'

const loading = ref(false)
const errorMessage = ref('')
const actionMessage = ref('')

const importTotal = ref(0)
const failedImportTotal = ref(0)
const importJobs = ref<ImportJobListItem[]>([])
const failedImportJobs = ref<ImportJobListItem[]>([])

const batchTotal = ref(0)
const failedBatchTotal = ref(0)
const sendCardBatches = ref<SessionSendCardBatchSummary[]>([])
const failedSendCardBatches = ref<SessionSendCardBatchSummary[]>([])

const exportTotal = ref(0)
const failedExportTotal = ref(0)
const exportJobs = ref<ReportExportJobListItem[]>([])
const failedExportJobs = ref<ReportExportJobListItem[]>([])

const totalFailedCount = computed(() => failedImportTotal.value + failedBatchTotal.value + failedExportTotal.value)
const canRetryTasks = computed(() => hasAdminPerm('task:center:retry'))

function formatFailureRate(total: number, failed: number) {
  if (!total) return '0%'
  return `${Math.round((failed / total) * 100)}%`
}

const importFailureRate = computed(() => formatFailureRate(importTotal.value, failedImportTotal.value))
const batchFailureRate = computed(() => formatFailureRate(batchTotal.value, failedBatchTotal.value))
const exportFailureRate = computed(() => formatFailureRate(exportTotal.value, failedExportTotal.value))

async function loadTaskCenter() {
  loading.value = true
  errorMessage.value = ''
  try {
    const [importData, failedImportData, batchData, failedBatchData, exportData, failedExportData] = await Promise.all([
      listImportJobs({
        pageNo: 1,
        pageSize: 3,
        jobStatus: undefined,
        keyword: undefined,
        bankName: undefined,
        bankType: undefined,
      }),
      listImportJobs({
        pageNo: 1,
        pageSize: 10,
        jobStatus: 'failed',
        keyword: undefined,
        bankName: undefined,
        bankType: undefined,
      }),
      listSendCardBatches({
        pageNo: 1,
        pageSize: 3,
        sessionId: undefined,
        batchNo: undefined,
        hasFailed: undefined,
        errorCode: undefined,
        rawErrorCode: undefined,
        batchStatus: undefined,
      }),
      listSendCardBatches({
        pageNo: 1,
        pageSize: 10,
        sessionId: undefined,
        batchNo: undefined,
        hasFailed: undefined,
        errorCode: undefined,
        rawErrorCode: undefined,
        batchStatus: 'partial_failed',
      }),
      listReportExportJobs({
        pageNo: 1,
        pageSize: 3,
        sessionId: undefined,
        exportType: undefined,
        jobStatus: undefined,
      }),
      listReportExportJobs({
        pageNo: 1,
        pageSize: 10,
        sessionId: undefined,
        exportType: undefined,
        jobStatus: 'failed',
      }),
    ])
    importTotal.value = importData.total
    failedImportTotal.value = failedImportData.total
    importJobs.value = importData.records
    failedImportJobs.value = failedImportData.records
    batchTotal.value = batchData.total
    failedBatchTotal.value = failedBatchData.total
    sendCardBatches.value = batchData.records
    failedSendCardBatches.value = failedBatchData.records
    exportTotal.value = exportData.total
    failedExportTotal.value = failedExportData.total
    exportJobs.value = exportData.records
    failedExportJobs.value = failedExportData.records
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载任务中心失败'
  } finally {
    loading.value = false
  }
}

async function retryFailedImports() {
  const jobIds = failedImportJobs.value.map((item) => item.jobId)
  if (!jobIds.length) return
  const result = await batchRetryImportJobs(jobIds)
  actionMessage.value = `最近失败导入已提交 ${result.submittedCount} 条重试`
  await loadTaskCenter()
}

async function retryFailedExports() {
  const jobIds = failedExportJobs.value.map((item) => item.jobId)
  if (!jobIds.length) return
  const result = await batchRetryReportExportJobs(jobIds)
  actionMessage.value = `最近失败导出已提交 ${result.submittedCount} 条重试`
  await loadTaskCenter()
}

async function retryFailedSendCards() {
  if (!failedSendCardBatches.value.length) return
  const receiverIds = new Set<number>()
  for (const batch of failedSendCardBatches.value) {
    const logData = await listSendCardBatchLogs({
      batchNo: batch.batchNo,
      success: false,
      errorCode: undefined,
      rawErrorCode: undefined,
      createdAtFrom: undefined,
      createdAtTo: undefined,
      pageNo: 1,
      pageSize: 100,
    })
    logData.records.forEach((item) => {
      if (!item.success) {
        receiverIds.add(item.receiverId)
      }
    })
  }
  if (!receiverIds.size) return
  const result = await batchRetrySendCards([...receiverIds])
  actionMessage.value = `最近失败发卡已提交 ${result.totalCount} 条重试`
  await loadTaskCenter()
}

async function retryAllFailedTasks() {
  const importJobIds = failedImportJobs.value.map((item) => item.jobId)
  const exportJobIds = failedExportJobs.value.map((item) => item.jobId)
  const receiverIds = new Set<number>()

  for (const batch of failedSendCardBatches.value) {
    const logData = await listSendCardBatchLogs({
      batchNo: batch.batchNo,
      success: false,
      errorCode: undefined,
      rawErrorCode: undefined,
      createdAtFrom: undefined,
      createdAtTo: undefined,
      pageNo: 1,
      pageSize: 100,
    })
    logData.records.forEach((item) => {
      if (!item.success) {
        receiverIds.add(item.receiverId)
      }
    })
  }

  const importSubmitted = importJobIds.length ? (await batchRetryImportJobs(importJobIds)).submittedCount : 0
  const exportSubmitted = exportJobIds.length ? (await batchRetryReportExportJobs(exportJobIds)).submittedCount : 0
  const sendCardSubmitted = receiverIds.size ? (await batchRetrySendCards([...receiverIds])).totalCount : 0

  actionMessage.value = `异常任务处理结果：导入 ${importSubmitted} 条，导出 ${exportSubmitted} 条，发卡 ${sendCardSubmitted} 条`
  await loadTaskCenter()
}

onMounted(loadTaskCenter)
</script>

<template>
  <main class="admin-task-center admin-page">
    <section class="admin-task-center__hero admin-page__hero">
      <div>
        <p class="admin-task-center__eyebrow admin-page__eyebrow">任务中心总览</p>
        <h1>任务中心</h1>
        <p class="admin-task-center__intro admin-page__intro">集中查看导入任务、发卡批次和导出任务，适合分享和巡检当前后台执行状态。</p>
      </div>
      <button type="button" class="admin-task-center__button" @click="loadTaskCenter">查询</button>
    </section>

    <p v-if="loading" class="admin-task-center__tip">正在加载任务中心...</p>
    <p v-if="errorMessage" class="admin-task-center__error">{{ errorMessage }}</p>
    <p v-if="actionMessage" class="admin-task-center__success">{{ actionMessage }}</p>

    <section class="admin-task-center__overview admin-task-center__panel">
      <header class="admin-task-center__panel-header">
        <div>
          <h2>系统任务概览</h2>
          <span>先看指标，再决定处理动作</span>
        </div>
      </header>
      <div class="admin-task-center__summary-grid">
        <article class="admin-task-center__summary-card admin-task-center__summary-card--total">
          <strong>待处理异常任务</strong>
          <span>{{ totalFailedCount }} 条</span>
        </article>
        <router-link
          class="admin-task-center__summary-card"
          data-testid="task-center-failed-import-link"
          :to="{ name: 'admin-import-job-list', query: { jobStatus: 'failed' } }"
        >
          <strong>失败导入</strong>
          <span>{{ failedImportTotal }} 条</span>
        </router-link>
        <router-link
          class="admin-task-center__summary-card"
          data-testid="task-center-failed-batch-link"
          :to="{ name: 'admin-send-card-batch-list', query: { batchStatus: 'partial_failed' } }"
        >
          <strong>失败发卡</strong>
          <span>{{ failedBatchTotal }} 条</span>
        </router-link>
        <router-link
          class="admin-task-center__summary-card"
          data-testid="task-center-failed-export-link"
          :to="{ name: 'admin-export-job-list', query: { jobStatus: 'failed' } }"
        >
          <strong>失败导出</strong>
          <span>{{ failedExportTotal }} 条</span>
        </router-link>
      </div>
      <div class="admin-task-center__trend-grid">
        <article class="admin-task-center__trend-card">
          <strong>异常率概览</strong>
          <span>帮助快速判断当前任务健康度</span>
        </article>
        <article class="admin-task-center__trend-card">
          <strong>导入异常率</strong>
          <span>{{ importFailureRate }}</span>
        </article>
        <article class="admin-task-center__trend-card">
          <strong>发卡异常率</strong>
          <span>{{ batchFailureRate }}</span>
        </article>
        <article class="admin-task-center__trend-card">
          <strong>导出异常率</strong>
          <span>{{ exportFailureRate }}</span>
        </article>
      </div>
    </section>

    <section class="admin-task-center__actions admin-task-center__panel">
      <header class="admin-task-center__panel-header">
        <div>
          <h2>快捷处理</h2>
          <span>操作按钮与指标拆开，避免混排</span>
        </div>
      </header>
      <div class="admin-task-center__action-grid">
        <button
          v-if="canRetryTasks"
          data-testid="task-center-retry-all"
          type="button"
          class="admin-task-center__button"
          :disabled="!totalFailedCount"
          @click="retryAllFailedTasks"
        >
          一键处理全部异常任务
        </button>
        <button
          v-if="canRetryTasks"
          data-testid="task-center-retry-imports"
          type="button"
          class="admin-task-center__summary-action"
          :disabled="!failedImportJobs.length"
          @click="retryFailedImports"
        >
          一键重试最近失败导入
        </button>
        <button
          v-if="canRetryTasks"
          data-testid="task-center-retry-send-cards"
          type="button"
          class="admin-task-center__summary-action"
          :disabled="!failedSendCardBatches.length"
          @click="retryFailedSendCards"
        >
          一键重试最近失败发卡
        </button>
        <button
          v-if="canRetryTasks"
          data-testid="task-center-retry-exports"
          type="button"
          class="admin-task-center__summary-action"
          :disabled="!failedExportJobs.length"
          @click="retryFailedExports"
        >
          一键重试最近失败导出
        </button>
      </div>
    </section>

    <section class="admin-page__split">
      <div class="admin-page__side-stack">
        <section class="admin-task-center__grid">
          <article class="admin-task-center__panel">
        <header class="admin-task-center__panel-header">
          <div>
            <h2>题库导入任务</h2>
            <span>共 {{ importTotal }} 条</span>
          </div>
          <router-link class="admin-task-center__link" :to="{ name: 'admin-import-job-list' }">
            查看全部导入任务
          </router-link>
        </header>
        <div v-if="importJobs.length" class="admin-task-center__items">
          <article v-for="item in importJobs" :key="item.jobId" class="admin-task-center__item">
            <strong>#{{ item.jobId }} · {{ item.fileName }}</strong>
            <p>{{ item.bankName || '未绑定题库' }}</p>
            <span>{{ item.jobStatus }} / {{ item.successRows }} / {{ item.failedRows }}</span>
          </article>
        </div>
        <div v-if="failedImportJobs.length" class="admin-task-center__failed-list">
          <h3>最近失败导入</h3>
          <router-link
            v-for="item in failedImportJobs.slice(0, 3)"
            :key="item.jobId"
            class="admin-task-center__failed-link"
            :data-testid="`task-center-import-detail-${item.jobId}`"
            :to="{ name: 'admin-import-job-detail', params: { jobId: String(item.jobId) } }"
          >
            <strong>#{{ item.jobId }}</strong>
            <span>{{ item.fileName }} / {{ item.failedRows }} 条失败</span>
          </router-link>
        </div>
          </article>

          <article class="admin-task-center__panel">
        <header class="admin-task-center__panel-header">
          <div>
            <h2>发卡批次</h2>
            <span>共 {{ batchTotal }} 条</span>
          </div>
          <router-link class="admin-task-center__link" :to="{ name: 'admin-send-card-batch-list' }">
            查看全部发卡批次
          </router-link>
        </header>
        <div v-if="sendCardBatches.length" class="admin-task-center__items">
          <article v-for="item in sendCardBatches" :key="item.batchNo" class="admin-task-center__item">
            <strong>{{ item.batchNo }}</strong>
            <p>session {{ item.sessionId }}</p>
            <span>{{ item.batchStatus }} / {{ item.successCount }} / {{ item.failedCount }}</span>
          </article>
        </div>
        <div v-if="failedSendCardBatches.length" class="admin-task-center__failed-list">
          <h3>最近失败发卡</h3>
          <router-link
            v-for="item in failedSendCardBatches.slice(0, 3)"
            :key="item.batchNo"
            class="admin-task-center__failed-link"
            :data-testid="`task-center-batch-detail-${item.batchNo}`"
            :to="{ name: 'admin-send-card-batch-detail', params: { batchNo: item.batchNo } }"
          >
            <strong>{{ item.batchNo }}</strong>
            <span>失败 {{ item.failedCount }} 条 / {{ item.latestRawErrorCode || item.latestErrorMessage || '-' }}</span>
          </router-link>
        </div>
          </article>

          <article class="admin-task-center__panel">
        <header class="admin-task-center__panel-header">
          <div>
            <h2>导出任务</h2>
            <span>共 {{ exportTotal }} 条</span>
          </div>
          <router-link class="admin-task-center__link" :to="{ name: 'admin-export-job-list' }">
            查看全部导出任务
          </router-link>
        </header>
        <div v-if="exportJobs.length" class="admin-task-center__items">
          <article v-for="item in exportJobs" :key="item.jobId" class="admin-task-center__item">
            <strong>#{{ item.jobId }} · {{ item.exportType }}</strong>
            <p>session {{ item.sessionId }}</p>
            <span>{{ item.jobStatus }}</span>
          </article>
        </div>
        <div v-if="failedExportJobs.length" class="admin-task-center__failed-list">
          <h3>最近失败导出</h3>
          <router-link
            v-for="item in failedExportJobs.slice(0, 3)"
            :key="item.jobId"
            class="admin-task-center__failed-link"
            :data-testid="`task-center-export-detail-${item.jobId}`"
            :to="{ name: 'admin-export-job-detail', params: { jobId: String(item.jobId) } }"
          >
            <strong>#{{ item.jobId }}</strong>
            <span>session {{ item.sessionId }} / {{ item.exportType }}</span>
          </router-link>
        </div>
          </article>
        </section>
      </div>

      <div class="admin-page__side-stack">
        <AdminAsideCard
          title="巡检建议"
          description="建议先查看异常率，再处理失败任务，最后进入详情页核对错误明细。"
          :items="[
            '导入失败优先确认模板和字段映射。',
            '发卡失败优先查看批次日志里的错误码与原始错误码。',
            '导出失败建议先查日志，再决定重试还是取消。'
          ]"
        />
        <AdminAsideCard title="当前总览" description="这里汇总最近任务总量，适合和中间分组任务区交叉查看。">
          <div class="admin-task-center__aside-metrics">
            <div class="admin-page__metric">
              <span>导入总量</span>
              <strong>{{ importTotal }}</strong>
            </div>
            <div class="admin-page__metric">
              <span>发卡总量</span>
              <strong>{{ batchTotal }}</strong>
            </div>
            <div class="admin-page__metric">
              <span>导出总量</span>
              <strong>{{ exportTotal }}</strong>
            </div>
          </div>
        </AdminAsideCard>
      </div>
    </section>
  </main>
</template>

<style scoped>
.admin-task-center {
  max-width: 78rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-task-center__hero,
.admin-task-center__panel {
  background: #fff;
  border-radius: 4px;
  padding: 1.25rem;
  border: 1px solid #ebeef5;
  box-shadow: none;
}

.admin-task-center__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-task-center__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-task-center__intro {
  color: #909399;
}

.admin-task-center__button,
.admin-task-center__link {
  border-radius: 4px;
  padding: 0.75rem 1rem;
  font-weight: 500;
  background: #fff;
  border: 1px solid #dcdfe6;
  color: #606266;
}

.admin-task-center__grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 1rem;
}

.admin-task-center__aside-metrics {
  margin-top: 12px;
  display: grid;
  gap: 10px;
}

.admin-task-center__panel--summary {
  grid-column: 1 / -1;
}

.admin-task-center__panel-header {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
  align-items: flex-start;
}

.admin-task-center__items {
  display: grid;
  gap: 0.75rem;
}

.admin-task-center__summary-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 0.75rem;
}

.admin-task-center__trend-grid {
  margin-top: 0.85rem;
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0.75rem;
}

.admin-task-center__summary-card {
  border-radius: 4px;
  background: #fef0f0;
  padding: 1rem;
  display: grid;
  gap: 0.35rem;
  box-shadow: none;
  border: 1px solid #fde2e2;
}

.admin-task-center__summary-card strong {
  color: #f56c6c;
}

.admin-task-center__summary-card span {
  color: #909399;
}

.admin-task-center__summary-card--total {
  background: #ecf5ff;
  box-shadow: none;
  border: 1px solid #d9ecff;
}

.admin-task-center__summary-card--total strong,
.admin-task-center__summary-card--total span {
  color: #409eff;
}

.admin-task-center__summary-action {
  border-radius: 4px;
  border: 1px solid #409eff;
  background: #409eff;
  color: #fff;
  font-weight: 600;
  padding: 0.85rem 1rem;
}

.admin-task-center__trend-card {
  border-radius: 4px;
  background: #fafafa;
  padding: 1rem;
  display: grid;
  gap: 0.35rem;
  box-shadow: none;
  border: 1px solid #ebeef5;
}

.admin-task-center__trend-card strong {
  color: #0f172a;
}

.admin-task-center__trend-card span {
  color: #475569;
}

.admin-task-center__item {
  border-radius: 4px;
  background: #fafafa;
  padding: 1rem;
  display: grid;
  gap: 0.35rem;
  border: 1px solid #ebeef5;
}

.admin-task-center__tip,
.admin-task-center__error,
.admin-task-center__item p,
.admin-task-center__item span,
.admin-task-center__panel-header span {
  margin: 0;
  color: #909399;
}

.admin-task-center__error {
  color: #dc2626;
}

.admin-task-center__success {
  margin: 0;
  color: #67c23a;
  background: #f0f9eb;
  border-radius: 4px;
  padding: 0.85rem 1rem;
  border: 1px solid #e1f3d8;
}

.admin-task-center__failed-list {
  margin-top: 0.9rem;
  display: grid;
  gap: 0.65rem;
}

.admin-task-center__failed-list h3 {
  margin: 0;
  font-size: 0.95rem;
}

.admin-task-center__failed-link {
  display: grid;
  gap: 0.2rem;
  border-radius: 4px;
  background: #fef0f0;
  padding: 0.9rem 1rem;
  border: 1px solid #fde2e2;
}

.admin-task-center__failed-link strong {
  color: #f56c6c;
}

.admin-task-center__failed-link span {
  color: #909399;
}

@media (max-width: 960px) {
  .admin-task-center__hero,
  .admin-task-center__grid,
  .admin-task-center__summary-grid,
  .admin-task-center__trend-grid {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
