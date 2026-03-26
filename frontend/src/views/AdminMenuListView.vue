<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { getAdminMenuDetail, listAdminMenus, saveAdminMenu } from '../api/adminMenu'
import type { AdminMenuDetail, AdminMenuListItem, AdminMenuSavePayload } from '../types/adminMenu'
import AdminDialog from '../components/AdminDialog.vue'
import AdminMenuTreeNode from '../components/AdminMenuTreeNode.vue'
import AdminAsideCard from '../components/AdminAsideCard.vue'
import AdminEmptyState from '../components/AdminEmptyState.vue'

const loading = ref(false)
const saving = ref(false)
const errorMessage = ref('')
const menus = ref<AdminMenuListItem[]>([])
const menuOptions = ref<AdminMenuListItem[]>([])
const drawerVisible = ref(false)

const query = reactive({
  keyword: '',
  status: '1',
  menuType: '',
})

const form = reactive<AdminMenuSavePayload>({
  id: null,
  parentId: 0,
  menuName: '',
  menuType: 'menu',
  routePath: '',
  componentPath: '',
  permKey: '',
  icon: '',
  visible: 1,
  status: 1,
  sortNo: 1,
})

function countNodes(items: AdminMenuListItem[]): number {
  return items.reduce((total, item) => total + 1 + countNodes(item.children || []), 0)
}

function countButtonNodes(items: AdminMenuListItem[]): number {
  return items.reduce((total, item) => {
    const current = item.menuType === 'button' ? 1 : 0
    return total + current + countButtonNodes(item.children || [])
  }, 0)
}

const menuNodeCount = computed(() => countNodes(menus.value))
const buttonNodeCount = computed(() => countButtonNodes(menus.value))

function resetForm() {
  form.id = null
  form.parentId = 0
  form.menuName = ''
  form.menuType = 'menu'
  form.routePath = ''
  form.componentPath = ''
  form.permKey = ''
  form.icon = ''
  form.visible = 1
  form.status = 1
  form.sortNo = 1
}

async function loadMenus() {
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await listAdminMenus({
      keyword: query.keyword.trim() || undefined,
      status: query.status ? Number(query.status) : undefined,
      menuType: query.menuType || undefined,
    })
    menus.value = data
    menuOptions.value = data
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载菜单列表失败'
  } finally {
    loading.value = false
  }
}

async function openCreate() {
  resetForm()
  drawerVisible.value = true
}

async function openEdit(menuId: number) {
  errorMessage.value = ''
  try {
    const detail = await getAdminMenuDetail(menuId)
    applyDetail(detail)
    drawerVisible.value = true
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载菜单详情失败'
  }
}

function applyDetail(detail: AdminMenuDetail) {
  form.id = detail.id
  form.parentId = detail.parentId
  form.menuName = detail.menuName
  form.menuType = detail.menuType
  form.routePath = detail.routePath || ''
  form.componentPath = detail.componentPath || ''
  form.permKey = detail.permKey || ''
  form.icon = detail.icon || ''
  form.visible = detail.visible
  form.status = detail.status
  form.sortNo = detail.sortNo
}

async function submit() {
  saving.value = true
  errorMessage.value = ''
  try {
    await saveAdminMenu({ ...form })
    drawerVisible.value = false
    await loadMenus()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '保存菜单失败'
  } finally {
    saving.value = false
  }
}

onMounted(loadMenus)
</script>

<template>
  <main class="admin-menu-list admin-page">
    <section class="admin-menu-list__hero admin-page__hero">
      <div>
        <p class="admin-menu-list__eyebrow admin-page__eyebrow">系统菜单管理</p>
        <h1>菜单管理</h1>
        <p class="admin-menu-list__intro admin-page__intro">维护后台目录、页面菜单与按钮权限标识。</p>
      </div>
      <div class="admin-page__hero-actions">
        <button data-testid="create-menu" type="button" class="admin-menu-list__button" @click="openCreate">新建菜单</button>
      </div>
    </section>

    <section class="admin-menu-list__filters">
      <div class="admin-page__filters-grid">
        <label><span>关键字</span><input v-model="query.keyword" placeholder="菜单名/路由/权限" /></label>
        <label>
          <span>状态</span>
          <select v-model="query.status">
            <option value="">全部</option>
            <option value="1">启用</option>
            <option value="0">停用</option>
          </select>
        </label>
        <label>
          <span>类型</span>
          <select v-model="query.menuType">
            <option value="">全部</option>
            <option value="directory">目录</option>
            <option value="menu">菜单</option>
            <option value="button">按钮</option>
          </select>
        </label>
        <button type="button" class="admin-menu-list__button" @click="loadMenus">查询</button>
      </div>
    </section>

    <section class="admin-page__metrics">
      <div class="admin-page__metric"><span>根菜单数</span><strong>{{ menus.length }}</strong></div>
      <div class="admin-page__metric"><span>当前筛选节点数</span><strong>{{ menuNodeCount }}</strong></div>
      <div class="admin-page__metric"><span>按钮权限节点</span><strong>{{ buttonNodeCount }}</strong></div>
    </section>

    <section class="admin-page__split">
      <section class="admin-menu-list__panel">
        <header class="admin-menu-list__panel-header">
          <h2>菜单树</h2>
          <span class="admin-page__panel-note">{{ menus.length }} 个根节点</span>
        </header>
        <p v-if="loading" class="admin-menu-list__tip">正在加载菜单树...</p>
        <p v-if="errorMessage" class="admin-menu-list__error">{{ errorMessage }}</p>
        <div v-if="menus.length" class="admin-menu-list__tree">
          <div class="admin-page__table-head">
            <span>菜单名称 / 类型 / 权限标识</span>
            <span>右侧直接编辑当前菜单</span>
          </div>
          <div class="admin-menu-list__tree-body">
            <AdminMenuTreeNode
              v-for="item in menus"
              :key="item.id"
              :node="item"
              :depth="0"
              @edit="openEdit"
            />
          </div>
        </div>
        <AdminEmptyState v-else-if="!loading" text="当前没有匹配的菜单记录。" />
      </section>

      <aside class="admin-page__side-stack">
        <AdminAsideCard
          title="菜单规则"
          :items="[
            '目录负责分组展示，通常只填写名称、图标与排序。',
            '菜单需要补齐路由地址和组件路径，才会在后台导航中正常打开。',
            '按钮只用于权限控制，建议统一填写 模块:动作 的权限标识。',
          ]"
        />
      </aside>
    </section>

    <AdminDialog v-if="drawerVisible" :title="form.id ? `编辑菜单 #${form.id}` : '新建菜单'" width="760px" @close="drawerVisible = false">
      <div class="admin-page__editor-form">
        <label>
          <span>父菜单</span>
          <select v-model="form.parentId">
            <option :value="0">根节点</option>
            <option v-for="menu in menuOptions" :key="menu.id" :value="menu.id">{{ menu.menuName }}</option>
          </select>
        </label>
        <label><span>菜单名称</span><input data-testid="menu-name" v-model="form.menuName" /></label>
        <label>
            <span>菜单类型</span>
            <select data-testid="menu-type" v-model="form.menuType">
            <option value="directory">目录</option>
            <option value="menu">菜单</option>
            <option value="button">按钮</option>
          </select>
        </label>
        <label><span>路由地址</span><input data-testid="menu-route-path" v-model="form.routePath" /></label>
        <label><span>组件路径</span><input data-testid="menu-component-path" v-model="form.componentPath" /></label>
        <label><span>权限标识</span><input data-testid="menu-perm-key" v-model="form.permKey" /></label>
        <label><span>图标</span><input v-model="form.icon" /></label>
        <label>
          <span>显示</span>
          <select v-model="form.visible">
            <option :value="1">显示</option>
            <option :value="0">隐藏</option>
          </select>
        </label>
        <label>
          <span>状态</span>
          <select v-model="form.status">
            <option :value="1">启用</option>
            <option :value="0">停用</option>
          </select>
        </label>
        <label><span>排序</span><input v-model="form.sortNo" type="number" /></label>
      </div>
      <footer class="admin-page__editor-actions">
        <button data-testid="save-menu" type="button" class="admin-menu-list__button" :disabled="saving" @click="submit">
          {{ saving ? '保存中...' : '保存菜单' }}
        </button>
      </footer>
    </AdminDialog>
  </main>
</template>

<style scoped>
.admin-menu-list { max-width: 1280px; }
.admin-menu-list__hero,
.admin-menu-list__filters,
.admin-menu-list__panel,
.admin-menu-list__editor {
  background: #fff;
  border-radius: 4px;
  padding: 16px 20px;
  box-shadow: none;
  border: 1px solid #ebeef5;
}
.admin-menu-list__hero { min-height: 96px; }
.admin-menu-list__eyebrow { margin: 0; letter-spacing: .16em; text-transform: uppercase; color: #2563eb; font-size: .82rem; }
.admin-menu-list__button,.admin-menu-list__panel button { border-radius: 4px; padding: 8px 14px; font-weight: 600; background: #fff; }
.admin-menu-list__panel-header { display: flex; justify-content: space-between; align-items: center; }
.admin-menu-list__tip,.admin-menu-list__error { margin: 0; }
.admin-menu-list__error { color: #dc2626; }
.admin-menu-list__tree-body { display: grid; gap: 10px; }
.admin-menu-list__tree-body { display: grid; gap: 8px; }
@media (max-width: 960px) {
  .admin-menu-list__hero,
  .admin-menu-list__panel-header {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
