<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import ActionFooter from '../components/ActionFooter.vue'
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
    eyebrow="Feishu Exam"
    title="正式答题入口"
    subtitle="输入场次编码后，可通过飞书登录进入正式答题；如果已经处于登录态，也可以直接检查准入。"
  >
    <section class="feishu-entry__card">
      <StatusBanner
        v-if="errorMessage"
        tone="error"
        title="进入失败"
        :message="errorMessage"
      />

      <label class="feishu-entry__field">
        <span>场次编码</span>
        <input v-model="form.sessionCode" placeholder="请输入 sessionCode" />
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
  </UserFlowShell>
</template>

<style scoped>
.feishu-entry__card {
  width: min(100%, 30rem);
  display: grid;
  gap: 1rem;
  padding: 1.4rem;
  border-radius: 1.8rem;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.12);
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
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 1rem;
  padding: 0.95rem 1rem;
}

.feishu-entry__primary,
.feishu-entry__secondary {
  border: 0;
  border-radius: 999px;
  padding: 0.95rem 1rem;
  font: inherit;
  font-weight: 700;
}

.feishu-entry__primary {
  color: #eff6ff;
  background: linear-gradient(135deg, #2563eb, #38bdf8);
}

.feishu-entry__secondary {
  color: #172033;
  background: rgba(241, 245, 249, 0.92);
}
</style>
