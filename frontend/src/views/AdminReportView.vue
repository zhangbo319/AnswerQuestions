<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getQuestionStats, getReportSummary, getSubjectiveQuestionStats } from '../api/adminReport'
import type { ReportQuestionStat, ReportSubjectiveStat, ReportSummary } from '../types/adminReport'
import { hasAdminPerm } from '../utils/adminAuth'

const route = useRoute()
const sessionId = computed(() => Number(route.params.sessionId ?? 0))

const loading = ref(false)
const errorMessage = ref('')
const summary = ref<ReportSummary | null>(null)
const questionStats = ref<ReportQuestionStat[]>([])
const subjectiveStats = ref<ReportSubjectiveStat[]>([])
const filters = reactive({
  departmentId: '',
  entryType: '',
  startTime: '',
  endTime: '',
})

function queryPayload() {
  return {
    departmentId: filters.departmentId || undefined,
    entryType: filters.entryType || undefined,
    startTime: filters.startTime || undefined,
    endTime: filters.endTime || undefined,
  }
}

async function loadReport() {
  if (!sessionId.value) {
    errorMessage.value = '缺少场次 ID'
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    const query = queryPayload()
    const [summaryData, questionStatData, subjectiveStatData] = await Promise.all([
      getReportSummary(sessionId.value, query),
      getQuestionStats(sessionId.value, query),
      getSubjectiveQuestionStats(sessionId.value, query),
    ])
    summary.value = summaryData
    questionStats.value = questionStatData
    subjectiveStats.value = subjectiveStatData
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载报表失败'
  } finally {
    loading.value = false
  }
}

onMounted(loadReport)
</script>

<template>
  <main class="admin-report">
    <section class="admin-report__hero">
      <div>
        <p class="admin-report__eyebrow">Admin Reports</p>
        <h1>{{ summary?.paperName || '场次报表总览' }}</h1>
        <p class="admin-report__sub">场次 ID：{{ sessionId || '-' }}</p>
      </div>
      <router-link class="admin-report__link" :to="{ name: 'admin-session-list' }">
        返回场次列表
      </router-link>
    </section>

    <section class="admin-report__filters">
      <label>
        <span>部门 ID</span>
        <input v-model="filters.departmentId" placeholder="departmentId" />
      </label>
      <label>
        <span>作答来源</span>
        <select v-model="filters.entryType" data-testid="entry-type-filter">
          <option value="">全部</option>
          <option value="feishu">飞书</option>
          <option value="h5">H5</option>
        </select>
      </label>
      <label>
        <span>开始时间</span>
        <input v-model="filters.startTime" placeholder="2026-03-24 00:00:00" />
      </label>
      <label>
        <span>结束时间</span>
        <input v-model="filters.endTime" placeholder="2026-03-24 23:59:59" />
      </label>
      <button
        v-if="hasAdminPerm('report:refresh')"
        data-testid="refresh-report"
        type="button"
        class="admin-report__button"
        @click="loadReport"
      >
        刷新报表
      </button>
    </section>

    <section v-if="summary" class="admin-report__summary">
      <div><span>接收人数</span><strong>{{ summary.receiverCount }}</strong></div>
      <div><span>提交人数</span><strong>{{ summary.submittedCount }}</strong></div>
      <div><span>及格人数</span><strong>{{ summary.passCount }}</strong></div>
      <div><span>不及格人数</span><strong>{{ summary.failCount }}</strong></div>
      <div><span>最高分</span><strong>{{ summary.highestScore }}</strong></div>
      <div><span>平均分</span><strong>{{ summary.avgScore }}</strong></div>
    </section>

    <section class="admin-report__panel">
      <header class="admin-report__panel-header">
        <h2>客观题统计</h2>
        <span>{{ questionStats.length }} 题</span>
      </header>
      <p v-if="loading" class="admin-report__tip">正在加载报表数据...</p>
      <p v-if="errorMessage" class="admin-report__error">{{ errorMessage }}</p>
      <div v-if="questionStats.length" class="admin-report__table">
        <article v-for="item in questionStats" :key="item.paperQuestionId" class="admin-report__row">
          <div>
            <strong>Q{{ item.paperQuestionId }}</strong>
            <p>{{ item.questionType }}</p>
          </div>
          <div><span>正确率</span><strong>{{ item.correctRate }}</strong></div>
          <div><span>错误率</span><strong>{{ item.wrongRate }}</strong></div>
          <div><span>选项分布</span><strong>{{ Object.keys(item.optionDistribution).join(', ') || '-' }}</strong></div>
        </article>
      </div>
    </section>

    <section class="admin-report__panel">
      <header class="admin-report__panel-header">
        <h2>主观题统计</h2>
        <span>{{ subjectiveStats.length }} 题</span>
      </header>
      <div v-if="subjectiveStats.length" class="admin-report__table">
        <article v-for="item in subjectiveStats" :key="item.paperQuestionId" class="admin-report__row">
          <div>
            <strong>Q{{ item.paperQuestionId }}</strong>
            <p>{{ item.questionType }}</p>
          </div>
          <div><span>已评分</span><strong>{{ item.reviewedCount }}</strong></div>
          <div><span>待评分</span><strong>{{ item.pendingCount }}</strong></div>
          <div><span>平均分</span><strong>{{ item.avgScore }}</strong></div>
        </article>
      </div>
    </section>
  </main>
</template>

<style scoped>
.admin-report {
  max-width: 72rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-report__hero,
.admin-report__filters,
.admin-report__summary,
.admin-report__panel {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-report__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-report__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-report__sub {
  color: #64748b;
}

.admin-report__link,
.admin-report__button {
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-report__filters {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-report__filters label {
  display: grid;
  gap: 0.45rem;
}

.admin-report__filters span,
.admin-report__row span {
  color: #64748b;
  font-size: 0.84rem;
}

.admin-report__filters input,
.admin-report__filters select {
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 1rem;
  padding: 0.85rem 0.95rem;
  background: #fff;
}

.admin-report__summary {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-report__summary div,
.admin-report__row {
  border-radius: 1rem;
  background: rgba(248, 250, 252, 0.96);
}

.admin-report__summary div {
  padding: 0.95rem;
  display: grid;
  gap: 0.35rem;
}

.admin-report__panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.admin-report__table {
  display: grid;
  gap: 0.75rem;
}

.admin-report__row {
  display: grid;
  grid-template-columns: 1.3fr repeat(3, 1fr);
  gap: 0.75rem;
  padding: 1rem;
}

.admin-report__row p,
.admin-report__tip {
  margin: 0;
  color: #64748b;
}

.admin-report__error {
  color: #dc2626;
}

@media (max-width: 768px) {
  .admin-report__hero,
  .admin-report__filters,
  .admin-report__summary,
  .admin-report__row {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
