<script setup lang="ts">
defineProps<{
  tone?: 'info' | 'success' | 'warning' | 'error'
  title?: string
  message: string
}>()
</script>

<template>
  <section class="status-banner" :data-tone="tone ?? 'info'">
    <div v-if="title" class="status-banner__title">{{ title }}</div>
    <div class="status-banner__message">{{ message }}</div>
    <div v-if="$slots.default" class="status-banner__extra">
      <slot />
    </div>
  </section>
</template>

<style scoped>
.status-banner {
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: flex-start;
  padding: 10px 14px;
  border-radius: 0 8px 8px 0;
  border: 1px solid #e2e8f0;
  border-left-width: 4px;
  background: #fff;
}

.status-banner[data-tone='info'] {
  border-color: #bfdbfe;
  border-left-color: #3b82f6;
  background: #eff6ff;
}

.status-banner[data-tone='success'] {
  border-color: #bbf7d0;
  border-left-color: #22c55e;
  background: #f0fdf4;
}

.status-banner[data-tone='warning'] {
  border-color: #fde68a;
  border-left-color: #f59e0b;
  background: #fffbeb;
}

.status-banner[data-tone='error'] {
  border-color: #fecaca;
  border-left-color: #ef4444;
  background: #fef2f2;
}

.status-banner__title {
  font-size: 12px;
  font-weight: 700;
  color: inherit;
}

.status-banner[data-tone='info']    .status-banner__title { color: #1e40af; }
.status-banner[data-tone='success'] .status-banner__title { color: #15803d; }
.status-banner[data-tone='warning'] .status-banner__title { color: #92400e; }
.status-banner[data-tone='error']   .status-banner__title { color: #b91c1c; }

.status-banner__message {
  font-size: 12px;
  margin-top: 1px;
  line-height: 1.65;
  color: #374151;
}

.status-banner__extra {
  display: flex;
  gap: 0.65rem;
  flex-wrap: wrap;
  margin-top: 4px;
}
</style>
