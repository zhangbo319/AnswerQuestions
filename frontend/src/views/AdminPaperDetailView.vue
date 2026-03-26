<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { copyAdminPaperVersion, getAdminPaperDetail, getAdminPaperPublishHistories, publishAdminPaper, publishCheckAdminPaper } from '../api/adminPaper'
import type { PaperDetail, PaperPublishHistoryListItem } from '../types/adminPaper'
import { hasAdminPerm } from '../utils/adminAuth'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const detail = ref<PaperDetail | null>(null)
const histories = ref<PaperPublishHistoryListItem[]>([])
const canEditPaper = () => hasAdminPerm('paper:edit')
const canPublishPaper = () => hasAdminPerm('paper:publish')
const canCopyPaper = () => hasAdminPerm('paper:copy')

async function loadDetail() {
  const paperId = Number(route.params.paperId ?? 0)
  if (!paperId) {
    errorMessage.value = '缺少试卷 ID'
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    const [detailData, historyData] = await Promise.all([
      getAdminPaperDetail(paperId),
      getAdminPaperPublishHistories(paperId),
    ])
    detail.value = detailData
    histories.value = historyData
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载试卷详情失败'
  } finally {
    loading.value = false
  }
}

async function runPublishCheck() {
  if (!detail.value) {
    return
  }
  errorMessage.value = ''
  successMessage.value = ''
  try {
    const result = await publishCheckAdminPaper({ paperId: detail.value.id })
    successMessage.value = result.pass ? '发布校验通过' : `发布校验未通过：${result.errors.join('；')}`
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '发布校验失败'
  }
}

async function runPublish() {
  if (!detail.value) {
    return
  }
  errorMessage.value = ''
  successMessage.value = ''
  try {
    await publishAdminPaper({ paperId: detail.value.id })
    successMessage.value = '试卷已发布'
    await loadDetail()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '发布试卷失败'
  }
}

async function runCopyVersion() {
  if (!detail.value) {
    return
  }
  errorMessage.value = ''
  successMessage.value = ''
  try {
    const result = await copyAdminPaperVersion({ sourcePaperId: detail.value.id })
    successMessage.value = `已复制为版本 ${result.versionNo}`
    await router.push({ name: 'admin-paper-detail', params: { paperId: String(result.newPaperId) } })
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '复制版本失败'
  }
}

onMounted(loadDetail)
</script>

<template>
  <main class="admin-paper-detail">
    <section class="admin-paper-detail__hero">
      <div>
        <p class="admin-paper-detail__eyebrow">Admin Paper Detail</p>
        <h1>{{ detail?.paperName || '试卷详情' }}</h1>
        <p class="admin-paper-detail__sub">试卷 ID：{{ detail?.id || '-' }}</p>
      </div>
      <div class="admin-paper-detail__hero-actions">
        <router-link
          v-if="canEditPaper()"
          class="admin-paper-detail__link"
          :to="{ name: 'admin-paper-edit', params: { paperId: String(detail?.id || route.params.paperId) } }"
        >
          编辑试卷
        </router-link>
        <button
          v-if="canPublishPaper()"
          data-testid="paper-publish-check"
          type="button"
          class="admin-paper-detail__button"
          @click="runPublishCheck"
        >
          发布校验
        </button>
        <button
          v-if="canPublishPaper()"
          data-testid="paper-publish"
          type="button"
          class="admin-paper-detail__button"
          @click="runPublish"
        >
          发布试卷
        </button>
        <button
          v-if="canCopyPaper()"
          data-testid="paper-copy-version"
          type="button"
          class="admin-paper-detail__button"
          @click="runCopyVersion"
        >
          复制版本
        </button>
        <router-link class="admin-paper-detail__link" :to="{ name: 'admin-paper-list' }">
          返回试卷列表
        </router-link>
      </div>
    </section>

    <section v-if="detail" class="admin-paper-detail__meta">
      <div><span>模式</span><strong>{{ detail.paperMode }}</strong></div>
      <div><span>时长</span><strong>{{ detail.durationMinutes }}</strong></div>
      <div><span>总分</span><strong>{{ detail.totalScore }}</strong></div>
      <div><span>及格分</span><strong>{{ detail.passScore }}</strong></div>
      <div><span>版本</span><strong>{{ detail.versionNo }}</strong></div>
      <div><span>随机种子</span><strong>{{ detail.randomSeed || '-' }}</strong></div>
    </section>

    <p v-if="loading" class="admin-paper-detail__tip">正在加载试卷详情...</p>
    <p v-if="errorMessage" class="admin-paper-detail__error">{{ errorMessage }}</p>
    <p v-if="successMessage" class="admin-paper-detail__success">{{ successMessage }}</p>

    <section v-if="detail" class="admin-paper-detail__panel">
      <header class="admin-paper-detail__panel-header">
        <h2>随机规则</h2>
        <span>{{ detail.rules.length }} 条</span>
      </header>
      <div v-if="detail.rules.length" class="admin-paper-detail__table">
        <article v-for="rule in detail.rules" :key="rule.id" class="admin-paper-detail__row">
          <div><strong>{{ rule.questionType }}</strong><p>题库 {{ rule.sourceBankId }}</p></div>
          <div><span>题量</span><strong>{{ rule.questionCount }}</strong></div>
          <div><span>期望分值</span><strong>{{ rule.expectedScore }}</strong></div>
          <div><span>顺序</span><strong>{{ rule.sortNo }}</strong></div>
        </article>
      </div>
    </section>

    <section v-if="detail" class="admin-paper-detail__panel">
      <header class="admin-paper-detail__panel-header">
        <h2>题目快照</h2>
        <span>{{ detail.questions.length }} 题</span>
      </header>
      <div v-if="detail.questions.length" class="admin-paper-detail__questions">
        <article v-for="question in detail.questions" :key="question.id" class="admin-paper-detail__question">
          <div>
            <strong>{{ question.questionType }}</strong>
            <p>{{ question.stem }}</p>
          </div>
          <div><span>分类</span><strong>{{ question.categoryName || '-' }}</strong></div>
          <div><span>分值</span><strong>{{ question.score }}</strong></div>
          <div><span>选项</span><strong>{{ question.options.map((item) => item.optionKey).join(', ') || '-' }}</strong></div>
        </article>
      </div>
    </section>

    <section class="admin-paper-detail__panel">
      <header class="admin-paper-detail__panel-header">
        <h2>发布历史</h2>
        <span>{{ histories.length }} 次</span>
      </header>
      <div v-if="histories.length" class="admin-paper-detail__table">
        <article v-for="history in histories" :key="history.historyId" class="admin-paper-detail__row">
          <div><strong>版本 {{ history.versionNo }}</strong><p>{{ history.publishTime }}</p></div>
          <div><span>状态</span><strong>{{ history.publishStatus }}</strong></div>
          <div><span>随机种子</span><strong>{{ history.randomSeed || '-' }}</strong></div>
          <div><span>historyId</span><strong>{{ history.historyId }}</strong></div>
        </article>
      </div>
    </section>
  </main>
</template>

<style scoped>
.admin-paper-detail {
  max-width: 78rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-paper-detail__hero,
.admin-paper-detail__meta,
.admin-paper-detail__panel {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-paper-detail__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-paper-detail__hero-actions {
  display: flex;
  gap: 0.75rem;
  align-items: flex-start;
  flex-wrap: wrap;
}

.admin-paper-detail__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-paper-detail__sub {
  color: #64748b;
}

.admin-paper-detail__link,
.admin-paper-detail__button {
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-paper-detail__meta {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-paper-detail__meta div,
.admin-paper-detail__row,
.admin-paper-detail__question {
  border-radius: 1rem;
  background: rgba(248, 250, 252, 0.96);
}

.admin-paper-detail__meta div {
  padding: 0.95rem;
  display: grid;
  gap: 0.35rem;
}

.admin-paper-detail__panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.admin-paper-detail__table,
.admin-paper-detail__questions {
  display: grid;
  gap: 0.75rem;
}

.admin-paper-detail__row,
.admin-paper-detail__question {
  display: grid;
  grid-template-columns: 1.5fr repeat(3, 1fr);
  gap: 0.75rem;
  padding: 1rem;
}

.admin-paper-detail__tip,
.admin-paper-detail__row p,
.admin-paper-detail__row span,
.admin-paper-detail__question p,
.admin-paper-detail__question span,
.admin-paper-detail__meta span {
  margin: 0;
  color: #64748b;
}

.admin-paper-detail__error {
  color: #dc2626;
}

.admin-paper-detail__success {
  color: #166534;
}

@media (max-width: 960px) {
  .admin-paper-detail__hero,
  .admin-paper-detail__meta,
  .admin-paper-detail__row,
  .admin-paper-detail__question {
    grid-template-columns: 1fr;
    display: grid;
  }

  .admin-paper-detail__hero-actions {
    flex-direction: column;
  }
}
</style>
