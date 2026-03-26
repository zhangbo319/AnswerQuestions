<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { listReviewTasks } from '../api/adminReview'
import type { ReviewListItem } from '../types/adminReview'
import AdminPagination from '../components/AdminPagination.vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const errorMessage = ref('')
const total = ref(0)
const records = ref<ReviewListItem[]>([])
const query = reactive({
  keyword: '',
  reviewStatus: 'pending',
  entryType: '',
  pageNo: 1,
  pageSize: 20,
})

async function loadReviewTasks() {
  const sessionId = Number(route.params.sessionId ?? 0)
  if (!sessionId) {
    errorMessage.value = '缺少场次 ID'
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await listReviewTasks({
      sessionId,
      reviewStatus: query.reviewStatus || undefined,
      keyword: query.keyword.trim() || undefined,
      entryType: query.entryType || undefined,
      pageNo: query.pageNo,
      pageSize: query.pageSize,
    })
    total.value = data.total
    records.value = data.records
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载评分列表失败'
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  query.pageNo = 1
  loadReviewTasks()
}

function updatePageNo(pageNo: number) {
  query.pageNo = pageNo
  loadReviewTasks()
}

function updatePageSize(pageSize: number) {
  query.pageSize = pageSize
  query.pageNo = 1
  loadReviewTasks()
}

async function goDetail(sheetId: number) {
  await router.push({ name: 'admin-review-detail', params: { sheetId: String(sheetId) } })
}

onMounted(loadReviewTasks)
</script>

<template>
  <main class="admin-review-list admin-page">
    <section class="admin-review-list__hero admin-page__hero">
      <div>
        <p class="admin-review-list__eyebrow admin-page__eyebrow">评分任务管理</p>
        <h1>评分任务</h1>
        <p class="admin-review-list__intro admin-page__intro">按场次查看待评分答卷并进入逐题评分详情。</p>
      </div>
      <div class="admin-page__hero-actions">
        <router-link class="admin-review-list__link" :to="{ name: 'admin-session-list' }">返回场次列表</router-link>
      </div>
    </section>

    <section class="admin-review-list__filters">
      <div class="admin-page__filters-grid">
        <label><span>关键字</span><input v-model="query.keyword" placeholder="请输入姓名或工号" /></label>
        <label>
          <span>评分状态</span>
          <select v-model="query.reviewStatus">
            <option value="pending">待评分</option>
            <option value="finished">已完成</option>
          </select>
        </label>
        <label>
          <span>作答来源</span>
          <select v-model="query.entryType" data-testid="review-entry-type-filter">
            <option value="">全部</option>
            <option value="feishu">飞书</option>
            <option value="h5">H5作答</option>
          </select>
        </label>
        <button type="button" class="admin-review-list__button" @click="handleQuery">查询</button>
      </div>
    </section>

    <section class="admin-page__metrics">
      <div class="admin-page__metric"><span>当前任务总数</span><strong>{{ total }}</strong></div>
      <div class="admin-page__metric"><span>当前页待评分答卷</span><strong>{{ records.filter((item) => item.pendingCount > 0).length }}</strong></div>
      <div class="admin-page__metric"><span>当前筛选来源</span><strong>{{ query.entryType === 'h5' ? 'H5作答' : query.entryType === 'feishu' ? '飞书' : '全部' }}</strong></div>
    </section>

    <section class="admin-review-list__panel">
      <header class="admin-review-list__panel-header">
        <h2>评分任务列表</h2>
        <span class="admin-page__panel-note">共 {{ total }} 条</span>
      </header>

      <p v-if="loading" class="admin-review-list__tip">正在加载评分任务...</p>
      <p v-if="errorMessage" class="admin-review-list__error">{{ errorMessage }}</p>

      <div v-if="records.length" class="admin-review-list__table">
        <div class="admin-page__table-head">
          <span>姓名 / 部门 / 工号 / 待评分 / 状态 / 来源</span>
          <span>点击整行进入评分详情</span>
        </div>
        <article v-for="item in records" :key="item.sheetId" class="admin-review-list__row admin-page__list-row" @click="goDetail(item.sheetId)">
          <div class="admin-page__list-main">
            <strong>{{ item.userName }}</strong>
            <p>{{ item.departmentName || '未分配部门' }}</p>
          </div>
          <div><span>工号</span><strong>{{ item.employeeNo || '-' }}</strong></div>
          <div><span>待评分</span><strong>{{ item.pendingCount }}</strong></div>
          <div><span>状态</span><strong>{{ item.sheetStatus === 'finished' ? '已完成' : item.sheetStatus === 'reviewing' ? '评分中' : item.sheetStatus }}</strong></div>
          <div><span>来源</span><strong class="admin-page__tag">{{ item.entryType === 'h5' ? 'H5作答' : '飞书' }}</strong></div>
        </article>
        <AdminPagination
          :total="total"
          :page-no="query.pageNo"
          :page-size="query.pageSize"
          :current-size="records.length"
          @update:page-no="updatePageNo"
          @update:page-size="updatePageSize"
        />
      </div>

      <p v-else-if="!loading" class="admin-page__empty">当前没有匹配的评分任务。</p>
    </section>
  </main>
</template>

<style scoped>
.admin-review-list { max-width: 1280px; }
.admin-review-list__hero,
.admin-review-list__filters,
.admin-review-list__panel {
  background: #fff;
  border-radius: 4px;
  padding: 16px 20px;
  box-shadow: none;
  border: 1px solid #ebeef5;
}
.admin-review-list__hero { min-height: 96px; }
.admin-review-list__eyebrow { margin: 0; letter-spacing: .16em; text-transform: uppercase; color: #2563eb; font-size: .82rem; }
.admin-review-list__button,.admin-review-list__link { border-radius: 4px; padding: 8px 14px; font-weight: 600; background: #fff; }
.admin-review-list__panel-header { display: flex; justify-content: space-between; align-items: center; }
.admin-review-list__row { grid-template-columns: 2fr repeat(4, 1fr); }
.admin-review-list__tip,.admin-review-list__error { margin: 0; }
.admin-review-list__error { color: #dc2626; }
@media (max-width: 960px) {
  .admin-review-list__hero,
  .admin-review-list__row,
  .admin-review-list__panel-header {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
