<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { completeFeishuCallback } from '../api/exam'

const route = useRoute()
const router = useRouter()
const errorMessage = ref('')

onMounted(async () => {
  const code = String(route.query.code ?? '')
  const state = String(route.query.state ?? '')
  if (!code || !state) {
    errorMessage.value = '缺少飞书回调参数'
    return
  }
  try {
    const data = await completeFeishuCallback(code, state)
    await router.replace({
      name: 'exam-gate',
      query: {
        sessionCode: data.sessionCode,
      },
    })
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '飞书登录回调失败'
  }
})
</script>

<template>
  <main class="feishu-callback">
    <section class="feishu-callback__card">
      <h1>正在确认飞书登录状态...</h1>
      <p v-if="errorMessage" class="feishu-callback__error">{{ errorMessage }}</p>
      <p v-else class="feishu-callback__tip">请稍候，正在进入正式答题流程。</p>
    </section>
  </main>
</template>

<style scoped>
.feishu-callback {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 1.25rem;
}

.feishu-callback__card {
  width: min(100%, 28rem);
  padding: 1.4rem;
  border-radius: 1.6rem;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.12);
}

.feishu-callback__tip {
  color: #64748b;
}

.feishu-callback__error {
  color: #dc2626;
}
</style>
