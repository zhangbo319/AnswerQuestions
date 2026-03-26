<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getAdminQuestionBankDetail, saveAdminQuestionBank } from '../api/adminQuestionBank'

const route = useRoute()
const router = useRouter()
const errorMessage = ref('')
const successMessage = ref('')
const saving = ref(false)
const loading = ref(false)
const bankId = ref<number | null>(null)
const form = reactive({
  bankName: '',
  bankType: 'exam',
  sourceType: 'manual',
  status: '1',
})

async function loadDetail() {
  const routeBankId = Number(route.params.bankId ?? 0)
  if (!routeBankId) {
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    const detail = await getAdminQuestionBankDetail(routeBankId)
    bankId.value = detail.id
    form.bankName = detail.bankName
    form.bankType = detail.bankType
    form.sourceType = detail.sourceType
    form.status = String(detail.status)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载题库详情失败'
  } finally {
    loading.value = false
  }
}

async function submit() {
  saving.value = true
  errorMessage.value = ''
  successMessage.value = ''
  try {
    const savedBankId = await saveAdminQuestionBank({
      id: bankId.value,
      bankName: form.bankName.trim(),
      bankType: form.bankType,
      sourceType: form.sourceType,
      status: Number(form.status),
    })
    successMessage.value = `题库已创建 #${savedBankId}`
    await router.push({ name: 'admin-question-bank-detail', params: { bankId: String(savedBankId) } })
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '保存题库失败'
  } finally {
    saving.value = false
  }
}

onMounted(loadDetail)
</script>

<template>
  <main class="admin-question-bank-editor">
    <section class="admin-question-bank-editor__hero">
      <div>
        <p class="admin-question-bank-editor__eyebrow">Admin Question Bank Editor</p>
        <h1>{{ bankId ? '编辑题库' : '新建题库' }}</h1>
        <p class="admin-question-bank-editor__intro">先维护题库基础信息，再进入详情页维护题目与选项。</p>
      </div>
      <router-link class="admin-question-bank-editor__link" :to="{ name: 'admin-question-bank-list' }">
        返回题库列表
      </router-link>
    </section>

    <section class="admin-question-bank-editor__panel">
      <p v-if="loading" class="admin-question-bank-editor__tip">正在加载题库详情...</p>
      <label>
        <span>题库名称</span>
        <input data-testid="bank-name" v-model="form.bankName" placeholder="请输入题库名称" />
      </label>
      <label>
        <span>题库类型</span>
        <select data-testid="bank-type" v-model="form.bankType">
          <option value="exam">exam</option>
          <option value="questionnaire">questionnaire</option>
        </select>
      </label>
      <label>
        <span>来源类型</span>
        <select data-testid="bank-source-type" v-model="form.sourceType">
          <option value="manual">manual</option>
          <option value="import">import</option>
        </select>
      </label>
      <label>
        <span>状态</span>
        <select data-testid="bank-status" v-model="form.status">
          <option value="1">1</option>
          <option value="0">0</option>
        </select>
      </label>

      <button data-testid="save-bank" type="button" class="admin-question-bank-editor__button" :disabled="saving" @click="submit">
        {{ saving ? '保存中...' : '保存题库' }}
      </button>
      <p v-if="successMessage" class="admin-question-bank-editor__success">{{ successMessage }}</p>
      <p v-if="errorMessage" class="admin-question-bank-editor__error">{{ errorMessage }}</p>
    </section>
  </main>
</template>

<style scoped>
.admin-question-bank-editor {
  max-width: 56rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-question-bank-editor__hero,
.admin-question-bank-editor__panel {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-question-bank-editor__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-question-bank-editor__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-question-bank-editor__intro,
.admin-question-bank-editor__panel span {
  color: #64748b;
}

.admin-question-bank-editor__link,
.admin-question-bank-editor__button {
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-question-bank-editor__panel {
  display: grid;
  gap: 0.85rem;
}

.admin-question-bank-editor__panel label {
  display: grid;
  gap: 0.45rem;
}

.admin-question-bank-editor__panel input,
.admin-question-bank-editor__panel select {
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 1rem;
  padding: 0.85rem 0.95rem;
}

.admin-question-bank-editor__success {
  margin: 0;
  color: #166534;
}

.admin-question-bank-editor__tip {
  margin: 0;
  color: #64748b;
}

.admin-question-bank-editor__error {
  margin: 0;
  color: #dc2626;
}

@media (max-width: 720px) {
  .admin-question-bank-editor__hero {
    display: grid;
    grid-template-columns: 1fr;
  }
}
</style>
