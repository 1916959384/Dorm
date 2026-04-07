import { createRouter, createWebHistory } from 'vue-router'
import LoginPage from './pages/LoginPage.vue'
import StudentIndexPage from './pages/StudentIndexPage.vue'
import StudentRepairPage from './pages/StudentRepairPage.vue'
import StudentListPage from './pages/StudentListPage.vue'
import DormAuditPage from './pages/DormAuditPage.vue'
import DormDispatchPage from './pages/DormDispatchPage.vue'
import DormHistoryPage from './pages/DormHistoryPage.vue'
import DormStatsPage from './pages/DormStatsPage.vue'
import RepairmanPendingPage from './pages/RepairmanPendingPage.vue'
import RepairmanProcessingPage from './pages/RepairmanProcessingPage.vue'
import RepairmanCompletedPage from './pages/RepairmanCompletedPage.vue'
import RepairmanTasksPage from './pages/RepairmanTasksPage.vue'
import AdminUsersPage from './pages/AdminUsersPage.vue'
import AdminDormPage from './pages/AdminDormPage.vue'
import AdminRepairPage from './pages/AdminRepairPage.vue'
import AdminRepairmanPage from './pages/AdminRepairmanPage.vue'
import AdminStatsPage from './pages/AdminStatsPage.vue'
import AdminSettingsPage from './pages/AdminSettingsPage.vue'
import BigScreenPage from './pages/BigScreenPage.vue'
import { getToken, getUser, routeByRole } from './auth'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: LoginPage },
  { path: '/student/index', component: StudentIndexPage, meta: { role: ['STUDENT'] } },
  { path: '/student/repair', component: StudentRepairPage, meta: { role: ['STUDENT'] } },
  { path: '/student/list', component: StudentListPage, meta: { role: ['STUDENT'] } },
  { path: '/dorm/center', redirect: '/dorm/audit' },
  { path: '/dorm/audit', component: DormAuditPage, meta: { role: ['DORM_MANAGER'] } },
  { path: '/dorm/dispatch', component: DormDispatchPage, meta: { role: ['DORM_MANAGER'] } },
  { path: '/dorm/history', component: DormHistoryPage, meta: { role: ['DORM_MANAGER'] } },
  { path: '/dorm/stats', component: DormStatsPage, meta: { role: ['DORM_MANAGER'] } },
  { path: '/repairman/pending', component: RepairmanPendingPage, meta: { role: ['REPAIRMAN'] } },
  { path: '/repairman/processing', component: RepairmanProcessingPage, meta: { role: ['REPAIRMAN'] } },
  { path: '/repairman/completed', component: RepairmanCompletedPage, meta: { role: ['REPAIRMAN'] } },
  { path: '/repairman/tasks', component: RepairmanTasksPage, meta: { role: ['REPAIRMAN'] } },
  { path: '/manager/center', redirect: '/admin/users' },
  { path: '/admin/users', component: AdminUsersPage, meta: { role: ['ADMIN'] } },
  { path: '/admin/dorms', component: AdminDormPage, meta: { role: ['ADMIN'] } },
  { path: '/admin/repairs', component: AdminRepairPage, meta: { role: ['ADMIN'] } },
  { path: '/admin/repairmen', component: AdminRepairmanPage, meta: { role: ['ADMIN'] } },
  { path: '/admin/stats', component: AdminStatsPage, meta: { role: ['ADMIN'] } },
  { path: '/admin/settings', component: AdminSettingsPage, meta: { role: ['ADMIN'] } },
  { path: '/big-screen', component: BigScreenPage }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  if (to.path === '/login') {
    const user = getUser()
    if (getToken() && user) {
      next(routeByRole(user.role))
      return
    }
    next()
    return
  }
  const token = getToken()
  const user = getUser()
  if (!token || !user) {
    next('/login')
    return
  }
  const roles = to.meta.role || []
  if (roles.length > 0 && !roles.includes(user.role)) {
    next(routeByRole(user.role))
    return
  }
  next()
})

export default router
