<script setup lang="ts">
defineProps<{
  eyebrow: string
  title: string
  subtitle?: string
  timerText?: string
  identityTitle?: string
  identitySubtitle?: string
}>()
</script>

<template>
  <main class="user-flow-shell">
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
  color: #c2410c;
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
  border-radius: 1.1rem;
  padding: 0.85rem 1rem;
  background: rgba(255, 255, 255, 0.84);
  border: 1px solid rgba(148, 163, 184, 0.18);
  box-shadow: 0 14px 32px rgba(15, 23, 42, 0.08);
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
