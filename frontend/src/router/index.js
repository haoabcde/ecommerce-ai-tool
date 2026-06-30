import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  { path: '/login', name: 'login', component: () => import('../views/Login.vue') },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '经营概览' } },
      { path: 'orders', name: 'orders', component: () => import('../views/OrderAnalysis.vue'), meta: { title: '订单分析' } },
      { path: 'traffic', name: 'traffic', component: () => import('../views/TrafficAnalysis.vue'), meta: { title: '流量分析' } },
      { path: 'reviews', name: 'reviews', component: () => import('../views/ReviewAnalysis.vue'), meta: { title: '评价分析' } },
      { path: 'copy', name: 'copy', component: () => import('../views/CopyGenerator.vue'), meta: { title: '商品文案' } },
      { path: 'marketing', name: 'marketing', component: () => import('../views/Marketing.vue'), meta: { title: '营销获客' } },
      { path: 'knowledge', name: 'knowledge', component: () => import('../views/Knowledge.vue'), meta: { title: '知识库' } },
      { path: 'chat', name: 'chat', component: () => import('../views/Chat.vue'), meta: { title: '经营对话' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.name !== 'login' && !auth.token) {
    return { name: 'login' }
  }
})

export default router
