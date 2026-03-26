<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import {
  exportImportJobErrors,
  getImportJobDetail,
  listImportJobErrors,
} from '../api/adminImportJob'
import type {
  ImportJobDetail,
  ImportJobErrorExportResult,
  ImportJobErrorItem,
} from '../types/adminImportJob'

const route = useRoute()
const loading = ref(false)
const errorMessage = ref('')
const detail = ref<ImportJobDetail | null>(null)
const errors = ref<ImportJobErrorItem[]>([])
const errorTotal = ref(0)
const exportResult = ref<ImportJobErrorExportResult | null>(null)

async function loadDetail() {
  const jobId = Number(route.params.jobId ?? 0)
  if (!jobId) {
    errorMessage.value = '缺少导入任务 ID'
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    const [detailData, errorData] = await Promise.all([
      getImportJobDetail(jobId),
      listImportJobErrors({
        jobId,
        rowNo: undefined,
        columnName: undefined,
        pageNo: 1,
        pageSize: 20,
      }),
    ])
    detail.value = detailData
    errors.value = errorData.records
    errorTotal.value = errorData.total
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载导入任务详情失败'
  } finally {
    loading.value = false
  }
}

async function exportErrors() {
  if (!detail.value) {
    return
  }
  exportResult.value = await exportImportJobErrors(detail.value.jobId)
}

onMounted(loadDetail)
</script>

<template>
  <main class="admin-import-job-detail">
    <section class="admin-import-job-detail__hero">
      <div>
        <p class="admin-import-job-detail__eyebrow">Admin Import Job Detail</p>
        <h1>{{ detail?.fileName || '导入任务详情' }}</h1>
        <p class="admin-import-job-detail__sub">任务 ID：{{ detail?.jobId || '-' }}</p>
      </div>
      <router-link class="admin-import-job-detail__link" :to="{ name: 'admin-import-job-list' }">
        返回导入任务列表
      </router-link>
    </section>

    <section v-if="detail" class="admin-import-job-detail__meta">
      <div><span>状态</span><strong>{{ detail.jobStatus }}</strong></div>
      <div><span>题库名称</span><strong>{{ detail.bankName || '-' }}</strong></div>
      <div><span>成功行数</span><strong>{{ detail.successRows }}</strong></div>
      <div><span>失败行数</span><strong>{{ detail.failedRows }}</strong></div>
      <div><span>开始时间</span><strong>{{ detail.startedAt || '-' }}</strong></div>
      <div><span>结束时间</span><strong>{{ detail.finishedAt || '-' }}</strong></div>
    </section>

    <p v-if="loading" class="admin-import-job-detail__tip">正在加载导入任务详情...</p>
    <p v-if="errorMessage" class="admin-import-job-detail__error">{{ errorMessage }}</p>

    <section v-if="detail" class="admin-import-job-detail__panel">
      <header class="admin-import-job-detail__panel-header">
        <div>
          <h2>错误明细</h2>
          <span>共 {{ errorTotal }} 条</span>
        </div>
        <button
          data-testid="export-import-errors"
          type="button"
          class="admin-import-job-detail__button"
          @click="exportErrors"
        >
          导出错误文件
        </button>
      </header>

      <div v-if="exportResult" class="admin-import-job-detail__export">
        <strong>{{ exportResult.fileName }}</strong>
        <p>{{ exportResult.filePath }}</p>
      </div>

      <div v-if="errors.length" class="admin-import-job-detail__table">
        <article v-for="item in errors" :key="item.id" class="admin-import-job-detail__row">
          <div><span>行号</span><strong>{{ item.rowNo }}</strong></div>
          <div><span>字段</span><strong>{{ item.columnName }}</strong></div>
          <div><span>错误信息</span><strong>{{ item.errorMessage }}</strong></div>
        </article>
      </div>

      <p v-else-if="!loading" class="admin-import-job-detail__tip">当前没有错误明细。</p>
    </section>
  </main>
</template>

<style scoped>
.admin-import-job-detail {
  max-width: 78rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-import-job-detail__hero,
.admin-import-job-detail__meta,
.admin-import-job-detail__panel {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-import-job-detail__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-import-job-detail__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-import-job-detail__sub {
  color: #64748b;
}

.admin-import-job-detail__link,
.admin-import-job-detail__button {
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-import-job-detail__meta {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-import-job-detail__meta div,
.admin-import-job-detail__row,
.admin-import-job-detail__export {
  border-radius: 1rem;
  background: rgba(248, 250, 252, 0.96);
}

.admin-import-job-detail__meta div,
.admin-import-job-detail__export {
  padding: 0.95rem;
  display: grid;
  gap: 0.35rem;
}

.admin-import-job-detail__panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
}

.admin-import-job-detail__table {
  display: grid;
  gap: 0.75rem;
}

.admin-import-job-detail__row {
  display: grid;
  grid-template-columns: 0.7fr 1fr 2fr;
  gap: 0.75rem;
  padding: 1rem;
}

.admin-import-job-detail__tip,
.admin-import-job-detail__row span,
.admin-import-job-detail__meta span,
.admin-import-job-detail__export p {
  margin: 0;
  color: #64748b;
}

.admin-import-job-detail__error {
  color: #dc2626;
}

@media (max-width: 960px) {
  .admin-import-job-detail__hero,
  .admin-import-job-detail__meta,
  .admin-import-job-detail__row {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
