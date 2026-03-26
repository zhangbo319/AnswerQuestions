<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getQuestionStats, getReportSummary, getSubjectiveQuestionStats } from '../api/adminReport'
import type { ReportQuestionStat, ReportSubjectiveStat, ReportSummary } from '../types/adminReport'
import { hasAdminPerm } from '../utils/adminAuth'
import { questionTypeLabel } from '../utils/questionType'
import AdminAsideCard from '../components/AdminAsideCard.vue'
import AdminEmptyState from '../components/AdminEmptyState.vue'
import AdminPagination from '../components/AdminPagination.vue'

const route = useRoute()
const sessionId = computed(() => Number(route.params.sessionId ?? 0))

const loading = ref(false)
const errorMessage = ref('')
const summary = ref<ReportSummary | null>(null)
const questionStats = ref<ReportQuestionStat[]>([])
const subjectiveStats = ref<ReportSubjectiveStat[]>([])
const questionTotal = ref(0)
const subjectiveTotal = ref(0)
const filters = reactive({
  departmentId: '',
  entryType: '',
  startTime: '',
  endTime: '',
})
const questionQuery = reactive({
  pageNo: 1,
  pageSize: 10,
})
const subjectiveQuery = reactive({
  pageNo: 1,
  pageSize: 10,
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
    const baseQuery = queryPayload()
    const [summaryData, questionStatData, subjectiveStatData] = await Promise.all([
      getReportSummary(sessionId.value, baseQuery),
      getQuestionStats(sessionId.value, {
        ...baseQuery,
        pageNo: String(questionQuery.pageNo),
        pageSize: String(questionQuery.pageSize),
      }),
      getSubjectiveQuestionStats(sessionId.value, {
        ...baseQuery,
        pageNo: String(subjectiveQuery.pageNo),
        pageSize: String(subjectiveQuery.pageSize),
      }),
    ])
    summary.value = summaryData
    questionStats.value = questionStatData.records
    questionTotal.value = questionStatData.total
    subjectiveStats.value = subjectiveStatData.records
    subjectiveTotal.value = subjectiveStatData.total
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载报表失败'
  } finally {
    loading.value = false
  }
}

function updateQuestionPageNo(pageNo: number) {
  questionQuery.pageNo = pageNo
  void loadReport()
}

function updateQuestionPageSize(pageSize: number) {
  questionQuery.pageSize = pageSize
  questionQuery.pageNo = 1
  void loadReport()
}

function updateSubjectivePageNo(pageNo: number) {
  subjectiveQuery.pageNo = pageNo
  void loadReport()
}

function updateSubjectivePageSize(pageSize: number) {
  subjectiveQuery.pageSize = pageSize
  subjectiveQuery.pageNo = 1
  void loadReport()
}

onMounted(loadReport)
</script>

<template>
  <main class="admin-report admin-page">
    <section class="admin-report__hero admin-page__hero">
      <div>
        <p class="admin-report__eyebrow admin-page__eyebrow">报表统计分析</p>
        <h1>{{ summary?.paperName || '场次报表总览' }}</h1>
        <p class="admin-report__sub admin-page__sub">场次 ID：{{ sessionId || '-' }}</p>
      </div>
      <div class="admin-page__hero-actions">
        <router-link class="admin-report__link" :to="{ name: 'admin-session-list' }">返回场次列表</router-link>
      </div>
    </section>

    <section class="admin-report__filters">
      <div class="admin-page__filters-grid">
        <label><span>部门 ID</span><input v-model="filters.departmentId" placeholder="请输入部门ID" /></label>
        <label>
          <span>作答来源</span>
          <select v-model="filters.entryType" data-testid="entry-type-filter">
            <option value="">全部</option>
            <option value="feishu">飞书</option>
            <option value="h5">H5作答</option>
          </select>
        </label>
        <label><span>开始时间</span><input v-model="filters.startTime" type="datetime-local" step="1" /></label>
        <label><span>结束时间</span><input v-model="filters.endTime" type="datetime-local" step="1" /></label>
        <button
          v-if="hasAdminPerm('report:refresh')"
          data-testid="refresh-report"
          type="button"
          class="admin-report__button"
          @click="loadReport"
        >
          查询
        </button>
      </div>
    </section>

    <section class="admin-page__split">
      <div class="admin-page__side-stack">
        <section v-if="summary" class="admin-page__summary">
          <div class="admin-page__summary-item"><span>接收人数</span><strong>{{ summary.receiverCount }}</strong></div>
          <div class="admin-page__summary-item"><span>提交人数</span><strong>{{ summary.submittedCount }}</strong></div>
          <div class="admin-page__summary-item"><span>及格人数</span><strong>{{ summary.passCount }}</strong></div>
          <div class="admin-page__summary-item"><span>不及格人数</span><strong>{{ summary.failCount }}</strong></div>
          <div class="admin-page__summary-item"><span>最高分</span><strong>{{ summary.highestScore }}</strong></div>
          <div class="admin-page__summary-item"><span>平均分</span><strong>{{ summary.avgScore }}</strong></div>
        </section>

        <section class="admin-report__panel">
      <header class="admin-report__panel-header">
        <h2>客观题统计</h2>
        <span class="admin-page__panel-note">{{ questionTotal }} 题 · 当前统计口径：{{ filters.entryType === 'h5' ? 'H5作答' : filters.entryType === 'feishu' ? '飞书' : '全部来源' }}</span>
      </header>
      <p v-if="loading" class="admin-report__tip">正在加载报表数据...</p>
      <p v-if="errorMessage" class="admin-report__error">{{ errorMessage }}</p>
      <div v-if="questionStats.length" class="admin-report__table">
        <div class="admin-page__table-head">
          <span>题号 / 题型 / 正确率 / 错误率 / 选项分布</span>
          <span>按当前筛选口径实时统计</span>
        </div>
        <article
          v-for="item in questionStats"
          :key="item.paperQuestionId"
          :data-testid="`objective-row-${item.paperQuestionId}`"
          class="admin-report__row admin-page__list-row"
        >
          <div class="admin-page__list-main">
            <strong>Q{{ item.paperQuestionId }}</strong>
            <p>{{ questionTypeLabel(item.questionType) }}</p>
          </div>
          <div><span>正确率</span><strong>{{ item.correctRate }}</strong></div>
          <div><span>错误率</span><strong>{{ item.wrongRate }}</strong></div>
          <div><span>选项分布</span><strong>{{ Object.keys(item.optionDistribution).join(', ') || '-' }}</strong></div>
        </article>
        <AdminPagination
          :total="questionTotal"
          :page-no="questionQuery.pageNo"
          :page-size="questionQuery.pageSize"
          :current-size="questionStats.length"
          @update:page-no="updateQuestionPageNo"
          @update:page-size="updateQuestionPageSize"
        />
      </div>
          <AdminEmptyState v-else-if="!loading" text="当前没有匹配的客观题统计。" />
        </section>

        <section class="admin-report__panel">
      <header class="admin-report__panel-header">
        <h2>主观题统计</h2>
        <span class="admin-page__panel-note">{{ subjectiveTotal }} 题 · 当前统计口径：{{ filters.entryType === 'h5' ? 'H5作答' : filters.entryType === 'feishu' ? '飞书' : '全部来源' }}</span>
      </header>
      <div v-if="subjectiveStats.length" class="admin-report__table">
        <div class="admin-page__table-head">
          <span>题号 / 题型 / 已评分 / 待评分 / 平均分</span>
          <span>主观题评分状态总览</span>
        </div>
        <article
          v-for="item in subjectiveStats"
          :key="item.paperQuestionId"
          :data-testid="`subjective-row-${item.paperQuestionId}`"
          class="admin-report__row admin-page__list-row"
        >
          <div class="admin-page__list-main">
            <strong>Q{{ item.paperQuestionId }}</strong>
            <p>{{ questionTypeLabel(item.questionType) }}</p>
          </div>
          <div><span>已评分</span><strong>{{ item.reviewedCount }}</strong></div>
          <div><span>待评分</span><strong>{{ item.pendingCount }}</strong></div>
          <div><span>平均分</span><strong>{{ item.avgScore }}</strong></div>
        </article>
        <AdminPagination
          :total="subjectiveTotal"
          :page-no="subjectiveQuery.pageNo"
          :page-size="subjectiveQuery.pageSize"
          :current-size="subjectiveStats.length"
          @update:page-no="updateSubjectivePageNo"
          @update:page-size="updateSubjectivePageSize"
        />
      </div>
          <AdminEmptyState v-else-if="!loading" text="当前没有匹配的主观题统计。" />
        </section>
      </div>

      <div class="admin-page__side-stack">
        <AdminAsideCard
          title="统计口径"
          description="报表严格按部门、时间范围和作答来源过滤当前场次答卷。"
          :items="[
            '未选择作答来源时，统计口径为全部来源。',
            '选择 H5作答 后，接收人数会按 H5 答卷重新计算。',
            '客观题与主观题分页互不影响，可分别查看。'
          ]"
        />
        <AdminAsideCard title="复核提醒" description="若主观题仍有待评分记录，建议先完成评分再导出最终报表。">
          <div class="admin-report__aside-metrics">
            <div class="admin-page__metric">
              <span>客观题总量</span>
              <strong>{{ questionTotal }}</strong>
            </div>
            <div class="admin-page__metric">
              <span>主观题总量</span>
              <strong>{{ subjectiveTotal }}</strong>
            </div>
          </div>
        </AdminAsideCard>
      </div>
    </section>
  </main>
</template>

<style scoped>
.admin-report { max-width: 1280px; }
.admin-report__hero,
.admin-report__filters,
.admin-report__panel {
  background: #fff;
  border-radius: 4px;
  padding: 16px 20px;
  box-shadow: none;
  border: 1px solid #ebeef5;
}
.admin-report__hero { min-height: 96px; }
.admin-report__eyebrow { margin: 0; letter-spacing: .16em; text-transform: uppercase; color: #2563eb; font-size: .82rem; }
.admin-report__button,.admin-report__link { border-radius: 4px; padding: 8px 14px; font-weight: 600; background: #fff; }
.admin-report__panel-header { display: flex; justify-content: space-between; align-items: center; }
.admin-report__row { grid-template-columns: 1.4fr repeat(3, 1fr); }
.admin-report__tip,.admin-report__error { margin: 0; }
.admin-report__error { color: #dc2626; }
.admin-report__aside-metrics { display: grid; gap: 10px; margin-top: 12px; }
@media (max-width: 960px) {
  .admin-report__hero,
  .admin-report__row,
  .admin-report__panel-header {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
