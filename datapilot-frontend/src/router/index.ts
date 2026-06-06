import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Hello',
    component: () => import('@/views/Hello.vue'),
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router