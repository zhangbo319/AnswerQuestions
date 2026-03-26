<script setup lang="ts">
import { computed } from 'vue'
import type { InteractiveQuestion } from '../types/h5'
import { questionTypeLabel } from '../utils/questionType'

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
      <div class="question-card__badge">{{ questionTypeLabel(question.questionType) }}</div>
      <div class="question-card__score">{{ question.score }} 分</div>
    </header>

    <div v-if="isChoice" class="question-card__options" role="group">
      <!-- 单选题 / 判断题 -->
      <template v-if="question?.questionType !== 'multiple'">
        <div
          v-for="option in question?.options ?? []"
          :key="option.key"
          class="question-card__option"
          :class="{ 'question-card__option--selected': singleValue === option.key }"
          role="radio"
          :aria-checked="singleValue === option.key"
          tabindex="0"
          @click="emit('update:singleValue', option.key)"
          @keydown.space.prevent="emit('update:singleValue', option.key)"
          @keydown.enter.prevent="emit('update:singleValue', option.key)"
        >
          <div class="question-card__option-indicator">
            <div v-if="singleValue === option.key" class="question-card__option-dot" />
          </div>
          <span class="question-card__option-key">{{ option.key }}</span>
          <span class="question-card__option-text">{{ option.text }}</span>
        </div>
      </template>

      <!-- 多选题 -->
      <template v-else>
        <div
          v-for="option in question?.options ?? []"
          :key="option.key"
          class="question-card__option question-card__option--checkbox"
          :class="{ 'question-card__option--selected': multipleValue.includes(option.key) }"
          role="checkbox"
          :aria-checked="multipleValue.includes(option.key)"
          tabindex="0"
          @click="toggleMultiple(option.key, !multipleValue.includes(option.key))"
          @keydown.space.prevent="toggleMultiple(option.key, !multipleValue.includes(option.key))"
        >
          <div class="question-card__option-indicator">
            <span v-if="multipleValue.includes(option.key)" class="question-card__option-check">✓</span>
          </div>
          <span class="question-card__option-key">{{ option.key }}</span>
          <span class="question-card__option-text">{{ option.text }}</span>
        </div>
      </template>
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
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 11px 14px;
  border: 1.5px solid #e2e8f0;
  border-radius: 8px;
  background: #fff;
  cursor: pointer;
  transition: border-color 0.15s, background 0.15s;
  user-select: none;
}

.question-card__option:focus-visible {
  outline: 2px solid #2563eb;
  outline-offset: 2px;
}

.question-card__option--selected {
  border: 2px solid #2563eb;
  background: #eff6ff;
}

/* === Radio 指示器（默认圆形） === */
.question-card__option-indicator {
  width: 20px;
  height: 20px;
  border: 2px solid #cbd5e1;
  border-radius: 50%;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.question-card__option--selected .question-card__option-indicator {
  border-color: #2563eb;
  background: #2563eb;
}

.question-card__option-dot {
  width: 8px;
  height: 8px;
  background: #fff;
  border-radius: 50%;
}

/* === Checkbox 指示器（方形） === */
.question-card__option--checkbox .question-card__option-indicator {
  border-radius: 4px;
}

.question-card__option-check {
  font-size: 13px;
  font-weight: 700;
  color: #fff;
  line-height: 1;
}

/* === 文字 === */
.question-card__option-key {
  font-weight: 700;
  font-size: 13px;
  color: #64748b;
  flex-shrink: 0;
}

.question-card__option--selected .question-card__option-key {
  color: #1d4ed8;
}

.question-card__option-text {
  font-size: 13px;
  color: #374151;
  line-height: 1.5;
}

.question-card__option--selected .question-card__option-text {
  color: #1d4ed8;
  font-weight: 500;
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
