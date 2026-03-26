<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import {
  getReviewDetail,
  getReviewQuestions,
  getReviewHistory,
  reopenReviewQuestion,
  scoreReviewQuestion,
} from '../api/adminReview'
import type { ReviewDetail, ReviewHistoryItem, ReviewQuestionDetail } from '../types/adminReview'
import { hasAdminPerm } from '../utils/adminAuth'
import AdminAsideCard from '../components/AdminAsideCard.vue'
import AdminEmptyState from '../components/AdminEmptyState.vue'
import AdminPagination from '../components/AdminPagination.vue'

const route = useRoute()

const loading = ref(false)
const errorMessage = ref('')
const actionMessage = ref('')
const detail = ref<ReviewDetail | null>(null)
const questionRecords = ref<ReviewQuestionDetail[]>([])
const questionTotal = ref(0)
const historyRecords = ref<ReviewHistoryItem[]>([])
const historyTotal = ref(0)
const selectedQuestionId = ref<number | null>(null)
const questionQuery = reactive({
  pageNo: 1,
  pageSize: 10,
})
const historyQuery = reactive({
  pageNo: 1,
  pageSize: 10,
})

const score = ref('')
const commentText = ref('')
const reopenReason = ref('需要复评')

const selectedQuestion = computed<ReviewQuestionDetail | null>(() => {
  if (selectedQuestionId.value == null) {
    return null
  }
  return questionRecords.value.find((item) => item.answerItemId === selectedQuestionId.value) || null
})

async function loadDetail() {
  const sheetId = Number(route.params.sheetId ?? 0)
  if (!sheetId) {
    errorMessage.value = '缺少答卷 ID'
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await getReviewDetail(sheetId)
    detail.value = data
    questionQuery.pageNo = 1
    await loadQuestionPage(true)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载评分详情失败'
  } finally {
    loading.value = false
  }
}

async function loadQuestionPage(resetSelection = false) {
  if (!detail.value) {
    return
  }
  const result = await getReviewQuestions({
    sheetId: detail.value.sheetId,
    pageNo: questionQuery.pageNo,
    pageSize: questionQuery.pageSize,
  })
  questionRecords.value = result.records
  questionTotal.value = result.total
  if (!questionRecords.value.length) {
    selectedQuestionId.value = null
    score.value = ''
    commentText.value = ''
    historyRecords.value = []
    historyTotal.value = 0
    return
  }
  const matched = questionRecords.value.find((item) => item.answerItemId === selectedQuestionId.value)
  const target = resetSelection || !matched ? questionRecords.value[0] : matched
  selectQuestion(target, true)
}

function selectQuestion(question: ReviewQuestionDetail, keepHistory = false) {
  selectedQuestionId.value = question.answerItemId
  score.value = String(question.finalScore || '')
  commentText.value = question.latestCommentText || ''
  if (!keepHistory) {
    historyRecords.value = []
    historyTotal.value = 0
    historyQuery.pageNo = 1
  }
  actionMessage.value = ''
}

async function loadHistory() {
  if (!selectedQuestion.value) {
    return
  }
  const result = await getReviewHistory({
    answerItemId: selectedQuestion.value.answerItemId,
    pageNo: historyQuery.pageNo,
    pageSize: historyQuery.pageSize,
  })
  historyRecords.value = result.records
  historyTotal.value = result.total
}

async function submitScore() {
  if (!selectedQuestion.value) {
    return
  }
  const scoreValue = Number(score.value)
  await scoreReviewQuestion({
    answerItemId: selectedQuestion.value.answerItemId,
    reviewerId: 0,
    score: scoreValue,
    commentText: commentText.value.trim(),
    reviewRound: selectedQuestion.value.currentReviewRound || 1,
    effectiveFlag: true,
  })
  actionMessage.value = '评分已提交'
  await loadDetail()
  await loadHistory()
}

async function reopenReview() {
  if (!selectedQuestion.value) {
    return
  }
  await reopenReviewQuestion({
    answerItemId: selectedQuestion.value.answerItemId,
    reason: reopenReason.value.trim() || '需要复评',
  })
  actionMessage.value = '已打回复评'
  await loadDetail()
  await loadHistory()
}

function updateQuestionPageNo(pageNo: number) {
  questionQuery.pageNo = pageNo
  void loadQuestionPage(true)
}

function updateQuestionPageSize(pageSize: number) {
  questionQuery.pageSize = pageSize
  questionQuery.pageNo = 1
  void loadQuestionPage(true)
}

function updateHistoryPageNo(pageNo: number) {
  historyQuery.pageNo = pageNo
  void loadHistory()
}

function updateHistoryPageSize(pageSize: number) {
  historyQuery.pageSize = pageSize
  historyQuery.pageNo = 1
  void loadHistory()
}

onMounted(loadDetail)
</script>

<template>
  <main class="admin-review-detail admin-page">
    <section class="admin-review-detail__hero admin-page__hero">
      <div>
        <p class="admin-review-detail__eyebrow admin-page__eyebrow">评分详情处理</p>
        <h1>{{ detail?.userName || '评分详情' }}</h1>
        <p class="admin-review-detail__sub admin-page__sub">答卷 ID：{{ detail?.sheetId || '-' }}</p>
      </div>
      <div class="admin-page__hero-actions">
        <router-link class="admin-review-detail__link" :to="{ name: 'admin-review-list', params: { sessionId: '2001' } }">
          返回评分列表
        </router-link>
      </div>
    </section>

    <section v-if="detail" class="admin-review-detail__meta admin-page__summary">
      <div class="admin-page__summary-item"><span>工号</span><strong>{{ detail.employeeNo || '-' }}</strong></div>
      <div class="admin-page__summary-item"><span>部门</span><strong>{{ detail.departmentName || '-' }}</strong></div>
      <div class="admin-page__summary-item"><span>总分</span><strong>{{ detail.finalScore }}</strong></div>
      <div class="admin-page__summary-item"><span>状态</span><strong>{{ detail.sheetStatus }}</strong></div>
    </section>

    <p v-if="loading" class="admin-review-detail__tip">正在加载评分详情...</p>
    <p v-if="errorMessage" class="admin-review-detail__error">{{ errorMessage }}</p>

    <section v-if="detail" class="admin-review-detail__body admin-review-detail__panel">
      <aside class="admin-review-detail__sidebar">
        <div class="admin-review-detail__sidebar-header">
          <h2>题目列表</h2>
          <span class="admin-page__panel-note">共 {{ questionTotal }} 题</span>
        </div>
        <button
          v-for="question in questionRecords"
          :key="question.answerItemId"
          type="button"
          class="admin-review-detail__question"
          :class="{ 'is-active': selectedQuestion?.answerItemId === question.answerItemId }"
          @click="selectQuestion(question)"
        >
          <strong>Q{{ question.questionSortNo }}</strong>
          <span>{{ question.questionType }}</span>
          <span>历史 {{ question.historyCount }}</span>
        </button>
        <AdminEmptyState v-if="!questionRecords.length" text="当前分页没有待评分题目。" />
        <AdminPagination
          :total="questionTotal"
          :page-no="questionQuery.pageNo"
          :page-size="questionQuery.pageSize"
          :current-size="questionRecords.length"
          @update:page-no="updateQuestionPageNo"
          @update:page-size="updateQuestionPageSize"
        />
        <AdminAsideCard
          title="评分说明"
          description="建议先查看评分历史，再决定补分或打回复评。"
          :items="[
            '提交评分会刷新当前题目和历史记录。',
            '打回复评会提升轮次，并把答卷重新置为评分中。',
            '题目列表走后台分页，切页后会自动切换当前题。'
          ]"
        />
      </aside>

      <section v-if="selectedQuestion" class="admin-review-detail__panel">
        <header class="admin-review-detail__panel-header">
          <div>
            <h2>{{ selectedQuestion.stem }}</h2>
            <p>用户答案：{{ selectedQuestion.userAnswer }}</p>
            <p>最近备注：{{ selectedQuestion.latestCommentText || '-' }}</p>
          </div>
          <div class="admin-review-detail__tags">
            <span>当前轮次 {{ selectedQuestion.currentReviewRound }}</span>
            <span>{{ selectedQuestion.reviewPending ? '待评' : '已评' }}</span>
          </div>
        </header>

        <div class="admin-review-detail__form">
          <label>
            <span>评分</span>
            <input name="score" v-model="score" type="number" min="0" />
          </label>
          <label>
            <span>备注</span>
            <textarea name="commentText" v-model="commentText" rows="4" />
          </label>
          <div class="admin-review-detail__actions">
            <button
              v-if="hasAdminPerm('review:score')"
              data-testid="submit-score"
              type="button"
              @click="submitScore"
            >
              提交评分
            </button>
            <button
              v-if="hasAdminPerm('review:history')"
              data-testid="load-history"
              type="button"
              @click="loadHistory"
            >
              查看历史
            </button>
          </div>
        </div>

        <div v-if="hasAdminPerm('review:reopen')" class="admin-review-detail__reopen">
          <label>
            <span>复评原因</span>
            <input v-model="reopenReason" />
          </label>
          <button data-testid="reopen-review" type="button" @click="reopenReview">打回复评</button>
        </div>

        <p v-if="actionMessage" class="admin-review-detail__message">{{ actionMessage }}</p>

        <section class="admin-review-detail__history admin-review-detail__history-panel">
          <div class="admin-review-detail__history-header">
            <h3>评分历史</h3>
            <span class="admin-page__panel-note">共 {{ historyTotal }} 条</span>
          </div>
          <article
            v-for="item in historyRecords"
            :key="item.scoreRecordId"
            class="admin-review-detail__history-row"
          >
            <div>
              <strong>{{ item.reviewerName }}</strong>
              <p>{{ item.scoredAt }}</p>
            </div>
            <div><span>分数</span><strong>{{ item.score }}</strong></div>
            <div><span>轮次</span><strong>{{ item.reviewRound }}</strong></div>
            <div><span>备注</span><strong>{{ item.commentText }}</strong></div>
          </article>
          <AdminEmptyState v-if="!historyRecords.length" text="当前题目暂无评分历史。" />
          <AdminPagination
            v-if="historyTotal"
            :total="historyTotal"
            :page-no="historyQuery.pageNo"
            :page-size="historyQuery.pageSize"
            :current-size="historyRecords.length"
            @update:page-no="updateHistoryPageNo"
            @update:page-size="updateHistoryPageSize"
          />
        </section>
      </section>
      <section v-else class="admin-review-detail__panel">
        <AdminEmptyState text="当前没有可处理的评分题目。" />
      </section>
    </section>
  </main>
</template>

<style scoped>
.admin-review-detail {
  max-width: 1280px;
  display: grid;
  gap: 1rem;
}

.admin-review-detail__hero,
.admin-review-detail__meta,
.admin-review-detail__body {
  background: #fff;
  border-radius: 4px;
  padding: 16px 20px;
  box-shadow: none;
  border: 1px solid #ebeef5;
}

.admin-review-detail__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-review-detail__eyebrow {
  margin: 0;
  letter-spacing: 0.08em;
  color: #409eff;
  font-size: 0.82rem;
}

.admin-review-detail__sub {
  color: #909399;
}

.admin-review-detail__link,
.admin-review-detail__actions button,
.admin-review-detail__reopen button {
  border-radius: 4px;
  padding: 8px 14px;
  font-weight: 600;
  background: #fff;
  border: 1px solid #dcdfe6;
  color: #606266;
}

.admin-review-detail__meta {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-review-detail__meta div,
.admin-review-detail__question,
.admin-review-detail__history-row {
  border-radius: 4px;
  background: #fafafa;
  border: 1px solid #ebeef5;
}

.admin-review-detail__meta div {
  padding: 0.95rem;
  display: grid;
  gap: 0.35rem;
}

.admin-review-detail__body {
  display: grid;
  grid-template-columns: 18rem minmax(0, 1fr);
  gap: 1rem;
}

.admin-review-detail__sidebar {
  display: grid;
  gap: 0.75rem;
  align-content: start;
}

.admin-review-detail__sidebar-header,
.admin-review-detail__history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.admin-review-detail__question {
  border: 1px solid #ebeef5;
  padding: 1rem;
  display: grid;
  gap: 0.35rem;
  text-align: left;
  cursor: pointer;
}

.admin-review-detail__question.is-active {
  border-color: #409eff;
  background: #ecf5ff;
}

.admin-review-detail__panel {
  display: grid;
  gap: 1rem;
}

.admin-review-detail__panel-header {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-review-detail__tags {
  display: grid;
  gap: 0.35rem;
  color: #909399;
}

.admin-review-detail__form,
.admin-review-detail__reopen,
.admin-review-detail__history {
  display: grid;
  gap: 0.8rem;
}

.admin-review-detail__form label,
.admin-review-detail__reopen label {
  display: grid;
  gap: 0.45rem;
}

.admin-review-detail__form input,
.admin-review-detail__form textarea,
.admin-review-detail__reopen input {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 0.85rem 0.95rem;
}

.admin-review-detail__actions {
  display: flex;
  gap: 0.75rem;
}

.admin-review-detail__history-panel {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 16px;
}

.admin-review-detail__history-row {
  display: grid;
  grid-template-columns: 1.3fr repeat(3, 1fr);
  gap: 0.75rem;
  padding: 1rem;
}

.admin-review-detail__message {
  color: #409eff;
  font-weight: 600;
}

.admin-review-detail__tip,
.admin-review-detail__history-row p,
.admin-review-detail__history-row span,
.admin-review-detail__question span,
.admin-review-detail__meta span {
  margin: 0;
  color: #909399;
}

.admin-review-detail__error {
  color: #dc2626;
}

@media (max-width: 960px) {
  .admin-review-detail__body,
  .admin-review-detail__meta,
  .admin-review-detail__panel-header,
  .admin-review-detail__history-row {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
