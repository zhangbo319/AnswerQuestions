<script setup lang="ts">
defineProps<{
  label: string
  text: string
  tone?: 'question' | 'answer'
  done?: boolean
}>()
</script>

<template>
  <section class="typewriter-panel" :data-tone="tone ?? 'question'">
    <div class="typewriter-panel__label">{{ label }}</div>
    <div class="typewriter-panel__content">
      <template v-if="text.length > 0">
        {{ text }}<span class="typewriter-panel__cursor" :class="{ 'is-done': done }">▋</span>
      </template>
      <span v-else class="typewriter-panel__placeholder">···</span>
    </div>
  </section>
</template>

<style scoped>
.typewriter-panel {
  border-radius: 6px;
  padding: 1rem 1.1rem;
  border: 1px solid #ebeef5;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.typewriter-panel[data-tone='answer'] {
  background: #f5f7fa;
}

.typewriter-panel__label {
  font-size: 0.78rem;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: var(--primary, #2563eb);
  margin-bottom: 0.75rem;
}

.typewriter-panel__content {
  white-space: pre-wrap;
  line-height: 1.75;
  color: #172033;
  min-height: 3rem;
}

.typewriter-panel__placeholder {
  color: var(--text-muted, #909399);
  font-style: italic;
}

.typewriter-panel__cursor {
  display: inline-block;
  color: var(--primary, #2563eb);
  animation: tw-blink 0.8s step-end infinite;
  margin-left: 1px;
}

.typewriter-panel__cursor.is-done {
  opacity: 0;
  transition: opacity 0.4s ease;
  animation: none;
}

@keyframes tw-blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}
</style>
