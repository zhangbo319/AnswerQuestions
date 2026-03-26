<script setup lang="ts">
defineProps<{
  title: string
  description?: string
  items?: string[]
}>()
</script>

<template>
  <article class="admin-aside-card">
    <h3>{{ title }}</h3>
    <p v-if="description">{{ description }}</p>
    <ul v-if="items?.length" class="admin-aside-card__bullets">
      <li v-for="item in items" :key="item">{{ item }}</li>
    </ul>
    <slot />
  </article>
</template>

<style scoped>
.admin-aside-card {
  padding: 16px 18px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  background: #fff;
}

.admin-aside-card h3 {
  margin: 0 0 12px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.admin-aside-card p {
  margin: 0;
  color: #606266;
  line-height: 1.7;
}

.admin-aside-card__bullets {
  margin: 0;
  padding-left: 18px;
  color: #606266;
  display: grid;
  gap: 8px;
}
</style>
