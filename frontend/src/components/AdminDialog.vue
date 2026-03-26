<script setup lang="ts">
defineProps<{
  title: string
  width?: string
}>()

const emit = defineEmits<{
  close: []
}>()

function handleMaskClick(event: MouseEvent) {
  if (event.target === event.currentTarget) {
    emit('close')
  }
}
</script>

<template>
  <section class="admin-dialog" @click="handleMaskClick">
    <div class="admin-dialog__panel" :style="{ width: width ?? '720px' }">
      <header class="admin-dialog__header">
        <h2>{{ title }}</h2>
        <button type="button" class="admin-dialog__close" @click="emit('close')">关闭</button>
      </header>
      <div class="admin-dialog__body">
        <slot />
      </div>
    </div>
  </section>
</template>

<style scoped>
.admin-dialog {
  position: fixed;
  inset: 0;
  z-index: 40;
  background: rgba(0, 0, 0, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px;
}

.admin-dialog__panel {
  max-width: calc(100vw - 32px);
  max-height: calc(100vh - 32px);
  overflow: auto;
  background: #fff;
  border: 1px solid #d8e0ec;
  border-radius: 4px;
  box-shadow: 0 12px 24px rgba(0, 21, 41, 0.12);
}

.admin-dialog__header {
  height: 50px;
  padding: 0 18px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e5eaf3;
  background: #f8faff;
}

.admin-dialog__header h2 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.admin-dialog__close {
  min-height: 32px;
  padding: 6px 14px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background: #fff;
  color: #606266;
}

.admin-dialog__body {
  padding: 18px;
}
</style>
