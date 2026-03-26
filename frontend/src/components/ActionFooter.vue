<template>
  <footer class="action-footer">
    <slot />
  </footer>
</template>

<style scoped>
.action-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  background: #fff;
  border-top: 1px solid #e2e8f0;
  border-radius: 0 0 10px 10px;
}
</style>
