<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  batchCancelReportExportJobs,
  batchRetryReportExportJobs,
  cancelReportExportJob,
  listReportExportJobs,
  retryReportExportJob,
} from '../api/adminExportJob'
import type { ReportExportJobListItem } from '../types/adminExportJob'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const errorMessage = ref('')
const total = ref(0)
const records = ref<ReportExportJobListItem[]>([])
const selectedJobIds = ref<number[]>([])
const query = reactive({
  sessionId: route.query.sessionId ? String(route.query.sessionId) : '',
  exportType: route.query.exportType ? String(route.query.exportType) : '',
  jobStatus: route.query.jobStatus ? String(route.query.jobStatus) : '',
  createdBy: route.query.createdBy ? String(route.query.createdBy) : '',
  createdAtFrom: route.query.createdAtFrom ? String(route.query.createdAtFrom) : '',
  createdAtTo: route.query.createdAtTo ? String(route.query.createdAtTo) : '',
  finishedAtFrom: route.query.finishedAtFrom ? String(route.query.finishedAtFrom) : '',
  finishedAtTo: route.query.finishedAtTo ? String(route.query.finishedAtTo) : '',
})

const selectedProcessingJobIds = computed(() =>
  records.value.filter((item) => selectedJobIds.value.includes(item.jobId) && item.jobStatus === 'processing').map((item) => item.jobId),
)

const selectedFailedJobIds = computed(() =>
  records.value.filter((item) => selectedJobIds.value.includes(item.jobId) && item.jobStatus === 'failed').map((item) => item.jobId),
)

const filteredProcessingJobIds = computed(() =>
  records.value.filter((item) => item.jobStatus === 'processing').map((item) => item.jobId),
)

const filteredFailedJobIds = computed(() =>
  records.value.filter((item) => item.jobStatus === 'failed').map((item) => item.jobId),
)

function buildPayload() {
  return {
    sessionId: query.sessionId ? Number(query.sessionId) : undefined,
    exportType: query.exportType || undefined,
    jobStatus: query.jobStatus || undefined,
    createdBy: query.createdBy ? Number(query.createdBy) : undefined,
    createdAtFrom: query.createdAtFrom || undefined,
    createdAtTo: query.createdAtTo || undefined,
    finishedAtFrom: query.finishedAtFrom || undefined,
    finishedAtTo: query.finishedAtTo || undefined,
    pageNo: 1,
    pageSize: 20,
  }
}

async function syncRouteQuery() {
  await router.replace({
    name: 'admin-export-job-list',
    query: {
      sessionId: query.sessionId || undefined,
      exportType: query.exportType || undefined,
      jobStatus: query.jobStatus || undefined,
      createdBy: query.createdBy || undefined,
      createdAtFrom: query.createdAtFrom || undefined,
      createdAtTo: query.createdAtTo || undefined,
      finishedAtFrom: query.finishedAtFrom || undefined,
      finishedAtTo: query.finishedAtTo || undefined,
    },
  })
}

async function loadJobs() {
  loading.value = true
  errorMessage.value = ''
  try {
    await syncRouteQuery()
    const data = await listReportExportJobs(buildPayload())
    total.value = data.total
    records.value = data.records
    selectedJobIds.value = selectedJobIds.value.filter((jobId) => records.value.some((item) => item.jobId === jobId))
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载导出任务失败'
  } finally {
    loading.value = false
  }
}

async function goDetail(jobId: number) {
  await router.push({ name: 'admin-export-job-detail', params: { jobId: String(jobId) } })
}

async function goDetailFromAction(jobId: number) {
  await goDetail(jobId)
}

async function retryJob(jobId: number) {
  await retryReportExportJob(jobId)
  await loadJobs()
}

async function cancelJob(jobId: number) {
  await cancelReportExportJob(jobId)
  await loadJobs()
}

function toggleSelection(jobId: number, checked: boolean) {
  if (checked) {
    selectedJobIds.value = Array.from(new Set([...selectedJobIds.value, jobId]))
    return
  }
  selectedJobIds.value = selectedJobIds.value.filter((item) => item !== jobId)
}

async function batchCancelJobs() {
  if (!selectedProcessingJobIds.value.length) return
  await batchCancelReportExportJobs(selectedProcessingJobIds.value)
  selectedJobIds.value = selectedJobIds.value.filter((jobId) => !selectedProcessingJobIds.value.includes(jobId))
  await loadJobs()
}

async function batchRetryJobs() {
  if (!selectedFailedJobIds.value.length) return
  await batchRetryReportExportJobs(selectedFailedJobIds.value)
  selectedJobIds.value = selectedJobIds.value.filter((jobId) => !selectedFailedJobIds.value.includes(jobId))
  await loadJobs()
}

async function batchCancelFilteredJobs() {
  if (!filteredProcessingJobIds.value.length) return
  await batchCancelReportExportJobs([...filteredProcessingJobIds.value])
  selectedJobIds.value = selectedJobIds.value.filter((jobId) => !filteredProcessingJobIds.value.includes(jobId))
  await loadJobs()
}

async function batchRetryFilteredJobs() {
  if (!filteredFailedJobIds.value.length) return
  await batchRetryReportExportJobs([...filteredFailedJobIds.value])
  selectedJobIds.value = selectedJobIds.value.filter((jobId) => !filteredFailedJobIds.value.includes(jobId))
  await loadJobs()
}

async function showOnlyFailedJobs() {
  query.jobStatus = 'failed'
  await loadJobs()
}

onMounted(loadJobs)
</script>

<template>
  <main class="admin-export-job-list">
    <section class="admin-export-job-list__hero">
      <div>
        <p class="admin-export-job-list__eyebrow">Admin Export Jobs</p>
        <h1>导出任务</h1>
        <p class="admin-export-job-list__intro">查看报表导出任务状态，处理失败或处理中任务。</p>
      </div>
      <router-link class="admin-export-job-list__link" :to="{ name: 'admin-session-list' }">
        返回场次列表
      </router-link>
    </section>

    <section class="admin-export-job-list__filters">
      <label>
        <span>场次 ID</span>
        <input v-model="query.sessionId" placeholder="sessionId" />
      </label>
      <label>
        <span>导出类型</span>
        <input v-model="query.exportType" placeholder="summary" />
      </label>
      <label>
        <span>任务状态</span>
        <select v-model="query.jobStatus">
          <option value="">全部</option>
          <option value="processing">processing</option>
          <option value="finished">finished</option>
          <option value="failed">failed</option>
          <option value="cancelled">cancelled</option>
        </select>
      </label>
      <label>
        <span>创建人</span>
        <input v-model="query.createdBy" placeholder="createdBy" />
      </label>
      <label>
        <span>创建时间从</span>
        <input v-model="query.createdAtFrom" type="datetime-local" />
      </label>
      <label>
        <span>创建时间到</span>
        <input v-model="query.createdAtTo" type="datetime-local" />
      </label>
      <label>
        <span>完成时间从</span>
        <input v-model="query.finishedAtFrom" type="datetime-local" />
      </label>
      <label>
        <span>完成时间到</span>
        <input v-model="query.finishedAtTo" type="datetime-local" />
      </label>
      <button type="button" class="admin-export-job-list__button" @click="loadJobs">刷新</button>
    </section>

    <section class="admin-export-job-list__panel">
      <header class="admin-export-job-list__panel-header">
        <h2>任务列表</h2>
        <div class="admin-export-job-list__toolbar">
          <span>共 {{ total }} 条</span>
          <button
            data-testid="only-failed-export-jobs"
            type="button"
            class="admin-export-job-list__button"
            @click="showOnlyFailedJobs"
          >
            只看失败任务
          </button>
          <button
            data-testid="batch-cancel-filtered-jobs"
            type="button"
            class="admin-export-job-list__button"
            :disabled="!filteredProcessingJobIds.length"
            @click="batchCancelFilteredJobs"
          >
            按当前筛选取消处理中任务
          </button>
          <button
            data-testid="batch-retry-filtered-jobs"
            type="button"
            class="admin-export-job-list__button"
            :disabled="!filteredFailedJobIds.length"
            @click="batchRetryFilteredJobs"
          >
            按当前筛选重试失败任务
          </button>
          <button
            data-testid="batch-cancel-jobs"
            type="button"
            class="admin-export-job-list__button"
            :disabled="!selectedProcessingJobIds.length"
            @click="batchCancelJobs"
          >
            批量取消处理中任务
          </button>
          <button
            data-testid="batch-retry-jobs"
            type="button"
            class="admin-export-job-list__button"
            :disabled="!selectedFailedJobIds.length"
            @click="batchRetryJobs"
          >
            批量重试失败任务
          </button>
        </div>
      </header>

      <p v-if="loading" class="admin-export-job-list__tip">正在加载导出任务...</p>
      <p v-if="errorMessage" class="admin-export-job-list__error">{{ errorMessage }}</p>

      <div v-if="records.length" class="admin-export-job-list__table">
        <article v-for="item in records" :key="item.jobId" class="admin-export-job-list__row">
          <label class="admin-export-job-list__select">
            <input
              :data-testid="`select-job-${item.jobId}`"
              type="checkbox"
              :checked="selectedJobIds.includes(item.jobId)"
              @change="toggleSelection(item.jobId, ($event.target as HTMLInputElement).checked)"
            />
          </label>
          <div class="admin-export-job-list__main" @click="goDetail(item.jobId)">
            <strong>#{{ item.jobId }}</strong>
            <p>session {{ item.sessionId }} / {{ item.exportType }}</p>
          </div>
          <div><span>状态</span><strong>{{ item.jobStatus }}</strong></div>
          <div><span>创建时间</span><strong>{{ item.createdAt }}</strong></div>
          <div><span>完成时间</span><strong>{{ item.finishedAt || '-' }}</strong></div>
          <div class="admin-export-job-list__actions">
            <button
              :data-testid="`detail-job-${item.jobId}`"
              type="button"
              @click.stop="goDetailFromAction(item.jobId)"
            >
              详情/日志
            </button>
            <button
              v-if="item.jobStatus === 'processing'"
              :data-testid="`cancel-job-${item.jobId}`"
              type="button"
              @click.stop="cancelJob(item.jobId)"
            >
              取消
            </button>
            <button
              v-if="item.jobStatus === 'failed'"
              :data-testid="`retry-job-${item.jobId}`"
              type="button"
              @click.stop="retryJob(item.jobId)"
            >
              重试
            </button>
          </div>
        </article>
      </div>

      <p v-else-if="!loading" class="admin-export-job-list__tip">当前没有匹配的导出任务。</p>
    </section>
  </main>
</template>

<style scoped>
.admin-export-job-list {
  max-width: 76rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-export-job-list__hero,
.admin-export-job-list__filters,
.admin-export-job-list__panel {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-export-job-list__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-export-job-list__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-export-job-list__intro {
  color: #64748b;
}

.admin-export-job-list__link,
.admin-export-job-list__button,
.admin-export-job-list__actions button {
  border-radius: 999px;
  padding: 0.75rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-export-job-list__filters {
  display: grid;
  grid-template-columns: repeat(9, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-export-job-list__filters label {
  display: grid;
  gap: 0.45rem;
}

.admin-export-job-list__filters input,
.admin-export-job-list__filters select {
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 1rem;
  padding: 0.85rem 0.95rem;
}

.admin-export-job-list__filters span,
.admin-export-job-list__row span {
  color: #64748b;
  font-size: 0.84rem;
}

.admin-export-job-list__panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.admin-export-job-list__toolbar {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.admin-export-job-list__table {
  display: grid;
  gap: 0.75rem;
}

.admin-export-job-list__row {
  display: grid;
  grid-template-columns: auto 1.5fr repeat(3, 1fr) auto;
  gap: 0.75rem;
  padding: 1rem;
  border-radius: 1rem;
  background: rgba(248, 250, 252, 0.96);
}

.admin-export-job-list__select {
  display: flex;
  align-items: center;
  justify-content: center;
}

.admin-export-job-list__select input {
  width: 1rem;
  height: 1rem;
}

.admin-export-job-list__main {
  cursor: pointer;
}

.admin-export-job-list__actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.admin-export-job-list__tip,
.admin-export-job-list__main p {
  margin: 0;
  color: #64748b;
}

.admin-export-job-list__error {
  color: #dc2626;
}

@media (max-width: 960px) {
  .admin-export-job-list__hero,
  .admin-export-job-list__filters,
  .admin-export-job-list__row {
    grid-template-columns: 1fr;
    display: grid;
  }

  .admin-export-job-list__panel-header,
  .admin-export-job-list__toolbar {
    display: grid;
    gap: 0.75rem;
  }
}
</style>
