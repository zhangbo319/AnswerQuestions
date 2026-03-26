<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listAdminPapers } from '../api/adminPaper'
import type { PaperListItem } from '../types/adminPaper'
import AdminPagination from '../components/AdminPagination.vue'
import AdminStatusBadge from '../components/AdminStatusBadge.vue'

const router = useRouter()
const loading = ref(false)
const errorMessage = ref('')
const total = ref(0)
const records = ref<PaperListItem[]>([])
const query = reactive({
  keyword: '',
  paperMode: '',
  publishStatus: '',
  pageNo: 1,
  pageSize: 20,
})

async function loadPapers() {
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await listAdminPapers({
      keyword: query.keyword.trim() || undefined,
      paperMode: query.paperMode || undefined,
      publishStatus: query.publishStatus || undefined,
      pageNo: query.pageNo,
      pageSize: query.pageSize,
    })
    total.value = data.total
    records.value = data.records
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载试卷列表失败'
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  query.pageNo = 1
  loadPapers()
}

function updatePageNo(pageNo: number) {
  query.pageNo = pageNo
  loadPapers()
}

function updatePageSize(pageSize: number) {
  query.pageSize = pageSize
  query.pageNo = 1
  loadPapers()
}

async function goDetail(paperId: number) {
  await router.push({ name: 'admin-paper-detail', params: { paperId: String(paperId) } })
}

function paperPublishStatusToBadge(status: string): 'draft' | 'published' | 'closed' {
  if (status === 'draft') return 'draft'
  if (status === 'published') return 'published'
  return 'closed'
}

onMounted(loadPapers)
</script>

<template>
  <main class="admin-paper-list admin-page">
    <section class="admin-paper-list__hero admin-page__hero">
      <div>
        <p class="admin-paper-list__eyebrow admin-page__eyebrow">试卷资源管理</p>
        <h1>试卷管理</h1>
        <p class="admin-paper-list__intro admin-page__intro">查看试卷版本、发布状态、总分和随机种子。</p>
      </div>
      <div class="admin-paper-list__hero-actions admin-page__hero-actions">
        <router-link class="admin-paper-list__link" :to="{ name: 'admin-paper-create' }">
          新建试卷
        </router-link>
        <router-link class="admin-paper-list__link" :to="{ name: 'admin-session-list' }">
          返回场次列表
        </router-link>
        <router-link class="admin-paper-list__bank-link" :to="{ name: 'admin-question-bank-list' }">
          查看题库管理
        </router-link>
      </div>
    </section>

    <section class="admin-paper-list__filters">
      <div class="admin-page__filters-grid">
        <label>
          <span>关键字</span>
          <input v-model="query.keyword" placeholder="请输入试卷名称" />
        </label>
        <label>
          <span>模式</span>
          <select v-model="query.paperMode">
            <option value="">全部</option>
            <option value="exam">考试试卷</option>
            <option value="questionnaire">问卷试卷</option>
          </select>
        </label>
        <label>
          <span>发布状态</span>
          <select v-model="query.publishStatus">
            <option value="">全部</option>
            <option value="draft">草稿</option>
            <option value="published">已发布</option>
            <option value="disabled">已停用</option>
          </select>
        </label>
        <div class="admin-page__toolbar">
          <button type="button" class="admin-paper-list__button" @click="handleQuery">查询</button>
        </div>
      </div>
    </section>

    <section class="admin-page__metrics">
      <div class="admin-page__metric"><span>试卷总数</span><strong>{{ total }}</strong></div>
      <div class="admin-page__metric"><span>当前页已发布</span><strong>{{ records.filter((item) => item.publishStatus === 'published').length }}</strong></div>
      <div class="admin-page__metric"><span>当前页考试试卷</span><strong>{{ records.filter((item) => item.paperMode === 'exam').length }}</strong></div>
      <div class="admin-page__metric"><span>当前页问卷试卷</span><strong>{{ records.filter((item) => item.paperMode === 'questionnaire').length }}</strong></div>
    </section>

    <section class="admin-paper-list__panel">
      <header class="admin-paper-list__panel-header">
        <h2>试卷列表</h2>
        <span>共 {{ total }} 条</span>
      </header>
      <p v-if="loading" class="admin-paper-list__tip">正在加载试卷列表...</p>
      <p v-if="errorMessage" class="admin-paper-list__error">{{ errorMessage }}</p>

      <div v-if="records.length" class="admin-paper-list__table">
        <div class="admin-page__table-head">
          <span>试卷名称 / 模式 / 总分 / 版本 / 发布状态</span>
          <span>点击整行进入详情页</span>
        </div>
        <article v-for="item in records" :key="item.id" class="admin-paper-list__row" @click="goDetail(item.id)">
          <div class="admin-page__list-main">
            <strong>{{ item.paperName }}</strong>
            <p>{{ item.paperMode === 'exam' ? '考试试卷' : '问卷试卷' }}</p>
          </div>
          <div><span>总分</span><strong>{{ item.totalScore }}</strong></div>
          <div><span>及格分</span><strong>{{ item.passScore }}</strong></div>
          <div><span>版本</span><strong>{{ item.versionNo }}</strong></div>
          <div><span>状态</span>
            <AdminStatusBadge :status="paperPublishStatusToBadge(item.publishStatus)" />
          </div>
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

      <p v-else-if="!loading" class="admin-paper-list__tip">当前没有匹配的试卷记录。</p>
    </section>
  </main>
</template>

<style scoped>
.admin-paper-list {
  max-width: 1360px;
}

.admin-paper-list__hero-actions {
  justify-content: flex-end;
}

.admin-paper-list__panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.admin-paper-list__table {
  display: grid;
  gap: 0.75rem;
}

.admin-paper-list__row {
  display: grid;
  grid-template-columns: 2fr repeat(4, 1fr);
  gap: 0.75rem;
}

.admin-paper-list__tip,
.admin-paper-list__row p {
  margin: 0;
}

.admin-paper-list__error {
  color: #dc2626;
}

@media (max-width: 960px) {
  .admin-paper-list__row {
    grid-template-columns: 1fr;
  }

  .admin-paper-list__hero-actions {
    flex-direction: column;
  }
}
</style>
