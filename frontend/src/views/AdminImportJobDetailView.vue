<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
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
import AdminPagination from '../components/AdminPagination.vue'
import AdminAsideCard from '../components/AdminAsideCard.vue'
import AdminEmptyState from '../components/AdminEmptyState.vue'

const route = useRoute()
const loading = ref(false)
const errorMessage = ref('')
const detail = ref<ImportJobDetail | null>(null)
const errors = ref<ImportJobErrorItem[]>([])
const errorTotal = ref(0)
const exportResult = ref<ImportJobErrorExportResult | null>(null)
const query = reactive({
  pageNo: 1,
  pageSize: 20,
})
const formatJobStatus = (jobStatus?: string | null) => {
  if (jobStatus === 'processing') return '处理中'
  if (jobStatus === 'finished') return '已完成'
  if (jobStatus === 'failed') return '失败'
  return jobStatus || '-'
}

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
        pageNo: query.pageNo,
        pageSize: query.pageSize,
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

function updatePageNo(pageNo: number) {
  query.pageNo = pageNo
  loadDetail()
}

function updatePageSize(pageSize: number) {
  query.pageSize = pageSize
  query.pageNo = 1
  loadDetail()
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
  <main class="admin-import-job-detail admin-page">
    <section class="admin-import-job-detail__hero admin-page__hero">
      <div>
        <p class="admin-import-job-detail__eyebrow admin-page__eyebrow">导入任务详情</p>
        <h1>{{ detail?.fileName || '导入任务详情' }}</h1>
        <p class="admin-import-job-detail__sub admin-page__sub">任务 ID：{{ detail?.jobId || '-' }}</p>
      </div>
      <div class="admin-page__hero-actions">
        <router-link class="admin-import-job-detail__link" :to="{ name: 'admin-import-job-list' }">
          返回导入任务列表
        </router-link>
      </div>
    </section>

    <section v-if="detail" class="admin-import-job-detail__meta admin-page__summary">
      <div class="admin-page__summary-item"><span>状态</span><strong>{{ formatJobStatus(detail.jobStatus) }}</strong></div>
      <div class="admin-page__summary-item"><span>题库名称</span><strong>{{ detail.bankName || '-' }}</strong></div>
      <div class="admin-page__summary-item"><span>成功行数</span><strong>{{ detail.successRows }}</strong></div>
      <div class="admin-page__summary-item"><span>失败行数</span><strong>{{ detail.failedRows }}</strong></div>
      <div class="admin-page__summary-item"><span>开始时间</span><strong>{{ detail.startedAt || '-' }}</strong></div>
      <div class="admin-page__summary-item"><span>结束时间</span><strong>{{ detail.finishedAt || '-' }}</strong></div>
    </section>

    <p v-if="loading" class="admin-import-job-detail__tip">正在加载导入任务详情...</p>
    <p v-if="errorMessage" class="admin-import-job-detail__error">{{ errorMessage }}</p>

    <section v-if="detail" class="admin-page__split">
      <section class="admin-import-job-detail__panel">
        <header class="admin-import-job-detail__panel-header">
          <div>
            <h2>错误明细</h2>
            <p class="admin-page__panel-note">共 {{ errorTotal }} 条，可直接导出错误文件继续排查。</p>
          </div>
          <div class="admin-page__panel-actions">
            <button
              data-testid="export-import-errors"
              type="button"
              class="admin-import-job-detail__button"
              @click="exportErrors"
            >
              导出错误文件
            </button>
          </div>
        </header>

        <div v-if="exportResult" class="admin-import-job-detail__export admin-page__list-row">
          <strong>{{ exportResult.fileName }}</strong>
          <p>{{ exportResult.filePath }}</p>
        </div>

        <div v-if="errors.length" class="admin-import-job-detail__table">
          <article v-for="item in errors" :key="item.id" class="admin-import-job-detail__row admin-page__list-row">
            <div class="admin-page__list-main">
              <strong>第 {{ item.rowNo }} 行 · {{ item.columnName }}</strong>
              <p>{{ item.errorMessage }}</p>
            </div>
            <div class="admin-page__list-actions">
              <span class="admin-page__tag">行号 {{ item.rowNo }}</span>
              <span class="admin-page__tag">{{ item.columnName }}</span>
            </div>
          </article>
          <AdminPagination
            :total="errorTotal"
            :page-no="query.pageNo"
            :page-size="query.pageSize"
            :current-size="errors.length"
            @update:page-no="updatePageNo"
            @update:page-size="updatePageSize"
          />
        </div>

        <AdminEmptyState v-else-if="!loading" text="当前没有错误明细。" />
      </section>

      <aside class="admin-page__side-stack">
        <AdminAsideCard
          title="排查建议"
          description="导入失败优先定位模板表头、题型和值域错误，再决定是否重试任务。"
          :items="[
            '同一列反复失败时，请优先检查模板列名和取值范围。',
            '导出错误文件适合交由题库维护人员做离线修正。',
            '重试前建议确认原始题库类型和来源方式是否匹配。'
          ]"
        />
        <AdminAsideCard title="当前摘要">
          <dl class="admin-import-job-detail__aside-metrics">
            <div><dt>失败条数</dt><dd>{{ errorTotal }}</dd></div>
            <div><dt>成功行数</dt><dd>{{ detail.successRows }}</dd></div>
            <div><dt>失败行数</dt><dd>{{ detail.failedRows }}</dd></div>
          </dl>
        </AdminAsideCard>
      </aside>
    </section>
  </main>
</template>

<style scoped>
.admin-import-job-detail {
  max-width: 1360px;
}

.admin-import-job-detail__panel {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 20px;
}

.admin-import-job-detail__link,
.admin-import-job-detail__button {
  min-height: 32px;
  padding: 8px 15px;
  border-radius: 4px;
  font-weight: 500;
  border: 1px solid #dcdfe6;
  background: #fff;
  color: #606266;
}

.admin-import-job-detail__export {
  padding: 14px 16px;
  display: grid;
  gap: 6px;
}

.admin-import-job-detail__panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
  padding-bottom: 14px;
  border-bottom: 1px solid #ebeef5;
}

.admin-import-job-detail__table {
  display: grid;
  gap: 12px;
  margin-top: 16px;
}

.admin-import-job-detail__row {
  grid-template-columns: minmax(0, 1fr) auto;
}

.admin-import-job-detail__error {
  color: #dc2626;
}

.admin-import-job-detail__aside-metrics {
  display: grid;
  gap: 10px;
  margin: 0;
}

.admin-import-job-detail__aside-metrics div {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.admin-import-job-detail__aside-metrics dt {
  color: #909399;
}

.admin-import-job-detail__aside-metrics dd {
  margin: 0;
  font-weight: 600;
  color: #303133;
}

@media (max-width: 960px) {
  .admin-import-job-detail__panel-header,
  .admin-import-job-detail__row {
    display: grid;
    grid-template-columns: 1fr;
  }
}
</style>
