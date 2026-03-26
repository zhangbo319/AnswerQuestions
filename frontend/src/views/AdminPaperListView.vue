<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listAdminPapers } from '../api/adminPaper'
import type { PaperListItem } from '../types/adminPaper'

const router = useRouter()
const loading = ref(false)
const errorMessage = ref('')
const total = ref(0)
const records = ref<PaperListItem[]>([])
const query = reactive({
  keyword: '',
  paperMode: '',
  publishStatus: '',
})

async function loadPapers() {
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await listAdminPapers({
      keyword: query.keyword.trim() || undefined,
      paperMode: query.paperMode || undefined,
      publishStatus: query.publishStatus || undefined,
      pageNo: 1,
      pageSize: 20,
    })
    total.value = data.total
    records.value = data.records
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载试卷列表失败'
  } finally {
    loading.value = false
  }
}

async function goDetail(paperId: number) {
  await router.push({ name: 'admin-paper-detail', params: { paperId: String(paperId) } })
}

onMounted(loadPapers)
</script>

<template>
  <main class="admin-paper-list">
    <section class="admin-paper-list__hero">
      <div>
        <p class="admin-paper-list__eyebrow">Admin Papers</p>
        <h1>试卷管理</h1>
        <p class="admin-paper-list__intro">查看试卷版本、发布状态、总分和随机种子。</p>
      </div>
      <div class="admin-paper-list__hero-actions">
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
      <label>
        <span>关键字</span>
        <input v-model="query.keyword" placeholder="按试卷名称筛选" />
      </label>
      <label>
        <span>模式</span>
        <select v-model="query.paperMode">
          <option value="">全部</option>
          <option value="exam">exam</option>
          <option value="questionnaire">questionnaire</option>
        </select>
      </label>
      <label>
        <span>发布状态</span>
        <select v-model="query.publishStatus">
          <option value="">全部</option>
          <option value="draft">draft</option>
          <option value="published">published</option>
          <option value="disabled">disabled</option>
        </select>
      </label>
      <button type="button" class="admin-paper-list__button" @click="loadPapers">刷新</button>
    </section>

    <section class="admin-paper-list__panel">
      <header class="admin-paper-list__panel-header">
        <h2>试卷列表</h2>
        <span>共 {{ total }} 条</span>
      </header>
      <p v-if="loading" class="admin-paper-list__tip">正在加载试卷列表...</p>
      <p v-if="errorMessage" class="admin-paper-list__error">{{ errorMessage }}</p>

      <div v-if="records.length" class="admin-paper-list__table">
        <article v-for="item in records" :key="item.id" class="admin-paper-list__row" @click="goDetail(item.id)">
          <div>
            <strong>{{ item.paperName }}</strong>
            <p>{{ item.paperMode }}</p>
          </div>
          <div><span>总分</span><strong>{{ item.totalScore }}</strong></div>
          <div><span>及格分</span><strong>{{ item.passScore }}</strong></div>
          <div><span>版本</span><strong>{{ item.versionNo }}</strong></div>
          <div><span>状态</span><strong>{{ item.publishStatus }}</strong></div>
        </article>
      </div>

      <p v-else-if="!loading" class="admin-paper-list__tip">当前没有匹配的试卷记录。</p>
    </section>
  </main>
</template>

<style scoped>
.admin-paper-list {
  max-width: 76rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-paper-list__hero,
.admin-paper-list__filters,
.admin-paper-list__panel {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-paper-list__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-paper-list__hero-actions {
  display: flex;
  gap: 0.75rem;
  align-items: flex-start;
}

.admin-paper-list__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-paper-list__intro {
  color: #64748b;
}

.admin-paper-list__link,
.admin-paper-list__button {
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-paper-list__bank-link {
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  color: #3b0764;
  background: linear-gradient(135deg, #f5d0fe, #e879f9);
}

.admin-paper-list__filters {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-paper-list__filters label {
  display: grid;
  gap: 0.45rem;
}

.admin-paper-list__filters input,
.admin-paper-list__filters select {
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 1rem;
  padding: 0.85rem 0.95rem;
}

.admin-paper-list__filters span,
.admin-paper-list__row span {
  color: #64748b;
  font-size: 0.84rem;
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
  padding: 1rem;
  border-radius: 1rem;
  background: rgba(248, 250, 252, 0.96);
  cursor: pointer;
}

.admin-paper-list__tip,
.admin-paper-list__row p {
  margin: 0;
  color: #64748b;
}

.admin-paper-list__error {
  color: #dc2626;
}

@media (max-width: 960px) {
  .admin-paper-list__hero,
  .admin-paper-list__filters,
  .admin-paper-list__row {
    grid-template-columns: 1fr;
    display: grid;
  }

  .admin-paper-list__hero-actions {
    flex-direction: column;
  }
}
</style>
