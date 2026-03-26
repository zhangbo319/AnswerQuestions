<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getAdminSessionDetail, saveAdminSession } from '../api/adminSession'
import { listAdminPapers } from '../api/adminPaper'
import type { PaperListItem } from '../types/adminPaper'

const route = useRoute()
const router = useRouter()
const sessionId = computed(() => Number(route.params.sessionId ?? 0))
const loading = ref(false)
const saving = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const imagePreview = ref('')
const paperOptions = ref<PaperListItem[]>([])
const form = reactive({
  paperId: '',
  sessionName: '',
  bgType: 'image',
  bgValue: '',
  enableH5Entry: true,
  enableSseTrialMode: true,
})

async function loadPaperOptions() {
  const data = await listAdminPapers({
    keyword: undefined,
    paperMode: undefined,
    publishStatus: undefined,
    pageNo: 1,
    pageSize: 200,
  })
  paperOptions.value = data.records
}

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
    imagePreview.value = detail.bgType === 'image' ? detail.bgValue || '' : ''
    form.enableH5Entry = detail.enableH5Entry === 1
    form.enableSseTrialMode = detail.enableSseTrialMode === 1
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载场次详情失败'
  } finally {
    loading.value = false
  }
}

watch(
  () => form.bgType,
  (bgType) => {
    if (bgType === 'color') {
      imagePreview.value = ''
      if (!form.bgValue || form.bgValue.startsWith('data:') || /^https?:/i.test(form.bgValue)) {
        form.bgValue = '#409eff'
      }
      return
    }
    if (bgType === 'image' && form.bgValue.startsWith('#')) {
      form.bgValue = ''
    }
  },
)

async function submit() {
  saving.value = true
  errorMessage.value = ''
  successMessage.value = ''
  try {
    if (!form.paperId) {
      throw new Error('请选择试卷')
    }
    if (!form.sessionName.trim()) {
      throw new Error('请输入场次名称')
    }
    const savedSessionId = await saveAdminSession({
      id: sessionId.value || null,
      paperId: Number(form.paperId),
      sessionName: form.sessionName.trim(),
      bgType: form.bgType,
      bgValue: form.bgType === 'color' ? form.bgValue : form.bgValue.trim(),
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

function handleImageUpload(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) {
    return
  }
  const reader = new FileReader()
  reader.onload = () => {
    const result = String(reader.result || '')
    form.bgValue = result
    imagePreview.value = result
  }
  reader.readAsDataURL(file)
}

onMounted(async () => {
  await loadPaperOptions()
  await loadSessionDetail()
})
</script>

<template>
  <main class="admin-session-editor admin-page">
    <section class="admin-session-editor__hero admin-page__hero">
      <div>
        <p class="admin-session-editor__eyebrow admin-page__eyebrow">场次配置维护</p>
        <h1>{{ sessionId ? '编辑场次' : '新建场次' }}</h1>
        <p class="admin-session-editor__intro admin-page__intro">优先收口可直接发布 H5 场次的最小后台操作链。</p>
      </div>
      <div class="admin-page__hero-actions">
        <router-link class="admin-session-editor__link" :to="{ name: 'admin-session-list' }">
          返回场次列表
        </router-link>
      </div>
    </section>

    <section class="admin-page__metrics">
      <div class="admin-page__metric"><span>已选试卷</span><strong>{{ form.paperId || '未选择' }}</strong></div>
      <div class="admin-page__metric"><span>背景类型</span><strong>{{ form.bgType === 'image' ? '图片背景' : '颜色背景' }}</strong></div>
      <div class="admin-page__metric"><span>H5 入口</span><strong>{{ form.enableH5Entry ? '开启' : '关闭' }}</strong></div>
      <div class="admin-page__metric"><span>SSE 试答</span><strong>{{ form.enableSseTrialMode ? '开启' : '关闭' }}</strong></div>
    </section>

    <section class="admin-session-editor__panel">
      <label>
        <span>试卷</span>
        <select data-testid="session-paper-id" v-model="form.paperId">
          <option value="">请选择试卷</option>
          <option v-for="paper in paperOptions" :key="paper.id" :value="String(paper.id)">
            {{ paper.paperName }} / {{ paper.paperMode === 'exam' ? '考试试卷' : '问卷试卷' }}
          </option>
        </select>
      </label>
      <label>
        <span>场次名称</span>
        <input data-testid="session-name" v-model="form.sessionName" placeholder="场次名称" />
      </label>
      <label>
        <span>背景类型</span>
        <select data-testid="session-bg-type" v-model="form.bgType">
          <option value="image">图片</option>
          <option value="color">颜色</option>
        </select>
      </label>
      <label>
        <span>背景值</span>
        <template v-if="form.bgType === 'color'">
          <div class="admin-session-editor__color-picker">
            <input data-testid="session-bg-value" v-model="form.bgValue" type="color" />
            <span>{{ form.bgValue || '#409eff' }}</span>
          </div>
        </template>
        <template v-else>
          <input data-testid="session-bg-value" v-model="form.bgValue" placeholder="背景图片地址或 Base64" />
          <input data-testid="session-bg-image-upload" type="file" accept="image/*" @change="handleImageUpload" />
          <img v-if="imagePreview" :src="imagePreview" alt="背景预览" class="admin-session-editor__preview" />
        </template>
      </label>
      <label class="admin-session-editor__check">
        <input data-testid="session-enable-h5" v-model="form.enableH5Entry" type="checkbox" />
        <span>开启 H5 入口</span>
      </label>
      <label class="admin-session-editor__check">
        <input data-testid="session-enable-sse" v-model="form.enableSseTrialMode" type="checkbox" />
        <span>开启 SSE 试答</span>
      </label>
      <div class="admin-page__editor-actions">
        <button data-testid="save-session" type="button" class="admin-session-editor__button" :disabled="saving" @click="submit">
          {{ saving ? '保存中...' : '保存场次' }}
        </button>
      </div>
    </section>

    <p v-if="loading" class="admin-session-editor__success">正在加载场次详情...</p>
    <p v-if="successMessage" class="admin-session-editor__success">{{ successMessage }}</p>
    <p v-if="errorMessage" class="admin-session-editor__error">{{ errorMessage }}</p>
  </main>
</template>

<style scoped>
.admin-session-editor {
  max-width: 1320px;
}

.admin-session-editor__panel {
  display: grid;
  gap: 12px;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 20px;
}

.admin-session-editor__link,
.admin-session-editor__button {
  min-height: 32px;
  padding: 8px 15px;
  border-radius: 4px;
  font-weight: 500;
}

.admin-session-editor__link {
  border: 1px solid #dcdfe6;
  background: #fff;
  color: #606266;
}

.admin-session-editor__button {
  border: 1px solid #409eff;
  background: #409eff;
  color: #fff;
}

.admin-session-editor__panel {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.admin-session-editor__panel input,
.admin-session-editor__panel select {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 8px 12px;
}

.admin-session-editor__color-picker {
  display: flex;
  align-items: center;
  gap: 12px;
}

.admin-session-editor__preview {
  width: 100%;
  max-height: 160px;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
}

.admin-session-editor__check {
  display: flex !important;
  align-items: center;
  gap: 0.6rem;
  grid-column: span 1;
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
  .admin-session-editor__panel { grid-template-columns: 1fr; }
}
</style>
