<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Close,
  ArrowDown,
  ArrowRight,
  Expand,
  Fold,
  DataAnalysis,
  Monitor,
  Calendar,
  Tickets,
  Document,
  Collection,
  Folder,
  Upload,
  Download,
  TrendCharts,
  EditPen,
  User,
  UserFilled,
  Menu,
} from '@element-plus/icons-vue'
import { authState, clearAdminAuth } from './utils/adminAuth'
import type { AdminMenuTree } from './types/adminAuth'

interface AdminNavLink {
  label: string
  path: string
  menuName: string
  icon: object
}

interface AdminMenuGroup {
  key: string
  label: string
  icon: object
  links: AdminNavLink[]
}

interface AdminVisitedTab {
  title: string
  path: string
  closable: boolean
}

const iconMap = {
  task: Monitor,
  session: Calendar,
  paper: Document,
  bank: Collection,
  category: Folder,
  sendCard: Tickets,
  import: Upload,
  export: Download,
  report: TrendCharts,
  review: EditPen,
  user: User,
  role: UserFilled,
  setting: UserFilled,
  menu: Menu,
  log: DataAnalysis,
  default: Document,
}

const route = useRoute()
const router = useRouter()
const activeGroupKey = ref('workbench')
const sidebarCollapsed = ref(false)
const refreshKey = ref(0)
const visitedTabs = ref<AdminVisitedTab[]>([])

const showAdminShell = computed(() => route.path.startsWith('/admin') && route.name !== 'admin-login')
const adminGroups = computed<AdminMenuGroup[]>(() => buildMenuGroups(authState.menus))
const currentPageTitle = computed(() => {
  const current = adminGroups.value.flatMap((group) => group.links).find((link) => route.path === link.path || route.path.startsWith(`${link.path}/`))
  return current?.label ?? '管理后台'
})
const currentGroupLabel = computed(() => {
  const currentGroup = adminGroups.value.find((group) => group.links.some((link) => route.path === link.path || route.path.startsWith(`${link.path}/`)))
  return currentGroup?.label ?? '工作台'
})

watch(
  adminGroups,
  (groups) => {
    if (!groups.length) {
      return
    }
    const matchedGroup = groups.find((group) => group.links.some((link) => route.path === link.path || route.path.startsWith(`${link.path}/`)))
    activeGroupKey.value = matchedGroup?.key ?? groups[0].key
  },
  { immediate: true },
)

watch(
  () => route.path,
  () => {
    if (!showAdminShell.value) return
    const path = route.path
    const title = currentPageTitle.value
    const exists = visitedTabs.value.find((item) => item.path === path)
    if (exists) {
      exists.title = title
      return
    }
    visitedTabs.value.push({
      title,
      path,
      closable: path !== '/admin/tasks',
    })
  },
  { immediate: true },
)

function flattenMenus(menus: AdminMenuTree[]): AdminNavLink[] {
  return menus.flatMap((menu) => {
    const current: AdminNavLink[] = menu.menuType === 'button' || !menu.routePath
      ? []
      : [{ label: menu.menuName, path: menu.routePath, menuName: menu.menuName, icon: resolveMenuIcon(menu.routePath) }]
    const children: AdminNavLink[] = Array.isArray(menu.children) ? flattenMenus(menu.children) : []
    return [...current, ...children]
  })
}

function resolveMenuIcon(path: string) {
  if (path.startsWith('/admin/tasks')) return iconMap.task
  if (path.startsWith('/admin/sessions')) return iconMap.session
  if (path.startsWith('/admin/question-banks')) return iconMap.bank
  if (path.startsWith('/admin/categories')) return iconMap.category
  if (path.startsWith('/admin/papers')) return iconMap.paper
  if (path.startsWith('/admin/send-card-batches')) return iconMap.sendCard
  if (path.startsWith('/admin/import-jobs')) return iconMap.import
  if (path.startsWith('/admin/export-jobs')) return iconMap.export
  if (path.startsWith('/admin/reports')) return iconMap.report
  if (path.startsWith('/admin/reviews')) return iconMap.review
  if (path.startsWith('/admin/system/users')) return iconMap.user
  if (path.startsWith('/admin/system/roles')) return iconMap.role
  if (path.startsWith('/admin/system/menus')) return iconMap.menu
  if (path.startsWith('/admin/operation-logs')) return iconMap.log
  return iconMap.default
}

function buildMenuGroups(menus: AdminMenuTree[]): AdminMenuGroup[] {
  const links = flattenMenus(menus)
  const groups: AdminMenuGroup[] = [
    {
      key: 'workbench',
      label: '工作台',
      icon: iconMap.task,
      links: links.filter((link) => link.path === '/admin/tasks'),
    },
    {
      key: 'business',
      label: '业务管理',
      icon: iconMap.paper,
      links: links.filter((link) =>
        ['/admin/sessions', '/admin/question-banks', '/admin/categories', '/admin/papers'].some((prefix) => link.path.startsWith(prefix)),
      ),
    },
    {
      key: 'ops',
      label: '任务与运营',
      icon: iconMap.report,
      links: links.filter((link) =>
        ['/admin/send-card-batches', '/admin/import-jobs', '/admin/export-jobs', '/admin/reports', '/admin/reviews'].some((prefix) =>
          link.path.startsWith(prefix),
        ),
      ),
    },
    {
      key: 'system',
      label: '系统管理',
      icon: iconMap.setting,
      links: links.filter((link) =>
        ['/admin/system', '/admin/operation-logs'].some((prefix) => link.path.startsWith(prefix)),
      ),
    },
  ]
  const groupedPaths = new Set(groups.flatMap((group) => group.links.map((link) => link.path)))
  const remain = links.filter((link) => !groupedPaths.has(link.path))
  if (remain.length) {
    groups.push({
      key: 'other',
      label: '其他',
      icon: iconMap.default,
      links: remain,
    })
  }
  return groups.filter((group) => group.links.length > 0)
}

function toggleGroup(groupKey: string) {
  if (sidebarCollapsed.value) {
    activeGroupKey.value = groupKey
    return
  }
  activeGroupKey.value = activeGroupKey.value === groupKey ? '' : groupKey
}

function toggleSidebar() {
  sidebarCollapsed.value = !sidebarCollapsed.value
}

function go(path: string) {
  router.push(path)
}

function refreshCurrent() {
  refreshKey.value += 1
}

function closeTab(path: string) {
  const index = visitedTabs.value.findIndex((item) => item.path === path)
  if (index === -1) return
  const isCurrent = route.path === path
  visitedTabs.value.splice(index, 1)
  if (isCurrent) {
    const next = visitedTabs.value[index - 1] || visitedTabs.value[index] || { path: '/admin/tasks' }
    router.push(next.path)
  }
}

function closeCurrentTab() {
  if (route.path === '/admin/tasks') return
  closeTab(route.path)
}

function closeOtherTabs() {
  visitedTabs.value = visitedTabs.value.filter((item) => item.path === route.path || item.path === '/admin/tasks')
}

function closeAllTabs() {
  visitedTabs.value = visitedTabs.value.filter((item) => item.path === '/admin/tasks')
  if (route.path !== '/admin/tasks') {
    router.push('/admin/tasks')
  }
}

function handleLogout() {
  clearAdminAuth()
  router.push({ name: 'admin-login' })
}
</script>

<template>
  <div class="app-shell">
    <div v-if="showAdminShell" class="admin-shell admin-shell--ruoyi" :class="{ 'admin-shell--collapsed': sidebarCollapsed }">
      <aside class="ruoyi-sidebar">
        <div class="ruoyi-sidebar__brand">
          <div class="ruoyi-sidebar__logo">智</div>
          <div v-if="!sidebarCollapsed" class="ruoyi-sidebar__brand-copy">
            <div class="ruoyi-sidebar__title">智能问答系统</div>
            <div class="ruoyi-sidebar__subtitle">AI Q&A Admin</div>
          </div>
        </div>

        <div class="ruoyi-sidebar__scroll">
          <section
            v-for="group in adminGroups"
            :key="group.key"
            class="ruoyi-menu-group"
            :class="{ 'is-collapsed': !sidebarCollapsed && activeGroupKey !== group.key }"
          >
            <button v-if="!sidebarCollapsed" class="ruoyi-menu-group__toggle" type="button" @click="toggleGroup(group.key)">
              <span class="ruoyi-menu-group__label">
                <span class="ruoyi-menu-group__icon">
                  <component :is="group.icon" />
                </span>
                <span class="ruoyi-menu-group__title">{{ group.label }}</span>
              </span>
              <span class="ruoyi-menu-group__arrow">
                <component :is="activeGroupKey === group.key ? ArrowDown : ArrowRight" />
              </span>
            </button>
            <div v-if="sidebarCollapsed || activeGroupKey === group.key" class="ruoyi-menu-group__body">
              <router-link
                v-for="link in group.links"
                :key="link.path"
                class="ruoyi-menu-item"
                :class="{ 'is-active': route.path === link.path || route.path.startsWith(`${link.path}/`) }"
                :to="link.path"
              >
                <span class="ruoyi-menu-item__icon">
                  <component :is="link.icon" />
                </span>
                <span v-if="!sidebarCollapsed" class="ruoyi-menu-item__text">{{ link.label }}</span>
              </router-link>
            </div>
          </section>
        </div>
      </aside>

      <div class="ruoyi-main">
        <header class="ruoyi-topbar">
          <div class="ruoyi-topbar__left">
              <button class="ruoyi-sidebar-toggle" type="button" @click="toggleSidebar">
                <component :is="sidebarCollapsed ? Expand : Fold" />
              </button>
            <div class="ruoyi-breadcrumb">
              <span class="ruoyi-breadcrumb__item">首页</span>
              <span class="ruoyi-breadcrumb__sep">/</span>
              <span class="ruoyi-breadcrumb__item">{{ currentGroupLabel }}</span>
              <span class="ruoyi-breadcrumb__sep">/</span>
              <span class="ruoyi-breadcrumb__current">{{ currentPageTitle }}</span>
            </div>
            <div class="ruoyi-topbar__title">{{ currentPageTitle }}</div>
          </div>
          <div class="ruoyi-topbar__right">
            <button class="ruoyi-refresh-btn" type="button" @click="refreshCurrent">刷新</button>
            <div class="ruoyi-topbar__workspace">智能问答后台</div>
            <div v-if="authState.currentUser" class="ruoyi-userbox">
              <div class="ruoyi-userbox__name">{{ authState.currentUser.nickname }}</div>
              <div class="ruoyi-userbox__meta">{{ authState.currentUser.username }}</div>
            </div>
            <button class="ruoyi-refresh-btn" type="button" @click="handleLogout">退出登录</button>
          </div>
        </header>
        <div class="ruoyi-tabbar">
          <div class="ruoyi-tabbar__scroll">
            <button
              v-for="tab in visitedTabs"
              :key="tab.path"
              class="ruoyi-tab"
              :class="{ 'is-active': route.path === tab.path }"
              type="button"
              @click="go(tab.path)"
            >
              <span class="ruoyi-tab__label">{{ tab.title }}</span>
              <span v-if="tab.closable" class="ruoyi-tab__close" @click.stop="closeTab(tab.path)">
                <Close />
              </span>
            </button>
          </div>
          <div class="ruoyi-tabbar__actions">
            <button class="ruoyi-tabbar__action-btn" type="button" @click="closeCurrentTab">关闭当前</button>
            <button class="ruoyi-tabbar__action-btn" type="button" @click="closeOtherTabs">关闭其他</button>
            <button class="ruoyi-tabbar__action-btn" type="button" @click="closeAllTabs">关闭全部</button>
          </div>
        </div>
        <section class="ruoyi-content">
          <router-view :key="`${route.fullPath}:${refreshKey}`" />
        </section>
      </div>
    </div>
    <router-view v-else />
  </div>
</template>
