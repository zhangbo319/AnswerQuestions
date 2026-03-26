<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listAdminSessions } from '../api/adminSession'
import type { AdminSessionListItem } from '../types/adminSession'

const router = useRouter()
const loading = ref(false)
const errorMessage = ref('')
const sessions = ref<AdminSessionListItem[]>([])
const total = ref(0)
const query = reactive({
  keyword: '',
  status: '',
})

async function loadSessions() {
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await listAdminSessions({
      keyword: query.keyword.trim() || undefined,
      status: query.status || undefined,
      pageNo: 1,
      pageSize: 20,
    })
    sessions.value = data.records
    total.value = data.total
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载场次列表失败'
  } finally {
    loading.value = false
  }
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
  <main class="admin-session-list">
    <section class="admin-session-list__hero">
      <div>
        <p class="admin-session-list__eyebrow">Admin Sessions</p>
        <h1>场次管理</h1>
        <p class="admin-session-list__intro">从前端直接查看正式考试场次、状态和所挂载试卷。</p>
      </div>
      <router-link class="admin-session-list__link" :to="{ name: 'feishu-entry' }">
        返回答题端
      </router-link>
      <router-link class="admin-session-list__paper-link" :to="{ name: 'admin-paper-list' }">
        查看试卷管理
      </router-link>
    </section>

    <section class="admin-session-list__filters">
      <label>
        <span>关键字</span>
        <input v-model="query.keyword" placeholder="按场次名称筛选" />
      </label>
      <label>
        <span>状态</span>
        <select v-model="query.status">
          <option value="">全部</option>
          <option value="draft">draft</option>
          <option value="published">published</option>
          <option value="running">running</option>
          <option value="closed">closed</option>
        </select>
      </label>
      <button type="button" class="admin-session-list__button" @click="loadSessions">筛选</button>
    </section>

    <section class="admin-session-list__panel">
      <header class="admin-session-list__panel-header">
        <h2>场次列表</h2>
        <span>共 {{ total }} 条</span>
      </header>

      <p v-if="loading" class="admin-session-list__tip">正在加载场次列表...</p>
      <p v-if="errorMessage" class="admin-session-list__error">{{ errorMessage }}</p>

      <div v-if="sessions.length" class="admin-session-list__table">
        <article
          v-for="item in sessions"
          :key="item.id"
          class="admin-session-list__row"
          @click="goDetail(item.id)"
        >
          <div>
            <strong>{{ item.sessionName }}</strong>
            <p>{{ item.paperName }}</p>
          </div>
          <div>
            <span>编码</span>
            <strong>{{ item.sessionCode }}</strong>
          </div>
          <div>
            <span>状态</span>
            <strong>{{ item.status }}</strong>
          </div>
          <div>
            <span>手动关闭</span>
            <strong>{{ item.manualClosedFlag }}</strong>
          </div>
        </article>
      </div>

      <p v-else-if="!loading" class="admin-session-list__tip">当前没有匹配的场次记录。</p>
    </section>
  </main>
</template>

<style scoped>
.admin-session-list {
  max-width: 72rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-session-list__hero,
.admin-session-list__filters,
.admin-session-list__panel {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-session-list__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-session-list__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-session-list__hero h1,
.admin-session-list__intro {
  margin: 0.35rem 0 0;
}

.admin-session-list__intro {
  color: #64748b;
}

.admin-session-list__link,
.admin-session-list__button {
  border: 0;
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-session-list__paper-link {
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  color: #052e16;
  background: linear-gradient(135deg, #86efac, #4ade80);
}

.admin-session-list__filters {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-session-list__filters label {
  display: grid;
  gap: 0.45rem;
}

.admin-session-list__filters span {
  color: #64748b;
  font-size: 0.84rem;
}

.admin-session-list__filters input,
.admin-session-list__filters select {
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 1rem;
  padding: 0.85rem 0.95rem;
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
  grid-template-columns: 2fr repeat(3, 1fr);
  gap: 0.75rem;
  padding: 1rem;
  border-radius: 1rem;
  background: rgba(248, 250, 252, 0.96);
  cursor: pointer;
}

.admin-session-list__row p,
.admin-session-list__row span,
.admin-session-list__tip {
  margin: 0;
  color: #64748b;
}

.admin-session-list__error {
  color: #dc2626;
}

@media (max-width: 768px) {
  .admin-session-list__hero,
  .admin-session-list__filters,
  .admin-session-list__row {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
