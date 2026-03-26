<script setup lang="ts">
defineProps<{
  text: string
}>()
</script>

<template>
  <p class="admin-empty-state">{{ text }}</p>
</template>

<style scoped>
.admin-empty-state {
  padding: 18px 0 6px;
  color: #909399;
}
</style>
