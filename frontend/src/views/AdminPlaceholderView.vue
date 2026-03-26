<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const title = computed(() => String(route.meta.menuName ?? '功能建设中'))
</script>

<template>
  <section class="admin-placeholder">
    <p class="admin-placeholder__eyebrow">后台功能模块</p>
    <h1>{{ title }}</h1>
    <p>当前权限菜单已接入，但该页面的前端实现仍在排期中。</p>
  </section>
</template>

<style scoped>
.admin-placeholder {
  margin: 2rem;
  padding: 2rem;
  border-radius: 1.4rem;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 24px 50px rgba(15, 23, 42, 0.08);
}

.admin-placeholder__eyebrow {
  margin: 0 0 0.5rem;
  color: #2563eb;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  font-size: 0.82rem;
}

.admin-placeholder h1 {
  margin: 0;
  color: #0f172a;
}

.admin-placeholder p:last-child {
  margin-bottom: 0;
  color: #475569;
}
</style>
