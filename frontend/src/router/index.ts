import { createRouter, createWebHistory } from 'vue-router'
import H5EntryView from '../views/H5EntryView.vue'
import H5TrialView from '../views/H5TrialView.vue'
import H5ResultView from '../views/H5ResultView.vue'
import FeishuEntryView from '../views/FeishuEntryView.vue'
import FeishuCallbackView from '../views/FeishuCallbackView.vue'
import ExamGateView from '../views/ExamGateView.vue'
import ExamAnswerView from '../views/ExamAnswerView.vue'
import ExamResultView from '../views/ExamResultView.vue'
import AdminTaskCenterView from '../views/AdminTaskCenterView.vue'
import AdminSessionListView from '../views/AdminSessionListView.vue'
import AdminSessionDetailView from '../views/AdminSessionDetailView.vue'
import AdminSessionEditorView from '../views/AdminSessionEditorView.vue'
import AdminSendCardBatchListView from '../views/AdminSendCardBatchListView.vue'
import AdminSendCardBatchDetailView from '../views/AdminSendCardBatchDetailView.vue'
import AdminReportView from '../views/AdminReportView.vue'
import AdminReviewListView from '../views/AdminReviewListView.vue'
import AdminReviewDetailView from '../views/AdminReviewDetailView.vue'
import AdminPaperListView from '../views/AdminPaperListView.vue'
import AdminPaperDetailView from '../views/AdminPaperDetailView.vue'
import AdminPaperEditorView from '../views/AdminPaperEditorView.vue'
import AdminQuestionBankListView from '../views/AdminQuestionBankListView.vue'
import AdminQuestionBankDetailView from '../views/AdminQuestionBankDetailView.vue'
import AdminQuestionBankEditorView from '../views/AdminQuestionBankEditorView.vue'
import AdminQuestionBankImportView from '../views/AdminQuestionBankImportView.vue'
import AdminCategoryListView from '../views/AdminCategoryListView.vue'
import AdminImportJobListView from '../views/AdminImportJobListView.vue'
import AdminImportJobDetailView from '../views/AdminImportJobDetailView.vue'
import AdminExportJobListView from '../views/AdminExportJobListView.vue'
import AdminExportJobDetailView from '../views/AdminExportJobDetailView.vue'
import AdminLoginView from '../views/AdminLoginView.vue'
import AdminUserListView from '../views/AdminUserListView.vue'
import AdminRoleListView from '../views/AdminRoleListView.vue'
import AdminMenuListView from '../views/AdminMenuListView.vue'
import { clearAdminAuth, ensureAdminSession, getAdminToken } from '../utils/adminAuth'

const publicRoutes = [
  { path: '/', name: 'entry', component: H5EntryView },
  { path: '/trial', name: 'trial', component: H5TrialView },
  { path: '/result', name: 'result', component: H5ResultView },
  { path: '/feishu', name: 'feishu-entry', component: FeishuEntryView },
  { path: '/feishu/callback', name: 'feishu-callback', component: FeishuCallbackView },
  { path: '/exam/gate', name: 'exam-gate', component: ExamGateView },
  { path: '/exam/answer', name: 'exam-answer', component: ExamAnswerView },
  { path: '/exam/result', name: 'exam-result', component: ExamResultView },
  { path: '/admin/login', name: 'admin-login', component: AdminLoginView },
]

const hiddenAdminRoutes = [
  { path: '/admin/tasks', name: 'admin-task-center', component: AdminTaskCenterView },
  { path: '/admin/sessions', name: 'admin-session-list', component: AdminSessionListView },
  { path: '/admin/sessions/new', name: 'admin-session-create', component: AdminSessionEditorView },
  { path: '/admin/sessions/:sessionId/edit', name: 'admin-session-edit', component: AdminSessionEditorView },
  { path: '/admin/sessions/:sessionId', name: 'admin-session-detail', component: AdminSessionDetailView },
  { path: '/admin/send-card-batches', name: 'admin-send-card-batch-list', component: AdminSendCardBatchListView },
  { path: '/admin/send-card-batches/:batchNo', name: 'admin-send-card-batch-detail', component: AdminSendCardBatchDetailView },
  { path: '/admin/papers', name: 'admin-paper-list', component: AdminPaperListView },
  { path: '/admin/papers/new', name: 'admin-paper-create', component: AdminPaperEditorView },
  { path: '/admin/papers/:paperId/edit', name: 'admin-paper-edit', component: AdminPaperEditorView },
  { path: '/admin/papers/:paperId', name: 'admin-paper-detail', component: AdminPaperDetailView },
  { path: '/admin/question-banks', name: 'admin-question-bank-list', component: AdminQuestionBankListView },
  { path: '/admin/categories', name: 'admin-category-list', component: AdminCategoryListView },
  { path: '/admin/question-banks/new', name: 'admin-question-bank-create', component: AdminQuestionBankEditorView },
  { path: '/admin/question-banks/import', name: 'admin-question-bank-import', component: AdminQuestionBankImportView },
  { path: '/admin/question-banks/:bankId/edit', name: 'admin-question-bank-edit', component: AdminQuestionBankEditorView },
  { path: '/admin/question-banks/:bankId', name: 'admin-question-bank-detail', component: AdminQuestionBankDetailView },
  { path: '/admin/import-jobs', name: 'admin-import-job-list', component: AdminImportJobListView },
  { path: '/admin/import-jobs/:jobId', name: 'admin-import-job-detail', component: AdminImportJobDetailView },
  { path: '/admin/export-jobs', name: 'admin-export-job-list', component: AdminExportJobListView },
  { path: '/admin/export-jobs/:jobId', name: 'admin-export-job-detail', component: AdminExportJobDetailView },
  { path: '/admin/system/users', name: 'admin-user-list', component: AdminUserListView },
  { path: '/admin/system/roles', name: 'admin-role-list', component: AdminRoleListView },
  { path: '/admin/system/menus', name: 'admin-menu-list', component: AdminMenuListView },
  { path: '/admin/reports/:sessionId', name: 'admin-report', component: AdminReportView },
  { path: '/admin/reviews/:sessionId', name: 'admin-review-list', component: AdminReviewListView },
  { path: '/admin/reviews/detail/:sheetId', name: 'admin-review-detail', component: AdminReviewDetailView },
].map((route) => ({
  ...route,
  meta: {
    requiresAdminAuth: true,
  },
}))

export function createAppRouter() {
  const router = createRouter({
    history: createWebHistory(),
    routes: [...publicRoutes, ...hiddenAdminRoutes],
  })

  router.beforeEach(async (to) => {
    if (!to.path.startsWith('/admin') || to.name === 'admin-login') {
      return true
    }
    const token = getAdminToken()
    if (!token) {
      return {
        name: 'admin-login',
        query: { redirect: to.fullPath },
      }
    }
    try {
      await ensureAdminSession(router)
      return true
    } catch {
      clearAdminAuth()
      return {
        name: 'admin-login',
        query: { redirect: to.fullPath },
      }
    }
  })

  return router
}

const router = createAppRouter()

export default router
