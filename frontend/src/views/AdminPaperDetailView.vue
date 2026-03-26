<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  copyAdminPaperVersion,
  getAdminPaperDetail,
  listAdminPaperPublishHistories,
  listAdminPaperQuestions,
  listAdminPaperRules,
  publishAdminPaper,
  publishCheckAdminPaper,
  saveAdminPaperQuestionOptions,
  saveAdminPaperQuestions,
  saveAdminPaperRandomRules,
} from '../api/adminPaper'
import { listAdminQuestionBankQuestions, listAdminQuestionBanks } from '../api/adminQuestionBank'
import type {
  PaperDetail,
  PaperPublishHistoryListItem,
  PaperQuestionItem,
  PaperQuestionOption,
  PaperRandomRuleItem,
} from '../types/adminPaper'
import type { QuestionBankListItem, QuestionBankQuestionItem } from '../types/adminQuestionBank'
import { hasAdminPerm } from '../utils/adminAuth'
import { questionTypeLabel } from '../utils/questionType'
import AdminPagination from '../components/AdminPagination.vue'

type EditableQuestion = Omit<PaperQuestionItem, 'id' | 'options'> & {
  id: number | null
  options: PaperQuestionOption[]
}

type EditableRule = PaperRandomRuleItem

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const detail = ref<PaperDetail | null>(null)
const currentQuestions = ref<EditableQuestion[]>([])
const currentRules = ref<EditableRule[]>([])
const histories = ref<PaperPublishHistoryListItem[]>([])
const pendingQuestions = ref<EditableQuestion[]>([])
const pendingRules = ref<EditableRule[]>([])
const questionDrafts = ref<Record<string, EditableQuestion>>({})
const ruleDrafts = ref<Record<string, EditableRule>>({})
const questionTotal = ref(0)
const ruleTotal = ref(0)
const historyTotal = ref(0)
const bankSearchKeyword = ref('')
const bankSearchLoading = ref(false)
const bankSearchOptions = ref<QuestionBankListItem[]>([])
const selectedBankId = ref<number | null>(null)
const selectedBankQuestions = ref<QuestionBankQuestionItem[]>([])
const selectedBankQuestionIds = ref<number[]>([])
const bankQuestionLoading = ref(false)
const bankQuestionTotal = ref(0)
const bankQuestionQuery = reactive({ pageNo: 1, pageSize: 10 })
const ruleQuery = reactive({ pageNo: 1, pageSize: 10 })
const questionQuery = reactive({ pageNo: 1, pageSize: 10 })
const historyQuery = reactive({ pageNo: 1, pageSize: 10 })

const canEditPaper = () => hasAdminPerm('paper:edit')
const canPublishPaper = () => hasAdminPerm('paper:publish')
const canCopyPaper = () => hasAdminPerm('paper:copy')

const pagedQuestions = computed(() => currentQuestions.value.map(applyQuestionDraft))
const pagedRules = computed(() => currentRules.value.map(applyRuleDraft))
const pagedHistories = computed(() => histories.value)
const questionServerPageCount = computed(() => Math.max(1, Math.ceil(questionTotal.value / questionQuery.pageSize)))
const ruleServerPageCount = computed(() => Math.max(1, Math.ceil(ruleTotal.value / ruleQuery.pageSize)))
const showPendingQuestions = computed(() => pendingQuestions.value.length > 0 && questionQuery.pageNo >= questionServerPageCount.value)
const showPendingRules = computed(() => pendingRules.value.length > 0 && ruleQuery.pageNo >= ruleServerPageCount.value)

function cloneQuestion(question: EditableQuestion): EditableQuestion {
  return {
    ...question,
    options: question.options.map((option) => ({ ...option })),
  }
}

function cloneRule(rule: EditableRule): EditableRule {
  return { ...rule }
}

function questionKey(question: EditableQuestion) {
  return String(question.id)
}

function ruleKey(rule: EditableRule) {
  return String(rule.id)
}

function applyQuestionDraft(question: EditableQuestion) {
  const draft = questionDrafts.value[questionKey(question)]
  return draft ? cloneQuestion(draft) : cloneQuestion(question)
}

function applyRuleDraft(rule: EditableRule) {
  const draft = ruleDrafts.value[ruleKey(rule)]
  return draft ? cloneRule(draft) : cloneRule(rule)
}

function cacheQuestionDraft(question: EditableQuestion) {
  questionDrafts.value[questionKey(question)] = cloneQuestion(question)
}

function cacheRuleDraft(rule: EditableRule) {
  ruleDrafts.value[ruleKey(rule)] = cloneRule(rule)
}

async function loadQuestionPage() {
  const paperId = Number(route.params.paperId ?? 0)
  if (!paperId) return
  const page = await listAdminPaperQuestions({
    paperId,
    pageNo: questionQuery.pageNo,
    pageSize: questionQuery.pageSize,
  })
  questionTotal.value = page.total
  currentQuestions.value = page.records.map((question) => applyQuestionDraft({
    ...question,
    options: question.options.map((option) => ({ ...option })),
  }))
  currentQuestions.value.forEach(cacheQuestionDraft)
}

async function loadRulePage() {
  const paperId = Number(route.params.paperId ?? 0)
  if (!paperId) return
  const page = await listAdminPaperRules({
    paperId,
    pageNo: ruleQuery.pageNo,
    pageSize: ruleQuery.pageSize,
  })
  ruleTotal.value = page.total
  currentRules.value = page.records.map((rule) => applyRuleDraft(rule))
  currentRules.value.forEach(cacheRuleDraft)
}

async function loadHistoryPage() {
  const paperId = Number(route.params.paperId ?? 0)
  if (!paperId) return
  const page = await listAdminPaperPublishHistories({
    paperId,
    pageNo: historyQuery.pageNo,
    pageSize: historyQuery.pageSize,
  })
  historyTotal.value = page.total
  histories.value = page.records
}

async function searchSourceBanks() {
  bankSearchLoading.value = true
  try {
    const page = await listAdminQuestionBanks({
      keyword: bankSearchKeyword.value.trim(),
      pageNo: 1,
      pageSize: 10,
    })
    bankSearchOptions.value = page.records
    if (page.records.length > 0 && !page.records.some((item) => item.id === selectedBankId.value)) {
      selectedBankId.value = page.records[0].id
    }
    if (page.records.length === 0) {
      selectedBankId.value = null
      selectedBankQuestions.value = []
      selectedBankQuestionIds.value = []
      bankQuestionTotal.value = 0
    }
  } finally {
    bankSearchLoading.value = false
  }
}

async function loadSelectedBankQuestions() {
  if (!selectedBankId.value) {
    selectedBankQuestions.value = []
    selectedBankQuestionIds.value = []
    bankQuestionTotal.value = 0
    return
  }
  bankQuestionLoading.value = true
  try {
    const page = await listAdminQuestionBankQuestions({
      bankId: selectedBankId.value,
      pageNo: bankQuestionQuery.pageNo,
      pageSize: bankQuestionQuery.pageSize,
    })
    selectedBankQuestions.value = page.records
    bankQuestionTotal.value = page.total
    selectedBankQuestionIds.value = selectedBankQuestionIds.value.filter((id) =>
      page.records.some((item) => item.id === id),
    )
  } finally {
    bankQuestionLoading.value = false
  }
}

async function loadDetail() {
  const paperId = Number(route.params.paperId ?? 0)
  if (!paperId) {
    errorMessage.value = '缺少试卷 ID'
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    detail.value = await getAdminPaperDetail(paperId)
    pendingQuestions.value = []
    pendingRules.value = []
    questionDrafts.value = {}
    ruleDrafts.value = {}
    await Promise.all([loadQuestionPage(), loadRulePage(), loadHistoryPage()])
    if (!bankSearchOptions.value.length) {
      await searchSourceBanks()
    }
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载试卷详情失败'
  } finally {
    loading.value = false
  }
}

function clearMessages() {
  errorMessage.value = ''
  successMessage.value = ''
}

async function runPublishCheck() {
  if (!detail.value) return
  clearMessages()
  try {
    const result = await publishCheckAdminPaper({ paperId: detail.value.id })
    successMessage.value = result.pass ? '发布校验通过' : `发布校验未通过：${result.errors.join('；')}`
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '发布校验失败'
  }
}

async function runPublish() {
  if (!detail.value) return
  clearMessages()
  try {
    await publishAdminPaper({ paperId: detail.value.id })
    successMessage.value = '试卷已发布'
    await loadDetail()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '发布试卷失败'
  }
}

async function runCopyVersion() {
  if (!detail.value) return
  clearMessages()
  try {
    const result = await copyAdminPaperVersion({ sourcePaperId: detail.value.id })
    successMessage.value = `已复制为版本 ${result.versionNo}`
    await router.push({ name: 'admin-paper-detail', params: { paperId: String(result.newPaperId) } })
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '复制版本失败'
  }
}

function addQuestion() {
  pendingQuestions.value.push({
    id: null,
    questionType: 'single',
    stem: '',
    score: 0,
    categoryName: '',
    requiredFlag: 1,
    sortNo: questionTotal.value + pendingQuestions.value.length + 1,
    options: [],
  })
  questionQuery.pageNo = Math.max(questionServerPageCount.value, 1)
}

function resolveQuestion(questionIndex: number) {
  if (questionIndex < currentQuestions.value.length) {
    return currentQuestions.value[questionIndex]
  }
  return pendingQuestions.value[questionIndex - currentQuestions.value.length]
}

function addQuestionOption(questionIndex: number) {
  const question = resolveQuestion(questionIndex)
  if (!question) return
  question.options.push({
    optionKey: String.fromCharCode(65 + question.options.length),
    optionText: '',
    sortNo: question.options.length + 1,
  })
}

function addRule() {
  pendingRules.value.push({
    id: Date.now(),
    sourceBankId: selectedBankId.value ?? 0,
    questionType: 'single',
    questionCount: 1,
    expectedScore: 0,
    sortNo: ruleTotal.value + pendingRules.value.length + 1,
  })
  ruleQuery.pageNo = Math.max(ruleServerPageCount.value, 1)
}

function updateBankQuestionPageNo(pageNo: number) { bankQuestionQuery.pageNo = pageNo }
function updateBankQuestionPageSize(pageSize: number) { bankQuestionQuery.pageSize = pageSize; bankQuestionQuery.pageNo = 1 }

function toggleBankQuestion(questionId: number, checked: boolean) {
  if (checked) {
    if (!selectedBankQuestionIds.value.includes(questionId)) {
      selectedBankQuestionIds.value.push(questionId)
    }
    return
  }
  selectedBankQuestionIds.value = selectedBankQuestionIds.value.filter((id) => id !== questionId)
}

async function syncRuleSourceBank(rule: EditableRule, bankId: string | number) {
  rule.sourceBankId = Number(bankId)
  if (!rule.sourceBankId) return
  try {
    const result = await listAdminQuestionBankQuestions({ bankId: rule.sourceBankId, pageNo: 1, pageSize: 1 })
    rule.questionCount = result.total
  } catch {
    // 题量联动失败时不强制阻断，用户可手动修改
  }
}

function importSelectedBankQuestions() {
  const selected = selectedBankQuestions.value.filter((item) => selectedBankQuestionIds.value.includes(item.id))
  if (!selected.length) {
    errorMessage.value = '请先勾选要引入的题目'
    return
  }
  pendingQuestions.value.push(
    ...selected.map((item, index) => ({
      id: null,
      questionType: item.questionType,
      stem: item.stem,
      score: item.score,
      categoryName: item.categoryId ? `分类 ${item.categoryId}` : '',
      requiredFlag: item.requiredFlag,
      sortNo: questionTotal.value + pendingQuestions.value.length + index + 1,
      options: item.options.map((option) => ({ ...option })),
    })),
  )
  questionQuery.pageNo = Math.max(questionServerPageCount.value, 1)
  selectedBankQuestionIds.value = []
  successMessage.value = `已从题库引入 ${selected.length} 道题目`
}

function updateRulePageNo(pageNo: number) { ruleQuery.pageNo = pageNo }
function updateRulePageSize(pageSize: number) { ruleQuery.pageSize = pageSize; ruleQuery.pageNo = 1 }
function updateQuestionPageNo(pageNo: number) { questionQuery.pageNo = pageNo }
function updateQuestionPageSize(pageSize: number) { questionQuery.pageSize = pageSize; questionQuery.pageNo = 1 }
function updateHistoryPageNo(pageNo: number) { historyQuery.pageNo = pageNo }
function updateHistoryPageSize(pageSize: number) { historyQuery.pageSize = pageSize; historyQuery.pageNo = 1 }

async function loadAllPaperQuestions(paperId: number) {
  const records: EditableQuestion[] = []
  let pageNo = 1
  while (true) {
    const page = await listAdminPaperQuestions({ paperId, pageNo, pageSize: 100 })
    records.push(...page.records.map((question) => ({
      ...question,
      options: question.options.map((option) => ({ ...option })),
    })))
    if (records.length >= page.total || page.records.length === 0) {
      break
    }
    pageNo += 1
  }
  return records
}

async function loadAllPaperRules(paperId: number) {
  const records: EditableRule[] = []
  let pageNo = 1
  while (true) {
    const page = await listAdminPaperRules({ paperId, pageNo, pageSize: 100 })
    records.push(...page.records)
    if (records.length >= page.total || page.records.length === 0) {
      break
    }
    pageNo += 1
  }
  return records
}

async function saveQuestions() {
  if (!detail.value) return
  clearMessages()
  try {
    const persistedQuestions = await loadAllPaperQuestions(detail.value.id)
    const currentQuestionMap = Object.fromEntries(
      currentQuestions.value.map((question) => [questionKey(question), cloneQuestion(question)]),
    )
    const mergedQuestions = persistedQuestions.map((question) => {
      return currentQuestionMap[questionKey(question)] ?? cloneQuestion(question)
    })
    await saveAdminPaperQuestions({
      paperId: detail.value.id,
      questions: [...mergedQuestions, ...pendingQuestions.value].map((question) => ({
        questionType: question.questionType,
        stem: question.stem,
        score: Number(question.score),
        categoryName: question.categoryName,
        requiredFlag: Number(question.requiredFlag),
        sortNo: Number(question.sortNo),
        options: question.options.map((opt) => ({
          optionKey: opt.optionKey,
          optionText: opt.optionText,
          sortNo: opt.sortNo,
        })),
      })),
    })
    successMessage.value = '题目快照已保存'
    pendingQuestions.value = []
    questionDrafts.value = {}
    await loadDetail()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '保存题目快照失败'
  }
}

async function saveOptions(question: EditableQuestion) {
  if (!detail.value) return
  if (!question.id) {
    errorMessage.value = '请先保存题目快照，再保存选项'
    return
  }
  clearMessages()
  try {
    await saveAdminPaperQuestionOptions({
      paperId: detail.value.id,
      paperQuestionId: question.id,
      options: question.options.map((option) => ({
        optionKey: option.optionKey,
        optionText: option.optionText,
        sortNo: Number(option.sortNo),
      })),
    })
    successMessage.value = `题目 #${question.id} 选项已保存`
    await loadDetail()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '保存题目选项失败'
  }
}

async function saveRules() {
  if (!detail.value) return
  clearMessages()
  try {
    const persistedRules = await loadAllPaperRules(detail.value.id)
    const currentRuleMap = Object.fromEntries(
      currentRules.value.map((rule) => [ruleKey(rule), cloneRule(rule)]),
    )
    const mergedRules = persistedRules.map((rule) => {
      return currentRuleMap[ruleKey(rule)] ?? cloneRule(rule)
    })
    await saveAdminPaperRandomRules({
      paperId: detail.value.id,
      rules: [...mergedRules, ...pendingRules.value].map((rule) => ({
        sourceBankId: Number(rule.sourceBankId),
        questionType: rule.questionType,
        questionCount: Number(rule.questionCount),
        expectedScore: Number(rule.expectedScore),
        sortNo: Number(rule.sortNo),
      })),
    })
    successMessage.value = '随机规则已保存'
    pendingRules.value = []
    ruleDrafts.value = {}
    await loadDetail()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '保存随机规则失败'
  }
}

onMounted(loadDetail)

watch(() => [ruleQuery.pageNo, ruleQuery.pageSize], () => {
  if (detail.value) {
    loadRulePage()
  }
})

watch(() => [questionQuery.pageNo, questionQuery.pageSize], () => {
  if (detail.value) {
    loadQuestionPage()
  }
})

watch(() => [historyQuery.pageNo, historyQuery.pageSize], () => {
  if (detail.value) {
    loadHistoryPage()
  }
})

watch(() => selectedBankId.value, () => {
  bankQuestionQuery.pageNo = 1
  void loadSelectedBankQuestions()
})

watch(() => [bankQuestionQuery.pageNo, bankQuestionQuery.pageSize], () => {
  if (selectedBankId.value) {
    void loadSelectedBankQuestions()
  }
})
</script>

<template>
  <main class="admin-paper-detail admin-page">
    <section class="admin-paper-detail__hero admin-page__hero">
      <div>
        <p class="admin-paper-detail__eyebrow admin-page__eyebrow">试卷详情维护</p>
        <h1>{{ detail?.paperName || '试卷详情' }}</h1>
        <p class="admin-paper-detail__sub admin-page__sub">试卷 ID：{{ detail?.id || '-' }}</p>
      </div>
      <div class="admin-paper-detail__hero-actions admin-page__hero-actions">
        <router-link
          v-if="canEditPaper()"
          class="admin-paper-detail__link"
          :to="{ name: 'admin-paper-edit', params: { paperId: String(detail?.id || route.params.paperId) } }"
        >
          编辑试卷
        </router-link>
        <button v-if="canPublishPaper()" data-testid="paper-publish-check" data-secondary="true" type="button" class="admin-paper-detail__button" @click="runPublishCheck">
          发布校验
        </button>
        <button v-if="canPublishPaper()" data-testid="paper-publish" data-primary="true" type="button" class="admin-paper-detail__button" @click="runPublish">
          发布试卷
        </button>
        <button v-if="canCopyPaper()" data-testid="paper-copy-version" data-secondary="true" type="button" class="admin-paper-detail__button" @click="runCopyVersion">
          复制版本
        </button>
        <router-link class="admin-paper-detail__link" :to="{ name: 'admin-paper-list' }">返回试卷列表</router-link>
      </div>
    </section>

    <section v-if="detail" class="admin-paper-detail__meta admin-page__summary">
      <div class="admin-page__summary-item"><span>模式</span><strong>{{ detail.paperMode }}</strong></div>
      <div class="admin-page__summary-item"><span>时长</span><strong>{{ detail.durationMinutes }}</strong></div>
      <div class="admin-page__summary-item"><span>总分</span><strong>{{ detail.totalScore }}</strong></div>
      <div class="admin-page__summary-item"><span>及格分</span><strong>{{ detail.passScore }}</strong></div>
      <div class="admin-page__summary-item"><span>版本</span><strong>{{ detail.versionNo }}</strong></div>
      <div class="admin-page__summary-item"><span>随机种子</span><strong>{{ detail.randomSeed || '-' }}</strong></div>
    </section>

    <p v-if="loading" class="admin-paper-detail__tip">正在加载试卷详情...</p>
    <p v-if="errorMessage" class="admin-paper-detail__error">{{ errorMessage }}</p>
    <p v-if="successMessage" class="admin-paper-detail__success">{{ successMessage }}</p>

    <section v-if="detail" class="admin-paper-detail__panel">
      <header class="admin-paper-detail__panel-header">
        <h2>随机规则</h2>
        <div class="admin-paper-detail__panel-actions admin-page__panel-actions">
          <span class="admin-page__panel-note">{{ ruleTotal + pendingRules.length }} 条</span>
          <input v-model="bankSearchKeyword" class="admin-paper-detail__search-input" placeholder="输入题库名称模糊搜索" />
          <button type="button" class="admin-paper-detail__button" :disabled="bankSearchLoading" @click="searchSourceBanks">
            {{ bankSearchLoading ? '搜索中...' : '查询题库' }}
          </button>
          <button v-if="canEditPaper()" data-testid="add-paper-rule" type="button" class="admin-paper-detail__button" @click="addRule">新增规则</button>
          <button v-if="canEditPaper()" data-testid="save-paper-rules" type="button" class="admin-paper-detail__button" @click="saveRules">保存规则</button>
        </div>
      </header>
      <div v-if="pagedRules.length || showPendingRules" class="admin-paper-detail__table">
        <article v-for="(rule, pageIndex) in pagedRules" :key="`${rule.id}-${pageIndex}`" class="admin-paper-detail__row">
          <div class="admin-paper-detail__summary admin-page__list-main">
            <strong>{{ questionTypeLabel(rule.questionType) }}</strong>
            <p>题库 {{ rule.sourceBankId }}</p>
          </div>
          <div class="admin-paper-detail__editor-field">
            <span>题型</span>
            <select v-model="currentRules[pageIndex].questionType" :disabled="!canEditPaper()">
              <option value="single">单选题</option>
              <option value="multiple">多选题</option>
              <option value="judge">判断题</option>
              <option value="text">填空题</option>
              <option value="essay">问答题</option>
            </select>
          </div>
          <div class="admin-paper-detail__editor-field">
            <span>来源题库</span>
            <select :value="currentRules[pageIndex].sourceBankId" :disabled="!canEditPaper() || !bankSearchOptions.length" @change="syncRuleSourceBank(currentRules[pageIndex], ($event.target as HTMLSelectElement).value)">
              <option v-for="bank in bankSearchOptions" :key="bank.id" :value="bank.id">{{ bank.bankName }}</option>
            </select>
          </div>
          <div class="admin-paper-detail__editor-field">
            <span>题量</span>
            <input v-model="currentRules[pageIndex].questionCount" type="number" :readonly="!canEditPaper()" />
          </div>
          <div class="admin-paper-detail__editor-field">
            <span>期望分值</span>
            <input :data-testid="`rule-expected-score-${pageIndex}`" v-model="currentRules[pageIndex].expectedScore" type="number" :readonly="!canEditPaper()" />
          </div>
          <div class="admin-paper-detail__editor-field">
            <span>顺序</span>
            <input v-model="currentRules[pageIndex].sortNo" type="number" :readonly="!canEditPaper()" />
          </div>
        </article>
        <AdminPagination :total="ruleTotal" :page-no="ruleQuery.pageNo" :page-size="ruleQuery.pageSize" :current-size="pagedRules.length" @update:page-no="updateRulePageNo" @update:page-size="updateRulePageSize" />
        <section v-if="showPendingRules" class="admin-paper-detail__pending">
          <header class="admin-paper-detail__pending-header">
            <h3>待保存新增规则</h3>
            <span>{{ pendingRules.length }} 条</span>
          </header>
          <article v-for="(rule, pendingIndex) in pendingRules" :key="`${rule.id}-${pendingIndex}`" class="admin-paper-detail__row">
            <div class="admin-paper-detail__summary admin-page__list-main">
              <strong>{{ questionTypeLabel(rule.questionType) }}</strong>
              <p>题库 {{ rule.sourceBankId }}</p>
            </div>
            <div class="admin-paper-detail__editor-field">
              <span>题型</span>
              <select v-model="rule.questionType" :disabled="!canEditPaper()">
                <option value="single">单选题</option>
                <option value="multiple">多选题</option>
                <option value="judge">判断题</option>
                <option value="text">填空题</option>
                <option value="essay">问答题</option>
              </select>
            </div>
            <div class="admin-paper-detail__editor-field">
              <span>来源题库</span>
              <select :value="rule.sourceBankId" :disabled="!canEditPaper() || !bankSearchOptions.length" @change="syncRuleSourceBank(rule, ($event.target as HTMLSelectElement).value)">
                <option v-for="bank in bankSearchOptions" :key="bank.id" :value="bank.id">{{ bank.bankName }}</option>
              </select>
            </div>
            <div class="admin-paper-detail__editor-field">
              <span>题量</span>
              <input v-model="rule.questionCount" type="number" :readonly="!canEditPaper()" />
            </div>
            <div class="admin-paper-detail__editor-field">
              <span>期望分值</span>
              <input :data-testid="`rule-expected-score-${pagedRules.length + pendingIndex}`" v-model="rule.expectedScore" type="number" :readonly="!canEditPaper()" />
            </div>
            <div class="admin-paper-detail__editor-field">
              <span>顺序</span>
              <input v-model="rule.sortNo" type="number" :readonly="!canEditPaper()" />
            </div>
          </article>
        </section>
      </div>
    </section>

    <section v-if="detail" class="admin-paper-detail__panel">
      <header class="admin-paper-detail__panel-header">
        <h2>题目快照</h2>
        <div class="admin-paper-detail__panel-actions admin-page__panel-actions">
          <span class="admin-page__panel-note">{{ questionTotal + pendingQuestions.length }} 题</span>
          <button v-if="canEditPaper()" data-testid="add-paper-question" type="button" class="admin-paper-detail__button" @click="addQuestion">新增题目</button>
          <button v-if="canEditPaper()" data-testid="save-paper-questions" type="button" class="admin-paper-detail__button" @click="saveQuestions">保存题目</button>
        </div>
      </header>
      <section class="admin-paper-detail__import-panel">
        <div class="admin-paper-detail__import-header">
          <strong>从题库引题</strong>
          <div class="admin-page__panel-actions">
            <input v-model="bankSearchKeyword" class="admin-paper-detail__search-input" placeholder="输入题库名称模糊搜索" />
            <button type="button" class="admin-paper-detail__button" :disabled="bankSearchLoading" @click="searchSourceBanks">
              {{ bankSearchLoading ? '搜索中...' : '查询题库' }}
            </button>
          </div>
        </div>
        <div class="admin-paper-detail__import-toolbar">
          <label class="admin-paper-detail__editor-field">
            <span>选择题库</span>
            <select v-model="selectedBankId">
              <option :value="null">请选择题库</option>
              <option v-for="bank in bankSearchOptions" :key="bank.id" :value="bank.id">{{ bank.bankName }}</option>
            </select>
          </label>
          <button type="button" class="admin-paper-detail__button" :disabled="!selectedBankQuestionIds.length" @click="importSelectedBankQuestions">
            引入已勾选题目
          </button>
        </div>
        <div v-if="selectedBankQuestions.length" class="admin-paper-detail__import-list">
          <article v-for="item in selectedBankQuestions" :key="item.id" class="admin-paper-detail__import-row">
            <label class="admin-paper-detail__import-check">
              <input
                type="checkbox"
                :checked="selectedBankQuestionIds.includes(item.id)"
                @change="toggleBankQuestion(item.id, ($event.target as HTMLInputElement).checked)"
              />
              <span>{{ questionTypeLabel(item.questionType) }}</span>
            </label>
            <div class="admin-page__list-main">
              <strong>{{ item.stem }}</strong>
              <p>{{ item.analysis || '无解析' }}</p>
            </div>
            <div><span>分值</span><strong>{{ item.score }}</strong></div>
          </article>
          <AdminPagination :total="bankQuestionTotal" :page-no="bankQuestionQuery.pageNo" :page-size="bankQuestionQuery.pageSize" :current-size="selectedBankQuestions.length" @update:page-no="updateBankQuestionPageNo" @update:page-size="updateBankQuestionPageSize" />
        </div>
        <p v-else class="admin-paper-detail__tip">{{ bankQuestionLoading ? '正在加载题库题目...' : '请先查询题库并选择来源题库。' }}</p>
      </section>
      <div v-if="pagedQuestions.length || showPendingQuestions" class="admin-paper-detail__questions">
        <article v-for="(question, pageIndex) in pagedQuestions" :key="`${question.id ?? 'new'}-${pageIndex}`" class="admin-paper-detail__question-card">
          <div class="admin-paper-detail__summary admin-page__list-main">
            <strong>{{ questionTypeLabel(question.questionType) }}</strong>
            <p>{{ question.categoryName || '未分类' }}</p>
          </div>
          <div class="admin-paper-detail__question-grid">
            <div class="admin-paper-detail__editor-field">
              <span>题型</span>
              <input v-model="currentQuestions[pageIndex].questionType" :readonly="!canEditPaper()" />
            </div>
            <div class="admin-paper-detail__editor-field admin-paper-detail__editor-field--wide">
              <span>题干</span>
              <textarea :data-testid="`question-stem-${pageIndex}`" v-model="currentQuestions[pageIndex].stem" :readonly="!canEditPaper()" rows="3" />
            </div>
            <div class="admin-paper-detail__editor-field">
              <span>分类</span>
              <input v-model="currentQuestions[pageIndex].categoryName" :readonly="!canEditPaper()" />
            </div>
            <div class="admin-paper-detail__editor-field">
              <span>分值</span>
              <input v-model="currentQuestions[pageIndex].score" type="number" :readonly="!canEditPaper()" />
            </div>
            <div class="admin-paper-detail__editor-field">
              <span>必答</span>
              <input v-model="currentQuestions[pageIndex].requiredFlag" type="number" :readonly="!canEditPaper()" />
            </div>
            <div class="admin-paper-detail__editor-field">
              <span>顺序</span>
              <input v-model="currentQuestions[pageIndex].sortNo" type="number" :readonly="!canEditPaper()" />
            </div>
          </div>
          <div class="admin-paper-detail__option-header">
            <strong>选项快照</strong>
            <div class="admin-paper-detail__panel-actions admin-page__panel-actions">
              <button v-if="canEditPaper()" :data-testid="`add-paper-option-${question.id ?? pageIndex}`" type="button" class="admin-paper-detail__button" @click="addQuestionOption(pageIndex)">新增选项</button>
              <button v-if="canEditPaper()" :data-testid="`save-paper-options-${question.id ?? pageIndex}`" type="button" class="admin-paper-detail__button" @click="saveOptions(currentQuestions[pageIndex])">保存选项</button>
            </div>
          </div>
          <div v-if="question.options.length" class="admin-paper-detail__options">
            <article v-for="(option, optionIndex) in question.options" :key="`${question.id ?? pageIndex}-${option.optionKey}-${optionIndex}`" class="admin-paper-detail__option-row">
              <input v-model="currentQuestions[pageIndex].options[optionIndex].optionKey" class="admin-paper-detail__option-key" :readonly="!canEditPaper()" />
              <input :data-testid="`option-text-${question.id ?? pageIndex}-${optionIndex}`" v-model="currentQuestions[pageIndex].options[optionIndex].optionText" class="admin-paper-detail__option-text" :readonly="!canEditPaper()" />
              <input v-model="currentQuestions[pageIndex].options[optionIndex].sortNo" type="number" class="admin-paper-detail__option-sort" :readonly="!canEditPaper()" />
            </article>
          </div>
        </article>
        <AdminPagination :total="questionTotal" :page-no="questionQuery.pageNo" :page-size="questionQuery.pageSize" :current-size="pagedQuestions.length" @update:page-no="updateQuestionPageNo" @update:page-size="updateQuestionPageSize" />
        <section v-if="showPendingQuestions" class="admin-paper-detail__pending">
          <header class="admin-paper-detail__pending-header">
            <h3>待保存新增题目</h3>
            <span>{{ pendingQuestions.length }} 题</span>
          </header>
          <article v-for="(question, pendingIndex) in pendingQuestions" :key="`${question.id ?? 'new'}-${pendingIndex}`" class="admin-paper-detail__question-card">
            <div class="admin-paper-detail__summary admin-page__list-main">
              <strong>{{ questionTypeLabel(question.questionType) }}</strong>
              <p>{{ question.categoryName || '未分类' }}</p>
            </div>
            <div class="admin-paper-detail__question-grid">
              <div class="admin-paper-detail__editor-field">
                <span>题型</span>
                <input v-model="question.questionType" :readonly="!canEditPaper()" />
              </div>
              <div class="admin-paper-detail__editor-field admin-paper-detail__editor-field--wide">
                <span>题干</span>
                <textarea :data-testid="`question-stem-${pagedQuestions.length + pendingIndex}`" v-model="question.stem" :readonly="!canEditPaper()" rows="3" />
              </div>
              <div class="admin-paper-detail__editor-field">
                <span>分类</span>
                <input v-model="question.categoryName" :readonly="!canEditPaper()" />
              </div>
              <div class="admin-paper-detail__editor-field">
                <span>分值</span>
                <input v-model="question.score" type="number" :readonly="!canEditPaper()" />
              </div>
              <div class="admin-paper-detail__editor-field">
                <span>必答</span>
                <input v-model="question.requiredFlag" type="number" :readonly="!canEditPaper()" />
              </div>
              <div class="admin-paper-detail__editor-field">
                <span>顺序</span>
                <input v-model="question.sortNo" type="number" :readonly="!canEditPaper()" />
              </div>
            </div>
          </article>
        </section>
      </div>
    </section>

    <section class="admin-paper-detail__panel">
      <header class="admin-paper-detail__panel-header">
        <h2>发布历史</h2>
        <span class="admin-page__panel-note">{{ historyTotal }} 次</span>
      </header>
      <div v-if="pagedHistories.length" class="admin-paper-detail__table">
        <article v-for="history in pagedHistories" :key="history.historyId" class="admin-paper-detail__row admin-page__list-row">
          <div class="admin-page__list-main"><strong>版本 {{ history.versionNo }}</strong><p>{{ history.publishTime }}</p></div>
          <div><span>状态</span><strong>{{ history.publishStatus }}</strong></div>
          <div><span>随机种子</span><strong>{{ history.randomSeed || '-' }}</strong></div>
          <div><span>historyId</span><strong>{{ history.historyId }}</strong></div>
        </article>
        <AdminPagination :total="historyTotal" :page-no="historyQuery.pageNo" :page-size="historyQuery.pageSize" :current-size="pagedHistories.length" @update:page-no="updateHistoryPageNo" @update:page-size="updateHistoryPageSize" />
      </div>
    </section>
  </main>
</template>

<style scoped>
.admin-paper-detail {
  max-width: 1360px;
}

.admin-paper-detail__hero,
.admin-paper-detail__meta,
.admin-paper-detail__panel {
  background: #fff;
  border-radius: 4px;
  padding: 16px 20px;
  box-shadow: none;
  border: 1px solid #ebeef5;
}

.admin-paper-detail__hero {
  min-height: 96px;
}

.admin-paper-detail__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-paper-detail__sub,
.admin-paper-detail__row p,
.admin-paper-detail__summary p {
  color: #64748b;
}

.admin-paper-detail__link,
.admin-paper-detail__button {
  border-radius: 4px;
  padding: 8px 14px;
  font-weight: 600;
  background: #fff;
}

.admin-paper-detail__table,
.admin-paper-detail__questions,
.admin-paper-detail__pending {
  display: grid;
  gap: 0.75rem;
}

.admin-paper-detail__import-panel {
  display: grid;
  gap: 0.75rem;
  padding: 14px 16px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  background: #fafafa;
  margin-bottom: 0.75rem;
}

.admin-paper-detail__import-header,
.admin-paper-detail__import-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.75rem;
}

.admin-paper-detail__import-list {
  display: grid;
  gap: 0.5rem;
}

.admin-paper-detail__import-row {
  display: grid;
  grid-template-columns: 140px minmax(0, 1fr) 120px;
  gap: 0.75rem;
  align-items: center;
  padding: 12px 14px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  background: #fff;
}

.admin-paper-detail__import-check {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #606266;
}

.admin-paper-detail__search-input {
  min-width: 220px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 8px 12px;
  background: #fff;
}

.admin-paper-detail__panel-header,
.admin-paper-detail__pending-header,
.admin-paper-detail__panel-actions,
.admin-paper-detail__option-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.75rem;
}

.admin-paper-detail__row {
  grid-template-columns: 1.1fr repeat(4, minmax(0, 1fr));
}

.admin-paper-detail__question-card {
  display: grid;
  gap: 0.75rem;
  padding: 14px 16px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  background: #fafafa;
}

.admin-paper-detail__question-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0.75rem;
}

.admin-paper-detail__editor-field {
  display: grid;
  gap: 0.35rem;
}

.admin-paper-detail__editor-field--wide {
  grid-column: 2 / span 3;
}

.admin-paper-detail__editor-field input,
.admin-paper-detail__editor-field select,
.admin-paper-detail__editor-field textarea,
.admin-paper-detail__option-row input {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 4px;
  padding: 8px 12px;
}

.admin-paper-detail__options {
  display: grid;
  gap: 0.5rem;
}

.admin-paper-detail__option-row {
  display: grid;
  grid-template-columns: 90px 1fr 90px;
  gap: 0.5rem;
}

.admin-paper-detail__tip {
  margin: 0;
}

.admin-paper-detail__error {
  margin: 0;
  color: #dc2626;
}

.admin-paper-detail__success {
  margin: 0;
  color: #166534;
}

@media (max-width: 960px) {
  .admin-paper-detail__hero-actions,
  .admin-paper-detail__panel-actions,
  .admin-paper-detail__option-header,
  .admin-paper-detail__pending-header {
    flex-direction: column;
    align-items: stretch;
  }

  .admin-paper-detail__row,
  .admin-paper-detail__question-grid,
  .admin-paper-detail__import-row {
    grid-template-columns: 1fr;
  }

  .admin-paper-detail__editor-field--wide {
    grid-column: auto;
  }

  .admin-paper-detail__import-header,
  .admin-paper-detail__import-toolbar {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
