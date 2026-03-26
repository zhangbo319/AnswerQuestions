<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getReportExportJobDetail, listReportExportJobLogsByQuery } from '../api/adminExportJob'
import type { ReportExportJobDetail, ReportExportJobLogItem } from '../types/adminExportJob'
import AdminPagination from '../components/AdminPagination.vue'
import AdminAsideCard from '../components/AdminAsideCard.vue'
import AdminEmptyState from '../components/AdminEmptyState.vue'

const route = useRoute()
const loading = ref(false)
const errorMessage = ref('')
const detail = ref<ReportExportJobDetail | null>(null)
const logs = ref<ReportExportJobLogItem[]>([])
const total = ref(0)
const query = reactive({
  pageNo: 1,
  pageSize: 20,
})
const formatJobStatus = (jobStatus?: string | null) => {
  if (jobStatus === 'processing') return '处理中'
  if (jobStatus === 'finished') return '已完成'
  if (jobStatus === 'failed') return '失败'
  if (jobStatus === 'cancelled') return '已取消'
  return jobStatus || '-'
}
const formatExportType = (exportType?: string | null) => exportType === 'report' ? '报表导出' : (exportType || '-')

async function loadDetail() {
  const jobId = Number(route.params.jobId ?? 0)
  if (!jobId) {
    errorMessage.value = '缺少导出任务 ID'
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    const [detailData, logData] = await Promise.all([
      getReportExportJobDetail(jobId),
      listReportExportJobLogsByQuery({
        jobId,
        operationType: undefined,
        createdAtFrom: undefined,
        createdAtTo: undefined,
        pageNo: query.pageNo,
        pageSize: query.pageSize,
      }),
    ])
    detail.value = detailData
    logs.value = logData.records
    total.value = logData.total
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载导出任务详情失败'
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

onMounted(loadDetail)
</script>

<template>
  <main class="admin-export-job-detail admin-page">
    <section class="admin-export-job-detail__hero admin-page__hero">
      <div>
        <p class="admin-export-job-detail__eyebrow admin-page__eyebrow">导出任务详情</p>
        <h1>导出任务 #{{ detail?.jobId || '-' }}</h1>
        <p class="admin-export-job-detail__sub admin-page__sub">任务状态：{{ formatJobStatus(detail?.jobStatus) }}</p>
      </div>
      <div class="admin-page__hero-actions">
        <router-link class="admin-export-job-detail__link" :to="{ name: 'admin-export-job-list' }">
          返回导出任务列表
        </router-link>
      </div>
    </section>

    <section v-if="detail" class="admin-export-job-detail__meta admin-page__summary">
      <div class="admin-page__summary-item"><span>场次 ID</span><strong>{{ detail.sessionId }}</strong></div>
      <div class="admin-page__summary-item"><span>导出类型</span><strong>{{ formatExportType(detail.exportType) }}</strong></div>
      <div class="admin-page__summary-item"><span>创建时间</span><strong>{{ detail.createdAt }}</strong></div>
      <div class="admin-page__summary-item"><span>完成时间</span><strong>{{ detail.finishedAt || '-' }}</strong></div>
      <div class="admin-page__summary-item admin-export-job-detail__file"><span>文件路径</span><strong>{{ detail.fileUrl || '-' }}</strong></div>
    </section>

    <p v-if="loading" class="admin-export-job-detail__tip">正在加载导出任务详情...</p>
    <p v-if="errorMessage" class="admin-export-job-detail__error">{{ errorMessage }}</p>

    <section class="admin-page__split">
      <section class="admin-export-job-detail__panel">
        <header class="admin-export-job-detail__panel-header">
          <div>
            <h2>操作日志</h2>
            <p class="admin-page__panel-note">共 {{ total }} 条，展示导出任务处理过程。</p>
          </div>
        </header>
        <div v-if="logs.length" class="admin-export-job-detail__table">
          <article v-for="log in logs" :key="log.logId" class="admin-export-job-detail__row admin-page__list-row">
            <div class="admin-page__list-main">
              <strong>{{ log.operationType }}</strong>
              <p>{{ log.contentJson }}</p>
            </div>
            <div class="admin-page__list-actions">
              <span class="admin-page__tag">{{ log.createdAt }}</span>
              <span class="admin-page__tag">operatorId {{ log.operatorId }}</span>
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
        <AdminEmptyState v-else-if="!loading" text="当前没有导出任务日志。" />
      </section>

      <aside class="admin-page__side-stack">
        <AdminAsideCard
          title="排查建议"
          description="导出任务优先关注状态流转、日志时间和文件路径，必要时再对照报表触发动作。"
          :items="[
            '处理中长时间不结束时，建议先回到列表页取消后再重试。',
            '已完成但文件路径为空时，应重点检查文件生成或回写链路。',
            '失败任务建议结合操作日志确认是提交、执行还是收尾阶段异常。'
          ]"
        />
        <AdminAsideCard v-if="detail" title="当前摘要">
          <dl class="admin-export-job-detail__aside-metrics">
            <div><dt>任务状态</dt><dd>{{ formatJobStatus(detail.jobStatus) }}</dd></div>
            <div><dt>日志条数</dt><dd>{{ total }}</dd></div>
            <div><dt>导出类型</dt><dd>{{ formatExportType(detail.exportType) }}</dd></div>
          </dl>
        </AdminAsideCard>
      </aside>
    </section>
  </main>
</template>

<style scoped>
.admin-export-job-detail {
  max-width: 1360px;
}

.admin-export-job-detail__panel {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 20px;
}

.admin-export-job-detail__link {
  min-height: 32px;
  padding: 8px 15px;
  border-radius: 4px;
  font-weight: 500;
  border: 1px solid #dcdfe6;
  background: #fff;
  color: #606266;
}

.admin-export-job-detail__file {
  grid-column: 1 / -1;
}

.admin-export-job-detail__panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding-bottom: 14px;
  border-bottom: 1px solid #ebeef5;
}

.admin-export-job-detail__table {
  display: grid;
  gap: 12px;
  margin-top: 16px;
}

.admin-export-job-detail__row {
  grid-template-columns: minmax(0, 1fr) auto;
}

.admin-export-job-detail__error {
  color: #dc2626;
}

.admin-export-job-detail__aside-metrics {
  display: grid;
  gap: 10px;
  margin: 0;
}

.admin-export-job-detail__aside-metrics div {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.admin-export-job-detail__aside-metrics dt {
  color: #909399;
}

.admin-export-job-detail__aside-metrics dd {
  margin: 0;
  font-weight: 600;
  color: #303133;
}

@media (max-width: 960px) {
  .admin-export-job-detail__panel-header,
  .admin-export-job-detail__row {
    display: grid;
    grid-template-columns: 1fr;
  }
}
</style>
