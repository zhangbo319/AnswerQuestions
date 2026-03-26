<script setup lang="ts">
import type { InteractiveFeedback } from '../types/h5'

defineProps<{
  feedback: InteractiveFeedback | null
}>()
</script>

<template>
  <section v-if="feedback" class="feedback-panel">
    <div class="feedback-panel__title">本题反馈</div>
    <div class="feedback-panel__row">
      <span>正确答案</span>
      <strong>{{ feedback.correctAnswers.join(' / ') || '暂无' }}</strong>
    </div>
    <div class="feedback-panel__analysis">{{ feedback.analysis || '暂无解析' }}</div>
    <div class="feedback-panel__footer">
      <div class="feedback-panel__score">得分 {{ feedback.score }}</div>
      <div v-if="feedback.manualReviewRequired" class="feedback-panel__tag">主观题待人工复核</div>
    </div>
  </section>
</template>

<style scoped>
.feedback-panel {
  border-radius: 1.4rem;
  padding: 1rem 1.1rem;
  background: linear-gradient(135deg, rgba(255, 247, 237, 0.96), rgba(255, 255, 255, 0.95));
  border: 1px solid rgba(251, 146, 60, 0.24);
}

.feedback-panel__title {
  font-size: 0.82rem;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: #c2410c;
  margin-bottom: 0.8rem;
}

.feedback-panel__row {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
  color: #172033;
}

.feedback-panel__analysis {
  margin-top: 0.85rem;
  line-height: 1.7;
  color: #334155;
  white-space: pre-wrap;
}

.feedback-panel__footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 1rem;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.feedback-panel__score {
  font-weight: 700;
  color: #9a3412;
}

.feedback-panel__tag {
  font-size: 0.8rem;
  color: #475569;
}
</style>
