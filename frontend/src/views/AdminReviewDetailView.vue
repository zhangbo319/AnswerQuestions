<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import {
  getReviewDetail,
  getReviewHistory,
  reopenReviewQuestion,
  scoreReviewQuestion,
} from '../api/adminReview'
import type { ReviewDetail, ReviewHistoryItem, ReviewQuestionDetail } from '../types/adminReview'
import { hasAdminPerm } from '../utils/adminAuth'

const route = useRoute()

const loading = ref(false)
const errorMessage = ref('')
const actionMessage = ref('')
const detail = ref<ReviewDetail | null>(null)
const historyRecords = ref<ReviewHistoryItem[]>([])
const selectedQuestionId = ref<number | null>(null)

const score = ref('')
const commentText = ref('')
const reopenReason = ref('需要复评')

const selectedQuestion = computed<ReviewQuestionDetail | null>(() => {
  if (!detail.value || selectedQuestionId.value == null) {
    return null
  }
  return detail.value.questions.find((item) => item.answerItemId === selectedQuestionId.value) || null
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
    if (data.questions.length && selectedQuestionId.value == null) {
      selectedQuestionId.value = data.questions[0].answerItemId
      score.value = String(data.questions[0].finalScore || '')
      commentText.value = data.questions[0].latestCommentText || ''
    }
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载评分详情失败'
  } finally {
    loading.value = false
  }
}

function selectQuestion(question: ReviewQuestionDetail) {
  selectedQuestionId.value = question.answerItemId
  score.value = String(question.finalScore || '')
  commentText.value = question.latestCommentText || ''
  historyRecords.value = []
  actionMessage.value = ''
}

async function loadHistory() {
  if (!selectedQuestion.value) {
    return
  }
  historyRecords.value = await getReviewHistory({ answerItemId: selectedQuestion.value.answerItemId })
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

onMounted(loadDetail)
</script>

<template>
  <main class="admin-review-detail">
    <section class="admin-review-detail__hero">
      <div>
        <p class="admin-review-detail__eyebrow">Admin Review Detail</p>
        <h1>{{ detail?.userName || '评分详情' }}</h1>
        <p class="admin-review-detail__sub">答卷 ID：{{ detail?.sheetId || '-' }}</p>
      </div>
      <router-link class="admin-review-detail__link" :to="{ name: 'admin-review-list', params: { sessionId: '2001' } }">
        返回评分列表
      </router-link>
    </section>

    <section v-if="detail" class="admin-review-detail__meta">
      <div><span>工号</span><strong>{{ detail.employeeNo || '-' }}</strong></div>
      <div><span>部门</span><strong>{{ detail.departmentName || '-' }}</strong></div>
      <div><span>总分</span><strong>{{ detail.finalScore }}</strong></div>
      <div><span>状态</span><strong>{{ detail.sheetStatus }}</strong></div>
    </section>

    <p v-if="loading" class="admin-review-detail__tip">正在加载评分详情...</p>
    <p v-if="errorMessage" class="admin-review-detail__error">{{ errorMessage }}</p>

    <section v-if="detail" class="admin-review-detail__body">
      <aside class="admin-review-detail__sidebar">
        <button
          v-for="question in detail.questions"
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

        <section class="admin-review-detail__history">
          <h3>评分历史</h3>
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
        </section>
      </section>
    </section>
  </main>
</template>

<style scoped>
.admin-review-detail {
  max-width: 78rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-review-detail__hero,
.admin-review-detail__meta,
.admin-review-detail__body {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-review-detail__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-review-detail__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-review-detail__sub {
  color: #64748b;
}

.admin-review-detail__link,
.admin-review-detail__actions button,
.admin-review-detail__reopen button {
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-review-detail__meta {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-review-detail__meta div,
.admin-review-detail__question,
.admin-review-detail__history-row {
  border-radius: 1rem;
  background: rgba(248, 250, 252, 0.96);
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
}

.admin-review-detail__question {
  border: 0;
  padding: 1rem;
  display: grid;
  gap: 0.35rem;
  text-align: left;
  cursor: pointer;
}

.admin-review-detail__question.is-active {
  outline: 2px solid rgba(37, 99, 235, 0.4);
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
  color: #64748b;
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
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 1rem;
  padding: 0.85rem 0.95rem;
}

.admin-review-detail__actions {
  display: flex;
  gap: 0.75rem;
}

.admin-review-detail__history-row {
  display: grid;
  grid-template-columns: 1.3fr repeat(3, 1fr);
  gap: 0.75rem;
  padding: 1rem;
}

.admin-review-detail__message {
  color: #2563eb;
  font-weight: 700;
}

.admin-review-detail__tip,
.admin-review-detail__history-row p,
.admin-review-detail__history-row span,
.admin-review-detail__question span,
.admin-review-detail__meta span {
  margin: 0;
  color: #64748b;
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
