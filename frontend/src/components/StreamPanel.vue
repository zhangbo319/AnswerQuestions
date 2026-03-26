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
  border-radius: 1.5rem;
  padding: 1rem 1.1rem;
  border: 1px solid rgba(30, 41, 59, 0.12);
  background: rgba(255, 255, 255, 0.84);
  box-shadow: 0 18px 40px rgba(15, 23, 42, 0.08);
  backdrop-filter: blur(12px);
}

.stream-panel[data-tone='answer'] {
  background: linear-gradient(135deg, rgba(255, 245, 236, 0.94), rgba(255, 255, 255, 0.92));
}

.stream-panel__label {
  font-size: 0.78rem;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: #c2410c;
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
