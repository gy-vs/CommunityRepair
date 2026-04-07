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
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/RegisterView.vue'),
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
    component: () => import('@/views/layout/MainLayout.vue'),
    redirect: '/home',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/home/HomeView.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'repair/submit',
        name: 'RepairSubmit',
        component: () => import('@/views/repair/SubmitView.vue'),
        meta: { title: '报修提交' }
      },
      {
        path: 'repair/progress',
        name: 'RepairProgress',
        component: () => import('@/views/repair/ProgressView.vue'),
        meta: { title: '进度查询' }
      },
      {
        path: 'repair/evaluate/:id',
        name: 'RepairEvaluate',
        component: () => import('@/views/repair/EvaluateView.vue'),
        meta: { title: '评价反馈' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/user/ProfileView.vue'),
        meta: { title: '个人中心' }
      },
      {
        path: 'announcements',
        name: 'Announcements',
        component: () => import('@/views/common/AnnouncementView.vue'),
        meta: { title: '社区公告' }
      },
      {
        path: 'help',
        name: 'Help',
        component: () => import('@/views/common/HelpView.vue'),
        meta: { title: '帮助中心' }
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
  
  // 初始化用户状态（如果有token，获取用户信息）
  if (!userStore.initialized) {
    await userStore.init()
  }
  
  if (requiresAuth && !userStore.isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (!requiresAuth && userStore.isLoggedIn && (to.name === 'Login' || to.name === 'Register')) {
    next({ name: 'Home' })
  } else {
    next()
  }
})

export default router
