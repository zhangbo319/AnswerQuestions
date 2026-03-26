<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { listAdminMenus } from '../api/adminMenu'
import { getAdminRoleDetail, listAdminRoles, saveAdminRole } from '../api/adminRole'
import type { AdminMenuOption, AdminRoleListItem, AdminRoleSavePayload } from '../types/adminRole'
import AdminDialog from '../components/AdminDialog.vue'
import AdminPagination from '../components/AdminPagination.vue'
import AdminAsideCard from '../components/AdminAsideCard.vue'
import AdminEmptyState from '../components/AdminEmptyState.vue'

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
  pageNo: 1,
  pageSize: 20,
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
  const menus = await listAdminMenus({ status: 1, menuType: undefined, keyword: undefined })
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
      pageNo: query.pageNo,
      pageSize: query.pageSize,
    })
    roles.value = data.records
    total.value = data.total
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载角色列表失败'
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  query.pageNo = 1
  loadRoles()
}

function updatePageNo(pageNo: number) {
  query.pageNo = pageNo
  loadRoles()
}

function updatePageSize(pageSize: number) {
  query.pageSize = pageSize
  query.pageNo = 1
  loadRoles()
}

async function openCreate() {
  resetForm()
  if (!menuOptions.value.length) await loadMenuOptions()
  drawerVisible.value = true
}

async function openEdit(roleId: number) {
  errorMessage.value = ''
  try {
    if (!menuOptions.value.length) await loadMenuOptions()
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
  <main class="admin-role-list admin-page">
    <section class="admin-role-list__hero admin-page__hero">
      <div>
        <p class="admin-role-list__eyebrow admin-page__eyebrow">系统角色管理</p>
        <h1>角色管理</h1>
        <p class="admin-role-list__intro admin-page__intro">维护角色标识、菜单授权和启停状态。</p>
      </div>
      <div class="admin-page__hero-actions">
        <button data-testid="create-role" type="button" class="admin-role-list__button" @click="openCreate">新建角色</button>
      </div>
    </section>

    <section class="admin-role-list__filters">
      <div class="admin-page__filters-grid">
        <label><span>关键字</span><input v-model="query.keyword" placeholder="角色名/标识" /></label>
        <label>
          <span>状态</span>
          <select v-model="query.status">
            <option value="">全部</option>
            <option value="1">启用</option>
            <option value="0">停用</option>
          </select>
        </label>
        <button type="button" class="admin-role-list__button" @click="handleQuery">查询</button>
      </div>
    </section>

    <section class="admin-page__metrics">
      <div class="admin-page__metric"><span>当前角色总数</span><strong>{{ total }}</strong></div>
      <div class="admin-page__metric"><span>当前页启用角色</span><strong>{{ roles.filter((item) => item.status === 1).length }}</strong></div>
      <div class="admin-page__metric"><span>当前页菜单授权数</span><strong>{{ roles.reduce((sum, item) => sum + item.menuCount, 0) }}</strong></div>
    </section>

    <section class="admin-page__split">
      <section class="admin-role-list__panel">
        <header class="admin-role-list__panel-header">
          <h2>角色列表</h2>
          <span class="admin-page__panel-note">共 {{ total }} 条</span>
        </header>
        <p v-if="loading" class="admin-role-list__tip">正在加载角色列表...</p>
        <p v-if="errorMessage" class="admin-role-list__error">{{ errorMessage }}</p>
        <div v-if="roles.length" class="admin-role-list__table">
          <div class="admin-page__table-head">
            <span>角色名 / 标识 / 状态 / 菜单数</span>
            <span>右侧直接编辑角色与菜单授权</span>
          </div>
          <article v-for="item in roles" :key="item.id" class="admin-role-list__row admin-page__list-row">
            <div class="admin-page__list-main"><strong>{{ item.roleName }}</strong><p>{{ item.roleKey }}</p></div>
            <div><span>状态</span><strong class="admin-page__tag">{{ item.status === 1 ? '启用' : '停用' }}</strong></div>
            <div><span>菜单数</span><strong>{{ item.menuCount }}</strong></div>
            <div class="admin-page__list-actions"><button type="button" @click="openEdit(item.id)">编辑</button></div>
          </article>
          <AdminPagination
            :total="total"
            :page-no="query.pageNo"
            :page-size="query.pageSize"
            :current-size="roles.length"
            @update:page-no="updatePageNo"
            @update:page-size="updatePageSize"
          />
        </div>
        <AdminEmptyState v-else-if="!loading" text="当前没有匹配的角色记录。" />
      </section>

      <aside class="admin-page__side-stack">
        <AdminAsideCard
          title="授权建议"
          :items="[
            '角色标识建议保持唯一且可读，便于接口权限追踪。',
            '菜单权限优先按业务域拆分，再按按钮颗粒度补充授权。',
            '停用角色不会删除历史绑定关系，但对应菜单不会再展示给用户。',
          ]"
        />
      </aside>
    </section>

    <AdminDialog v-if="drawerVisible" :title="form.id ? `编辑角色 #${form.id}` : '新建角色'" width="760px" @close="drawerVisible = false">
      <div class="admin-page__editor-form">
        <label><span>角色名称</span><input data-testid="role-name" v-model="form.roleName" /></label>
        <label><span>角色标识</span><input data-testid="role-key" v-model="form.roleKey" /></label>
        <label>
          <span>状态</span>
          <select v-model="form.status">
            <option :value="1">启用</option>
            <option :value="0">停用</option>
          </select>
        </label>
        <label class="admin-page__editor-form--full">
          <span>菜单权限</span>
          <select multiple :value="form.menuIds.map(String)" @change="updateMenuIds(Array.from(($event.target as HTMLSelectElement).selectedOptions).map((option) => option.value))">
            <option v-for="menu in menuOptions" :key="menu.id" :value="String(menu.id)">
              {{ menu.menuName }} / {{ menu.menuType === 'directory' ? '目录' : menu.menuType === 'menu' ? '菜单' : '按钮' }}
            </option>
          </select>
        </label>
      </div>
      <footer class="admin-page__editor-actions">
        <button data-testid="save-role" type="button" class="admin-role-list__button" :disabled="saving" @click="submit">
          {{ saving ? '保存中...' : '保存角色' }}
        </button>
      </footer>
    </AdminDialog>
  </main>
</template>

<style scoped>
.admin-role-list { max-width: 1280px; }
.admin-role-list__hero,
.admin-role-list__filters,
.admin-role-list__panel,
.admin-role-list__editor {
  background: #fff;
  border-radius: 4px;
  padding: 16px 20px;
  box-shadow: none;
  border: 1px solid #ebeef5;
}
.admin-role-list__hero { min-height: 96px; }
.admin-role-list__eyebrow { margin: 0; letter-spacing: .16em; text-transform: uppercase; color: #2563eb; font-size: .82rem; }
.admin-role-list__button,.admin-role-list__panel button { border-radius: 4px; padding: 8px 14px; font-weight: 600; background: #fff; }
.admin-role-list__panel-header { display: flex; justify-content: space-between; align-items: center; }
.admin-role-list__row { grid-template-columns: 2fr repeat(2, 1fr) auto; }
.admin-role-list__tip,.admin-role-list__error { margin: 0; }
.admin-role-list__error { color: #dc2626; }
@media (max-width: 960px) {
  .admin-role-list__hero,
  .admin-role-list__row,
  .admin-role-list__panel-header {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
