<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import {
  closeAdminSession,
  getAdminSessionDetail,
  importAdminSessionReceivers,
  listAdminSessionReceivers,
  publishAdminSession,
  publishCheckAdminSession,
} from '../api/adminSession'
import { sendAdminSessionCards } from '../api/adminSessionSendCard'
import type { AdminSessionDetail, AdminSessionReceiverListItem } from '../types/adminSession'
import { hasAdminPerm } from '../utils/adminAuth'

const route = useRoute()

const sessionId = computed(() => Number(route.params.sessionId ?? 0))
const loading = ref(false)
const errorMessage = ref('')
const actionMessage = ref('')
const detail = ref<AdminSessionDetail | null>(null)
const receivers = ref<AdminSessionReceiverListItem[]>([])
const total = ref(0)
const receiverUserIdsInput = ref('')
const canEditSession = computed(() => hasAdminPerm('session:edit'))
const canPublishSession = computed(() => hasAdminPerm('session:publish'))
const canCloseSession = computed(() => hasAdminPerm('session:close'))
const canImportReceivers = computed(() => hasAdminPerm('session:import'))
const canSendCards = computed(() => hasAdminPerm('session:send'))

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
        pageNo: 1,
        pageSize: 20,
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
  <main class="admin-session-detail">
    <section class="admin-session-detail__hero">
      <div>
        <p class="admin-session-detail__eyebrow">Admin Session Detail</p>
        <h1>{{ detail?.sessionName || '场次详情' }}</h1>
        <p class="admin-session-detail__sub">场次编码：{{ detail?.sessionCode || '-' }}</p>
      </div>
      <router-link class="admin-session-detail__link" :to="{ name: 'admin-session-list' }">
        返回场次列表
      </router-link>
    </section>

    <section v-if="detail" class="admin-session-detail__meta">
      <div><span>状态</span><strong>{{ detail.status }}</strong></div>
      <div><span>paperId</span><strong>{{ detail.paperId }}</strong></div>
      <div><span>背景类型</span><strong>{{ detail.bgType || '-' }}</strong></div>
      <div><span>手动关闭</span><strong>{{ detail.manualClosedFlag }}</strong></div>
      <div><span>H5 入口</span><strong>{{ detail.enableH5Entry ? '开启' : '关闭' }}</strong></div>
      <div><span>SSE 试答</span><strong>{{ detail.enableSseTrialMode ? '开启' : '关闭' }}</strong></div>
    </section>

    <section class="admin-session-detail__actions">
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
        type="button"
        class="admin-session-detail__action-button"
        @click="runPublishCheck"
      >
        发布校验
      </button>
      <button
        v-if="canPublishSession"
        data-testid="publish-session"
        type="button"
        class="admin-session-detail__action-button admin-session-detail__action-button--primary"
        @click="publishSession"
      >
        发布场次
      </button>
      <button
        v-if="canCloseSession"
        data-testid="close-session"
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
        <span>共 {{ total }} 条</span>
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
        <article v-for="item in receivers" :key="item.receiverId" class="admin-session-detail__row">
          <div>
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
      </div>

      <p v-else-if="!loading" class="admin-session-detail__tip">当前没有接收人记录。</p>
    </section>
  </main>
</template>

<style scoped>
.admin-session-detail {
  max-width: 72rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-session-detail__hero,
.admin-session-detail__meta,
.admin-session-detail__actions,
.admin-session-detail__panel {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-session-detail__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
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
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-session-detail__report-link {
  display: inline-block;
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  color: #eff6ff;
  background: linear-gradient(135deg, #2563eb, #38bdf8);
}

.admin-session-detail__edit-link {
  display: inline-block;
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  color: #172554;
  background: linear-gradient(135deg, #e0e7ff, #c7d2fe);
}

.admin-session-detail__review-link {
  display: inline-block;
  margin-left: 0.75rem;
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  color: #052e16;
  background: linear-gradient(135deg, #86efac, #4ade80);
}

.admin-session-detail__send-card-link {
  display: inline-block;
  margin-left: 0.75rem;
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  color: #172554;
  background: linear-gradient(135deg, #bfdbfe, #93c5fd);
}

.admin-session-detail__meta {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-session-detail__action-button {
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-session-detail__action-button--primary {
  color: #eff6ff;
  background: linear-gradient(135deg, #2563eb, #38bdf8);
}

.admin-session-detail__meta div,
.admin-session-detail__row {
  border-radius: 1rem;
  background: rgba(248, 250, 252, 0.96);
}

.admin-session-detail__meta div {
  padding: 0.95rem;
  display: grid;
  gap: 0.35rem;
}

.admin-session-detail__meta span,
.admin-session-detail__row span,
.admin-session-detail__row p,
.admin-session-detail__tip {
  color: #64748b;
  margin: 0;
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
}

.admin-session-detail__receiver-input {
  display: grid;
  gap: 0.45rem;
}

.admin-session-detail__receiver-input textarea {
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 1rem;
  padding: 0.85rem 0.95rem;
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
  padding: 1rem;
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
