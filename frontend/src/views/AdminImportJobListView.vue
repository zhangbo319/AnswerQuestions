<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { batchRetryImportJobs, listImportJobs, retryImportJob } from '../api/adminImportJob'
import type { ImportJobListItem } from '../types/adminImportJob'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const errorMessage = ref('')
const total = ref(0)
const records = ref<ImportJobListItem[]>([])
const selectedJobIds = ref<number[]>([])
const query = reactive({
  keyword: route.query.keyword ? String(route.query.keyword) : '',
  bankName: route.query.bankName ? String(route.query.bankName) : '',
  jobStatus: route.query.jobStatus ? String(route.query.jobStatus) : '',
  bankType: route.query.bankType ? String(route.query.bankType) : '',
  startedAtFrom: route.query.startedAtFrom ? String(route.query.startedAtFrom) : '',
  startedAtTo: route.query.startedAtTo ? String(route.query.startedAtTo) : '',
})

const selectedFailedJobIds = computed(() =>
  records.value.filter((item) => selectedJobIds.value.includes(item.jobId) && item.jobStatus === 'failed').map((item) => item.jobId),
)

const filteredFailedJobIds = computed(() => records.value.filter((item) => item.jobStatus === 'failed').map((item) => item.jobId))

function buildPayload() {
  return {
    keyword: query.keyword.trim() || undefined,
    bankName: query.bankName.trim() || undefined,
    jobStatus: query.jobStatus || undefined,
    bankType: query.bankType || undefined,
    startedAtFrom: query.startedAtFrom || undefined,
    startedAtTo: query.startedAtTo || undefined,
    pageNo: 1,
    pageSize: 20,
  }
}

async function syncRouteQuery() {
  await router.replace({
    name: 'admin-import-job-list',
    query: {
      keyword: query.keyword.trim() || undefined,
      bankName: query.bankName.trim() || undefined,
      jobStatus: query.jobStatus || undefined,
      bankType: query.bankType || undefined,
      startedAtFrom: query.startedAtFrom || undefined,
      startedAtTo: query.startedAtTo || undefined,
    },
  })
}

async function loadJobs() {
  loading.value = true
  errorMessage.value = ''
  try {
    await syncRouteQuery()
    const data = await listImportJobs(buildPayload())
    total.value = data.total
    records.value = data.records
    selectedJobIds.value = selectedJobIds.value.filter((jobId) => records.value.some((item) => item.jobId === jobId))
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载导入任务失败'
  } finally {
    loading.value = false
  }
}

async function goDetail(jobId: number) {
  await router.push({ name: 'admin-import-job-detail', params: { jobId: String(jobId) } })
}

async function goDetailFromAction(jobId: number) {
  await goDetail(jobId)
}

async function retryJob(jobId: number) {
  await retryImportJob(jobId)
  await loadJobs()
}

function toggleSelection(jobId: number, checked: boolean) {
  if (checked) {
    selectedJobIds.value = Array.from(new Set([...selectedJobIds.value, jobId]))
    return
  }
  selectedJobIds.value = selectedJobIds.value.filter((item) => item !== jobId)
}

async function batchRetryJobs() {
  if (!selectedFailedJobIds.value.length) return
  const retryIds = [...selectedFailedJobIds.value]
  await batchRetryImportJobs(retryIds)
  selectedJobIds.value = selectedJobIds.value.filter((jobId) => !retryIds.includes(jobId))
  await loadJobs()
}

async function batchRetryFilteredJobs() {
  if (!filteredFailedJobIds.value.length) return
  await batchRetryImportJobs([...filteredFailedJobIds.value])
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
  <main class="admin-import-job-list">
    <section class="admin-import-job-list__hero">
      <div>
        <p class="admin-import-job-list__eyebrow">Admin Import Jobs</p>
        <h1>题库导入任务</h1>
        <p class="admin-import-job-list__intro">查看导入状态、失败行数与重试情况，快速定位题库导入异常。</p>
      </div>
      <router-link class="admin-import-job-list__link" :to="{ name: 'admin-question-bank-list' }">
        返回题库列表
      </router-link>
    </section>

    <section class="admin-import-job-list__filters">
      <label>
        <span>文件关键字</span>
        <input v-model="query.keyword" placeholder="fileName" />
      </label>
      <label>
        <span>题库名称</span>
        <input v-model="query.bankName" placeholder="bankName" />
      </label>
      <label>
        <span>任务状态</span>
        <select v-model="query.jobStatus">
          <option value="">全部</option>
          <option value="processing">processing</option>
          <option value="finished">finished</option>
          <option value="failed">failed</option>
        </select>
      </label>
      <label>
        <span>题库类型</span>
        <select v-model="query.bankType">
          <option value="">全部</option>
          <option value="exam">exam</option>
          <option value="questionnaire">questionnaire</option>
        </select>
      </label>
      <label>
        <span>开始时间从</span>
        <input v-model="query.startedAtFrom" type="datetime-local" />
      </label>
      <label>
        <span>开始时间到</span>
        <input v-model="query.startedAtTo" type="datetime-local" />
      </label>
      <button type="button" class="admin-import-job-list__button" @click="loadJobs">刷新</button>
    </section>

    <section class="admin-import-job-list__panel">
      <header class="admin-import-job-list__panel-header">
        <h2>任务列表</h2>
        <div class="admin-import-job-list__toolbar">
        <span>共 {{ total }} 条</span>
        <button
          data-testid="only-failed-import-jobs"
          type="button"
          class="admin-import-job-list__button"
          @click="showOnlyFailedJobs"
        >
          只看失败任务
        </button>
        <button
          data-testid="batch-retry-filtered-import-jobs"
          type="button"
          class="admin-import-job-list__button"
          :disabled="!filteredFailedJobIds.length"
          @click="batchRetryFilteredJobs"
        >
          按当前筛选重试失败任务
        </button>
        <button
          data-testid="batch-retry-import-jobs"
          type="button"
          class="admin-import-job-list__button"
          :disabled="!selectedFailedJobIds.length"
          @click="batchRetryJobs"
          >
            批量重试失败任务
          </button>
        </div>
      </header>
      <p v-if="loading" class="admin-import-job-list__tip">正在加载导入任务...</p>
      <p v-if="errorMessage" class="admin-import-job-list__error">{{ errorMessage }}</p>

      <div v-if="records.length" class="admin-import-job-list__table">
        <article v-for="item in records" :key="item.jobId" class="admin-import-job-list__row">
          <label class="admin-import-job-list__select">
            <input
              :data-testid="`select-import-job-${item.jobId}`"
              type="checkbox"
              :checked="selectedJobIds.includes(item.jobId)"
              @change="toggleSelection(item.jobId, ($event.target as HTMLInputElement).checked)"
            />
          </label>
          <div class="admin-import-job-list__main" @click="goDetail(item.jobId)">
            <strong>#{{ item.jobId }} · {{ item.fileName }}</strong>
            <p>{{ item.bankName || '未绑定题库' }} / {{ item.fileType }}</p>
          </div>
          <div><span>状态</span><strong>{{ item.jobStatus }}</strong></div>
          <div><span>类型</span><strong>{{ item.bankType }}</strong></div>
          <div><span>成功/失败</span><strong>{{ item.successRows }}/{{ item.failedRows }}</strong></div>
          <div><span>重试次数</span><strong>{{ item.retryCount }}</strong></div>
          <div class="admin-import-job-list__actions">
            <button
              :data-testid="`detail-import-job-${item.jobId}`"
              type="button"
              @click.stop="goDetailFromAction(item.jobId)"
            >
              错误明细
            </button>
            <button
              v-if="item.jobStatus === 'failed'"
              :data-testid="`retry-import-job-${item.jobId}`"
              type="button"
              @click.stop="retryJob(item.jobId)"
            >
              重试
            </button>
          </div>
        </article>
      </div>

      <p v-else-if="!loading" class="admin-import-job-list__tip">当前没有匹配的导入任务。</p>
    </section>
  </main>
</template>

<style scoped>
.admin-import-job-list {
  max-width: 78rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-import-job-list__hero,
.admin-import-job-list__filters,
.admin-import-job-list__panel {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-import-job-list__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-import-job-list__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-import-job-list__intro {
  color: #64748b;
}

.admin-import-job-list__link,
.admin-import-job-list__button,
.admin-import-job-list__actions button {
  border-radius: 999px;
  padding: 0.75rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-import-job-list__filters {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-import-job-list__filters label {
  display: grid;
  gap: 0.45rem;
}

.admin-import-job-list__filters input,
.admin-import-job-list__filters select {
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 1rem;
  padding: 0.85rem 0.95rem;
}

.admin-import-job-list__filters span,
.admin-import-job-list__row span {
  color: #64748b;
  font-size: 0.84rem;
}

.admin-import-job-list__panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.admin-import-job-list__toolbar {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.admin-import-job-list__table {
  display: grid;
  gap: 0.75rem;
}

.admin-import-job-list__row {
  display: grid;
  grid-template-columns: auto 1.8fr repeat(4, 1fr) auto;
  gap: 0.75rem;
  padding: 1rem;
  border-radius: 1rem;
  background: rgba(248, 250, 252, 0.96);
}

.admin-import-job-list__select {
  display: flex;
  align-items: center;
  justify-content: center;
}

.admin-import-job-list__select input {
  width: 1rem;
  height: 1rem;
}

.admin-import-job-list__main {
  cursor: pointer;
}

.admin-import-job-list__actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.admin-import-job-list__tip,
.admin-import-job-list__main p {
  margin: 0;
  color: #64748b;
}

.admin-import-job-list__error {
  color: #dc2626;
}

@media (max-width: 960px) {
  .admin-import-job-list__hero,
  .admin-import-job-list__filters,
  .admin-import-job-list__row {
    grid-template-columns: 1fr;
    display: grid;
  }

  .admin-import-job-list__panel-header,
  .admin-import-job-list__toolbar {
    display: grid;
    gap: 0.75rem;
  }
}
</style>
