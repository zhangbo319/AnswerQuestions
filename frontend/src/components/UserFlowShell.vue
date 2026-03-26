<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  eyebrow: string
  title: string
  subtitle?: string
  timerText?: string
  identityTitle?: string
  identitySubtitle?: string
  questionNo?: number
  totalQuestionCount?: number
}>()

const progressPercent = computed(() =>
  props.totalQuestionCount && props.totalQuestionCount > 0
    ? Math.min(100, Math.round(((props.questionNo ?? 0) / props.totalQuestionCount) * 100))
    : 0
)
</script>

<template>
  <main class="user-flow-shell">
    <div class="user-flow-shell__progress-track" aria-hidden="true">
      <div
        class="user-flow-shell__progress-bar"
        :style="{ width: progressPercent + '%' }"
      />
    </div>
    <section class="user-flow-shell__hero">
      <div class="user-flow-shell__hero-main">
        <p class="user-flow-shell__eyebrow">{{ eyebrow }}</p>
        <h1>{{ title }}</h1>
        <p v-if="subtitle" class="user-flow-shell__subtitle">{{ subtitle }}</p>
      </div>
      <div v-if="timerText || identityTitle" class="user-flow-shell__hero-side">
        <div v-if="timerText" class="user-flow-shell__timer">{{ timerText }}</div>
        <div v-if="identityTitle" class="user-flow-shell__identity">
          <strong>{{ identityTitle }}</strong>
          <span v-if="identitySubtitle">{{ identitySubtitle }}</span>
        </div>
      </div>
    </section>
    <section class="user-flow-shell__content">
      <slot />
    </section>
  </main>
</template>

<style scoped>
.user-flow-shell {
  min-height: 100vh;
  display: grid;
  gap: 1rem;
  padding: 1.25rem;
  max-width: 70rem;
  margin: 0 auto;
}

.user-flow-shell__hero {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
  align-items: flex-start;
}

.user-flow-shell__hero-main {
  display: grid;
  gap: 0.6rem;
}

.user-flow-shell__eyebrow {
  margin: 0;
  font-size: 0.8rem;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: #409eff;
}

.user-flow-shell h1 {
  margin: 0;
  font-size: clamp(2rem, 5vw, 3rem);
  line-height: 1.05;
}

.user-flow-shell__subtitle {
  margin: 0;
  color: #475569;
  line-height: 1.7;
}

.user-flow-shell__hero-side {
  display: grid;
  gap: 0.75rem;
  justify-items: end;
}

.user-flow-shell__timer,
.user-flow-shell__identity {
  border-radius: 6px;
  padding: 0.85rem 1rem;
  background: #fff;
  border: 1px solid #dcdfe6;
  box-shadow: none;
}

.user-flow-shell__timer {
  font-weight: 700;
  color: #172033;
}

.user-flow-shell__identity {
  display: grid;
  gap: 0.2rem;
  justify-items: end;
}

.user-flow-shell__identity span {
  color: #64748b;
  font-size: 0.9rem;
}

.user-flow-shell__content {
  display: grid;
  gap: 1rem;
}

.user-flow-shell__progress-track {
  height: 3px;
  background: #e2e8f0;
  margin: -1.25rem -1.25rem 0;  /* 抵消父级 padding，使进度条撑满卡片宽度 */
}

.user-flow-shell__progress-bar {
  height: 3px;
  background: linear-gradient(90deg, #2563eb, #7c3aed);
  transition: width 0.3s ease;
}

@media (max-width: 640px) {
  .user-flow-shell {
    padding: 1rem;
  }

  .user-flow-shell__hero {
    flex-direction: column;
  }

  .user-flow-shell__hero-side {
    width: 100%;
    justify-items: stretch;
  }

  .user-flow-shell__identity {
    justify-items: start;
  }
}
</style>
