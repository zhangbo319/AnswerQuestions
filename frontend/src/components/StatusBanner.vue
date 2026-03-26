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
  border-radius: 1.2rem;
  padding: 0.9rem 1rem;
  border: 1px solid rgba(148, 163, 184, 0.18);
  background: rgba(255, 255, 255, 0.88);
}

.status-banner[data-tone='info'] {
  background: rgba(239, 246, 255, 0.92);
  border-color: rgba(96, 165, 250, 0.24);
}

.status-banner[data-tone='success'] {
  background: rgba(240, 253, 244, 0.94);
  border-color: rgba(74, 222, 128, 0.24);
}

.status-banner[data-tone='warning'] {
  background: rgba(255, 247, 237, 0.95);
  border-color: rgba(251, 146, 60, 0.24);
}

.status-banner[data-tone='error'] {
  background: rgba(254, 242, 242, 0.95);
  border-color: rgba(248, 113, 113, 0.28);
}

.status-banner__title {
  font-size: 0.82rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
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
