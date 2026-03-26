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
  display: grid;
  gap: 0.4rem;
  border-radius: 6px;
  padding: 0.9rem 1rem;
  border: 1px solid #dcdfe6;
  background: #fff;
}

.status-banner[data-tone='info'] {
  background: #ecf5ff;
  border-color: #d9ecff;
}

.status-banner[data-tone='success'] {
  background: #f0f9eb;
  border-color: #e1f3d8;
}

.status-banner[data-tone='warning'] {
  background: #fdf6ec;
  border-color: #faecd8;
}

.status-banner[data-tone='error'] {
  background: #fef0f0;
  border-color: #fde2e2;
}

.status-banner__title {
  font-size: 0.82rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: #409eff;
}

.status-banner__message {
  color: #334155;
  line-height: 1.65;
}

.status-banner__extra {
  display: flex;
  gap: 0.65rem;
  flex-wrap: wrap;
}
</style>
