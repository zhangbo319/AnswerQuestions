<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { listReviewTasks } from '../api/adminReview'
import type { ReviewListItem } from '../types/adminReview'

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
      pageNo: 1,
      pageSize: 20,
    })
    total.value = data.total
    records.value = data.records
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载评分列表失败'
  } finally {
    loading.value = false
  }
}

async function goDetail(sheetId: number) {
  await router.push({
    name: 'admin-review-detail',
    params: { sheetId: String(sheetId) },
  })
}

onMounted(loadReviewTasks)
</script>

<template>
  <main class="admin-review-list">
    <section class="admin-review-list__hero">
      <div>
        <p class="admin-review-list__eyebrow">Admin Reviews</p>
        <h1>评分任务</h1>
        <p class="admin-review-list__intro">按场次查看待评分答卷并进入逐题评分详情。</p>
      </div>
      <router-link class="admin-review-list__link" :to="{ name: 'admin-session-list' }">
        返回场次列表
      </router-link>
    </section>

    <section class="admin-review-list__filters">
      <label>
        <span>关键字</span>
        <input v-model="query.keyword" placeholder="姓名或工号" />
      </label>
      <label>
        <span>评分状态</span>
        <select v-model="query.reviewStatus">
          <option value="pending">pending</option>
          <option value="finished">finished</option>
        </select>
      </label>
      <label>
        <span>作答来源</span>
        <select v-model="query.entryType" data-testid="review-entry-type-filter">
          <option value="">全部</option>
          <option value="feishu">飞书</option>
          <option value="h5">H5</option>
        </select>
      </label>
      <button type="button" class="admin-review-list__button" @click="loadReviewTasks">刷新</button>
    </section>

    <section class="admin-review-list__panel">
      <header class="admin-review-list__panel-header">
        <h2>评分任务列表</h2>
        <span>共 {{ total }} 条</span>
      </header>

      <p v-if="loading" class="admin-review-list__tip">正在加载评分任务...</p>
      <p v-if="errorMessage" class="admin-review-list__error">{{ errorMessage }}</p>

      <div v-if="records.length" class="admin-review-list__table">
        <article
          v-for="item in records"
          :key="item.sheetId"
          class="admin-review-list__row"
          @click="goDetail(item.sheetId)"
        >
          <div>
            <strong>{{ item.userName }}</strong>
            <p>{{ item.departmentName || '未分配部门' }}</p>
          </div>
          <div>
            <span>工号</span>
            <strong>{{ item.employeeNo || '-' }}</strong>
          </div>
          <div>
            <span>待评分</span>
            <strong>{{ item.pendingCount }}</strong>
          </div>
          <div>
            <span>状态</span>
            <strong>{{ item.sheetStatus }}</strong>
          </div>
          <div>
            <span>来源</span>
            <strong>{{ item.entryType === 'h5' ? 'H5' : '飞书' }}</strong>
          </div>
        </article>
      </div>

      <p v-else-if="!loading" class="admin-review-list__tip">当前没有匹配的评分任务。</p>
    </section>
  </main>
</template>

<style scoped>
.admin-review-list {
  max-width: 72rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-review-list__hero,
.admin-review-list__filters,
.admin-review-list__panel {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-review-list__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-review-list__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-review-list__intro {
  color: #64748b;
}

.admin-review-list__link,
.admin-review-list__button {
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-review-list__filters {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-review-list__filters label {
  display: grid;
  gap: 0.45rem;
}

.admin-review-list__filters span,
.admin-review-list__row span {
  color: #64748b;
  font-size: 0.84rem;
}

.admin-review-list__filters input,
.admin-review-list__filters select {
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 1rem;
  padding: 0.85rem 0.95rem;
}

.admin-review-list__panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.admin-review-list__table {
  display: grid;
  gap: 0.75rem;
}

.admin-review-list__row {
  display: grid;
  grid-template-columns: 2fr repeat(4, 1fr);
  gap: 0.75rem;
  padding: 1rem;
  border-radius: 1rem;
  background: rgba(248, 250, 252, 0.96);
  cursor: pointer;
}

.admin-review-list__row p,
.admin-review-list__tip {
  margin: 0;
  color: #64748b;
}

.admin-review-list__error {
  color: #dc2626;
}

@media (max-width: 768px) {
  .admin-review-list__hero,
  .admin-review-list__filters,
  .admin-review-list__row {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
