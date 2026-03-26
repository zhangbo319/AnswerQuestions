<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listAdminQuestionBanks } from '../api/adminQuestionBank'
import type { QuestionBankListItem } from '../types/adminQuestionBank'

const router = useRouter()
const loading = ref(false)
const errorMessage = ref('')
const total = ref(0)
const records = ref<QuestionBankListItem[]>([])
const query = reactive({
  keyword: '',
  bankType: '',
})

async function loadQuestionBanks() {
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await listAdminQuestionBanks({
      keyword: query.keyword.trim() || undefined,
      bankType: query.bankType || undefined,
      pageNo: 1,
      pageSize: 20,
    })
    total.value = data.total
    records.value = data.records
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载题库列表失败'
  } finally {
    loading.value = false
  }
}

async function goDetail(bankId: number) {
  await router.push({ name: 'admin-question-bank-detail', params: { bankId: String(bankId) } })
}

onMounted(loadQuestionBanks)
</script>

<template>
  <main class="admin-question-bank-list">
    <section class="admin-question-bank-list__hero">
      <div>
        <p class="admin-question-bank-list__eyebrow">Admin Question Banks</p>
        <h1>题库管理</h1>
        <p class="admin-question-bank-list__intro">查看题库来源、类型与题目规模，支撑试卷组卷与导入巡检。</p>
      </div>
      <div class="admin-question-bank-list__hero-actions">
        <router-link class="admin-question-bank-list__link" :to="{ name: 'admin-question-bank-create' }">
          新建题库
        </router-link>
        <router-link class="admin-question-bank-list__link" :to="{ name: 'admin-question-bank-import' }">
          导入题库
        </router-link>
        <router-link class="admin-question-bank-list__link" :to="{ name: 'admin-paper-list' }">
          返回试卷列表
        </router-link>
        <router-link class="admin-question-bank-list__link" :to="{ name: 'admin-import-job-list' }">
          查看导入任务
        </router-link>
      </div>
    </section>

    <section class="admin-question-bank-list__filters">
      <label>
        <span>关键字</span>
        <input v-model="query.keyword" placeholder="按题库名称筛选" />
      </label>
      <label>
        <span>题库类型</span>
        <select v-model="query.bankType">
          <option value="">全部</option>
          <option value="exam">exam</option>
          <option value="questionnaire">questionnaire</option>
        </select>
      </label>
      <button type="button" class="admin-question-bank-list__button" @click="loadQuestionBanks">刷新</button>
    </section>

    <section class="admin-question-bank-list__panel">
      <header class="admin-question-bank-list__panel-header">
        <h2>题库列表</h2>
        <span>共 {{ total }} 条</span>
      </header>
      <p v-if="loading" class="admin-question-bank-list__tip">正在加载题库列表...</p>
      <p v-if="errorMessage" class="admin-question-bank-list__error">{{ errorMessage }}</p>

      <div v-if="records.length" class="admin-question-bank-list__table">
        <article
          v-for="item in records"
          :key="item.id"
          class="admin-question-bank-list__row"
          @click="goDetail(item.id)"
        >
          <div>
            <strong>{{ item.bankName }}</strong>
            <p>{{ item.sourceType }}</p>
          </div>
          <div><span>类型</span><strong>{{ item.bankType }}</strong></div>
          <div><span>状态</span><strong>{{ item.status }}</strong></div>
        </article>
      </div>

      <p v-else-if="!loading" class="admin-question-bank-list__tip">当前没有匹配的题库记录。</p>
    </section>
  </main>
</template>

<style scoped>
.admin-question-bank-list {
  max-width: 72rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-question-bank-list__hero,
.admin-question-bank-list__filters,
.admin-question-bank-list__panel {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-question-bank-list__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-question-bank-list__hero-actions {
  display: flex;
  gap: 0.75rem;
  align-items: flex-start;
}

.admin-question-bank-list__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-question-bank-list__intro {
  color: #64748b;
}

.admin-question-bank-list__link,
.admin-question-bank-list__button {
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-question-bank-list__filters {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-question-bank-list__filters label {
  display: grid;
  gap: 0.45rem;
}

.admin-question-bank-list__filters input,
.admin-question-bank-list__filters select {
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 1rem;
  padding: 0.85rem 0.95rem;
}

.admin-question-bank-list__filters span,
.admin-question-bank-list__row span {
  color: #64748b;
  font-size: 0.84rem;
}

.admin-question-bank-list__panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.admin-question-bank-list__table {
  display: grid;
  gap: 0.75rem;
}

.admin-question-bank-list__row {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr;
  gap: 0.75rem;
  padding: 1rem;
  border-radius: 1rem;
  background: rgba(248, 250, 252, 0.96);
  cursor: pointer;
}

.admin-question-bank-list__tip,
.admin-question-bank-list__row p {
  margin: 0;
  color: #64748b;
}

.admin-question-bank-list__error {
  color: #dc2626;
}

@media (max-width: 960px) {
  .admin-question-bank-list__hero,
  .admin-question-bank-list__filters,
  .admin-question-bank-list__row {
    grid-template-columns: 1fr;
    display: grid;
  }

  .admin-question-bank-list__hero-actions {
    flex-direction: column;
  }
}
</style>
