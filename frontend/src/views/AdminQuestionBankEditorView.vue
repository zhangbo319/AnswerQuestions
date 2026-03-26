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
  <main class="admin-question-bank-editor admin-page">
    <section class="admin-question-bank-editor__hero admin-page__hero">
      <div>
        <p class="admin-question-bank-editor__eyebrow admin-page__eyebrow">题库基础配置</p>
        <h1>{{ bankId ? '编辑题库' : '新建题库' }}</h1>
        <p class="admin-question-bank-editor__intro admin-page__intro">先维护题库基础信息，再进入详情页维护题目与选项。</p>
      </div>
      <div class="admin-page__hero-actions">
        <router-link class="admin-question-bank-editor__link" :to="{ name: 'admin-question-bank-list' }">
          返回题库列表
        </router-link>
      </div>
    </section>

    <section class="admin-page__metrics">
      <div class="admin-page__metric"><span>题库类型</span><strong>{{ form.bankType === 'exam' ? '考试题库' : '问卷题库' }}</strong></div>
      <div class="admin-page__metric"><span>来源方式</span><strong>{{ form.sourceType === 'manual' ? '手工维护' : '导入生成' }}</strong></div>
      <div class="admin-page__metric"><span>启停状态</span><strong>{{ form.status === '1' ? '启用' : '停用' }}</strong></div>
      <div class="admin-page__metric"><span>编辑模式</span><strong>{{ bankId ? '编辑现有题库' : '新建题库' }}</strong></div>
    </section>

    <section class="admin-question-bank-editor__panel">
      <p v-if="loading" class="admin-question-bank-editor__tip">正在加载题库详情...</p>
      <div class="admin-page__editor-form">
      <label>
        <span>题库名称</span>
        <input data-testid="bank-name" v-model="form.bankName" placeholder="请输入题库名称" />
      </label>
      <label>
        <span>题库类型</span>
        <select data-testid="bank-type" v-model="form.bankType">
          <option value="exam">考试题库</option>
          <option value="questionnaire">问卷题库</option>
        </select>
      </label>
      <label>
        <span>来源类型</span>
        <select data-testid="bank-source-type" v-model="form.sourceType">
          <option value="manual">手工维护</option>
          <option value="import">导入生成</option>
        </select>
      </label>
      <label>
        <span>状态</span>
        <select data-testid="bank-status" v-model="form.status">
          <option value="1">启用</option>
          <option value="0">停用</option>
        </select>
      </label>
      </div>

      <div class="admin-page__editor-actions">
        <button data-testid="save-bank" type="button" class="admin-question-bank-editor__button" :disabled="saving" @click="submit">
          {{ saving ? '保存中...' : '保存题库' }}
        </button>
      </div>
      <p v-if="successMessage" class="admin-question-bank-editor__success">{{ successMessage }}</p>
      <p v-if="errorMessage" class="admin-question-bank-editor__error">{{ errorMessage }}</p>
    </section>
  </main>
</template>

<style scoped>
.admin-question-bank-editor {
  max-width: 1320px;
}

.admin-question-bank-editor__panel {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 20px;
}

.admin-question-bank-editor__link,
.admin-question-bank-editor__button {
  min-height: 32px;
  padding: 8px 15px;
  border-radius: 4px;
  font-weight: 500;
}

.admin-question-bank-editor__link {
  border: 1px solid #dcdfe6;
  background: #fff;
  color: #606266;
}

.admin-question-bank-editor__button {
  border: 1px solid #409eff;
  background: #409eff;
  color: #fff;
}

.admin-question-bank-editor__panel input,
.admin-question-bank-editor__panel select {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 8px 12px;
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

</style>
