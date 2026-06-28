import { createRouter, createWebHistory } from 'vue-router'
import { useSessionStore } from './stores/session'
import LoginView from './views/LoginView.vue'
import DashboardView from './views/DashboardView.vue'
import OrderingView from './views/OrderingView.vue'
import OrdersView from './views/OrdersView.vue'
import ProductsView from './views/ProductsView.vue'
import InventoryView from './views/InventoryView.vue'
import StatsView from './views/StatsView.vue'

const routes = [
  { path: '/login', name: 'login', component: LoginView, meta: { public: true } },
  { path: '/', name: 'dashboard', component: DashboardView },
  { path: '/ordering', name: 'ordering', component: OrderingView },
  { path: '/orders', name: 'orders', component: OrdersView },
  { path: '/products', name: 'products', component: ProductsView, meta: { admin: true } },
  { path: '/inventory', name: 'inventory', component: InventoryView, meta: { admin: true } },
  { path: '/stats', name: 'stats', component: StatsView }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const session = useSessionStore()
  if (!to.meta.public && !session.isLoggedIn) {
    return '/login'
  }
  if (to.meta.admin && !session.isAdmin) {
    return '/'
  }
  if (to.name === 'login' && session.isLoggedIn) {
    return '/'
  }
  return true
})

export default router
