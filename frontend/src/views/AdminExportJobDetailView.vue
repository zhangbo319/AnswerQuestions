<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getReportExportJobDetail, listReportExportJobLogs } from '../api/adminExportJob'
import type { ReportExportJobDetail, ReportExportJobLogItem } from '../types/adminExportJob'

const route = useRoute()
const loading = ref(false)
const errorMessage = ref('')
const detail = ref<ReportExportJobDetail | null>(null)
const logs = ref<ReportExportJobLogItem[]>([])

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
      listReportExportJobLogs(jobId),
    ])
    detail.value = detailData
    logs.value = logData
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载导出任务详情失败'
  } finally {
    loading.value = false
  }
}

onMounted(loadDetail)
</script>

<template>
  <main class="admin-export-job-detail">
    <section class="admin-export-job-detail__hero">
      <div>
        <p class="admin-export-job-detail__eyebrow">Admin Export Job Detail</p>
        <h1>导出任务 #{{ detail?.jobId || '-' }}</h1>
        <p class="admin-export-job-detail__sub">任务状态：{{ detail?.jobStatus || '-' }}</p>
      </div>
      <router-link class="admin-export-job-detail__link" :to="{ name: 'admin-export-job-list' }">
        返回导出任务列表
      </router-link>
    </section>

    <section v-if="detail" class="admin-export-job-detail__meta">
      <div><span>场次 ID</span><strong>{{ detail.sessionId }}</strong></div>
      <div><span>导出类型</span><strong>{{ detail.exportType }}</strong></div>
      <div><span>创建时间</span><strong>{{ detail.createdAt }}</strong></div>
      <div><span>完成时间</span><strong>{{ detail.finishedAt || '-' }}</strong></div>
      <div class="admin-export-job-detail__file"><span>文件路径</span><strong>{{ detail.fileUrl || '-' }}</strong></div>
    </section>

    <p v-if="loading" class="admin-export-job-detail__tip">正在加载导出任务详情...</p>
    <p v-if="errorMessage" class="admin-export-job-detail__error">{{ errorMessage }}</p>

    <section class="admin-export-job-detail__panel">
      <header class="admin-export-job-detail__panel-header">
        <h2>操作日志</h2>
        <span>{{ logs.length }} 条</span>
      </header>
      <div v-if="logs.length" class="admin-export-job-detail__table">
        <article v-for="log in logs" :key="log.logId" class="admin-export-job-detail__row">
          <div><strong>{{ log.operationType }}</strong><p>{{ log.createdAt }}</p></div>
          <div><span>operatorId</span><strong>{{ log.operatorId }}</strong></div>
          <div><span>内容</span><strong>{{ log.contentJson }}</strong></div>
        </article>
      </div>
    </section>
  </main>
</template>

<style scoped>
.admin-export-job-detail {
  max-width: 78rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-export-job-detail__hero,
.admin-export-job-detail__meta,
.admin-export-job-detail__panel {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-export-job-detail__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-export-job-detail__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-export-job-detail__sub {
  color: #64748b;
}

.admin-export-job-detail__link {
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-export-job-detail__meta {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-export-job-detail__meta div,
.admin-export-job-detail__row {
  border-radius: 1rem;
  background: rgba(248, 250, 252, 0.96);
}

.admin-export-job-detail__meta div {
  padding: 0.95rem;
  display: grid;
  gap: 0.35rem;
}

.admin-export-job-detail__file {
  grid-column: 1 / -1;
}

.admin-export-job-detail__panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.admin-export-job-detail__table {
  display: grid;
  gap: 0.75rem;
}

.admin-export-job-detail__row {
  display: grid;
  grid-template-columns: 1fr 1fr 2fr;
  gap: 0.75rem;
  padding: 1rem;
}

.admin-export-job-detail__tip,
.admin-export-job-detail__row p,
.admin-export-job-detail__row span,
.admin-export-job-detail__meta span {
  margin: 0;
  color: #64748b;
}

.admin-export-job-detail__error {
  color: #dc2626;
}

@media (max-width: 960px) {
  .admin-export-job-detail__hero,
  .admin-export-job-detail__meta,
  .admin-export-job-detail__row {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
