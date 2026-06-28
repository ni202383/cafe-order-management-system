<template>
  <router-view v-if="isLoginPage" />
  <div v-else class="app-shell">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">CS</div>
        <div>
          <div class="brand-title">Cafe Studio</div>
          <div class="brand-subtitle">轻食咖啡店点单与库存管理系统</div>
        </div>
      </div>

      <nav class="nav">
        <RouterLink to="/"><LayoutDashboard :size="18" />首页</RouterLink>
        <RouterLink to="/ordering"><ShoppingCart :size="18" />点单</RouterLink>
        <RouterLink to="/orders"><ClipboardList :size="18" />订单</RouterLink>
        <RouterLink v-if="session.isAdmin" to="/products"><Coffee :size="18" />商品</RouterLink>
        <RouterLink v-if="session.isAdmin" to="/inventory"><Archive :size="18" />库存</RouterLink>
        <RouterLink to="/stats"><ChartNoAxesColumn :size="18" />统计</RouterLink>
      </nav>

      <div class="sidebar-footer">
        <button class="logout-button" @click="logout"><LogOut :size="18" />退出登录</button>
      </div>
    </aside>

    <main class="main">
      <header class="topbar">
        <div>
          <div class="topbar-title">{{ routeTitle }}</div>
        </div>
        <div class="user-chip">
          <CircleUserRound :size="18" />
          <span>{{ session.user?.displayName }}</span>
          <el-tag size="small" effect="plain">{{ roleLabel }}</el-tag>
        </div>
      </header>
      <section class="content fade-in">
        <router-view />
      </section>
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Archive,
  ChartNoAxesColumn,
  CircleUserRound,
  ClipboardList,
  Coffee,
  LayoutDashboard,
  LogOut,
  ShoppingCart
} from 'lucide-vue-next'
import { useSessionStore } from './stores/session'

const route = useRoute()
const router = useRouter()
const session = useSessionStore()

const titles = {
  dashboard: '经营首页',
  ordering: '点单工作台',
  orders: '订单管理',
  products: '商品管理',
  inventory: '库存管理',
  stats: '销售统计'
}

const isLoginPage = computed(() => route.name === 'login')
const routeTitle = computed(() => titles[route.name] || '经营首页')
const roleLabel = computed(() => (session.user?.role === 'ADMIN' ? '管理员' : '店员'))

function logout() {
  session.logout()
  router.push('/login')
}
</script>
