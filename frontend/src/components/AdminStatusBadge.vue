<script setup lang="ts">
type StatusValue = 'draft' | 'published' | 'active' | 'closed' | 'failed' | 'reviewing'

defineProps<{
  status: StatusValue
}>()

const labelMap: Record<StatusValue, string> = {
  draft: '草稿',
  published: '已发布',
  active: '进行中',
  closed: '已关闭',
  failed: '失败',
  reviewing: '评分中',
}
</script>

<template>
  <span class="status-badge" :data-status="status">
    {{ labelMap[status] }}
  </span>
</template>

<style scoped>
.status-badge {
  font-size: 11px;
  padding: 3px 10px;
  border-radius: 20px;
  font-weight: 600;
  display: inline-block;
  white-space: nowrap;
}

.status-badge[data-status='draft']     { background: #fef9c3; color: #92400e; }
.status-badge[data-status='published'] { background: #dbeafe; color: #1e40af; }
.status-badge[data-status='active']    { background: #dcfce7; color: #15803d; }
.status-badge[data-status='closed']    { background: #f1f5f9; color: #475569; }
.status-badge[data-status='failed']    { background: #fee2e2; color: #b91c1c; }
.status-badge[data-status='reviewing'] { background: #f3e8ff; color: #7e22ce; }
</style>
