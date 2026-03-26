import { reactive } from 'vue'
import type { Router } from 'vue-router'
import { getAdminCurrentUser, getAdminMenus } from '../api/adminAuth'
import type { AdminCurrentUser, AdminMenuTree } from '../types/adminAuth'

const ADMIN_TOKEN_KEY = 'admin_access_token'

export const authState = reactive<{
  token: string
  currentUser: AdminCurrentUser | null
  menus: AdminMenuTree[]
  initialized: boolean
}>({
  token: localStorage.getItem(ADMIN_TOKEN_KEY) ?? '',
  currentUser: null,
  menus: [],
  initialized: false,
})

let ensurePromise: Promise<void> | null = null

export function getAdminToken() {
  return authState.token || localStorage.getItem(ADMIN_TOKEN_KEY) || ''
}

export function setAdminToken(token: string) {
  authState.token = token
  localStorage.setItem(ADMIN_TOKEN_KEY, token)
}

export function clearAdminAuth() {
  authState.token = ''
  authState.currentUser = null
  authState.menus = []
  authState.initialized = false
  ensurePromise = null
  localStorage.removeItem(ADMIN_TOKEN_KEY)
}

export async function ensureAdminSession(router?: Router) {
  if (authState.initialized && authState.currentUser) {
    return
  }
  if (ensurePromise) {
    return ensurePromise
  }
  const token = getAdminToken()
  if (!token) {
    clearAdminAuth()
    throw new Error('后台未登录')
  }

  ensurePromise = (async () => {
    const [currentUser, menus] = await Promise.all([
      getAdminCurrentUser(token),
      getAdminMenus(token),
    ])
    authState.token = token
    authState.currentUser = currentUser
    authState.menus = menus
    authState.initialized = true
    if (router) {
      registerAdminMenuRoutes(router, menus)
    }
  })()

  try {
    await ensurePromise
  } finally {
    ensurePromise = null
  }
}

export function getFirstAdminMenuPath() {
  const queue = [...authState.menus]
  while (queue.length > 0) {
    const current = queue.shift()
    if (!current) {
      continue
    }
    if (current.routePath?.startsWith('/admin/')) {
      return current.routePath
    }
    if (current.children?.length) {
      queue.unshift(...current.children)
    }
  }
  return '/admin/tasks'
}

export function hasAdminPerm(permKey: string) {
  if (!permKey) {
    return true
  }
  if (authState.currentUser?.superAdmin) {
    return true
  }
  return authState.currentUser?.permKeys.includes(permKey) ?? false
}

function registerAdminMenuRoutes(router: Router, menus: AdminMenuTree[]) {
  for (const menu of menus) {
    if (menu.menuType !== 'button' && menu.routePath?.startsWith('/admin/') && !router.hasRoute(menu.routePath)) {
      router.addRoute({
        path: menu.routePath,
        name: menu.routePath,
        component: resolveAdminComponent(menu.componentPath),
        meta: {
          requiresAdminAuth: true,
          menuName: menu.menuName,
          permKey: menu.permKey,
        },
      })
    }
    if (menu.children?.length) {
      registerAdminMenuRoutes(router, menu.children)
    }
  }
}

function resolveAdminComponent(componentPath: string) {
  const componentMap: Record<string, () => Promise<unknown>> = {
    AdminTaskCenterView: () => import('../views/AdminTaskCenterView.vue'),
    AdminSessionListView: () => import('../views/AdminSessionListView.vue'),
    AdminPaperListView: () => import('../views/AdminPaperListView.vue'),
    AdminQuestionBankListView: () => import('../views/AdminQuestionBankListView.vue'),
    AdminExportJobListView: () => import('../views/AdminExportJobListView.vue'),
    AdminReviewListView: () => import('../views/AdminReviewListView.vue'),
    AdminSendCardBatchListView: () => import('../views/AdminSendCardBatchListView.vue'),
    AdminImportJobListView: () => import('../views/AdminImportJobListView.vue'),
    AdminCategoryListView: () => import('../views/AdminCategoryListView.vue'),
    AdminUserListView: () => import('../views/AdminUserListView.vue'),
    AdminRoleListView: () => import('../views/AdminRoleListView.vue'),
    AdminMenuListView: () => import('../views/AdminMenuListView.vue'),
  }
  return componentMap[componentPath] ?? (() => import('../views/AdminPlaceholderView.vue'))
}
