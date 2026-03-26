<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getAdminPaperDetail, saveAdminPaper } from '../api/adminPaper'

const route = useRoute()
const router = useRouter()
const saving = ref(false)
const loading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const paperId = ref<number | null>(null)
const form = reactive({
  paperName: '',
  paperMode: 'exam',
  durationMinutes: '30',
  totalScore: '100',
  passScore: '60',
})

async function loadDetail() {
  const routePaperId = Number(route.params.paperId ?? 0)
  if (!routePaperId) {
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    const detail = await getAdminPaperDetail(routePaperId)
    paperId.value = detail.id
    form.paperName = detail.paperName
    form.paperMode = detail.paperMode
    form.durationMinutes = String(detail.durationMinutes)
    form.totalScore = String(detail.totalScore)
    form.passScore = String(detail.passScore)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载试卷详情失败'
  } finally {
    loading.value = false
  }
}

async function submit() {
  saving.value = true
  errorMessage.value = ''
  successMessage.value = ''
  try {
    const savedPaperId = await saveAdminPaper({
      id: paperId.value,
      paperName: form.paperName.trim(),
      paperMode: form.paperMode,
      durationMinutes: Number(form.durationMinutes),
      totalScore: Number(form.totalScore),
      passScore: Number(form.passScore),
    })
    successMessage.value = `试卷已保存 #${savedPaperId}`
    await router.push({ name: 'admin-paper-detail', params: { paperId: String(savedPaperId) } })
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '保存试卷失败'
  } finally {
    saving.value = false
  }
}

onMounted(loadDetail)
</script>

<template>
  <main class="admin-paper-editor">
    <section class="admin-paper-editor__hero">
      <div>
        <p class="admin-paper-editor__eyebrow">Admin Paper Editor</p>
        <h1>{{ paperId ? '编辑试卷' : '新建试卷' }}</h1>
        <p class="admin-paper-editor__intro">先维护试卷基础信息，再进入详情页做发布校验、发布与版本管理。</p>
      </div>
      <router-link class="admin-paper-editor__link" :to="{ name: 'admin-paper-list' }">
        返回试卷列表
      </router-link>
    </section>

    <section class="admin-paper-editor__panel">
      <p v-if="loading" class="admin-paper-editor__tip">正在加载试卷详情...</p>
      <label>
        <span>试卷名称</span>
        <input data-testid="paper-name" v-model="form.paperName" placeholder="请输入试卷名称" />
      </label>
      <label>
        <span>试卷模式</span>
        <select data-testid="paper-mode" v-model="form.paperMode">
          <option value="exam">exam</option>
          <option value="questionnaire">questionnaire</option>
        </select>
      </label>
      <label>
        <span>时长（分钟）</span>
        <input data-testid="paper-duration" v-model="form.durationMinutes" type="number" min="1" />
      </label>
      <label>
        <span>总分</span>
        <input data-testid="paper-total-score" v-model="form.totalScore" type="number" min="0" />
      </label>
      <label>
        <span>及格分</span>
        <input data-testid="paper-pass-score" v-model="form.passScore" type="number" min="0" />
      </label>

      <button data-testid="save-paper" type="button" class="admin-paper-editor__button" :disabled="saving" @click="submit">
        {{ saving ? '保存中...' : '保存试卷' }}
      </button>
      <p v-if="successMessage" class="admin-paper-editor__success">{{ successMessage }}</p>
      <p v-if="errorMessage" class="admin-paper-editor__error">{{ errorMessage }}</p>
    </section>
  </main>
</template>

<style scoped>
.admin-paper-editor {
  max-width: 56rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-paper-editor__hero,
.admin-paper-editor__panel {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-paper-editor__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-paper-editor__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-paper-editor__intro,
.admin-paper-editor__panel span {
  color: #64748b;
}

.admin-paper-editor__link,
.admin-paper-editor__button {
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-paper-editor__panel {
  display: grid;
  gap: 0.85rem;
}

.admin-paper-editor__panel label {
  display: grid;
  gap: 0.45rem;
}

.admin-paper-editor__panel input,
.admin-paper-editor__panel select {
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 1rem;
  padding: 0.85rem 0.95rem;
}

.admin-paper-editor__success {
  margin: 0;
  color: #166534;
}

.admin-paper-editor__tip {
  margin: 0;
  color: #64748b;
}

.admin-paper-editor__error {
  margin: 0;
  color: #dc2626;
}

@media (max-width: 720px) {
  .admin-paper-editor__hero {
    display: grid;
    grid-template-columns: 1fr;
  }
}
</style>
