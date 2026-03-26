<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { listAdminCategories, saveAdminCategory } from '../api/adminCategory'
import type { CategoryListItem } from '../types/adminCategory'
import { hasAdminPerm } from '../utils/adminAuth'
import AdminDialog from '../components/AdminDialog.vue'
import AdminPagination from '../components/AdminPagination.vue'
import AdminAsideCard from '../components/AdminAsideCard.vue'
import AdminEmptyState from '../components/AdminEmptyState.vue'

const loading = ref(false)
const saving = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const total = ref(0)
const records = ref<CategoryListItem[]>([])
const query = reactive({
  keyword: '',
  status: '',
  pageNo: 1,
  pageSize: 20,
})
const form = reactive({
  id: null as number | null,
  code: '',
  name: '',
  sortNo: '1',
  status: '1',
  remark: '',
})
const dialogVisible = ref(false)

const canEditCategory = () => hasAdminPerm('category:edit')

function resetForm() {
  form.id = null
  form.code = ''
  form.name = ''
  form.sortNo = '1'
  form.status = '1'
  form.remark = ''
}

function fillForm(item: CategoryListItem) {
  form.id = item.id
  form.code = item.code
  form.name = item.name
  form.sortNo = String(item.sortNo)
  form.status = String(item.status)
  form.remark = item.remark || ''
  dialogVisible.value = true
}

async function loadCategories() {
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await listAdminCategories({
      keyword: query.keyword.trim() || undefined,
      status: query.status ? Number(query.status) : undefined,
      pageNo: query.pageNo,
      pageSize: query.pageSize,
    })
    total.value = data.total
    records.value = data.records
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载分类字典失败'
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  query.pageNo = 1
  loadCategories()
}

function updatePageNo(pageNo: number) {
  query.pageNo = pageNo
  loadCategories()
}

function updatePageSize(pageSize: number) {
  query.pageSize = pageSize
  query.pageNo = 1
  loadCategories()
}

async function submit() {
  saving.value = true
  errorMessage.value = ''
  successMessage.value = ''
  try {
    const categoryId = await saveAdminCategory({
      id: form.id,
      code: form.code.trim(),
      name: form.name.trim(),
      sortNo: Number(form.sortNo),
      status: Number(form.status),
      remark: form.remark.trim(),
    })
    successMessage.value = `分类已保存 #${categoryId}`
    resetForm()
    dialogVisible.value = false
    await loadCategories()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '保存分类失败'
  } finally {
    saving.value = false
  }
}

onMounted(loadCategories)

function openCreateDialog() {
  resetForm()
  dialogVisible.value = true
}
</script>

<template>
  <main class="admin-category-list admin-page">
    <section class="admin-category-list__hero admin-page__hero">
      <div>
        <p class="admin-category-list__eyebrow admin-page__eyebrow">分类字典配置</p>
        <h1>分类字典</h1>
        <p class="admin-category-list__intro admin-page__intro">维护题库、试卷和导入流程所依赖的分类字典。</p>
      </div>
      <div class="admin-page__hero-actions">
        <router-link class="admin-category-list__link" :to="{ name: 'admin-question-bank-list' }">返回题库列表</router-link>
      </div>
    </section>

    <section class="admin-category-list__filters">
      <div class="admin-page__filters-grid">
        <label><span>关键字</span><input v-model="query.keyword" placeholder="请输入分类编码或名称" /></label>
        <label>
          <span>状态</span>
          <select v-model="query.status">
            <option value="">全部</option>
            <option value="1">启用</option>
            <option value="0">停用</option>
          </select>
        </label>
        <button type="button" class="admin-category-list__button" @click="handleQuery">查询</button>
      </div>
    </section>

    <section class="admin-page__metrics">
      <div class="admin-page__metric"><span>当前分类总数</span><strong>{{ total }}</strong></div>
      <div class="admin-page__metric"><span>当前页启用分类</span><strong>{{ records.filter((item) => item.status === 1).length }}</strong></div>
      <div class="admin-page__metric"><span>当前编辑状态</span><strong>{{ form.id ? '编辑中' : '新建中' }}</strong></div>
    </section>

    <section class="admin-page__split">
      <section class="admin-category-list__panel">
        <header class="admin-category-list__panel-header">
          <h2>分类列表</h2>
          <div class="admin-page__panel-actions">
            <span class="admin-page__panel-note">共 {{ total }} 条</span>
            <button v-if="canEditCategory()" data-testid="create-category" type="button" class="admin-category-list__button" @click="openCreateDialog">新建分类</button>
          </div>
        </header>
        <p v-if="loading" class="admin-category-list__tip">正在加载分类字典...</p>
        <p v-if="errorMessage" class="admin-category-list__error">{{ errorMessage }}</p>
        <div v-if="records.length" class="admin-category-list__table">
          <div class="admin-page__table-head">
            <span>分类名称 / 编码 / 状态 / 排序 / 备注</span>
            <span>右侧直接编辑当前分类</span>
          </div>
          <article v-for="item in records" :key="item.id" class="admin-category-list__row admin-page__list-row">
            <div class="admin-page__list-main">
              <strong>{{ item.name }}</strong>
              <p>{{ item.code }}</p>
            </div>
            <div><span>状态</span><strong class="admin-page__tag">{{ item.status === 1 ? '启用' : '停用' }}</strong></div>
            <div><span>顺序</span><strong>{{ item.sortNo }}</strong></div>
            <div><span>备注</span><strong>{{ item.remark || '-' }}</strong></div>
            <div class="admin-page__list-actions">
              <button v-if="canEditCategory()" :data-testid="`edit-category-${item.id}`" type="button" @click="fillForm(item)">编辑</button>
            </div>
          </article>
          <AdminPagination
            :total="total"
            :page-no="query.pageNo"
            :page-size="query.pageSize"
            :current-size="records.length"
            @update:page-no="updatePageNo"
            @update:page-size="updatePageSize"
          />
        </div>
        <AdminEmptyState v-else-if="!loading" text="当前没有匹配的分类记录。" />
      </section>

      <aside class="admin-page__side-stack">
        <AdminAsideCard
          title="维护建议"
          :items="[
            '分类编码建议与题库、试卷导入模板保持一致，避免多套口径。',
            '启用状态会直接影响前台下拉与后台筛选项是否可见。',
            '排序值越小越靠前，建议按业务域预留间隔维护。',
          ]"
        />
      </aside>

      <AdminDialog v-if="dialogVisible" :title="form.id ? '编辑分类' : '新建分类'" width="720px" @close="dialogVisible = false">
          <div class="admin-page__editor-form">
          <label><span>编码</span><input data-testid="category-code" v-model="form.code" :readonly="!canEditCategory()" /></label>
          <label><span>名称</span><input data-testid="category-name" v-model="form.name" :readonly="!canEditCategory()" /></label>
          <label><span>排序</span><input data-testid="category-sort-no" v-model="form.sortNo" type="number" :readonly="!canEditCategory()" /></label>
          <label>
            <span>状态</span>
            <select data-testid="category-status" v-model="form.status" :disabled="!canEditCategory()">
              <option value="1">启用</option>
              <option value="0">停用</option>
            </select>
          </label>
          <label class="admin-page__editor-form--full">
            <span>备注</span>
            <textarea data-testid="category-remark" v-model="form.remark" rows="3" :readonly="!canEditCategory()" />
          </label>
        </div>
          <div class="admin-page__editor-actions">
            <button
              v-if="canEditCategory()"
              data-testid="save-category"
              type="button"
              class="admin-category-list__button"
              :disabled="saving"
              @click="submit"
            >
              {{ saving ? '保存中...' : '保存分类' }}
            </button>
          </div>
          <p v-if="successMessage" class="admin-category-list__success">{{ successMessage }}</p>
      </AdminDialog>
    </section>
  </main>
</template>

<style scoped>
.admin-category-list { max-width: 1280px; }
.admin-category-list__hero,
.admin-category-list__filters,
.admin-category-list__panel {
  background: #fff;
  border-radius: 4px;
  padding: 16px 20px;
  box-shadow: none;
  border: 1px solid #ebeef5;
}
.admin-category-list__hero { min-height: 96px; }
.admin-category-list__eyebrow { margin: 0; letter-spacing: .16em; text-transform: uppercase; color: #2563eb; font-size: .82rem; }
.admin-category-list__button,.admin-category-list__link,.admin-category-list__panel button { border-radius: 4px; padding: 8px 14px; font-weight: 600; background: #fff; }
.admin-category-list__panel-header { display: flex; justify-content: space-between; align-items: center; }
.admin-category-list__row { grid-template-columns: 1.5fr repeat(3, 1fr) auto; }
.admin-category-list__success { color: #67c23a; }
.admin-category-list__error { color: #dc2626; }
@media (max-width: 960px) {
  .admin-category-list__hero,
  .admin-category-list__row,
  .admin-category-list__panel-header {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
