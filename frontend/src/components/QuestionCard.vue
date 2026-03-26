<script setup lang="ts">
import { computed } from 'vue'
import type { InteractiveQuestion } from '../types/h5'

const props = defineProps<{
  question: InteractiveQuestion | null
  singleValue: string
  multipleValue: string[]
  textValue: string
  optionDisplays?: string[] // 可选，默认 []；未传时回退到 option.text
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
        v-for="(option, i) in question?.options ?? []"
        :key="option.key"
        class="question-card__option"
        :class="{ 'is-visible': (props.optionDisplays?.[i] ?? option.text).length > 0 }"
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
        <span class="question-card__option-text">
          {{ props.optionDisplays?.[i] !== undefined ? props.optionDisplays[i] : option.text }}
        </span>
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
  border-radius: 6px;
  background: #fff;
  color: #303133;
  padding: 1rem;
  border: 1px solid #ebeef5;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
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
  border-radius: 4px;
  background: #ecf5ff;
  color: #409eff;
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
  border-radius: 4px;
  border: 1px solid #ebeef5;
  background: #fafafa;
  opacity: 0;
  transform: translateY(4px);
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.question-card__option.is-visible {
  opacity: 1;
  transform: translateY(0);
}

.question-card__option input {
  margin-top: 0.18rem;
}

.question-card__option-key {
  font-weight: 700;
  color: #409eff;
}

.question-card__option-text {
  line-height: 1.6;
}

.question-card__textarea {
  width: 100%;
  min-height: 10rem;
  border: 1px solid #dcdfe6;
  resize: vertical;
  border-radius: 4px;
  padding: 1rem;
  box-sizing: border-box;
  font: inherit;
  color: #303133;
  background: #fff;
}
</style>
