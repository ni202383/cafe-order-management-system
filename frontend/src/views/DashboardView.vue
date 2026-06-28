<template>
  <div class="fade-in">
    <div class="hero-strip">
      <div>
        <h1>今日门店状态</h1>
        <p>订单、库存和销售数据实时同步，适合店长和店员快速切换工作。</p>
      </div>
    </div>

    <section class="metric-grid">
      <div class="metric">
        <div class="metric-label">今日营收</div>
        <div class="metric-value">{{ money(stats.todayRevenue) }}</div>
      </div>
      <div class="metric">
        <div class="metric-label">今日订单</div>
        <div class="metric-value">{{ stats.todayOrders || 0 }}</div>
      </div>
      <div class="metric">
        <div class="metric-label">在售商品</div>
        <div class="metric-value">{{ stats.activeProducts || 0 }}</div>
      </div>
      <div class="metric">
        <div class="metric-label">低库存</div>
        <div class="metric-value">{{ stats.lowStockCount || 0 }}</div>
      </div>
    </section>

    <div class="split-grid">
      <section class="panel">
        <h2 class="section-title">销售趋势</h2>
        <div ref="trendEl" class="chart"></div>
      </section>
      <section class="panel">
        <h2 class="section-title">库存预警</h2>
        <div v-if="warnings.length === 0" class="empty-state">暂无预警</div>
        <div v-for="item in warnings" :key="item.id" class="cart-line">
          <div>
            <strong>{{ item.name }}</strong>
            <div class="page-note">库存 {{ item.stockQuantity }} / 阈值 {{ item.warningThreshold }}</div>
          </div>
          <span class="status-pill danger">补货</span>
        </div>
      </section>
    </div>

    <div class="two-grid" style="margin-top: 18px">
      <section class="panel">
        <h2 class="section-title">活跃订单</h2>
        <el-table :data="activeOrders" height="260">
          <el-table-column prop="orderNo" label="订单号" min-width="150" />
          <el-table-column prop="customerName" label="顾客" width="100" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <span class="status-pill" :class="statusClass(row.status)">{{ statusText[row.status] }}</span>
            </template>
          </el-table-column>
          <el-table-column label="金额" width="100">
            <template #default="{ row }">{{ money(row.totalAmount) }}</template>
          </el-table-column>
        </el-table>
      </section>
      <section class="panel">
        <h2 class="section-title">热销商品</h2>
        <div ref="topEl" class="chart"></div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { api } from '../services/api'
import { money, statusClass, statusText } from '../utils'

const stats = ref({})
const warnings = ref([])
const orders = ref([])
const trendEl = ref(null)
const topEl = ref(null)

const activeOrders = computed(() =>
  orders.value.filter((order) => ['PAID', 'PREPARING', 'READY'].includes(order.status)).slice(0, 6)
)

async function load() {
  const [statsData, warningData, orderData] = await Promise.all([
    api.dashboardStats(),
    api.inventoryWarnings(),
    api.orders()
  ])
  stats.value = statsData
  warnings.value = warningData
  orders.value = orderData
  await nextTick()
  renderCharts()
}

function renderCharts() {
  const trend = echarts.init(trendEl.value)
  trend.setOption({
    color: ['#b8753c'],
    tooltip: {},
    grid: { left: 42, right: 18, top: 28, bottom: 34 },
    xAxis: { type: 'category', data: (stats.value.salesTrend || []).map((item) => item.saleDate) },
    yAxis: { type: 'value' },
    series: [{ type: 'line', smooth: true, areaStyle: {}, data: (stats.value.salesTrend || []).map((item) => item.revenue) }]
  })

  const top = echarts.init(topEl.value)
  top.setOption({
    color: ['#75866b'],
    tooltip: {},
    grid: { left: 90, right: 20, top: 18, bottom: 28 },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: (stats.value.topProducts || []).map((item) => item.productName).reverse() },
    series: [{ type: 'bar', data: (stats.value.topProducts || []).map((item) => item.quantity).reverse() }]
  })
}

onMounted(load)
</script>
