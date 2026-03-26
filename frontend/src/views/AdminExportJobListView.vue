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
import AdminAsideCard from '../components/AdminAsideCard.vue'
import AdminEmptyState from '../components/AdminEmptyState.vue'
import type { ReportExportJobListItem } from '../types/adminExportJob'
import AdminPagination from '../components/AdminPagination.vue'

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
  pageNo: route.query.pageNo ? Number(route.query.pageNo) : 1,
  pageSize: route.query.pageSize ? Number(route.query.pageSize) : 20,
})

const selectedProcessingJobIds = computed(() =>
  records.value.filter((item) => selectedJobIds.value.includes(item.jobId) && item.jobStatus === 'processing').map((item) => item.jobId),
)
const selectedFailedJobIds = computed(() =>
  records.value.filter((item) => selectedJobIds.value.includes(item.jobId) && item.jobStatus === 'failed').map((item) => item.jobId),
)
const filteredProcessingJobIds = computed(() => records.value.filter((item) => item.jobStatus === 'processing').map((item) => item.jobId))
const filteredFailedJobIds = computed(() => records.value.filter((item) => item.jobStatus === 'failed').map((item) => item.jobId))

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
    pageNo: query.pageNo,
    pageSize: query.pageSize,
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
      pageNo: query.pageNo > 1 ? String(query.pageNo) : undefined,
      pageSize: query.pageSize !== 20 ? String(query.pageSize) : undefined,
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

async function batchCancelJobs(jobIds: number[]) {
  if (!jobIds.length) return
  await batchCancelReportExportJobs(jobIds)
  selectedJobIds.value = selectedJobIds.value.filter((jobId) => !jobIds.includes(jobId))
  await loadJobs()
}

async function batchRetryJobs(jobIds: number[]) {
  if (!jobIds.length) return
  await batchRetryReportExportJobs(jobIds)
  selectedJobIds.value = selectedJobIds.value.filter((jobId) => !jobIds.includes(jobId))
  await loadJobs()
}

async function showOnlyFailedJobs() {
  query.jobStatus = 'failed'
  query.pageNo = 1
  await loadJobs()
}

function handleQuery() {
  query.pageNo = 1
  loadJobs()
}

function updatePageNo(pageNo: number) {
  query.pageNo = pageNo
  loadJobs()
}

function updatePageSize(pageSize: number) {
  query.pageSize = pageSize
  query.pageNo = 1
  loadJobs()
}

onMounted(loadJobs)
</script>

<template>
  <main class="admin-export-job-list admin-page">
    <section class="admin-export-job-list__hero admin-page__hero">
      <div>
        <p class="admin-export-job-list__eyebrow admin-page__eyebrow">导出任务巡检</p>
        <h1>导出任务</h1>
        <p class="admin-export-job-list__intro admin-page__intro">查看报表导出任务状态，处理失败或处理中任务。</p>
      </div>
      <div class="admin-page__hero-actions">
        <router-link class="admin-export-job-list__link" :to="{ name: 'admin-session-list' }">返回场次列表</router-link>
      </div>
    </section>

    <section class="admin-export-job-list__filters">
      <div class="admin-page__filters-grid">
        <label><span>场次 ID</span><input v-model="query.sessionId" placeholder="请输入场次ID" /></label>
        <label>
          <span>导出类型</span>
          <select v-model="query.exportType">
            <option value="">全部</option>
            <option value="report">报表导出</option>
          </select>
        </label>
        <label>
          <span>任务状态</span>
          <select v-model="query.jobStatus">
            <option value="">全部</option>
            <option value="processing">处理中</option>
            <option value="finished">已完成</option>
            <option value="failed">失败</option>
            <option value="cancelled">已取消</option>
          </select>
        </label>
        <label><span>创建人</span><input v-model="query.createdBy" placeholder="请输入创建人ID" /></label>
        <label><span>创建时间从</span><input v-model="query.createdAtFrom" type="datetime-local" step="1" /></label>
        <label><span>创建时间到</span><input v-model="query.createdAtTo" type="datetime-local" step="1" /></label>
        <label><span>完成时间从</span><input v-model="query.finishedAtFrom" type="datetime-local" step="1" /></label>
        <label><span>完成时间到</span><input v-model="query.finishedAtTo" type="datetime-local" step="1" /></label>
        <button type="button" class="admin-export-job-list__button" @click="handleQuery">查询</button>
      </div>
    </section>

    <section class="admin-page__metrics">
      <div class="admin-page__metric"><span>当前任务总数</span><strong>{{ total }}</strong></div>
      <div class="admin-page__metric"><span>当前页处理中</span><strong>{{ filteredProcessingJobIds.length }}</strong></div>
      <div class="admin-page__metric"><span>当前页失败任务</span><strong>{{ filteredFailedJobIds.length }}</strong></div>
      <div class="admin-page__metric"><span>已选任务</span><strong>{{ selectedJobIds.length }}</strong></div>
    </section>

    <section class="admin-page__split">
      <section class="admin-export-job-list__panel">
        <header class="admin-export-job-list__panel-header">
          <h2>任务列表</h2>
          <div class="admin-page__panel-actions">
            <span class="admin-page__panel-note">共 {{ total }} 条</span>
            <button data-testid="only-failed-export-jobs" type="button" class="admin-export-job-list__button" @click="showOnlyFailedJobs">只看失败任务</button>
            <button
              data-testid="batch-cancel-filtered-jobs"
              type="button"
              class="admin-export-job-list__button"
              :disabled="!filteredProcessingJobIds.length"
              @click="batchCancelJobs([...filteredProcessingJobIds])"
            >
              按当前筛选取消处理中任务
            </button>
            <button
              data-testid="batch-retry-filtered-jobs"
              type="button"
              class="admin-export-job-list__button"
              :disabled="!filteredFailedJobIds.length"
              @click="batchRetryJobs([...filteredFailedJobIds])"
            >
              按当前筛选重试失败任务
            </button>
            <button
              data-testid="batch-cancel-jobs"
              type="button"
              class="admin-export-job-list__button"
              :disabled="!selectedProcessingJobIds.length"
              @click="batchCancelJobs([...selectedProcessingJobIds])"
            >
              批量取消处理中任务
            </button>
            <button
              data-testid="batch-retry-jobs"
              type="button"
              class="admin-export-job-list__button"
              :disabled="!selectedFailedJobIds.length"
              @click="batchRetryJobs([...selectedFailedJobIds])"
            >
              批量重试失败任务
            </button>
          </div>
        </header>
        <p v-if="loading" class="admin-export-job-list__tip">正在加载导出任务...</p>
        <p v-if="errorMessage" class="admin-export-job-list__error">{{ errorMessage }}</p>

        <div v-if="records.length" class="admin-export-job-list__table">
          <div class="admin-page__table-head">
            <span>任务编号 / 场次 / 类型 / 状态 / 时间 / 操作</span>
            <span>支持当前筛选条件下一键取消或重试</span>
          </div>
          <article v-for="item in records" :key="item.jobId" class="admin-export-job-list__row admin-page__list-row">
            <label class="admin-export-job-list__select">
              <input
                :data-testid="`select-job-${item.jobId}`"
                type="checkbox"
                :checked="selectedJobIds.includes(item.jobId)"
                @change="toggleSelection(item.jobId, ($event.target as HTMLInputElement).checked)"
              />
            </label>
            <div class="admin-page__list-main" @click="goDetail(item.jobId)">
              <strong>#{{ item.jobId }}</strong>
              <p>场次 {{ item.sessionId }} / {{ item.exportType === 'report' ? '报表导出' : item.exportType === 'summary' ? '汇总报表' : item.exportType }}</p>
            </div>
            <div><span>状态</span><strong class="admin-page__tag">{{ item.jobStatus === 'processing' ? '处理中' : item.jobStatus === 'finished' ? '已完成' : item.jobStatus === 'failed' ? '失败' : '已取消' }}</strong></div>
            <div><span>创建时间</span><strong>{{ item.createdAt }}</strong></div>
            <div><span>完成时间</span><strong>{{ item.finishedAt || '-' }}</strong></div>
            <div class="admin-page__list-actions">
              <button :data-testid="`detail-job-${item.jobId}`" type="button" @click.stop="goDetail(item.jobId)">详情/日志</button>
              <button v-if="item.jobStatus === 'processing'" :data-testid="`cancel-job-${item.jobId}`" type="button" @click.stop="cancelJob(item.jobId)">取消</button>
              <button v-if="item.jobStatus === 'failed'" :data-testid="`retry-job-${item.jobId}`" type="button" @click.stop="retryJob(item.jobId)">重试</button>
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

        <AdminEmptyState v-else-if="!loading" text="当前没有匹配的导出任务。" />
      </section>

      <aside class="admin-page__side-stack">
        <AdminAsideCard
          title="处理建议"
          description="导出任务建议先按状态与时间筛选，再决定当前筛选条件下的一键取消或重试。"
          :items="[
            '失败任务可先进入详情/日志查看导出文件生成阶段的异常。',
            '处理中任务若长期未结束，建议优先取消后重新触发。',
            '完成时间筛选适合按单次导出窗口定位异常批次。'
          ]"
        />
        <AdminAsideCard title="当前页概览">
          <dl class="admin-export-job-list__aside-metrics">
            <div><dt>处理中</dt><dd>{{ filteredProcessingJobIds.length }}</dd></div>
            <div><dt>失败任务</dt><dd>{{ filteredFailedJobIds.length }}</dd></div>
            <div><dt>已选任务</dt><dd>{{ selectedJobIds.length }}</dd></div>
          </dl>
        </AdminAsideCard>
      </aside>
    </section>
  </main>
</template>

<style scoped>
.admin-export-job-list { max-width: 1280px; }
.admin-export-job-list__hero,
.admin-export-job-list__filters,
.admin-export-job-list__panel {
  background: #fff;
  border-radius: 4px;
  padding: 16px 20px;
  box-shadow: none;
  border: 1px solid #ebeef5;
}
.admin-export-job-list__hero { min-height: 96px; }
.admin-export-job-list__eyebrow { margin: 0; letter-spacing: .16em; text-transform: uppercase; color: #2563eb; font-size: .82rem; }
.admin-export-job-list__intro,.admin-export-job-list__tip { color: #64748b; }
.admin-export-job-list__button,.admin-export-job-list__link,.admin-export-job-list__panel button { border-radius: 4px; padding: 8px 14px; font-weight: 600; background: #fff; }
.admin-export-job-list__panel-header { display: flex; justify-content: space-between; align-items: center; }
.admin-export-job-list__row { grid-template-columns: auto 2fr repeat(3, 1fr) auto; }
.admin-export-job-list__select { display: flex; align-items: center; justify-content: center; }
.admin-export-job-list__error { color: #dc2626; }
.admin-export-job-list__aside-metrics { display: grid; gap: 10px; margin: 0; }
.admin-export-job-list__aside-metrics div { display: flex; justify-content: space-between; gap: 12px; }
.admin-export-job-list__aside-metrics dt { color: #909399; }
.admin-export-job-list__aside-metrics dd { margin: 0; font-weight: 600; color: #303133; }
@media (max-width: 960px) {
  .admin-export-job-list__hero,
  .admin-export-job-list__row,
  .admin-export-job-list__panel-header {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
