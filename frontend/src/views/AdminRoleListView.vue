<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { listAdminMenus } from '../api/adminMenu'
import { getAdminRoleDetail, listAdminRoles, saveAdminRole } from '../api/adminRole'
import type { AdminMenuOption, AdminRoleListItem, AdminRoleSavePayload } from '../types/adminRole'

const loading = ref(false)
const saving = ref(false)
const errorMessage = ref('')
const total = ref(0)
const roles = ref<AdminRoleListItem[]>([])
const menuOptions = ref<AdminMenuOption[]>([])
const drawerVisible = ref(false)

const query = reactive({
  keyword: '',
  status: '',
})

const form = reactive<AdminRoleSavePayload>({
  id: null,
  roleName: '',
  roleKey: '',
  status: 1,
  menuIds: [],
})

function resetForm() {
  form.id = null
  form.roleName = ''
  form.roleKey = ''
  form.status = 1
  form.menuIds = []
}

async function loadMenuOptions() {
  const menus = await listAdminMenus({
    status: 1,
    menuType: undefined,
    keyword: undefined,
  })
  menuOptions.value = flattenMenuOptions(menus)
}

function flattenMenuOptions(items: { id: number; parentId: number; menuName: string; menuType: string; children: typeof items }[]): AdminMenuOption[] {
  return items.flatMap((item) => [
    { id: item.id, parentId: item.parentId, menuName: item.menuName, menuType: item.menuType },
    ...flattenMenuOptions(item.children || []),
  ])
}

async function loadRoles() {
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await listAdminRoles({
      keyword: query.keyword.trim() || undefined,
      status: query.status ? Number(query.status) : undefined,
      pageNo: 1,
      pageSize: 20,
    })
    roles.value = data.records
    total.value = data.total
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载角色列表失败'
  } finally {
    loading.value = false
  }
}

async function openCreate() {
  resetForm()
  if (!menuOptions.value.length) {
    await loadMenuOptions()
  }
  drawerVisible.value = true
}

async function openEdit(roleId: number) {
  errorMessage.value = ''
  try {
    if (!menuOptions.value.length) {
      await loadMenuOptions()
    }
    const detail = await getAdminRoleDetail(roleId)
    form.id = detail.id
    form.roleName = detail.roleName
    form.roleKey = detail.roleKey
    form.status = detail.status
    form.menuIds = [...detail.menuIds]
    menuOptions.value = detail.menuOptions.length ? detail.menuOptions : menuOptions.value
    drawerVisible.value = true
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载角色详情失败'
  }
}

function updateMenuIds(values: string[]) {
  form.menuIds = values.map((value) => Number(value))
}

async function submit() {
  saving.value = true
  errorMessage.value = ''
  try {
    await saveAdminRole({ ...form, menuIds: [...form.menuIds] })
    drawerVisible.value = false
    await loadRoles()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '保存角色失败'
  } finally {
    saving.value = false
  }
}

onMounted(loadRoles)
</script>

<template>
  <main class="admin-role-list">
    <section class="admin-role-list__hero">
      <div>
        <p class="admin-role-list__eyebrow">Admin Roles</p>
        <h1>角色管理</h1>
        <p class="admin-role-list__intro">维护角色标识、菜单授权和启停状态。</p>
      </div>
      <button data-testid="create-role" type="button" class="admin-role-list__button" @click="openCreate">新建角色</button>
    </section>

    <section class="admin-role-list__filters">
      <label><span>关键字</span><input v-model="query.keyword" placeholder="角色名/标识" /></label>
      <label>
        <span>状态</span>
        <select v-model="query.status">
          <option value="">全部</option>
          <option value="1">启用</option>
          <option value="0">停用</option>
        </select>
      </label>
      <button type="button" class="admin-role-list__button" @click="loadRoles">刷新</button>
    </section>

    <section class="admin-role-list__panel">
      <header class="admin-role-list__panel-header"><h2>角色列表</h2><span>共 {{ total }} 条</span></header>
      <p v-if="loading" class="admin-role-list__tip">正在加载角色列表...</p>
      <p v-if="errorMessage" class="admin-role-list__error">{{ errorMessage }}</p>
      <div v-if="roles.length" class="admin-role-list__table">
        <article v-for="item in roles" :key="item.id" class="admin-role-list__row">
          <div class="admin-role-list__main"><strong>{{ item.roleName }}</strong><p>{{ item.roleKey }}</p></div>
          <div><span>状态</span><strong>{{ item.status === 1 ? '启用' : '停用' }}</strong></div>
          <div><span>菜单数</span><strong>{{ item.menuCount }}</strong></div>
          <div class="admin-role-list__actions"><button type="button" @click="openEdit(item.id)">编辑</button></div>
        </article>
      </div>
      <p v-else-if="!loading" class="admin-role-list__tip">当前没有匹配的角色记录。</p>
    </section>

    <section v-if="drawerVisible" class="admin-role-list__editor">
      <header class="admin-role-list__panel-header">
        <h2>{{ form.id ? `编辑角色 #${form.id}` : '新建角色' }}</h2>
        <button type="button" @click="drawerVisible = false">关闭</button>
      </header>
      <div class="admin-role-list__form">
        <label><span>角色名称</span><input data-testid="role-name" v-model="form.roleName" /></label>
        <label><span>角色标识</span><input data-testid="role-key" v-model="form.roleKey" /></label>
        <label>
          <span>状态</span>
          <select v-model="form.status">
            <option :value="1">启用</option>
            <option :value="0">停用</option>
          </select>
        </label>
        <label class="admin-role-list__full">
          <span>菜单权限</span>
          <select multiple :value="form.menuIds.map(String)" @change="updateMenuIds(Array.from(($event.target as HTMLSelectElement).selectedOptions).map((option) => option.value))">
            <option v-for="menu in menuOptions" :key="menu.id" :value="String(menu.id)">
              {{ menu.menuName }} / {{ menu.menuType }}
            </option>
          </select>
        </label>
      </div>
      <footer class="admin-role-list__editor-actions">
        <button data-testid="save-role" type="button" class="admin-role-list__button" :disabled="saving" @click="submit">
          {{ saving ? '保存中...' : '保存角色' }}
        </button>
      </footer>
    </section>
  </main>
</template>

<style scoped>
.admin-role-list { max-width: 72rem; margin: 0 auto; padding: 1.25rem 1rem 2rem; display: grid; gap: 1rem; }
.admin-role-list__hero,.admin-role-list__filters,.admin-role-list__panel,.admin-role-list__editor { background: rgba(255,255,255,.92); border-radius: 1.5rem; padding: 1.25rem; box-shadow: 0 20px 50px rgba(15,23,42,.08); }
.admin-role-list__hero,.admin-role-list__panel-header,.admin-role-list__row { display: flex; justify-content: space-between; gap: 1rem; align-items: center; }
.admin-role-list__filters,.admin-role-list__form { display: grid; grid-template-columns: repeat(3,minmax(0,1fr)); gap: .8rem; }
.admin-role-list__full { grid-column: 1 / -1; }
.admin-role-list__table { display: grid; gap: .75rem; }
.admin-role-list__row { padding: 1rem; border-radius: 1rem; background: rgba(248,250,252,.96); }
.admin-role-list__main p,.admin-role-list__tip { margin: 0; color: #64748b; }
.admin-role-list__eyebrow { margin: 0; letter-spacing: .16em; text-transform: uppercase; color: #2563eb; font-size: .82rem; }
.admin-role-list__intro,.admin-role-list__error { margin: .35rem 0 0; }
.admin-role-list__error { color: #dc2626; }
.admin-role-list__button,.admin-role-list__actions button,.admin-role-list__panel-header button { border: 0; border-radius: 999px; padding: .85rem 1rem; font-weight: 700; background: rgba(241,245,249,.96); }
.admin-role-list__form label,.admin-role-list__filters label { display: grid; gap: .45rem; }
.admin-role-list__form input,.admin-role-list__form select,.admin-role-list__filters input,.admin-role-list__filters select { border: 1px solid rgba(148,163,184,.28); border-radius: 1rem; padding: .85rem .95rem; }
.admin-role-list__editor-actions { margin-top: 1rem; display: flex; justify-content: flex-end; }
@media (max-width: 768px) { .admin-role-list__hero,.admin-role-list__panel-header,.admin-role-list__row,.admin-role-list__filters,.admin-role-list__form { grid-template-columns: 1fr; display: grid; } }
</style>
