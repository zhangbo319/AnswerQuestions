<script setup lang="ts">
import { computed } from 'vue'
import type { InteractiveQuestion } from '../types/h5'

const props = defineProps<{
  question: InteractiveQuestion | null
  singleValue: string
  multipleValue: string[]
  textValue: string
}>()

const emit = defineEmits<{
  'update:singleValue': [string]
  'update:multipleValue': [string[]]
  'update:textValue': [string]
}>()

const isChoice = computed(() =>
  ['single', 'multiple', 'judge'].includes(props.question?.questionType ?? ''),
)

function toggleMultiple(value: string, checked: boolean) {
  const next = new Set(props.multipleValue)
  if (checked) {
    next.add(value)
  } else {
    next.delete(value)
  }
  emit('update:multipleValue', Array.from(next))
}
</script>

<template>
  <section class="question-card">
    <header v-if="question" class="question-card__header">
      <div class="question-card__badge">{{ question.questionType }}</div>
      <div class="question-card__score">{{ question.score }} 分</div>
    </header>

    <div v-if="isChoice" class="question-card__options">
      <label
        v-for="option in question?.options ?? []"
        :key="option.key"
        class="question-card__option"
      >
        <input
          v-if="question?.questionType === 'multiple'"
          type="checkbox"
          :checked="multipleValue.includes(option.key)"
          @change="toggleMultiple(option.key, ($event.target as HTMLInputElement).checked)"
        />
        <input
          v-else
          type="radio"
          name="question-answer"
          :checked="singleValue === option.key"
          @change="emit('update:singleValue', option.key)"
        />
        <span class="question-card__option-key">{{ option.key }}</span>
        <span class="question-card__option-text">{{ option.text }}</span>
      </label>
    </div>

    <textarea
      v-else
      class="question-card__textarea"
      :value="textValue"
      placeholder="请输入你的答案"
      @input="emit('update:textValue', ($event.target as HTMLTextAreaElement).value)"
    />
  </section>
</template>

<style scoped>
.question-card {
  border-radius: 1.6rem;
  background: rgba(17, 24, 39, 0.92);
  color: #f8fafc;
  padding: 1rem;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.18);
}

.question-card__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.question-card__badge,
.question-card__score {
  font-size: 0.82rem;
  padding: 0.3rem 0.7rem;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
}

.question-card__options {
  display: grid;
  gap: 0.8rem;
}

.question-card__option {
  display: grid;
  grid-template-columns: auto auto 1fr;
  gap: 0.75rem;
  align-items: start;
  padding: 0.9rem 1rem;
  border-radius: 1rem;
  background: rgba(255, 255, 255, 0.08);
}

.question-card__option input {
  margin-top: 0.18rem;
}

.question-card__option-key {
  font-weight: 700;
  color: #fb923c;
}

.question-card__option-text {
  line-height: 1.6;
}

.question-card__textarea {
  width: 100%;
  min-height: 10rem;
  border: 0;
  resize: vertical;
  border-radius: 1rem;
  padding: 1rem;
  box-sizing: border-box;
  font: inherit;
  color: #172033;
}
</style>
