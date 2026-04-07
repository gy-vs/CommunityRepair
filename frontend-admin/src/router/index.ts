import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/LoginView.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/forgot-password',
    name: 'ForgotPassword',
    component: () => import('@/views/auth/ForgotPasswordView.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/views/layout/AdminLayout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      // 管理员路由
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/DashboardView.vue'),
        meta: { title: '工作台', roles: ['ADMIN', 'TECHNICIAN'] }
      },
      {
        path: 'orders',
        name: 'OrderList',
        component: () => import('@/views/order/OrderListView.vue'),
        meta: { title: '报修管理', roles: ['ADMIN'] }
      },
      {
        path: 'orders/assign',
        name: 'OrderAssign',
        component: () => import('@/views/order/AssignView.vue'),
        meta: { title: '派单处理', roles: ['ADMIN'] }
      },
      {
        path: 'orders/tracking',
        name: 'OrderTracking',
        component: () => import('@/views/order/TrackingView.vue'),
        meta: { title: '进度跟踪', roles: ['ADMIN'] }
      },
      {
        path: 'evaluation/statistics',
        name: 'EvaluationStatistics',
        component: () => import('@/views/evaluation/StatisticsView.vue'),
        meta: { title: '评价统计', roles: ['ADMIN'] }
      },
      {
        path: 'system/users',
        name: 'UserManage',
        component: () => import('@/views/system/UserManageView.vue'),
        meta: { title: '用户管理', roles: ['ADMIN'] }
      },
      {
        path: 'system/announcements',
        name: 'AnnouncementManage',
        component: () => import('@/views/system/AnnouncementManageView.vue'),
        meta: { title: '公告管理', roles: ['ADMIN'] }
      },
      {
        path: 'system/logs',
        name: 'LogView',
        component: () => import('@/views/system/LogView.vue'),
        meta: { title: '操作日志', roles: ['ADMIN'] }
      },
      // 维修人员路由
      {
        path: 'technician/orders',
        name: 'TechnicianOrders',
        component: () => import('@/views/technician/OrderReceiveView.vue'),
        meta: { title: '工单接收', roles: ['TECHNICIAN'] }
      },
      {
        path: 'technician/update/:id',
        name: 'TechnicianUpdate',
        component: () => import('@/views/technician/OrderUpdateView.vue'),
        meta: { title: '进度更新', roles: ['TECHNICIAN'] }
      },
      {
        path: 'technician/profile',
        name: 'TechnicianProfile',
        component: () => import('@/views/technician/ProfileView.vue'),
        meta: { title: '个人中心', roles: ['TECHNICIAN'] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  const requiresAuth = to.meta.requiresAuth !== false
  const allowedRoles = to.meta.roles as string[] | undefined
  
  // 初始化用户状态（如果有token，获取用户信息）
  if (!userStore.initialized) {
    await userStore.init()
  }
  
  if (requiresAuth && !userStore.isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (!requiresAuth && userStore.isLoggedIn && to.name === 'Login') {
    next({ name: 'Dashboard' })
  } else if (allowedRoles && userStore.user && !allowedRoles.includes(userStore.user.role)) {
    // 无权限访问
    next({ name: 'Dashboard' })
  } else {
    next()
  }
})

export default router
