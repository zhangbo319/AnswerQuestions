<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { getAdminMenuDetail, listAdminMenus, saveAdminMenu } from '../api/adminMenu'
import type { AdminMenuDetail, AdminMenuListItem, AdminMenuSavePayload } from '../types/adminMenu'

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

const flatMenus = computed(() => flattenMenus(menus.value))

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

function flattenMenus(items: AdminMenuListItem[], depth = 0): Array<AdminMenuListItem & { depth: number }> {
  return items.flatMap((item) => [
    { ...item, depth },
    ...flattenMenus(item.children || [], depth + 1),
  ])
}

function menuPadding(depth: number) {
  return `${depth * 1.25}rem`
}

onMounted(loadMenus)
</script>

<template>
  <main class="admin-menu-list">
    <section class="admin-menu-list__hero">
      <div>
        <p class="admin-menu-list__eyebrow">Admin Menus</p>
        <h1>菜单管理</h1>
        <p class="admin-menu-list__intro">维护后台目录、页面菜单与按钮权限标识。</p>
      </div>
      <button data-testid="create-menu" type="button" class="admin-menu-list__button" @click="openCreate">新建菜单</button>
    </section>

    <section class="admin-menu-list__filters">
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
          <option value="directory">directory</option>
          <option value="menu">menu</option>
          <option value="button">button</option>
        </select>
      </label>
      <button type="button" class="admin-menu-list__button" @click="loadMenus">刷新</button>
    </section>

    <section class="admin-menu-list__panel">
      <header class="admin-menu-list__panel-header"><h2>菜单树</h2><span>{{ menus.length }} 个根节点</span></header>
      <p v-if="loading" class="admin-menu-list__tip">正在加载菜单树...</p>
      <p v-if="errorMessage" class="admin-menu-list__error">{{ errorMessage }}</p>
      <div v-if="menus.length" class="admin-menu-list__tree">
        <article
          v-for="item in flatMenus"
          :key="item.id"
          class="admin-menu-list__tree-line"
          :style="{ paddingLeft: menuPadding(item.depth) }"
        >
          <strong>{{ item.menuName }}</strong>
          <span>{{ item.menuType }} / {{ item.permKey || '-' }}</span>
          <button type="button" @click="openEdit(item.id)">编辑</button>
        </article>
      </div>
      <p v-else-if="!loading" class="admin-menu-list__tip">当前没有匹配的菜单记录。</p>
    </section>

    <section v-if="drawerVisible" class="admin-menu-list__editor">
      <header class="admin-menu-list__panel-header">
        <h2>{{ form.id ? `编辑菜单 #${form.id}` : '新建菜单' }}</h2>
        <button type="button" @click="drawerVisible = false">关闭</button>
      </header>
      <div class="admin-menu-list__form">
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
            <option value="directory">directory</option>
            <option value="menu">menu</option>
            <option value="button">button</option>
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
      <footer class="admin-menu-list__editor-actions">
        <button data-testid="save-menu" type="button" class="admin-menu-list__button" :disabled="saving" @click="submit">
          {{ saving ? '保存中...' : '保存菜单' }}
        </button>
      </footer>
    </section>
  </main>
</template>

<style scoped>
.admin-menu-list { max-width: 72rem; margin: 0 auto; padding: 1.25rem 1rem 2rem; display: grid; gap: 1rem; }
.admin-menu-list__hero,.admin-menu-list__filters,.admin-menu-list__panel,.admin-menu-list__editor { background: rgba(255,255,255,.92); border-radius: 1.5rem; padding: 1.25rem; box-shadow: 0 20px 50px rgba(15,23,42,.08); }
.admin-menu-list__hero,.admin-menu-list__panel-header { display: flex; justify-content: space-between; gap: 1rem; align-items: center; }
.admin-menu-list__filters,.admin-menu-list__form { display: grid; grid-template-columns: repeat(4,minmax(0,1fr)); gap: .8rem; }
.admin-menu-list__eyebrow { margin: 0; letter-spacing: .16em; text-transform: uppercase; color: #2563eb; font-size: .82rem; }
.admin-menu-list__intro,.admin-menu-list__error,.admin-menu-list__tip { margin: .35rem 0 0; color: #64748b; }
.admin-menu-list__error { color: #dc2626; }
.admin-menu-list__button,.admin-menu-list__panel-header button,.admin-menu-list__tree-line button { border: 0; border-radius: 999px; padding: .85rem 1rem; font-weight: 700; background: rgba(241,245,249,.96); }
.admin-menu-list__form label,.admin-menu-list__filters label { display: grid; gap: .45rem; }
.admin-menu-list__form input,.admin-menu-list__form select,.admin-menu-list__filters input,.admin-menu-list__filters select { border: 1px solid rgba(148,163,184,.28); border-radius: 1rem; padding: .85rem .95rem; }
.admin-menu-list__tree { display: grid; gap: .75rem; }
.admin-menu-list__tree-line { display: flex; gap: .75rem; align-items: center; justify-content: space-between; padding: .9rem 1rem; border-radius: 1rem; background: rgba(248,250,252,.96); }
.admin-menu-list__tree-line span { color: #64748b; flex: 1; }
.admin-menu-list__editor-actions { margin-top: 1rem; display: flex; justify-content: flex-end; }
@media (max-width: 768px) { .admin-menu-list__hero,.admin-menu-list__panel-header,.admin-menu-list__filters,.admin-menu-list__form,.admin-menu-list__tree-line { grid-template-columns: 1fr; display: grid; } }
</style>
