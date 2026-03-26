<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import {
  closeAdminSession,
  getAdminSessionDetail,
  importAdminSessionReceivers,
  importAdminSessionReceiversByFile,
  listAdminSessionReceivers,
  publishAdminSession,
  publishCheckAdminSession,
} from '../api/adminSession'
import { sendAdminSessionCards } from '../api/adminSessionSendCard'
import type { AdminSessionDetail, AdminSessionReceiverListItem } from '../types/adminSession'
import { hasAdminPerm } from '../utils/adminAuth'
import AdminPagination from '../components/AdminPagination.vue'

const route = useRoute()

const sessionId = computed(() => Number(route.params.sessionId ?? 0))
const loading = ref(false)
const errorMessage = ref('')
const actionMessage = ref('')
const detail = ref<AdminSessionDetail | null>(null)
const receivers = ref<AdminSessionReceiverListItem[]>([])
const total = ref(0)
const receiverQuery = reactive({
  pageNo: 1,
  pageSize: 20,
})
const receiverUserIdsInput = ref('')
const receiverExcelFile = ref<File | null>(null)
const canEditSession = computed(() => hasAdminPerm('session:edit'))
const canPublishSession = computed(() => hasAdminPerm('session:publish'))
const canCloseSession = computed(() => hasAdminPerm('session:close'))
const canImportReceivers = computed(() => hasAdminPerm('session:import'))
const canSendCards = computed(() => hasAdminPerm('session:send'))
const formatBgType = (bgType?: string | null) => {
  if (bgType === 'color') return '颜色'
  if (bgType === 'image') return '图片'
  return bgType || '-'
}
const formatYesNo = (value?: number | string | null) => Number(value) === 1 ? '是' : '否'

async function loadDetail() {
  if (!sessionId.value) {
    errorMessage.value = '缺少场次 ID'
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    const [detailData, receiverData] = await Promise.all([
      getAdminSessionDetail(sessionId.value),
      listAdminSessionReceivers({
        sessionId: sessionId.value,
        pageNo: receiverQuery.pageNo,
        pageSize: receiverQuery.pageSize,
      }),
    ])
    detail.value = detailData
    receivers.value = receiverData.records
    total.value = receiverData.total
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载场次详情失败'
  } finally {
    loading.value = false
  }
}

function updateReceiverPageNo(pageNo: number) {
  receiverQuery.pageNo = pageNo
  loadDetail()
}

function updateReceiverPageSize(pageSize: number) {
  receiverQuery.pageSize = pageSize
  receiverQuery.pageNo = 1
  loadDetail()
}

async function runPublishCheck() {
  if (!sessionId.value) return
  actionMessage.value = ''
  errorMessage.value = ''
  try {
    const result = await publishCheckAdminSession(sessionId.value)
    actionMessage.value = result.pass ? '发布校验通过' : `发布校验未通过：${result.errors.join('；')}`
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '发布校验失败'
  }
}

async function publishSession() {
  if (!sessionId.value) return
  actionMessage.value = ''
  errorMessage.value = ''
  try {
    const result = await publishAdminSession(sessionId.value)
    actionMessage.value = result.success ? '场次已发布' : '场次发布失败'
    await loadDetail()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '发布场次失败'
  }
}

async function closeSession() {
  if (!sessionId.value) return
  actionMessage.value = ''
  errorMessage.value = ''
  try {
    const result = await closeAdminSession(sessionId.value, '前端手动关闭')
    actionMessage.value = result.success ? '场次已关闭' : '场次关闭失败'
    await loadDetail()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '关闭场次失败'
  }
}

function parseReceiverUserIds() {
  return receiverUserIdsInput.value
    .split(/[\s,，]+/)
    .map((item) => Number(item.trim()))
    .filter((item) => Number.isFinite(item) && item > 0)
}

async function importReceivers() {
  if (!sessionId.value) return
  actionMessage.value = ''
  errorMessage.value = ''
  try {
    const userIds = parseReceiverUserIds()
    const result = await importAdminSessionReceivers({
      sessionId: sessionId.value,
      userIds,
    })
    actionMessage.value = result.success ? `已导入 ${result.importedCount} / ${result.totalCount} 个接收人` : '导入接收人失败'
    await loadDetail()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '导入接收人失败'
  }
}

function onReceiverExcelChange(event: Event) {
  const input = event.target as HTMLInputElement
  receiverExcelFile.value = input.files?.[0] ?? null
}

async function importReceiversByExcel() {
  if (!sessionId.value) return
  if (!receiverExcelFile.value) {
    errorMessage.value = '请先选择 Excel 文件'
    actionMessage.value = ''
    return
  }
  actionMessage.value = ''
  errorMessage.value = ''
  try {
    const result = await importAdminSessionReceiversByFile({
      sessionId: sessionId.value,
      file: receiverExcelFile.value,
    })
    actionMessage.value = result.success
      ? `已通过 Excel 导入 ${result.importedCount} / ${result.totalCount} 个接收人`
      : 'Excel 导入接收人失败'
    receiverExcelFile.value = null
    await loadDetail()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : 'Excel 导入接收人失败'
  }
}

async function sendCards() {
  if (!sessionId.value) return
  actionMessage.value = ''
  errorMessage.value = ''
  try {
    const result = await sendAdminSessionCards({
      sessionId: sessionId.value,
      receiverUserIds: [],
    })
    actionMessage.value = result.success ? `发卡已提交，成功 ${result.sentCount}/${result.totalCount}` : '发卡提交失败'
    await loadDetail()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '发送卡片失败'
  }
}

onMounted(loadDetail)
</script>

<template>
  <main class="admin-session-detail admin-page">
    <section class="admin-session-detail__hero admin-page__hero">
      <div>
        <p class="admin-session-detail__eyebrow admin-page__eyebrow">场次详情总览</p>
        <h1>{{ detail?.sessionName || '场次详情' }}</h1>
        <p class="admin-session-detail__sub admin-page__sub">场次编码：{{ detail?.sessionCode || '-' }}</p>
      </div>
      <router-link class="admin-session-detail__link" :to="{ name: 'admin-session-list' }">
        返回场次列表
      </router-link>
    </section>

    <section v-if="detail" class="admin-session-detail__meta admin-page__summary">
      <div class="admin-page__summary-item"><span>状态</span><strong>{{ detail.status }}</strong></div>
      <div class="admin-page__summary-item"><span>paperId</span><strong>{{ detail.paperId }}</strong></div>
      <div class="admin-page__summary-item"><span>背景类型</span><strong>{{ formatBgType(detail.bgType) }}</strong></div>
      <div class="admin-page__summary-item"><span>手动关闭</span><strong>{{ formatYesNo(detail.manualClosedFlag) }}</strong></div>
      <div class="admin-page__summary-item"><span>H5 入口</span><strong>{{ detail.enableH5Entry ? '开启' : '关闭' }}</strong></div>
      <div class="admin-page__summary-item"><span>SSE 试答</span><strong>{{ detail.enableSseTrialMode ? '开启' : '关闭' }}</strong></div>
    </section>

    <section class="admin-session-detail__actions admin-page__toolbar">
      <router-link
        v-if="canEditSession"
        class="admin-session-detail__edit-link"
        :to="{ name: 'admin-session-edit', params: { sessionId: String(sessionId) } }"
      >
        编辑场次
      </router-link>
      <button
        v-if="canPublishSession"
        data-testid="publish-check-session"
        data-secondary="true"
        type="button"
        class="admin-session-detail__action-button"
        @click="runPublishCheck"
      >
        发布校验
      </button>
      <button
        v-if="canPublishSession"
        data-testid="publish-session"
        data-primary="true"
        type="button"
        class="admin-session-detail__action-button admin-session-detail__action-button--primary"
        @click="publishSession"
      >
        发布场次
      </button>
      <button
        v-if="canCloseSession"
        data-testid="close-session"
        data-ghost="true"
        type="button"
        class="admin-session-detail__action-button"
        @click="closeSession"
      >
        关闭场次
      </button>
      <router-link class="admin-session-detail__report-link" :to="{ name: 'admin-report', params: { sessionId: String(sessionId) } }">
        查看报表总览
      </router-link>
      <router-link class="admin-session-detail__review-link" :to="{ name: 'admin-review-list', params: { sessionId: String(sessionId) } }">
        进入评分任务
      </router-link>
      <router-link class="admin-session-detail__send-card-link" :to="{ name: 'admin-send-card-batch-list', query: { sessionId: String(sessionId) } }">
        查看发卡批次
      </router-link>
    </section>

    <section class="admin-session-detail__panel">
      <header class="admin-session-detail__panel-header">
        <h2>接收人列表</h2>
        <span class="admin-page__panel-note">共 {{ total }} 条</span>
      </header>

      <p v-if="loading" class="admin-session-detail__tip">正在加载场次详情...</p>
      <p v-if="actionMessage" class="admin-session-detail__success">{{ actionMessage }}</p>
      <p v-if="errorMessage" class="admin-session-detail__error">{{ errorMessage }}</p>

      <div class="admin-session-detail__receiver-actions">
        <label class="admin-session-detail__receiver-input">
          <span>接收人用户 ID</span>
          <textarea
            data-testid="receiver-user-ids"
            v-model="receiverUserIdsInput"
            rows="3"
            placeholder="输入 userId，支持逗号、空格或换行分隔"
          />
        </label>
        <label class="admin-session-detail__receiver-input">
          <span>上传 Excel</span>
          <input
            data-testid="receiver-excel-file"
            type="file"
            accept=".xls,.xlsx"
            @change="onReceiverExcelChange"
          />
        </label>
        <div class="admin-session-detail__receiver-buttons">
          <button
            v-if="canImportReceivers"
            data-testid="import-receivers"
            type="button"
            class="admin-session-detail__action-button"
            @click="importReceivers"
          >
            导入接收人
          </button>
          <button
            v-if="canImportReceivers"
            data-testid="import-receivers-file"
            type="button"
            class="admin-session-detail__action-button"
            @click="importReceiversByExcel"
          >
            上传 Excel 导入
          </button>
          <button
            v-if="canSendCards"
            data-testid="send-session-cards"
            type="button"
            class="admin-session-detail__action-button admin-session-detail__action-button--primary"
            @click="sendCards"
          >
            发送卡片
          </button>
        </div>
      </div>

      <div v-if="receivers.length" class="admin-session-detail__table">
        <article v-for="item in receivers" :key="item.receiverId" class="admin-session-detail__row admin-page__list-row">
          <div class="admin-page__list-main">
            <strong>{{ item.userName }}</strong>
            <p>{{ item.departmentName || '未分配部门' }}</p>
          </div>
          <div>
            <span>工号</span>
            <strong>{{ item.employeeNo || '-' }}</strong>
          </div>
          <div>
            <span>发卡</span>
            <strong>{{ item.receiveStatus }}</strong>
          </div>
          <div>
            <span>答题</span>
            <strong>{{ item.answerStatus }}</strong>
          </div>
        </article>
        <AdminPagination
          :total="total"
          :page-no="receiverQuery.pageNo"
          :page-size="receiverQuery.pageSize"
          :current-size="receivers.length"
          @update:page-no="updateReceiverPageNo"
          @update:page-size="updateReceiverPageSize"
        />
      </div>

      <p v-else-if="!loading" class="admin-session-detail__tip">当前没有接收人记录。</p>
    </section>
  </main>
</template>

<style scoped>
.admin-session-detail {
  max-width: 1360px;
}

.admin-session-detail__hero,
.admin-session-detail__meta,
.admin-session-detail__actions,
.admin-session-detail__panel {
  background: #fff;
  border-radius: 4px;
  padding: 16px 20px;
  box-shadow: none;
  border: 1px solid #ebeef5;
}

.admin-session-detail__hero {
  min-height: 96px;
}

.admin-session-detail__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-session-detail__sub {
  color: #64748b;
}

.admin-session-detail__link {
  border-radius: 4px;
  padding: 8px 14px;
  font-weight: 600;
  background: #fff;
}

.admin-session-detail__report-link {
  display: inline-block;
  border-radius: 4px;
  padding: 8px 14px;
  font-weight: 600;
  color: #fff;
  background: #409eff;
}

.admin-session-detail__edit-link {
  display: inline-block;
  border-radius: 4px;
  padding: 8px 14px;
  font-weight: 600;
  color: #606266;
  background: #fff;
  border: 1px solid #dcdfe6;
}

.admin-session-detail__review-link {
  display: inline-block;
  margin-left: 0.75rem;
  border-radius: 4px;
  padding: 8px 14px;
  font-weight: 600;
  color: #409eff;
  background: #ecf5ff;
  border: 1px solid #c6e2ff;
}

.admin-session-detail__send-card-link {
  display: inline-block;
  margin-left: 0.75rem;
  border-radius: 4px;
  padding: 8px 14px;
  font-weight: 600;
  color: #409eff;
  background: #ecf5ff;
  border: 1px solid #c6e2ff;
}

.admin-session-detail__meta {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-session-detail__action-button {
  border-radius: 4px;
  padding: 8px 14px;
  font-weight: 600;
  background: #fff;
}

.admin-session-detail__action-button--primary {
  color: #fff;
  background: #409eff;
}

.admin-session-detail__meta span,
.admin-session-detail__row span,
.admin-session-detail__row p,
.admin-session-detail__tip {
  color: #64748b;
  margin: 0;
}

.admin-session-detail__actions {
  padding: 16px 20px;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 4px;
}

.admin-session-detail__panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.admin-session-detail__table {
  display: grid;
  gap: 0.75rem;
}

.admin-session-detail__receiver-actions {
  display: grid;
  gap: 0.75rem;
  margin-bottom: 1rem;
  padding: 14px 16px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  background: #fafafa;
}

.admin-session-detail__receiver-input {
  display: grid;
  gap: 0.45rem;
}

.admin-session-detail__receiver-input textarea {
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 4px;
  padding: 8px 12px;
  resize: vertical;
}

.admin-session-detail__receiver-buttons {
  display: flex;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.admin-session-detail__row {
  display: grid;
  grid-template-columns: 2fr repeat(3, 1fr);
  gap: 0.75rem;
}

.admin-session-detail__error {
  color: #dc2626;
}

.admin-session-detail__success {
  color: #166534;
}

@media (max-width: 768px) {
  .admin-session-detail__hero,
  .admin-session-detail__meta,
  .admin-session-detail__row {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
