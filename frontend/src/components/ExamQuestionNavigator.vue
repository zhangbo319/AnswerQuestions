<script setup lang="ts">
defineProps<{
  total: number
  currentIndex: number
}>()

const emit = defineEmits<{
  select: [number]
}>()
</script>

<template>
  <nav class="exam-question-nav">
    <button
      v-for="index in total"
      :key="index"
      type="button"
      class="exam-question-nav__item"
      :class="{ 'exam-question-nav__item--active': currentIndex === index - 1 }"
      @click="emit('select', index - 1)"
    >
      {{ index }}
    </button>
  </nav>
</template>

<style scoped>
.exam-question-nav {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.exam-question-nav__item {
  width: 2.5rem;
  height: 2.5rem;
  border: 0;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.88);
  color: #334155;
  font-weight: 700;
}

.exam-question-nav__item--active {
  background: linear-gradient(135deg, #ea580c, #fb7185);
  color: #fff7ed;
}
</style>
