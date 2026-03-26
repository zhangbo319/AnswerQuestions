<script setup lang="ts">
import type { QuestionItem } from '../types/exam'

defineProps<{
  question: QuestionItem
  selectedSingle: string
  selectedMultiple: string[]
  answerText: string
}>()

const emit = defineEmits<{
  'update:single': [string]
  'update:multiple': [string[]]
  'update:text': [string]
}>()

function toggleMultiple(current: string[], value: string, checked: boolean) {
  const next = new Set(current)
  if (checked) {
    next.add(value)
  } else {
    next.delete(value)
  }
  emit('update:multiple', Array.from(next))
}
</script>

<template>
  <section class="exam-question-block">
    <header class="exam-question-block__header">
      <strong>第 {{ question.sortNo }} 题</strong>
      <span>{{ question.score }} 分</span>
    </header>
    <h3 class="exam-question-block__title">{{ question.stem }}</h3>

    <div
      v-if="['single', 'multiple', 'judge'].includes(question.questionType)"
      class="exam-question-block__options"
    >
      <label v-for="option in question.options" :key="option.key" class="exam-question-block__option">
        <input
          v-if="question.questionType === 'multiple'"
          type="checkbox"
          :checked="selectedMultiple.includes(option.key)"
          @change="toggleMultiple(selectedMultiple, option.key, ($event.target as HTMLInputElement).checked)"
        />
        <input
          v-else
          type="radio"
          :name="`question-${question.paperQuestionId}`"
          :checked="selectedSingle === option.key"
          @change="emit('update:single', option.key)"
        />
        <span class="exam-question-block__key">{{ option.key }}</span>
        <span>{{ option.text }}</span>
      </label>
    </div>

    <textarea
      v-else
      class="exam-question-block__textarea"
      :value="answerText"
      placeholder="请输入你的答案"
      @input="emit('update:text', ($event.target as HTMLTextAreaElement).value)"
    />
  </section>
</template>

<style scoped>
.exam-question-block {
  padding: 1rem;
  border-radius: 1.25rem;
  background: rgba(255, 255, 255, 0.92);
  border: 1px solid rgba(148, 163, 184, 0.18);
  box-shadow: 0 18px 40px rgba(15, 23, 42, 0.08);
}

.exam-question-block__header {
  display: flex;
  justify-content: space-between;
  color: #64748b;
  margin-bottom: 0.8rem;
}

.exam-question-block__title {
  margin: 0 0 1rem;
  line-height: 1.7;
}

.exam-question-block__options {
  display: grid;
  gap: 0.8rem;
}

.exam-question-block__option {
  display: grid;
  grid-template-columns: auto auto 1fr;
  gap: 0.65rem;
  align-items: start;
  padding: 0.9rem 1rem;
  border-radius: 1rem;
  background: rgba(248, 250, 252, 0.95);
}

.exam-question-block__key {
  color: #c2410c;
  font-weight: 700;
}

.exam-question-block__textarea {
  width: 100%;
  min-height: 9rem;
  border: 1px solid rgba(148, 163, 184, 0.26);
  border-radius: 1rem;
  padding: 0.9rem 1rem;
  resize: vertical;
}
</style>
