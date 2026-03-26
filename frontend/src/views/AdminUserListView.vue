<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { getAdminUserDetail, listAdminUsers, saveAdminUser } from '../api/adminUser'
import { listAdminRoles } from '../api/adminRole'
import type { AdminRoleOption, AdminUserListItem, AdminUserSavePayload } from '../types/adminUser'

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
  const data = await listAdminRoles({
    status: 1,
    pageNo: 1,
    pageSize: 100,
  })
  roleOptions.value = data.records.map((item) => ({
    id: item.id,
    roleName: item.roleName,
    roleKey: item.roleKey,
  }))
}

async function loadUsers() {
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await listAdminUsers({
      keyword: query.keyword.trim() || undefined,
      status: query.status ? Number(query.status) : undefined,
      pageNo: 1,
      pageSize: 20,
    })
    users.value = data.records
    total.value = data.total
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载用户列表失败'
  } finally {
    loading.value = false
  }
}

async function openCreate() {
  resetForm()
  if (!roleOptions.value.length) {
    await loadRoleOptions()
  }
  drawerVisible.value = true
}

async function openEdit(userId: number) {
  errorMessage.value = ''
  try {
    if (!roleOptions.value.length) {
      await loadRoleOptions()
    }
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

async function submit() {
  saving.value = true
  errorMessage.value = ''
  try {
    await saveAdminUser({
      ...form,
      password: form.password || undefined,
      roleIds: [...form.roleIds],
    })
    drawerVisible.value = false
    await loadUsers()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '保存用户失败'
  } finally {
    saving.value = false
  }
}

function updateRoleIds(values: string[]) {
  form.roleIds = values.map((value) => Number(value))
}

onMounted(loadUsers)
</script>

<template>
  <main class="admin-user-list">
    <section class="admin-user-list__hero">
      <div>
        <p class="admin-user-list__eyebrow">Admin Users</p>
        <h1>用户管理</h1>
        <p class="admin-user-list__intro">维护后台账号、启停状态和角色分配。</p>
      </div>
      <button data-testid="create-user" type="button" class="admin-user-list__button" @click="openCreate">
        新建用户
      </button>
    </section>

    <section class="admin-user-list__filters">
      <label>
        <span>关键字</span>
        <input v-model="query.keyword" placeholder="用户名/昵称" />
      </label>
      <label>
        <span>状态</span>
        <select v-model="query.status">
          <option value="">全部</option>
          <option value="1">启用</option>
          <option value="0">停用</option>
        </select>
      </label>
      <button type="button" class="admin-user-list__button" @click="loadUsers">刷新</button>
    </section>

    <section class="admin-user-list__panel">
      <header class="admin-user-list__panel-header">
        <h2>用户列表</h2>
        <span>共 {{ total }} 条</span>
      </header>
      <p v-if="loading" class="admin-user-list__tip">正在加载用户列表...</p>
      <p v-if="errorMessage" class="admin-user-list__error">{{ errorMessage }}</p>
      <div v-if="users.length" class="admin-user-list__table">
        <article v-for="item in users" :key="item.id" class="admin-user-list__row">
          <div class="admin-user-list__main">
            <strong>{{ item.nickname }}</strong>
            <p>{{ item.username }}</p>
          </div>
          <div><span>状态</span><strong>{{ item.status === 1 ? '启用' : '停用' }}</strong></div>
          <div><span>超管</span><strong>{{ item.superAdmin === 1 ? '是' : '否' }}</strong></div>
          <div><span>角色</span><strong>{{ item.roleNames.join(' / ') || '-' }}</strong></div>
          <div class="admin-user-list__actions">
            <button type="button" @click="openEdit(item.id)">编辑</button>
          </div>
        </article>
      </div>
      <p v-else-if="!loading" class="admin-user-list__tip">当前没有匹配的用户记录。</p>
    </section>

    <section v-if="drawerVisible" class="admin-user-list__editor">
      <header class="admin-user-list__panel-header">
        <h2>{{ editingTitle }}</h2>
        <button type="button" @click="drawerVisible = false">关闭</button>
      </header>
      <div class="admin-user-list__form">
        <label>
          <span>用户名</span>
          <input data-testid="user-username" v-model="form.username" />
        </label>
        <label>
          <span>昵称</span>
          <input data-testid="user-nickname" v-model="form.nickname" />
        </label>
        <label>
          <span>密码</span>
          <input data-testid="user-password" v-model="form.password" type="password" placeholder="编辑时可留空" />
        </label>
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
        <label>
          <span>角色</span>
          <select multiple :value="form.roleIds.map(String)" @change="updateRoleIds(Array.from(($event.target as HTMLSelectElement).selectedOptions).map((option) => option.value))">
            <option v-for="role in roleOptions" :key="role.id" :value="String(role.id)">
              {{ role.roleName }} / {{ role.roleKey }}
            </option>
          </select>
        </label>
      </div>
      <footer class="admin-user-list__editor-actions">
        <button data-testid="save-user" type="button" class="admin-user-list__button" :disabled="saving" @click="submit">
          {{ saving ? '保存中...' : '保存用户' }}
        </button>
      </footer>
    </section>
  </main>
</template>

<style scoped>
.admin-user-list { max-width: 72rem; margin: 0 auto; padding: 1.25rem 1rem 2rem; display: grid; gap: 1rem; }
.admin-user-list__hero,.admin-user-list__filters,.admin-user-list__panel,.admin-user-list__editor { background: rgba(255,255,255,.92); border-radius: 1.5rem; padding: 1.25rem; box-shadow: 0 20px 50px rgba(15,23,42,.08); }
.admin-user-list__hero,.admin-user-list__panel-header,.admin-user-list__row { display: flex; justify-content: space-between; gap: 1rem; align-items: center; }
.admin-user-list__filters,.admin-user-list__form { display: grid; grid-template-columns: repeat(3,minmax(0,1fr)); gap: .8rem; }
.admin-user-list__table { display: grid; gap: .75rem; }
.admin-user-list__row { padding: 1rem; border-radius: 1rem; background: rgba(248,250,252,.96); }
.admin-user-list__main p,.admin-user-list__tip { margin: 0; color: #64748b; }
.admin-user-list__eyebrow { margin: 0; letter-spacing: .16em; text-transform: uppercase; color: #2563eb; font-size: .82rem; }
.admin-user-list__intro,.admin-user-list__error { margin: .35rem 0 0; }
.admin-user-list__error { color: #dc2626; }
.admin-user-list__button,.admin-user-list__actions button,.admin-user-list__panel-header button { border: 0; border-radius: 999px; padding: .85rem 1rem; font-weight: 700; background: rgba(241,245,249,.96); }
.admin-user-list__form label,.admin-user-list__filters label { display: grid; gap: .45rem; }
.admin-user-list__form input,.admin-user-list__form select,.admin-user-list__filters input,.admin-user-list__filters select { border: 1px solid rgba(148,163,184,.28); border-radius: 1rem; padding: .85rem .95rem; }
.admin-user-list__editor-actions { margin-top: 1rem; display: flex; justify-content: flex-end; }
@media (max-width: 768px) { .admin-user-list__hero,.admin-user-list__panel-header,.admin-user-list__row,.admin-user-list__filters,.admin-user-list__form { grid-template-columns: 1fr; display: grid; } }
</style>
