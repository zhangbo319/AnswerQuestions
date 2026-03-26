<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  total: number
  pageNo: number
  pageSize: number
  currentSize: number
}>()

const emit = defineEmits<{
  'update:pageNo': [value: number]
  'update:pageSize': [value: number]
}>()

const totalPages = computed(() => Math.max(1, Math.ceil((props.total || 0) / props.pageSize)))
const startNo = computed(() => (props.total === 0 ? 0 : (props.pageNo - 1) * props.pageSize + 1))
const endNo = computed(() => (props.total === 0 ? 0 : startNo.value + props.currentSize - 1))

function goPrev() {
  if (props.pageNo > 1) {
    emit('update:pageNo', props.pageNo - 1)
  }
}

function goNext() {
  if (props.pageNo < totalPages.value) {
    emit('update:pageNo', props.pageNo + 1)
  }
}

function handlePageSizeChange(event: Event) {
  emit('update:pageSize', Number((event.target as HTMLSelectElement).value))
  emit('update:pageNo', 1)
}
</script>

<template>
  <div class="admin-pagination">
    <div class="admin-pagination__meta">
      <span>当前展示 {{ startNo }} - {{ endNo }} 条</span>
      <span>总计 {{ total }} 条记录</span>
    </div>
    <div class="admin-pagination__actions">
      <label>
        <span>每页</span>
        <select :value="pageSize" @change="handlePageSizeChange">
          <option :value="10">10</option>
          <option :value="20">20</option>
          <option :value="50">50</option>
          <option :value="100">100</option>
        </select>
      </label>
      <button type="button" :disabled="pageNo <= 1" @click="goPrev">上一页</button>
      <span>第 {{ pageNo }} / {{ totalPages }} 页</span>
      <button type="button" :disabled="pageNo >= totalPages" @click="goNext">下一页</button>
    </div>
  </div>
</template>

<style scoped>
.admin-pagination {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.admin-pagination__meta,
.admin-pagination__actions {
  display: flex;
  align-items: center;
  gap: 12px;
  color: var(--text-secondary);
  font-size: 13px;
}

.admin-pagination__meta {
  color: var(--text-muted);
}

.admin-pagination__actions label {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.admin-pagination__actions select,
.admin-pagination__actions button {
  min-height: 32px;
  padding: 6px 12px;
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  background: var(--card-bg);
  color: var(--text-secondary);
  transition: border-color 0.15s ease;
}

.admin-pagination__actions button:hover,
.admin-pagination__actions select:hover {
  border-color: var(--primary);
}

.admin-pagination__actions select:focus {
  border-color: var(--primary);
  outline: none;
}

.admin-pagination__actions span {
  color: var(--primary);
  font-weight: 600;
}

.admin-pagination__actions button:disabled {
  background: var(--border-light);
  color: var(--text-muted);
  border-color: var(--border);
}
</style>
