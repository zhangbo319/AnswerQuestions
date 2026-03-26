<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listAdminSessions } from '../api/adminSession'
import type { AdminSessionListItem } from '../types/adminSession'
import AdminPagination from '../components/AdminPagination.vue'
import AdminStatusBadge from '../components/AdminStatusBadge.vue'

const router = useRouter()
const loading = ref(false)
const errorMessage = ref('')
const sessions = ref<AdminSessionListItem[]>([])
const total = ref(0)
const query = reactive({
  keyword: '',
  status: '',
  pageNo: 1,
  pageSize: 20,
})

async function loadSessions() {
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await listAdminSessions({
      keyword: query.keyword.trim() || undefined,
      status: query.status || undefined,
      pageNo: query.pageNo,
      pageSize: query.pageSize,
    })
    sessions.value = data.records
    total.value = data.total
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载场次列表失败'
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  query.pageNo = 1
  loadSessions()
}

function updatePageNo(pageNo: number) {
  query.pageNo = pageNo
  loadSessions()
}

function updatePageSize(pageSize: number) {
  query.pageSize = pageSize
  query.pageNo = 1
  loadSessions()
}

function sessionStatusToBadge(status: string): 'draft' | 'published' | 'active' | 'closed' {
  if (status === 'running') return 'active'
  if (status === 'draft') return 'draft'
  if (status === 'published') return 'published'
  return 'closed'
}

async function goDetail(sessionId: number) {
  await router.push({
    name: 'admin-session-detail',
    params: { sessionId: String(sessionId) },
  })
}

onMounted(loadSessions)
</script>

<template>
  <main class="admin-session-list admin-page">
    <section class="admin-session-list__hero admin-page__hero">
      <div>
        <p class="admin-session-list__eyebrow admin-page__eyebrow">考试场次管理</p>
        <h1>场次管理</h1>
        <p class="admin-session-list__intro admin-page__intro">从前端直接查看正式考试场次、状态和所挂载试卷。</p>
      </div>
      <div class="admin-session-list__hero-actions admin-page__hero-actions">
        <router-link class="admin-session-list__link" :to="{ name: 'feishu-entry' }">
          返回答题端
        </router-link>
        <router-link class="admin-session-list__paper-link" :to="{ name: 'admin-paper-list' }">
          查看试卷管理
        </router-link>
        <router-link class="admin-session-list__create-link" :to="{ name: 'admin-session-create' }">
          新建场次
        </router-link>
      </div>
    </section>

    <section class="admin-session-list__filters">
      <div class="admin-page__filters-grid">
        <label>
          <span>关键字</span>
          <input v-model="query.keyword" placeholder="请输入场次名称" />
        </label>
        <label>
          <span>状态</span>
          <select v-model="query.status">
            <option value="">全部</option>
            <option value="draft">草稿</option>
            <option value="published">已发布</option>
            <option value="running">进行中</option>
            <option value="closed">已关闭</option>
          </select>
        </label>
        <div class="admin-page__toolbar">
          <button type="button" class="admin-session-list__button" @click="handleQuery">查询</button>
        </div>
      </div>
    </section>

    <section class="admin-page__metrics">
      <div class="admin-page__metric"><span>场次总数</span><strong>{{ total }}</strong></div>
      <div class="admin-page__metric"><span>当前页已发布</span><strong>{{ sessions.filter((item) => item.status === 'published').length }}</strong></div>
      <div class="admin-page__metric"><span>当前页进行中</span><strong>{{ sessions.filter((item) => item.status === 'running').length }}</strong></div>
      <div class="admin-page__metric"><span>当前页 H5 开启</span><strong>{{ sessions.filter((item) => item.enableH5Entry).length }}</strong></div>
    </section>

    <section class="admin-session-list__panel">
      <header class="admin-session-list__panel-header">
        <h2>场次列表</h2>
        <span>共 {{ total }} 条</span>
      </header>

      <p v-if="loading" class="admin-session-list__tip">正在加载场次列表...</p>
      <p v-if="errorMessage" class="admin-session-list__error">{{ errorMessage }}</p>

      <div v-if="sessions.length" class="admin-session-list__table">
        <div class="admin-page__table-head">
          <span>场次名称 / 编码 / 状态 / H5 与 SSE 开关</span>
          <span>点击整行进入详情页</span>
        </div>
        <article
          v-for="item in sessions"
          :key="item.id"
          class="admin-session-list__row"
          @click="goDetail(item.id)"
        >
          <div class="admin-page__list-main">
            <strong>{{ item.sessionName }}</strong>
            <p>{{ item.paperName }}</p>
          </div>
          <div>
            <span>编码</span>
            <strong>{{ item.sessionCode }}</strong>
          </div>
          <div>
            <span>状态</span>
            <AdminStatusBadge :status="sessionStatusToBadge(item.status)" />
          </div>
          <div>
            <span>手动关闭</span>
            <strong>{{ item.manualClosedFlag ? '是' : '否' }}</strong>
          </div>
          <div>
            <span>H5/SSE</span>
            <strong>{{ item.enableH5Entry ? 'H5 开启' : 'H5 关闭' }} / {{ item.enableSseTrialMode ? 'SSE 开启' : 'SSE 关闭' }}</strong>
          </div>
        </article>
        <AdminPagination
          :total="total"
          :page-no="query.pageNo"
          :page-size="query.pageSize"
          :current-size="sessions.length"
          @update:page-no="updatePageNo"
          @update:page-size="updatePageSize"
        />
      </div>

      <p v-else-if="!loading" class="admin-session-list__tip">当前没有匹配的场次记录。</p>
    </section>
  </main>
</template>

<style scoped>
.admin-session-list {
  max-width: 1360px;
}

.admin-session-list__hero h1,
.admin-session-list__intro {
  margin: 0.35rem 0 0;
}

.admin-session-list__hero-actions {
  justify-content: flex-end;
}

.admin-session-list__panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.admin-session-list__table {
  display: grid;
  gap: 0.75rem;
}

.admin-session-list__row {
  display: grid;
  grid-template-columns: 2fr repeat(4, 1fr);
  gap: 0.75rem;
}

.admin-session-list__row p,
.admin-session-list__row span,
.admin-session-list__tip {
  margin: 0;
}

.admin-session-list__error {
  color: #dc2626;
}

@media (max-width: 768px) {
  .admin-session-list__row {
    grid-template-columns: 1fr;
  }
}
</style>
