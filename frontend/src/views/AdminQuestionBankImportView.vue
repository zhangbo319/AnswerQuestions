<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { submitAdminQuestionBankImportTask } from '../api/adminQuestionBank'

const router = useRouter()
const bankName = ref('')
const bankType = ref('exam')
const selectedFile = ref<File | null>(null)
const errorMessage = ref('')
const successMessage = ref('')
const submitting = ref(false)

async function submit() {
  if (!selectedFile.value) {
    errorMessage.value = '请选择导入文件'
    return
  }
  submitting.value = true
  errorMessage.value = ''
  successMessage.value = ''
  try {
    const result = await submitAdminQuestionBankImportTask({
      bankName: bankName.value.trim(),
      bankType: bankType.value,
      file: selectedFile.value,
    })
    successMessage.value = `已提交导入任务 #${result.jobId}`
    await router.push({ name: 'admin-import-job-detail', params: { jobId: String(result.jobId) } })
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '提交导入任务失败'
  } finally {
    submitting.value = false
  }
}

function onFileChange(event: Event) {
  const input = event.target as HTMLInputElement
  selectedFile.value = input.files?.[0] ?? null
}
</script>

<template>
  <main class="admin-question-bank-import">
    <section class="admin-question-bank-import__hero">
      <div>
        <p class="admin-question-bank-import__eyebrow">Admin Question Bank Import</p>
        <h1>导入题库</h1>
        <p class="admin-question-bank-import__intro">上传题库文件后生成异步导入任务，并进入导入任务详情继续跟踪。</p>
      </div>
      <router-link class="admin-question-bank-import__link" :to="{ name: 'admin-question-bank-list' }">
        返回题库列表
      </router-link>
    </section>

    <section class="admin-question-bank-import__panel">
      <label>
        <span>题库名称</span>
        <input data-testid="import-bank-name" v-model="bankName" placeholder="请输入题库名称" />
      </label>
      <label>
        <span>题库类型</span>
        <select data-testid="import-bank-type" v-model="bankType">
          <option value="exam">exam</option>
          <option value="questionnaire">questionnaire</option>
        </select>
      </label>
      <label>
        <span>导入文件</span>
        <input data-testid="import-file" type="file" accept=".csv,.xls,.xlsx" @change="onFileChange" />
      </label>

      <button data-testid="submit-import" type="button" class="admin-question-bank-import__button" :disabled="submitting" @click="submit">
        {{ submitting ? '提交中...' : '提交异步导入任务' }}
      </button>
      <p v-if="successMessage" class="admin-question-bank-import__success">{{ successMessage }}</p>
      <p v-if="errorMessage" class="admin-question-bank-import__error">{{ errorMessage }}</p>
    </section>
  </main>
</template>

<style scoped>
.admin-question-bank-import {
  max-width: 56rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-question-bank-import__hero,
.admin-question-bank-import__panel {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-question-bank-import__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-question-bank-import__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-question-bank-import__intro,
.admin-question-bank-import__panel span {
  color: #64748b;
}

.admin-question-bank-import__link,
.admin-question-bank-import__button {
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-question-bank-import__panel {
  display: grid;
  gap: 0.85rem;
}

.admin-question-bank-import__panel label {
  display: grid;
  gap: 0.45rem;
}

.admin-question-bank-import__panel input,
.admin-question-bank-import__panel select {
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 1rem;
  padding: 0.85rem 0.95rem;
}

.admin-question-bank-import__success {
  margin: 0;
  color: #166534;
}

.admin-question-bank-import__error {
  margin: 0;
  color: #dc2626;
}

@media (max-width: 720px) {
  .admin-question-bank-import__hero {
    display: grid;
    grid-template-columns: 1fr;
  }
}
</style>
