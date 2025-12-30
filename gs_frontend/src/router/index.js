/**
 * Vue Router 配置
 */
import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
    {
        path: '/',
        redirect: '/home'
    },
    {
        path: '/home',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { requiresAuth: false }
    },
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/auth/Login.vue'),
        meta: { requiresAuth: false }
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('@/views/auth/Register.vue'),
        meta: { requiresAuth: false }
    },
    {
        path: '/plans',
        name: 'TicketPlans',
        component: () => import('@/views/plans/TicketPlans.vue'),
        meta: { requiresAuth: false }
    },
    {
        path: '/my-tickets',
        name: 'MyTickets',
        component: () => import('@/views/tickets/MyTickets.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/my-orders',
        name: 'MyOrders',
        component: () => import('@/views/orders/MyOrders.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/qr-code',
        name: 'QrCode',
        component: () => import('@/views/qr/QrCode.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/points',
        name: 'Points',
        component: () => import('@/views/points/Points.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/entry-logs',
        name: 'EntryLogs',
        component: () => import('@/views/entry/EntryLogs.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/profile',
        name: 'Profile',
        component: () => import('@/views/profile/Profile.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/payment/result',
        name: 'PaymentResult',
        component: () => import('@/views/PaymentResult.vue'),
        meta: { requiresAuth: false }
    },
    // 管理者路由
    {
        path: '/admin',
        name: 'Admin',
        component: () => import('@/views/admin/AdminLayout.vue'),
        meta: { requiresAuth: true, requiresAdmin: true },
        children: [
            {
                path: 'dashboard',
                name: 'AdminDashboard',
                component: () => import('@/views/admin/Dashboard.vue')
            },
            {
                path: 'plans',
                name: 'AdminPlans',
                component: () => import('@/views/admin/Plans.vue')
            },
            {
                path: 'reward-rates',
                name: 'AdminRewardRates',
                component: () => import('@/views/admin/RewardRates.vue')
            },
            {
                path: 'members',
                name: 'AdminMembers',
                component: () => import('@/views/admin/Members.vue')
            }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 路由守衛
router.beforeEach((to, from, next) => {
    const authStore = useAuthStore()

    // 檢查是否需要登入
    if (to.meta.requiresAuth && !authStore.isLoggedIn) {
        next('/login')
        return
    }

    // 檢查是否需要管理者權限
    if (to.meta.requiresAdmin && !authStore.isAdmin) {
        next('/')
        return
    }

    next()
})

export default router

