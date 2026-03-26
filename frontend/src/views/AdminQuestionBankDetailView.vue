<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getAdminQuestionBankDetail, listAdminQuestionBankQuestions, saveAdminQuestionBankQuestions } from '../api/adminQuestionBank'
import type { QuestionBankDetail, QuestionBankQuestionItem, QuestionBankQuestionSavePayload } from '../types/adminQuestionBank'
import { hasAdminPerm } from '../utils/adminAuth'
import AdminPagination from '../components/AdminPagination.vue'

const route = useRoute()
const loading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const detail = ref<QuestionBankDetail | null>(null)
const currentQuestions = ref<QuestionBankQuestionItem[]>([])
const questionDrafts = ref<Record<string, QuestionBankQuestionItem>>({})
const pendingQuestions = ref<QuestionBankQuestionItem[]>([])
const questionTotal = ref(0)
const questionQuery = reactive({
  pageNo: 1,
  pageSize: 10,
})

const questionCount = computed(() => questionTotal.value + pendingQuestions.value.length)
const pagedQuestions = computed(() => currentQuestions.value.map((question) => draftQuestion(question)))
const serverPageCount = computed(() => Math.max(1, Math.ceil(questionTotal.value / questionQuery.pageSize)))
const shouldShowPendingQuestions = computed(() => pendingQuestions.value.length > 0 && questionQuery.pageNo >= serverPageCount.value)
const canEditQuestionBank = computed(() => hasAdminPerm('questionbank:edit'))
const canImportQuestionBank = computed(() => hasAdminPerm('questionbank:import'))
const canSaveQuestions = computed(() => hasAdminPerm('questionbank:question:save'))

function cloneQuestion(question: QuestionBankQuestionItem): QuestionBankQuestionItem {
  return {
    ...question,
    options: question.options.map((option) => ({ ...option })),
  }
}

function getQuestionKey(question: QuestionBankQuestionItem) {
  return String(question.id)
}

function draftQuestion(question: QuestionBankQuestionItem) {
  const key = getQuestionKey(question)
  return questionDrafts.value[key] ? cloneQuestion(questionDrafts.value[key]) : cloneQuestion(question)
}

function cacheQuestionDraft(question: QuestionBankQuestionItem) {
  questionDrafts.value[getQuestionKey(question)] = cloneQuestion(question)
}

async function loadQuestionPage() {
  const bankId = Number(route.params.bankId ?? 0)
  if (!bankId) {
    return
  }
  try {
    const page = await listAdminQuestionBankQuestions({
      bankId,
      pageNo: questionQuery.pageNo,
      pageSize: questionQuery.pageSize,
    })
    questionTotal.value = page.total
    currentQuestions.value = page.records.map((question) => draftQuestion(question))
    currentQuestions.value.forEach(cacheQuestionDraft)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载题目分页失败'
  }
}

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
    pendingQuestions.value = []
    questionDrafts.value = {}
    await loadQuestionPage()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载题库详情失败'
  } finally {
    loading.value = false
  }
}

function addQuestion() {
  pendingQuestions.value.push({
    id: Date.now(),
    questionType: 'single',
    stem: '',
    correctAnswer: '',
    analysis: '',
    score: 5,
    categoryId: null,
    requiredFlag: 1,
    sortNo: questionTotal.value + pendingQuestions.value.length + 1,
    options: [
      { optionKey: 'A', optionText: '', sortNo: 1 },
      { optionKey: 'B', optionText: '', sortNo: 2 },
    ],
  })
  questionQuery.pageNo = Math.max(serverPageCount.value, 1)
}

function supportsOptions(questionType: string) {
  return ['single', 'multiple', 'judge'].includes(questionType)
}

function syncQuestionType(questionIndex: number, questionType: string) {
  const question = resolveEditableQuestion(questionIndex)
  question.questionType = questionType
  if (questionType === 'judge') {
    question.options = [
      { optionKey: 'A', optionText: '正确', sortNo: 1 },
      { optionKey: 'B', optionText: '错误', sortNo: 2 },
    ]
    if (!question.correctAnswer) {
      question.correctAnswer = 'A'
    }
    return
  }
  if (questionType === 'single' || questionType === 'multiple') {
    if (!question.options.length) {
      question.options = [
        { optionKey: 'A', optionText: '', sortNo: 1 },
        { optionKey: 'B', optionText: '', sortNo: 2 },
      ]
    }
    return
  }
  question.options = []
}

function setOptionText(questionIndex: number, optionIndex: number, value: string) {
  resolveEditableQuestion(questionIndex).options[optionIndex].optionText = value
}

function resolveEditableQuestion(questionIndex: number) {
  if (questionIndex < pagedQuestions.value.length) {
    return currentQuestions.value[questionIndex]
  }
  return pendingQuestions.value[questionIndex - pagedQuestions.value.length]
}

function updateQuestionPageNo(pageNo: number) {
  questionQuery.pageNo = pageNo
}

function updateQuestionPageSize(pageSize: number) {
  questionQuery.pageSize = pageSize
  questionQuery.pageNo = 1
}

async function loadAllQuestions(bankId: number) {
  const allQuestions: QuestionBankQuestionItem[] = []
  let pageNo = 1
  while (true) {
    const page = await listAdminQuestionBankQuestions({ bankId, pageNo, pageSize: 100 })
    allQuestions.push(...page.records)
    if (allQuestions.length >= page.total || page.records.length === 0) {
      break
    }
    pageNo += 1
  }
  return allQuestions
}

async function saveQuestions() {
  if (!detail.value) {
    return
  }
  errorMessage.value = ''
  successMessage.value = ''
  try {
    const persistedQuestions = await loadAllQuestions(detail.value.id)
    const mergedQuestions = persistedQuestions.map((question) => {
      const draft = questionDrafts.value[getQuestionKey(question)]
      return draft ? cloneQuestion(draft) : cloneQuestion(question)
    })
    const payload: QuestionBankQuestionSavePayload = {
      bankId: detail.value.id,
      questions: [...mergedQuestions, ...pendingQuestions.value].map((question, index) => ({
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
    pendingQuestions.value = []
    questionDrafts.value = {}
    await loadQuestionPage()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '保存题目失败'
  }
}

onMounted(loadDetail)
watch(() => [questionQuery.pageNo, questionQuery.pageSize], () => {
  if (detail.value) {
    loadQuestionPage()
  }
})
</script>

<template>
  <main class="admin-question-bank-detail admin-page">
    <section class="admin-question-bank-detail__hero admin-page__hero">
      <div>
        <p class="admin-question-bank-detail__eyebrow admin-page__eyebrow">题库详情维护</p>
        <h1>{{ detail?.bankName || '题库详情' }}</h1>
        <p class="admin-question-bank-detail__sub admin-page__sub">题库 ID：{{ detail?.id || '-' }}</p>
      </div>
      <div class="admin-question-bank-detail__hero-actions admin-page__hero-actions">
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

    <section v-if="detail" class="admin-question-bank-detail__meta admin-page__summary">
      <div class="admin-page__summary-item"><span>题库类型</span><strong>{{ detail.bankType }}</strong></div>
      <div class="admin-page__summary-item"><span>来源</span><strong>{{ detail.sourceType }}</strong></div>
      <div class="admin-page__summary-item"><span>状态</span><strong>{{ detail.status }}</strong></div>
      <div class="admin-page__summary-item"><span>题目数</span><strong>{{ questionCount }}</strong></div>
    </section>

    <p v-if="loading" class="admin-question-bank-detail__tip">正在加载题库详情...</p>
    <p v-if="errorMessage" class="admin-question-bank-detail__error">{{ errorMessage }}</p>
    <p v-if="successMessage" class="admin-question-bank-detail__success">{{ successMessage }}</p>

    <section v-if="detail" class="admin-question-bank-detail__panel">
      <header class="admin-question-bank-detail__panel-header">
        <h2>题目明细</h2>
        <div class="admin-question-bank-detail__panel-actions admin-page__panel-actions">
          <span class="admin-page__panel-note">{{ questionCount }} 题</span>
          <button v-if="canSaveQuestions" data-testid="add-question" type="button" @click="addQuestion">新增题目</button>
          <button v-if="canSaveQuestions" data-testid="save-questions" type="button" @click="saveQuestions">保存题目</button>
        </div>
      </header>
      <div v-if="pagedQuestions.length || shouldShowPendingQuestions" class="admin-question-bank-detail__questions">
        <article
          v-for="(question, pageIndex) in pagedQuestions"
          :key="question.id"
          class="admin-question-bank-detail__question"
        >
          <template v-if="true">
            <component :is="'div'" v-show="false">{{ pageIndex }}</component>
          </template>
            <div class="admin-page__list-main">
              <select
                :data-testid="`question-type-${(questionQuery.pageNo - 1) * questionQuery.pageSize + pageIndex}`"
                :value="question.questionType"
              @change="syncQuestionType((questionQuery.pageNo - 1) * questionQuery.pageSize + pageIndex, ($event.target as HTMLSelectElement).value)"
            >
              <option value="single">单选题</option>
              <option value="multiple">多选题</option>
              <option value="judge">判断题</option>
              <option value="blank">填空题</option>
              <option value="subjective">问答题</option>
            </select>
            <textarea :data-testid="`question-stem-${(questionQuery.pageNo - 1) * questionQuery.pageSize + pageIndex}`" v-model="question.stem" class="admin-question-bank-detail__textarea" />
          </div>
          <div>
            <span>答案</span>
            <input :data-testid="`question-answer-${(questionQuery.pageNo - 1) * questionQuery.pageSize + pageIndex}`" v-model="question.correctAnswer" />
          </div>
          <div>
            <span>分值</span>
            <input :data-testid="`question-score-${(questionQuery.pageNo - 1) * questionQuery.pageSize + pageIndex}`" v-model.number="question.score" type="number" min="0" />
          </div>
          <div>
            <span>解析</span>
            <textarea :data-testid="`question-analysis-${(questionQuery.pageNo - 1) * questionQuery.pageSize + pageIndex}`" v-model="question.analysis" class="admin-question-bank-detail__textarea" />
          </div>
          <div v-if="supportsOptions(question.questionType)" class="admin-question-bank-detail__options">
            <span>选项</span>
            <ul>
              <li v-for="(option, optionIndex) in question.options" :key="`${question.id}-${option.optionKey}`">
                {{ option.optionKey }}.
                <input
                  :data-testid="`question-option-${option.optionKey.toLowerCase()}-${(questionQuery.pageNo - 1) * questionQuery.pageSize + pageIndex}`"
                  :value="option.optionText"
                  @input="setOptionText((questionQuery.pageNo - 1) * questionQuery.pageSize + pageIndex, optionIndex, ($event.target as HTMLInputElement).value)"
                />
              </li>
            </ul>
          </div>
        </article>
        <AdminPagination
          :total="questionTotal"
          :page-no="questionQuery.pageNo"
          :page-size="questionQuery.pageSize"
          :current-size="pagedQuestions.length"
          @update:page-no="updateQuestionPageNo"
          @update:page-size="updateQuestionPageSize"
        />
        <section v-if="shouldShowPendingQuestions" class="admin-question-bank-detail__pending">
          <header class="admin-question-bank-detail__pending-header">
            <h3>待保存新增题目</h3>
            <span>{{ pendingQuestions.length }} 题</span>
          </header>
          <article
            v-for="(question, pendingIndex) in pendingQuestions"
            :key="question.id"
            class="admin-question-bank-detail__question"
          >
            <div class="admin-page__list-main">
              <select
                :data-testid="`question-type-${pagedQuestions.length + pendingIndex}`"
                :value="question.questionType"
                @change="syncQuestionType(pagedQuestions.length + pendingIndex, ($event.target as HTMLSelectElement).value)"
              >
                <option value="single">单选题</option>
                <option value="multiple">多选题</option>
                <option value="judge">判断题</option>
                <option value="blank">填空题</option>
                <option value="subjective">问答题</option>
              </select>
              <textarea :data-testid="`question-stem-${pagedQuestions.length + pendingIndex}`" v-model="question.stem" class="admin-question-bank-detail__textarea" />
            </div>
            <div>
              <span>答案</span>
              <input :data-testid="`question-answer-${pagedQuestions.length + pendingIndex}`" v-model="question.correctAnswer" />
            </div>
            <div>
              <span>分值</span>
              <input :data-testid="`question-score-${pagedQuestions.length + pendingIndex}`" v-model.number="question.score" type="number" min="0" />
            </div>
            <div>
              <span>解析</span>
              <textarea :data-testid="`question-analysis-${pagedQuestions.length + pendingIndex}`" v-model="question.analysis" class="admin-question-bank-detail__textarea" />
            </div>
            <div v-if="supportsOptions(question.questionType)" class="admin-question-bank-detail__options">
              <span>选项</span>
              <ul>
                <li v-for="(option, optionIndex) in question.options" :key="`${question.id}-${option.optionKey}`">
                  {{ option.optionKey }}.
                  <input
                    :data-testid="`question-option-${option.optionKey.toLowerCase()}-${pagedQuestions.length + pendingIndex}`"
                    :value="option.optionText"
                    @input="setOptionText(pagedQuestions.length + pendingIndex, optionIndex, ($event.target as HTMLInputElement).value)"
                  />
                </li>
              </ul>
            </div>
          </article>
        </section>
      </div>
    </section>
  </main>
</template>

<style scoped>
.admin-question-bank-detail {
  max-width: 1360px;
}

.admin-question-bank-detail__hero,
.admin-question-bank-detail__meta,
.admin-question-bank-detail__panel {
  background: #fff;
  border-radius: 4px;
  padding: 16px 20px;
  box-shadow: none;
  border: 1px solid #ebeef5;
}

.admin-question-bank-detail__hero {
  min-height: 96px;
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
  border-radius: 4px;
  padding: 8px 14px;
  font-weight: 600;
  background: #fff;
}

.admin-question-bank-detail__meta div,
.admin-question-bank-detail__question {
  border-radius: 4px;
  background: #fafafa;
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
  border-radius: 4px;
  padding: 8px 14px;
  font-weight: 600;
  background: #fff;
}

.admin-question-bank-detail__questions {
  display: grid;
  gap: 0.75rem;
}

.admin-question-bank-detail__pending {
  display: grid;
  gap: 0.75rem;
}

.admin-question-bank-detail__pending-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #606266;
}

.admin-question-bank-detail__question {
  display: grid;
  grid-template-columns: 2fr repeat(3, 1fr);
  gap: 0.75rem;
  padding: 14px 16px;
  border: 1px solid #ebeef5;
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
  border-radius: 4px;
  padding: 8px 12px;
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
