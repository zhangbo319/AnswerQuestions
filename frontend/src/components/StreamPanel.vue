<script setup lang="ts">
defineProps<{
  title: string
  content: string
  hint?: string
  tone?: 'question' | 'answer'
}>()
</script>

<template>
  <section class="stream-panel" :data-tone="tone ?? 'question'">
    <div class="stream-panel__label">{{ title }}</div>
    <div class="stream-panel__content">{{ content || '...' }}</div>
    <div v-if="hint" class="stream-panel__hint">{{ hint }}</div>
  </section>
</template>

<style scoped>
.stream-panel {
  border-radius: 6px;
  padding: 1rem 1.1rem;
  border: 1px solid #ebeef5;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.stream-panel[data-tone='answer'] {
  background: #f5f7fa;
}

.stream-panel__label {
  font-size: 0.78rem;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: #409eff;
  margin-bottom: 0.75rem;
}

.stream-panel__content {
  white-space: pre-wrap;
  line-height: 1.75;
  color: #172033;
  min-height: 3rem;
}

.stream-panel__hint {
  margin-top: 0.85rem;
  font-size: 0.86rem;
  color: #64748b;
}
</style>
