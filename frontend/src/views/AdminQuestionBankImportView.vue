<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import AdminAsideCard from '../components/AdminAsideCard.vue'
import { submitAdminQuestionBankImportTask } from '../api/adminQuestionBank'

const router = useRouter()
const bankName = ref('')
const bankType = ref('exam')
const selectedFile = ref<File | null>(null)
const errorMessage = ref('')
const successMessage = ref('')
const submitting = ref(false)

async function submit() {
  if (!bankName.value.trim()) {
    errorMessage.value = '请输入题库名称'
    return
  }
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
  <main class="admin-page admin-question-bank-import">
    <section class="admin-page__hero">
      <div>
        <p class="admin-page__eyebrow">题库导入任务</p>
        <h1>导入题库</h1>
        <p class="admin-page__hero-note">上传题库文件后生成异步导入任务，并进入导入任务详情继续跟踪。</p>
      </div>
      <div class="admin-page__hero-actions">
        <router-link class="admin-page__button admin-page__button--ghost" :to="{ name: 'admin-question-bank-list' }">
          返回题库列表
        </router-link>
      </div>
    </section>

    <section class="admin-page__split">
      <div class="admin-page__main">
        <section class="admin-page__panel">
          <div class="admin-page__panel-header">
            <div>
              <h2>导入配置</h2>
              <p>请先下载模板维护题库内容，再上传生成异步导入任务。</p>
            </div>
          </div>

          <div class="admin-question-bank-import__template">
            <div>
              <strong>导入模板</strong>
              <p>下载内置示例题数据的 CSV 模板，按模板维护后再上传，可减少字段格式错误。</p>
            </div>
            <a
              data-testid="download-template"
              class="admin-page__button admin-page__button--primary"
              href="/templates/question-bank-import-template.csv"
              download="题库导入模板-示例.csv"
            >
              下载题库导入模板
            </a>
          </div>

          <div class="admin-question-bank-import__tips">
            <p>模板已包含示例字段：题型、题干、正确答案、解析、分值、分类编码、是否必答、排序、选项A-选项D。</p>
            <p>示例题覆盖单选、多选、判断、填空四种常见题型，可直接删除示例后替换为你的题库内容。</p>
          </div>

          <div class="admin-page__form-grid">
            <label>
              <span>题库名称</span>
              <input data-testid="import-bank-name" v-model="bankName" placeholder="请输入题库名称" />
            </label>
            <label>
              <span>题库类型</span>
              <select data-testid="import-bank-type" v-model="bankType">
                <option value="exam">考试题库</option>
                <option value="questionnaire">问卷题库</option>
              </select>
            </label>
            <label class="admin-page__form-grid-full">
              <span>导入文件</span>
              <input data-testid="import-file" type="file" accept=".csv,.xls,.xlsx" @change="onFileChange" />
            </label>
          </div>

          <div class="admin-page__toolbar">
            <button
              data-testid="submit-import"
              type="button"
              class="admin-page__button admin-page__button--primary"
              :disabled="submitting"
              @click="submit"
            >
              {{ submitting ? '提交中...' : '提交异步导入任务' }}
            </button>
          </div>
          <p v-if="successMessage" class="admin-question-bank-import__success">{{ successMessage }}</p>
          <p v-if="errorMessage" class="admin-question-bank-import__error">{{ errorMessage }}</p>
        </section>
      </div>

      <aside class="admin-page__aside">
        <AdminAsideCard
          title="导入说明"
          description="建议先用模板整理题干、答案、解析和分类信息，再统一提交。"
          :items="[
            '模板已内置中文表头与示例题数据。',
            '导入后会生成异步任务，可在任务中心继续跟踪。',
            '如存在失败记录，可在导入任务详情页查看错误明细。'
          ]"
        />
        <AdminAsideCard title="当前摘要">
          <dl class="admin-question-bank-import__aside-metrics">
            <div>
              <dt>题库类型</dt>
              <dd>{{ bankType === 'exam' ? '考试题库' : '问卷题库' }}</dd>
            </div>
            <div>
              <dt>文件状态</dt>
              <dd>{{ selectedFile ? '已选择文件' : '待上传文件' }}</dd>
            </div>
            <div>
              <dt>提交状态</dt>
              <dd>{{ submitting ? '提交中' : '待提交' }}</dd>
            </div>
          </dl>
        </AdminAsideCard>
      </aside>
    </section>
  </main>
</template>

<style scoped>
.admin-question-bank-import label span {
  color: #909399;
}

.admin-question-bank-import__template {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
  align-items: center;
  padding: 1rem;
  border: 1px dashed #c6e2ff;
  border-radius: 4px;
  background: #f8fbff;
}

.admin-question-bank-import__template p,
.admin-question-bank-import__tips p {
  margin: 0;
  color: #606266;
  line-height: 1.7;
}

.admin-question-bank-import__tips {
  display: grid;
  gap: 0.4rem;
  padding: 0.85rem 1rem;
  border-radius: 4px;
  background: #f5f7fa;
  border: 1px solid #ebeef5;
}

.admin-question-bank-import input,
.admin-question-bank-import select {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 0.85rem 0.95rem;
}

.admin-question-bank-import__aside-metrics {
  display: grid;
  gap: 0.75rem;
  margin: 0;
}

.admin-question-bank-import__aside-metrics div {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.admin-question-bank-import__aside-metrics dt {
  color: #909399;
}

.admin-question-bank-import__aside-metrics dd {
  margin: 0;
  color: #303133;
  font-weight: 600;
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
  .admin-question-bank-import__template {
    display: grid;
  }
}
</style>
