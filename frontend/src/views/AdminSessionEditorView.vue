<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getAdminSessionDetail, saveAdminSession } from '../api/adminSession'

const route = useRoute()
const router = useRouter()
const sessionId = computed(() => Number(route.params.sessionId ?? 0))
const loading = ref(false)
const saving = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const form = reactive({
  paperId: '',
  sessionName: '',
  bgType: 'image',
  bgValue: '',
  enableH5Entry: true,
  enableSseTrialMode: true,
})

async function loadSessionDetail() {
  if (!sessionId.value) {
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    const detail = await getAdminSessionDetail(sessionId.value)
    form.paperId = String(detail.paperId)
    form.sessionName = detail.sessionName
    form.bgType = detail.bgType || 'image'
    form.bgValue = detail.bgValue || ''
    form.enableH5Entry = detail.enableH5Entry === 1
    form.enableSseTrialMode = detail.enableSseTrialMode === 1
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载场次详情失败'
  } finally {
    loading.value = false
  }
}

async function submit() {
  saving.value = true
  errorMessage.value = ''
  successMessage.value = ''
  try {
    const savedSessionId = await saveAdminSession({
      id: sessionId.value || null,
      paperId: Number(form.paperId),
      sessionName: form.sessionName.trim(),
      bgType: form.bgType,
      bgValue: form.bgValue.trim(),
      enableH5Entry: form.enableH5Entry ? 1 : 0,
      enableSseTrialMode: form.enableSseTrialMode ? 1 : 0,
    })
    successMessage.value = '场次已保存，正在跳转详情页'
    await router.push({ name: 'admin-session-detail', params: { sessionId: String(savedSessionId) } })
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '保存场次失败'
  } finally {
    saving.value = false
  }
}

onMounted(loadSessionDetail)
</script>

<template>
  <main class="admin-session-editor">
    <section class="admin-session-editor__hero">
      <div>
        <p class="admin-session-editor__eyebrow">Admin Session Editor</p>
        <h1>{{ sessionId ? '编辑场次' : '新建场次' }}</h1>
        <p class="admin-session-editor__intro">优先收口可直接发布 H5 场次的最小后台操作链。</p>
      </div>
      <router-link class="admin-session-editor__link" :to="{ name: 'admin-session-list' }">
        返回场次列表
      </router-link>
    </section>

    <section class="admin-session-editor__form">
      <label>
        <span>试卷 ID</span>
        <input data-testid="session-paper-id" v-model="form.paperId" placeholder="paperId" />
      </label>
      <label>
        <span>场次名称</span>
        <input data-testid="session-name" v-model="form.sessionName" placeholder="场次名称" />
      </label>
      <label>
        <span>背景类型</span>
        <select data-testid="session-bg-type" v-model="form.bgType">
          <option value="image">image</option>
          <option value="color">color</option>
        </select>
      </label>
      <label>
        <span>背景值</span>
        <input data-testid="session-bg-value" v-model="form.bgValue" placeholder="背景图 URL 或颜色值" />
      </label>
      <label class="admin-session-editor__check">
        <input data-testid="session-enable-h5" v-model="form.enableH5Entry" type="checkbox" />
        <span>开启 H5 入口</span>
      </label>
      <label class="admin-session-editor__check">
        <input data-testid="session-enable-sse" v-model="form.enableSseTrialMode" type="checkbox" />
        <span>开启 SSE 试答</span>
      </label>
      <button data-testid="save-session" type="button" class="admin-session-editor__button" :disabled="saving" @click="submit">
        {{ saving ? '保存中...' : '保存场次' }}
      </button>
    </section>

    <p v-if="loading" class="admin-session-editor__success">正在加载场次详情...</p>
    <p v-if="successMessage" class="admin-session-editor__success">{{ successMessage }}</p>
    <p v-if="errorMessage" class="admin-session-editor__error">{{ errorMessage }}</p>
  </main>
</template>

<style scoped>
.admin-session-editor {
  max-width: 64rem;
  margin: 0 auto;
  padding: 1.25rem 1rem 2rem;
  display: grid;
  gap: 1rem;
}

.admin-session-editor__hero,
.admin-session-editor__form {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 1.5rem;
  padding: 1.25rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.08);
}

.admin-session-editor__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-session-editor__eyebrow {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #2563eb;
  font-size: 0.82rem;
}

.admin-session-editor__intro {
  color: #64748b;
}

.admin-session-editor__link,
.admin-session-editor__button {
  border-radius: 999px;
  padding: 0.85rem 1rem;
  font-weight: 700;
  background: rgba(241, 245, 249, 0.96);
}

.admin-session-editor__form {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.8rem;
}

.admin-session-editor__form label {
  display: grid;
  gap: 0.45rem;
}

.admin-session-editor__form input,
.admin-session-editor__form select {
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 1rem;
  padding: 0.85rem 0.95rem;
}

.admin-session-editor__check {
  display: flex !important;
  align-items: center;
  gap: 0.6rem;
}

.admin-session-editor__success,
.admin-session-editor__error {
  margin: 0;
  border-radius: 1rem;
  padding: 0.9rem 1rem;
}

.admin-session-editor__success {
  background: rgba(220, 252, 231, 0.9);
  color: #166534;
}

.admin-session-editor__error {
  background: rgba(254, 242, 242, 0.9);
  color: #b91c1c;
}

@media (max-width: 768px) {
  .admin-session-editor__hero,
  .admin-session-editor__form {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
