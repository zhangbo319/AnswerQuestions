<template>
  <footer class="action-footer">
    <slot />
  </footer>
</template>

<style scoped>
.action-footer {
  display: grid;
  gap: 0.75rem;
}

@media (min-width: 640px) {
  .action-footer {
    grid-auto-flow: column;
    justify-content: stretch;
    grid-auto-columns: minmax(0, 1fr);
  }
}
</style>
