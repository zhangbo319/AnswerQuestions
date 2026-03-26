<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { getAdminUserDetail, listAdminUsers, saveAdminUser } from '../api/adminUser'
import { listAdminRoles } from '../api/adminRole'
import type { AdminRoleOption, AdminUserListItem, AdminUserSavePayload } from '../types/adminUser'
import AdminDialog from '../components/AdminDialog.vue'
import AdminPagination from '../components/AdminPagination.vue'
import AdminAsideCard from '../components/AdminAsideCard.vue'
import AdminEmptyState from '../components/AdminEmptyState.vue'

const loading = ref(false)
const saving = ref(false)
const errorMessage = ref('')
const total = ref(0)
const users = ref<AdminUserListItem[]>([])
const drawerVisible = ref(false)
const roleOptions = ref<AdminRoleOption[]>([])

const query = reactive({
  keyword: '',
  status: '',
  pageNo: 1,
  pageSize: 20,
})

const form = reactive<AdminUserSavePayload>({
  id: null,
  username: '',
  nickname: '',
  password: '',
  status: 1,
  superAdmin: 0,
  roleIds: [],
})

const editingTitle = computed(() => (form.id ? `编辑用户 #${form.id}` : '新建用户'))

function resetForm() {
  form.id = null
  form.username = ''
  form.nickname = ''
  form.password = ''
  form.status = 1
  form.superAdmin = 0
  form.roleIds = []
}

async function loadRoleOptions() {
  const data = await listAdminRoles({ status: 1, pageNo: 1, pageSize: 100 })
  roleOptions.value = data.records.map((item) => ({ id: item.id, roleName: item.roleName, roleKey: item.roleKey }))
}

async function loadUsers() {
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await listAdminUsers({
      keyword: query.keyword.trim() || undefined,
      status: query.status ? Number(query.status) : undefined,
      pageNo: query.pageNo,
      pageSize: query.pageSize,
    })
    users.value = data.records
    total.value = data.total
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载用户列表失败'
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  query.pageNo = 1
  loadUsers()
}

function updatePageNo(pageNo: number) {
  query.pageNo = pageNo
  loadUsers()
}

function updatePageSize(pageSize: number) {
  query.pageSize = pageSize
  query.pageNo = 1
  loadUsers()
}

async function openCreate() {
  resetForm()
  if (!roleOptions.value.length) await loadRoleOptions()
  drawerVisible.value = true
}

async function openEdit(userId: number) {
  errorMessage.value = ''
  try {
    if (!roleOptions.value.length) await loadRoleOptions()
    const detail = await getAdminUserDetail(userId)
    form.id = detail.id
    form.username = detail.username
    form.nickname = detail.nickname
    form.password = ''
    form.status = detail.status
    form.superAdmin = detail.superAdmin
    form.roleIds = [...detail.roleIds]
    roleOptions.value = detail.roleOptions.length ? detail.roleOptions : roleOptions.value
    drawerVisible.value = true
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载用户详情失败'
  }
}

function updateRoleIds(values: string[]) {
  form.roleIds = values.map((value) => Number(value))
}

async function submit() {
  saving.value = true
  errorMessage.value = ''
  try {
    await saveAdminUser({ ...form, password: form.password || undefined, roleIds: [...form.roleIds] })
    drawerVisible.value = false
    await loadUsers()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '保存用户失败'
  } finally {
    saving.value = false
  }
}

onMounted(loadUsers)
</script>

<template>
  <main class="admin-user-list admin-page">
    <section class="admin-user-list__hero admin-page__hero">
      <div>
        <p class="admin-user-list__eyebrow admin-page__eyebrow">系统用户管理</p>
        <h1>用户管理</h1>
        <p class="admin-user-list__intro admin-page__intro">维护后台账号、启停状态和角色分配。</p>
      </div>
      <div class="admin-page__hero-actions">
        <button data-testid="create-user" type="button" class="admin-user-list__button" @click="openCreate">新建用户</button>
      </div>
    </section>

    <section class="admin-user-list__filters">
      <div class="admin-page__filters-grid">
        <label><span>关键字</span><input v-model="query.keyword" placeholder="用户名/昵称" /></label>
        <label>
          <span>状态</span>
          <select v-model="query.status">
            <option value="">全部</option>
            <option value="1">启用</option>
            <option value="0">停用</option>
          </select>
        </label>
        <button type="button" class="admin-user-list__button" @click="handleQuery">查询</button>
      </div>
    </section>

    <section class="admin-page__metrics">
      <div class="admin-page__metric"><span>当前用户总数</span><strong>{{ total }}</strong></div>
      <div class="admin-page__metric"><span>当前页启用用户</span><strong>{{ users.filter((item) => item.status === 1).length }}</strong></div>
      <div class="admin-page__metric"><span>当前页超级管理员</span><strong>{{ users.filter((item) => item.superAdmin === 1).length }}</strong></div>
    </section>

    <section class="admin-page__split">
      <section class="admin-user-list__panel">
        <header class="admin-user-list__panel-header">
          <h2>用户列表</h2>
          <span class="admin-page__panel-note">共 {{ total }} 条</span>
        </header>
        <p v-if="loading" class="admin-user-list__tip">正在加载用户列表...</p>
        <p v-if="errorMessage" class="admin-user-list__error">{{ errorMessage }}</p>
        <div v-if="users.length" class="admin-user-list__table">
          <div class="admin-page__table-head">
            <span>昵称 / 用户名 / 状态 / 超管 / 角色</span>
            <span>右侧直接编辑当前用户</span>
          </div>
          <article v-for="item in users" :key="item.id" class="admin-user-list__row admin-page__list-row">
            <div class="admin-page__list-main">
              <strong>{{ item.nickname }}</strong>
              <p>{{ item.username }}</p>
            </div>
            <div><span>状态</span><strong class="admin-page__tag">{{ item.status === 1 ? '启用' : '停用' }}</strong></div>
            <div><span>超管</span><strong>{{ item.superAdmin === 1 ? '是' : '否' }}</strong></div>
            <div><span>角色</span><strong>{{ item.roleNames.join(' / ') || '-' }}</strong></div>
            <div class="admin-page__list-actions"><button type="button" @click="openEdit(item.id)">编辑</button></div>
          </article>
          <AdminPagination
            :total="total"
            :page-no="query.pageNo"
            :page-size="query.pageSize"
            :current-size="users.length"
            @update:page-no="updatePageNo"
            @update:page-size="updatePageSize"
          />
        </div>
        <AdminEmptyState v-else-if="!loading" text="当前没有匹配的用户记录。" />
      </section>

      <aside class="admin-page__side-stack">
        <AdminAsideCard
          title="使用说明"
          :items="[
            '超级管理员拥有全量菜单与按钮权限，建议仅保留少量核心账号。',
            '普通用户通过角色继承菜单和按钮权限，不建议直接赋予过多角色。',
            '停用用户会失去后台登录能力，但原有操作日志仍会保留。',
          ]"
        />
      </aside>
    </section>

    <AdminDialog v-if="drawerVisible" :title="editingTitle" width="760px" @close="drawerVisible = false">
      <div class="admin-page__editor-form">
        <label><span>用户名</span><input data-testid="user-username" v-model="form.username" /></label>
        <label><span>昵称</span><input data-testid="user-nickname" v-model="form.nickname" /></label>
        <label><span>密码</span><input data-testid="user-password" v-model="form.password" type="password" placeholder="编辑时可留空" /></label>
        <label>
          <span>状态</span>
          <select v-model="form.status">
            <option :value="1">启用</option>
            <option :value="0">停用</option>
          </select>
        </label>
        <label>
          <span>超级管理员</span>
          <select v-model="form.superAdmin">
            <option :value="0">否</option>
            <option :value="1">是</option>
          </select>
        </label>
        <label class="admin-page__editor-form--full">
          <span>角色</span>
          <select multiple :value="form.roleIds.map(String)" @change="updateRoleIds(Array.from(($event.target as HTMLSelectElement).selectedOptions).map((option) => option.value))">
            <option v-for="role in roleOptions" :key="role.id" :value="String(role.id)">
              {{ role.roleName }} / {{ role.roleKey }}
            </option>
          </select>
        </label>
      </div>
      <footer class="admin-page__editor-actions">
        <button data-testid="save-user" type="button" class="admin-user-list__button" :disabled="saving" @click="submit">
          {{ saving ? '保存中...' : '保存用户' }}
        </button>
      </footer>
    </AdminDialog>
  </main>
</template>

<style scoped>
.admin-user-list { max-width: 1280px; }
.admin-user-list__hero,
.admin-user-list__filters,
.admin-user-list__panel,
.admin-user-list__editor {
  background: #fff;
  border-radius: 4px;
  padding: 16px 20px;
  box-shadow: none;
  border: 1px solid #ebeef5;
}
.admin-user-list__hero { min-height: 96px; }
.admin-user-list__eyebrow { margin: 0; letter-spacing: .16em; text-transform: uppercase; color: #2563eb; font-size: .82rem; }
.admin-user-list__button,.admin-user-list__panel button { border-radius: 4px; padding: 8px 14px; font-weight: 600; background: #fff; }
.admin-user-list__panel-header { display: flex; justify-content: space-between; align-items: center; }
.admin-user-list__row { grid-template-columns: 2fr repeat(3, 1fr) auto; }
.admin-user-list__tip,.admin-user-list__error { margin: 0; }
.admin-user-list__error { color: #dc2626; }
@media (max-width: 960px) {
  .admin-user-list__hero,
  .admin-user-list__row,
  .admin-user-list__panel-header {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
