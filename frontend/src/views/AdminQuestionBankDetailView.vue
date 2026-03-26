<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getAdminQuestionBankDetail, saveAdminQuestionBankQuestions } from '../api/adminQuestionBank'
import type { QuestionBankDetail, QuestionBankQuestionItem, QuestionBankQuestionSavePayload } from '../types/adminQuestionBank'
import { hasAdminPerm } from '../utils/adminAuth'

const route = useRoute()
const loading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const detail = ref<QuestionBankDetail | null>(null)
const editableQuestions = ref<QuestionBankQuestionItem[]>([])

const questionCount = computed(() => editableQuestions.value.length || detail.value?.questions.length || 0)
const canEditQuestionBank = computed(() => hasAdminPerm('questionbank:edit'))
const canImportQuestionBank = computed(() => hasAdminPerm('questionbank:import'))
const canSaveQuestions = computed(() => hasAdminPerm('questionbank:question:save'))

async function loadDetail() {
  const bankId = Number(route.params.bankId ?? 0)
  if (!bankId) {
    errorMessage.value = '缺少题库 ID'
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    detail.value = await getAdminQuestionBankDetail(bankId)
    editableQuestions.value = detail.value.questions.map((question) => ({
      ...question,
      options: question.options.map((option) => ({ ...option })),
    }))
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载题库详情失败'
  } finally {
    loading.value = false
  }
}

function addQuestion() {
  editableQuestions.value.push({
    id: Date.now(),
    questionType: 'single',
    stem: '',
    correctAnswer: '',
    analysis: '',
    score: 5,
    categoryId: null,
    requiredFlag: 1,
    sortNo: editableQuestions.value.length + 1,
    options: [
      { optionKey: 'A', optionText: '', sortNo: 1 },
      { optionKey: 'B', optionText: '', sortNo: 2 },
    ],
  })
}

function setOptionText(questionIndex: number, optionIndex: number, value: string) {
  editableQuestions.value[questionIndex].options[optionIndex].optionText = value
}

async function saveQuestions() {
  if (!detail.value) {
    return
  }
  errorMessage.value = ''
  successMessage.value = ''
  try {
    const payload: QuestionBankQuestionSavePayload = {
      bankId: detail.value.id,
      questions: editableQuestions.value.map((question, index) => ({
        questionType: question.questionType,
        stem: question.stem,
        correctAnswer: question.correctAnswer,
        analysis: question.analysis,
        score: question.score,
        categoryId: question.categoryId,
        requiredFlag: question.requiredFlag,
        sortNo: index + 1,
        options: question.options
          .filter((option) => option.optionText.trim())
          .map((option, optionIndex) => ({
            optionKey: option.optionKey,
            optionText: option.optionText,
            sortNo: optionIndex + 1,
          })),
      })),
    }
    await saveAdminQuestionBankQuestions(payload)
    successMessage.value = '题目已保存'
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '保存题目失败'
  }
}

onMounted(loadDetail)
</script>

<template>
  <main class="admin-question-bank-detail">
    <section class="admin-question-bank-detail__hero">
      <div>
        <p class="admin-question-bank-detail__eyebrow">Admin Question Bank Detail</p>
        <h1>{{ detail?.bankName || '题库详情' }}</h1>
        <p class="admin-question-bank-detail__sub">题库 ID：{{ detail?.id || '-' }}</p>
      </div>
      <div class="admin-question-bank-detail__hero-actions">
        <router-link
          v-if="canEditQuestionBank"
          class="admin-question-bank-detail__link"
          :to="{ name: 'admin-question-bank-edit', params: { bankId: String(detail?.id || route.params.bankId) } }"
        >
          编辑题库
        </router-link>
        <router-link
          v-if="canImportQuestionBank"
          class="admin-question-bank-detail__link"
          :to="{ name: 'admin-question-bank-import' }"
        >
          导入题库
        </router-link>
        <router-link class="admin-question-bank-detail__link" :to="{ name: 'admin-question-bank-list' }">
          返回题库列表
        </router-link>
        <router-link class="admin-question-bank-detail__link" :to="{ name: 'admin-import-job-list' }">
          查看导入任务
        </router-link>
      </div>
    </section>

    <section v-if="detail" class="admin-question-bank-detail__meta">
      <div><span>题库类型</span><strong>{{ detail.bankType }}</strong></div>
      <div><span>来源</span><strong>{{ detail.sourceType }}</strong></div>
      <div><span>状态</span><strong>{{ detail.status }}</strong></div>
      <div><span>题目数</span><strong>{{ questionCount }}</strong></div>
    </section>

    <p v-if="loading" class="admin-question-bank-detail__tip">正在加载题库详情...</p>
    <p v-if="errorMessage" class="admin-question-bank-detail__error">{{ errorMessage }}</p>
    <p v-if="successMessage" class="admin-question-bank-detail__success">{{ successMessage }}</p>

    <section v-if="detail" class="admin-question-bank-detail__panel">
      <header class="admin-question-bank-detail__panel-header">
        <h2>题目明细</h2>
        <div class="admin-question-bank-detail__panel-actions">
          <span>{{ questionCount }} 题</span>
          <button v-if="canSaveQuestions" data-testid="add-question" type="button" @click="addQuestion">新增题目</button>
          <button v-if="canSaveQuestions" data-testid="save-questions" type="button" @click="saveQuestions">保存题目</button>
        </div>
      </header>
      <div v-if="editableQuestions.length" class="admin-question-bank-detail__questions">
        <article
          v-for="(question, index) in editableQuestions"
          :key="question.id"
          class="admin-question-bank-detail__question"
        >
          <div>
            <strong>{{ question.questionType }}</strong>
            <textarea :data-testid="`question-stem-${index}`" v-model="question.stem" class="admin-question-bank-detail__textarea" />
          </div>
          <div>
            <span>答案</span>
            <input :data-testid="`question-answer-${index}`" v-model="question.correctAnswer" />
          </div>
          <div>
            <span>分值</span>
            <input :data-testid="`question-score-${index}`" v-model.number="question.score" type="number" min="0" />
          </div>
          <div>
            <span>解析</span>
            <textarea :data-testid="`question-analysis-${index}`" v-model="question.analysis" class="admin-question-bank-detail__textarea" />
          </div>
          <div class="admin-question-bank-detail__options">
            <span>选项</span>
            <ul>
              <li v-for="(option, optionIndex) in question.options" :key="`${question.id}-${option.optionKey}`">
                {{ option.optionKey }}.
                <input
                  :data-testid="`question-option-${option.optionKey.toLowerCase()}-${index}`"
                  :value="option.optionText"
                  @input="setOptionText(index, optionIndex, ($event.target as HTMLInputElement).value)"
                />
              </li>
            </ul>
          </div>
        </article>
      </div>
    </section>
  </main>
</template>

<style scoped>
.admin-question-bank-detail {
  max-width: 78rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-question-bank-detail__hero,
.admin-question-bank-detail__meta,
.admin-question-bank-detail__panel {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-question-bank-detail__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-question-bank-detail__hero-actions {
  display: flex;
  gap: 0.75rem;
  align-items: flex-start;
}

.admin-question-bank-detail__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-question-bank-detail__sub {
  color: #64748b;
}

.admin-question-bank-detail__link {
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-question-bank-detail__meta {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-question-bank-detail__meta div,
.admin-question-bank-detail__question {
  border-radius: 1rem;
  background: rgba(248, 250, 252, 0.96);
}

.admin-question-bank-detail__meta div {
  padding: 0.95rem;
  display: grid;
  gap: 0.35rem;
}

.admin-question-bank-detail__panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.admin-question-bank-detail__panel-actions {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.admin-question-bank-detail__panel-actions button {
  border-radius: 999px;
  padding: 0.65rem 0.95rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-question-bank-detail__questions {
  display: grid;
  gap: 0.75rem;
}

.admin-question-bank-detail__question {
  display: grid;
  grid-template-columns: 2fr repeat(3, 1fr);
  gap: 0.75rem;
  padding: 1rem;
}

.admin-question-bank-detail__options {
  grid-column: 1 / -1;
  display: grid;
  gap: 0.35rem;
}

.admin-question-bank-detail__options ul {
  margin: 0;
  padding-left: 1.2rem;
}

.admin-question-bank-detail__options input,
.admin-question-bank-detail__question input,
.admin-question-bank-detail__textarea {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 0.85rem;
  padding: 0.7rem 0.8rem;
}

.admin-question-bank-detail__textarea {
  min-height: 4.5rem;
}

.admin-question-bank-detail__tip,
.admin-question-bank-detail__question p,
.admin-question-bank-detail__question span,
.admin-question-bank-detail__meta span {
  margin: 0;
  color: #64748b;
}

.admin-question-bank-detail__error {
  color: #dc2626;
}

.admin-question-bank-detail__success {
  margin: 0;
  color: #166534;
}

@media (max-width: 960px) {
  .admin-question-bank-detail__hero,
  .admin-question-bank-detail__meta,
  .admin-question-bank-detail__question {
    grid-template-columns: 1fr;
    display: grid;
  }

  .admin-question-bank-detail__hero-actions {
    flex-direction: column;
  }

  .admin-question-bank-detail__panel-actions {
    display: grid;
    grid-template-columns: 1fr;
  }
}
</style>
