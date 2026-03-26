<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import ActionFooter from '../components/ActionFooter.vue'
import AdminAsideCard from '../components/AdminAsideCard.vue'
import StatusBanner from '../components/StatusBanner.vue'
import UserFlowShell from '../components/UserFlowShell.vue'
import { getFeishuLoginUrl } from '../api/exam'

const router = useRouter()
const form = reactive({
  sessionCode: '',
})
const loading = ref(false)
const errorMessage = ref('')

onMounted(() => {
  form.sessionCode = String(router.currentRoute.value.query.sessionCode ?? '')
})

async function handleLogin() {
  const nextSessionCode = form.sessionCode.trim()
  if (!nextSessionCode) {
    errorMessage.value = '请输入场次编码'
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    const redirectUri = `${window.location.origin}${window.location.pathname}#/feishu/callback`
    const data = await getFeishuLoginUrl(nextSessionCode, redirectUri)
    window.location.href = data.loginUrl
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '获取登录地址失败'
  } finally {
    loading.value = false
  }
}

async function handleDirectEnter() {
  const nextSessionCode = form.sessionCode.trim()
  if (!nextSessionCode) {
    errorMessage.value = '请输入场次编码'
    return
  }
  await router.push({
    name: 'exam-gate',
    query: { sessionCode: nextSessionCode },
  })
}
</script>

<template>
  <UserFlowShell
    eyebrow="正式考试入口"
    title="正式答题入口"
    subtitle="输入场次编码后，可通过飞书登录进入正式答题；如果已经处于登录态，也可以直接检查准入。"
  >
    <section class="feishu-entry__layout">
      <section class="feishu-entry__card">
        <StatusBanner
          v-if="errorMessage"
          tone="error"
          title="进入失败"
          :message="errorMessage"
        />

        <label class="feishu-entry__field">
          <span>场次编码</span>
          <input v-model="form.sessionCode" placeholder="请输入场次编码" />
        </label>

        <ActionFooter>
          <button class="feishu-entry__primary" :disabled="loading" @click="handleLogin">
            {{ loading ? '正在跳转...' : '飞书登录并进入' }}
          </button>
          <button class="feishu-entry__secondary" type="button" @click="handleDirectEnter">
            直接检查准入
          </button>
        </ActionFooter>
      </section>

      <aside class="feishu-entry__aside">
        <AdminAsideCard
          title="使用说明"
          description="正式考试入口用于飞书授权和准入校验，适合企业内部正式答题流程。"
          :items="[
            '先输入场次编码，再进入飞书登录。',
            '如已具备登录态，可直接检查准入。',
            '当前环境不要求先接飞书联调也可继续验证正式答题页面。'
          ]"
        />
      </aside>
    </section>
  </UserFlowShell>
</template>

<style scoped>
.feishu-entry__layout {
  width: min(100%, 62rem);
  display: grid;
  grid-template-columns: minmax(0, 2fr) minmax(16rem, 1fr);
  gap: 1rem;
  align-items: start;
}

.feishu-entry__card {
  display: grid;
  gap: 1rem;
  padding: 1.25rem;
  border-radius: 4px;
  background: #fff;
  border: 1px solid #ebeef5;
}

.feishu-entry__field {
  display: grid;
  gap: 0.5rem;
}

.feishu-entry__field span {
  color: #64748b;
  font-size: 0.88rem;
}

.feishu-entry__field input {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 0.95rem 1rem;
}

.feishu-entry__primary,
.feishu-entry__secondary {
  border-radius: 4px;
  padding: 0.95rem 1rem;
  font: inherit;
  font-weight: 600;
}

.feishu-entry__primary {
  border: 1px solid #409eff;
  color: #fff;
  background: #409eff;
}

.feishu-entry__secondary {
  border: 1px solid #dcdfe6;
  color: #606266;
  background: #fff;
}

@media (max-width: 900px) {
  .feishu-entry__layout {
    grid-template-columns: 1fr;
  }
}
</style>
