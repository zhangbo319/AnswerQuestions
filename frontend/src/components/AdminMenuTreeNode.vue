<script setup lang="ts">
import type { AdminMenuListItem } from '../types/adminMenu'

defineProps<{
  node: AdminMenuListItem
  depth?: number
}>()

const emit = defineEmits<{
  edit: [menuId: number]
}>()
</script>

<template>
  <article class="admin-menu-tree-node" :style="{ '--tree-depth': String(depth ?? 0) }">
    <div class="admin-menu-tree-node__main">
      <span class="admin-menu-tree-node__indent" />
      <span class="admin-menu-tree-node__title">{{ node.menuName }}</span>
    </div>
    <div class="admin-menu-tree-node__meta">
      <span class="admin-page__tag">{{ node.menuType === 'directory' ? '目录' : node.menuType === 'menu' ? '菜单' : '按钮' }}</span>
      <span>{{ node.permKey || '-' }}</span>
    </div>
    <div class="admin-page__list-actions">
      <button type="button" @click="$emit('edit', node.id)">编辑</button>
    </div>
  </article>
  <div v-if="node.children?.length" class="admin-menu-tree-node__children">
    <AdminMenuTreeNode
      v-for="child in node.children"
      :key="child.id"
      :node="child"
      :depth="(depth ?? 0) + 1"
      @edit="$emit('edit', $event)"
    />
  </div>
</template>

<style scoped>
.admin-menu-tree-node {
  display: grid;
  grid-template-columns: minmax(0, 2fr) minmax(0, 1fr) auto;
  gap: 12px;
  align-items: center;
  padding: 12px 14px;
  border: 1px solid #ebeef5;
  border-radius: 6px;
  background: #fff;
}

.admin-menu-tree-node + .admin-menu-tree-node,
.admin-menu-tree-node__children {
  margin-top: 8px;
}

.admin-menu-tree-node__children {
  padding-left: 20px;
  border-left: 1px dashed #d8e0ec;
}

.admin-menu-tree-node__main {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.admin-menu-tree-node__indent {
  width: calc(var(--tree-depth) * 12px);
  flex: 0 0 calc(var(--tree-depth) * 12px);
}

.admin-menu-tree-node__title {
  font-weight: 600;
  color: #303133;
}

.admin-menu-tree-node__meta {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  min-width: 0;
}
</style>
