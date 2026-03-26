<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { batchRetryImportJobs, listImportJobs, retryImportJob } from '../api/adminImportJob'
import AdminAsideCard from '../components/AdminAsideCard.vue'
import AdminEmptyState from '../components/AdminEmptyState.vue'
import type { ImportJobListItem } from '../types/adminImportJob'
import AdminPagination from '../components/AdminPagination.vue'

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
  pageNo: route.query.pageNo ? Number(route.query.pageNo) : 1,
  pageSize: route.query.pageSize ? Number(route.query.pageSize) : 20,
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
    pageNo: query.pageNo,
    pageSize: query.pageSize,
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

async function batchRetryJobs(jobIds: number[]) {
  if (!jobIds.length) return
  await batchRetryImportJobs(jobIds)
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
  <main class="admin-import-job-list admin-page">
    <section class="admin-import-job-list__hero admin-page__hero">
      <div>
        <p class="admin-import-job-list__eyebrow admin-page__eyebrow">导入任务巡检</p>
        <h1>题库导入任务</h1>
        <p class="admin-import-job-list__intro admin-page__intro">查看导入状态、失败行数与重试情况，快速定位题库导入异常。</p>
      </div>
      <div class="admin-page__hero-actions">
        <router-link class="admin-import-job-list__link" :to="{ name: 'admin-question-bank-list' }">返回题库列表</router-link>
      </div>
    </section>

    <section class="admin-import-job-list__filters">
      <div class="admin-page__filters-grid">
        <label>
          <span>文件关键字</span>
          <input v-model="query.keyword" placeholder="请输入文件名关键字" />
        </label>
        <label>
          <span>题库名称</span>
          <input v-model="query.bankName" placeholder="请输入题库名称" />
        </label>
        <label>
          <span>任务状态</span>
          <select v-model="query.jobStatus">
            <option value="">全部</option>
            <option value="processing">处理中</option>
            <option value="finished">已完成</option>
            <option value="failed">失败</option>
          </select>
        </label>
        <label>
          <span>题库类型</span>
          <select v-model="query.bankType">
            <option value="">全部</option>
            <option value="exam">考试题库</option>
            <option value="questionnaire">问卷题库</option>
          </select>
        </label>
        <label>
          <span>开始时间从</span>
          <input v-model="query.startedAtFrom" type="datetime-local" step="1" />
        </label>
        <label>
          <span>开始时间到</span>
          <input v-model="query.startedAtTo" type="datetime-local" step="1" />
        </label>
        <button type="button" class="admin-import-job-list__button" @click="handleQuery">查询</button>
      </div>
    </section>

    <section class="admin-page__metrics">
      <div class="admin-page__metric">
        <span>当前任务总数</span>
        <strong>{{ total }}</strong>
      </div>
      <div class="admin-page__metric">
        <span>当前页失败任务</span>
        <strong>{{ filteredFailedJobIds.length }}</strong>
      </div>
      <div class="admin-page__metric">
        <span>已选失败任务</span>
        <strong>{{ selectedFailedJobIds.length }}</strong>
      </div>
    </section>

    <section class="admin-page__split">
      <section class="admin-import-job-list__panel">
        <header class="admin-import-job-list__panel-header">
          <h2>任务列表</h2>
          <div class="admin-page__panel-actions">
            <span class="admin-page__panel-note">共 {{ total }} 条</span>
            <button data-testid="only-failed-import-jobs" type="button" class="admin-import-job-list__button" @click="showOnlyFailedJobs">只看失败任务</button>
            <button
              data-testid="batch-retry-filtered-import-jobs"
              type="button"
              class="admin-import-job-list__button"
              :disabled="!filteredFailedJobIds.length"
              @click="batchRetryJobs([...filteredFailedJobIds])"
            >
              按当前筛选重试失败任务
            </button>
            <button
              data-testid="batch-retry-import-jobs"
              type="button"
              class="admin-import-job-list__button"
              :disabled="!selectedFailedJobIds.length"
              @click="batchRetryJobs([...selectedFailedJobIds])"
            >
              批量重试失败任务
            </button>
          </div>
        </header>
        <p v-if="loading" class="admin-import-job-list__tip">正在加载导入任务...</p>
        <p v-if="errorMessage" class="admin-import-job-list__error">{{ errorMessage }}</p>

        <div v-if="records.length" class="admin-import-job-list__table">
          <div class="admin-page__table-head">
            <span>任务编号 / 文件 / 题库 / 状态 / 类型 / 成功失败统计</span>
            <span>支持批量重试与错误明细直达</span>
          </div>
          <article v-for="item in records" :key="item.jobId" class="admin-import-job-list__row admin-page__list-row">
            <label class="admin-import-job-list__select">
              <input
                :data-testid="`select-import-job-${item.jobId}`"
                type="checkbox"
                :checked="selectedJobIds.includes(item.jobId)"
                @change="toggleSelection(item.jobId, ($event.target as HTMLInputElement).checked)"
              />
            </label>
            <div class="admin-page__list-main" @click="goDetail(item.jobId)">
              <strong>#{{ item.jobId }} · {{ item.fileName }}</strong>
              <p>{{ item.bankName || '未绑定题库' }} / {{ item.fileType.toUpperCase() }}</p>
            </div>
            <div><span>状态</span><strong class="admin-page__tag">{{ item.jobStatus === 'processing' ? '处理中' : item.jobStatus === 'finished' ? '已完成' : '失败' }}</strong></div>
            <div><span>类型</span><strong>{{ item.bankType === 'exam' ? '考试题库' : '问卷题库' }}</strong></div>
            <div><span>成功/失败</span><strong>{{ item.successRows }}/{{ item.failedRows }}</strong></div>
            <div><span>重试次数</span><strong>{{ item.retryCount }}</strong></div>
            <div class="admin-page__list-actions">
              <button :data-testid="`detail-import-job-${item.jobId}`" type="button" @click.stop="goDetail(item.jobId)">错误明细</button>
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
          <AdminPagination
            :total="total"
            :page-no="query.pageNo"
            :page-size="query.pageSize"
            :current-size="records.length"
            @update:page-no="updatePageNo"
            @update:page-size="updatePageSize"
          />
        </div>

        <AdminEmptyState v-else-if="!loading" text="当前没有匹配的导入任务。" />
      </section>

      <aside class="admin-page__side-stack">
        <AdminAsideCard
          title="处理建议"
          description="导入任务建议先确认模板内容，再决定是否按当前筛选条件重试失败任务。"
          :items="[
            '失败任务建议先查看错误明细，再决定是否直接重试。',
            '同一题库连续失败时，请优先检查模板表头、题型和值域。',
            '时间范围和题库类型联动筛选更适合排查批量导入窗口。'
          ]"
        />
        <AdminAsideCard title="当前页概览">
          <dl class="admin-import-job-list__aside-metrics">
            <div><dt>失败任务</dt><dd>{{ filteredFailedJobIds.length }}</dd></div>
            <div><dt>选中失败</dt><dd>{{ selectedFailedJobIds.length }}</dd></div>
            <div><dt>分页容量</dt><dd>{{ query.pageSize }}</dd></div>
          </dl>
        </AdminAsideCard>
      </aside>
    </section>
  </main>
</template>

<style scoped>
.admin-import-job-list { max-width: 1280px; }
.admin-import-job-list__hero,
.admin-import-job-list__filters,
.admin-import-job-list__panel {
  background: #fff;
  border-radius: 4px;
  padding: 16px 20px;
  box-shadow: none;
  border: 1px solid #ebeef5;
}
.admin-import-job-list__hero { min-height: 96px; }
.admin-import-job-list__eyebrow { margin: 0; letter-spacing: .16em; text-transform: uppercase; color: #2563eb; font-size: .82rem; }
.admin-import-job-list__intro,.admin-import-job-list__tip { color: #64748b; }
.admin-import-job-list__button,.admin-import-job-list__link,.admin-import-job-list__panel button { border-radius: 4px; padding: 8px 14px; font-weight: 600; background: #fff; }
.admin-import-job-list__panel-header { display: flex; justify-content: space-between; align-items: center; }
.admin-import-job-list__row { grid-template-columns: auto 2fr repeat(4, 1fr) auto; }
.admin-import-job-list__select { display: flex; align-items: center; justify-content: center; }
.admin-import-job-list__select input { width: 1rem; height: 1rem; }
.admin-import-job-list__error { color: #dc2626; }
.admin-import-job-list__aside-metrics { display: grid; gap: 10px; margin: 0; }
.admin-import-job-list__aside-metrics div { display: flex; justify-content: space-between; gap: 12px; }
.admin-import-job-list__aside-metrics dt { color: #909399; }
.admin-import-job-list__aside-metrics dd { margin: 0; font-weight: 600; color: #303133; }
@media (max-width: 960px) {
  .admin-import-job-list__hero,
  .admin-import-job-list__row,
  .admin-import-job-list__panel-header {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
