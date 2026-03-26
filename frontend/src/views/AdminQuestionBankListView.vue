<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listAdminQuestionBanks } from '../api/adminQuestionBank'
import type { QuestionBankListItem } from '../types/adminQuestionBank'
import AdminPagination from '../components/AdminPagination.vue'

const router = useRouter()
const loading = ref(false)
const errorMessage = ref('')
const total = ref(0)
const records = ref<QuestionBankListItem[]>([])
const query = reactive({
  keyword: '',
  bankType: '',
  pageNo: 1,
  pageSize: 20,
})

async function loadQuestionBanks() {
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await listAdminQuestionBanks({
      keyword: query.keyword.trim() || undefined,
      bankType: query.bankType || undefined,
      pageNo: query.pageNo,
      pageSize: query.pageSize,
    })
    total.value = data.total
    records.value = data.records
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载题库列表失败'
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  query.pageNo = 1
  loadQuestionBanks()
}

function updatePageNo(pageNo: number) {
  query.pageNo = pageNo
  loadQuestionBanks()
}

function updatePageSize(pageSize: number) {
  query.pageSize = pageSize
  query.pageNo = 1
  loadQuestionBanks()
}

async function goDetail(bankId: number) {
  await router.push({ name: 'admin-question-bank-detail', params: { bankId: String(bankId) } })
}

onMounted(loadQuestionBanks)
</script>

<template>
  <main class="admin-question-bank-list admin-page">
    <section class="admin-question-bank-list__hero admin-page__hero">
      <div>
        <p class="admin-question-bank-list__eyebrow admin-page__eyebrow">题库资源管理</p>
        <h1>题库管理</h1>
        <p class="admin-question-bank-list__intro admin-page__intro">查看题库来源、类型与题目规模，支撑试卷组卷与导入巡检。</p>
      </div>
      <div class="admin-question-bank-list__hero-actions admin-page__hero-actions">
        <router-link class="admin-question-bank-list__link" :to="{ name: 'admin-question-bank-create' }">
          新建题库
        </router-link>
        <router-link class="admin-question-bank-list__link" :to="{ name: 'admin-question-bank-import' }">
          导入题库
        </router-link>
        <router-link class="admin-question-bank-list__link" :to="{ name: 'admin-category-list' }">
          分类字典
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
      <div class="admin-page__filters-grid">
        <label>
          <span>关键字</span>
          <input v-model="query.keyword" placeholder="请输入题库名称" />
        </label>
        <label>
          <span>题库类型</span>
          <select v-model="query.bankType">
            <option value="">全部</option>
            <option value="exam">考试题库</option>
            <option value="questionnaire">问卷题库</option>
          </select>
        </label>
        <div class="admin-page__toolbar">
          <button type="button" class="admin-question-bank-list__button" @click="handleQuery">查询</button>
        </div>
      </div>
    </section>

    <section class="admin-page__metrics">
      <div class="admin-page__metric"><span>题库总数</span><strong>{{ total }}</strong></div>
      <div class="admin-page__metric"><span>当前页考试题库</span><strong>{{ records.filter((item) => item.bankType === 'exam').length }}</strong></div>
      <div class="admin-page__metric"><span>当前页问卷题库</span><strong>{{ records.filter((item) => item.bankType === 'questionnaire').length }}</strong></div>
      <div class="admin-page__metric"><span>当前页手工维护</span><strong>{{ records.filter((item) => item.sourceType === 'manual').length }}</strong></div>
    </section>

    <section class="admin-question-bank-list__panel">
      <header class="admin-question-bank-list__panel-header">
        <h2>题库列表</h2>
        <span>共 {{ total }} 条</span>
      </header>
      <p v-if="loading" class="admin-question-bank-list__tip">正在加载题库列表...</p>
      <p v-if="errorMessage" class="admin-question-bank-list__error">{{ errorMessage }}</p>

      <div v-if="records.length" class="admin-question-bank-list__table">
        <div class="admin-page__table-head">
          <span>题库名称 / 来源 / 类型 / 状态</span>
          <span>点击整行进入详情页</span>
        </div>
        <article
          v-for="item in records"
          :key="item.id"
          class="admin-question-bank-list__row"
          @click="goDetail(item.id)"
        >
          <div class="admin-page__list-main">
            <strong>{{ item.bankName }}</strong>
            <p>{{ item.sourceType === 'manual' ? '手工维护' : item.sourceType === 'import' ? '导入生成' : item.sourceType }}</p>
          </div>
          <div><span>类型</span><strong>{{ item.bankType === 'exam' ? '考试题库' : '问卷题库' }}</strong></div>
          <div><span>状态</span><strong>{{ item.status === 1 ? '启用' : '停用' }}</strong></div>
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

      <p v-else-if="!loading" class="admin-question-bank-list__tip">当前没有匹配的题库记录。</p>
    </section>
  </main>
</template>

<style scoped>
.admin-question-bank-list {
  max-width: 1360px;
}

.admin-question-bank-list__hero-actions {
  justify-content: flex-end;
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
}

.admin-question-bank-list__tip,
.admin-question-bank-list__row p {
  margin: 0;
}

.admin-question-bank-list__error {
  color: #dc2626;
}

@media (max-width: 960px) {
  .admin-question-bank-list__row {
    grid-template-columns: 1fr;
  }

  .admin-question-bank-list__hero-actions {
    flex-direction: column;
  }
}
</style>
