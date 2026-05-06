import { createRouter, createWebHistory } from 'vue-router'
import { getUser, isLogin } from '../utils/auth'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: () => import('../views/Login.vue') },
  {
    path: '/admin',
    component: () => import('../views/admin/AdminLayout.vue'),
    meta: { role: 'ADMIN' },
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', component: () => import('../views/admin/Dashboard.vue') },
      { path: 'books', component: () => import('../views/admin/Books.vue') },
      { path: 'readers', component: () => import('../views/admin/Readers.vue') },
      { path: 'borrows', component: () => import('../views/admin/Borrows.vue') },
      { path: 'profile', component: () => import('../views/admin/Profile.vue') }
    ]
  },
  {
    path: '/reader',
    component: () => import('../views/reader/ReaderLayout.vue'),
    meta: { role: 'READER' },
    redirect: '/reader/books',
    children: [
      { path: 'books', component: () => import('../views/reader/AvailableBooks.vue') },
      { path: 'borrowed', component: () => import('../views/reader/MyBorrows.vue') },
      { path: 'profile', component: () => import('../views/reader/Profile.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  if (to.path === '/login') return next()
  if (!isLogin()) return next('/login')
  const user = getUser()
  if (to.meta.role && user?.role !== to.meta.role) {
    return next(user?.role === 'ADMIN' ? '/admin/dashboard' : '/reader/books')
  }
  next()
})

export default router
