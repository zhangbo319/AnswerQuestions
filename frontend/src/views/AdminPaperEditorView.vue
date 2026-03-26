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
    if (!form.paperName.trim()) {
      throw new Error('请输入试卷名称')
    }
    if (Number(form.durationMinutes) <= 0) {
      throw new Error('试卷时长必须大于 0')
    }
    if (Number(form.totalScore) < 0) {
      throw new Error('总分不能小于 0')
    }
    if (Number(form.passScore) < 0 || Number(form.passScore) > Number(form.totalScore)) {
      throw new Error('及格分必须在 0 到总分之间')
    }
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
  <main class="admin-paper-editor admin-page">
    <section class="admin-paper-editor__hero admin-page__hero">
      <div>
        <p class="admin-paper-editor__eyebrow admin-page__eyebrow">试卷基础配置</p>
        <h1>{{ paperId ? '编辑试卷' : '新建试卷' }}</h1>
        <p class="admin-paper-editor__intro admin-page__intro">先维护试卷基础信息，再进入详情页做发布校验、发布与版本管理。</p>
      </div>
      <div class="admin-page__hero-actions">
        <router-link class="admin-paper-editor__link" :to="{ name: 'admin-paper-list' }">
          返回试卷列表
        </router-link>
      </div>
    </section>

    <section class="admin-page__metrics">
      <div class="admin-page__metric"><span>试卷模式</span><strong>{{ form.paperMode === 'exam' ? '考试试卷' : '问卷试卷' }}</strong></div>
      <div class="admin-page__metric"><span>考试时长</span><strong>{{ form.durationMinutes }} 分钟</strong></div>
      <div class="admin-page__metric"><span>总分</span><strong>{{ form.totalScore }}</strong></div>
      <div class="admin-page__metric"><span>及格分</span><strong>{{ form.passScore }}</strong></div>
    </section>

    <section class="admin-paper-editor__panel">
      <p v-if="loading" class="admin-paper-editor__tip">正在加载试卷详情...</p>
      <div class="admin-page__editor-form">
      <label>
        <span>试卷名称</span>
        <input data-testid="paper-name" v-model="form.paperName" placeholder="请输入试卷名称" />
      </label>
      <label>
        <span>试卷模式</span>
        <select data-testid="paper-mode" v-model="form.paperMode">
          <option value="exam">考试试卷</option>
          <option value="questionnaire">问卷试卷</option>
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
      </div>

      <div class="admin-page__editor-actions">
        <button data-testid="save-paper" type="button" class="admin-paper-editor__button" :disabled="saving" @click="submit">
          {{ saving ? '保存中...' : '保存试卷' }}
        </button>
      </div>
      <p v-if="successMessage" class="admin-paper-editor__success">{{ successMessage }}</p>
      <p v-if="errorMessage" class="admin-paper-editor__error">{{ errorMessage }}</p>
    </section>
  </main>
</template>

<style scoped>
.admin-paper-editor {
  max-width: 1320px;
}

.admin-paper-editor__panel {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 20px;
}

.admin-paper-editor__link,
.admin-paper-editor__button {
  min-height: 32px;
  padding: 8px 15px;
  border-radius: 4px;
  font-weight: 500;
}

.admin-paper-editor__link {
  border: 1px solid #dcdfe6;
  background: #fff;
  color: #606266;
}

.admin-paper-editor__button {
  border: 1px solid #409eff;
  background: #409eff;
  color: #fff;
}

.admin-paper-editor__panel input,
.admin-paper-editor__panel select {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 8px 12px;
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

</style>
