<template>
  <div>
    <div class="page-head">
      <div>
        <h1 class="page-title">销售统计</h1>
        <p class="page-note">ECharts 展示销量排行、分类营收和订单状态。</p>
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
        <div class="metric-label">预警商品</div>
        <div class="metric-value">{{ stats.lowStockCount || 0 }}</div>
      </div>
    </section>

    <div class="two-grid">
      <section class="panel">
        <h2 class="section-title">分类营收</h2>
        <div ref="categoryEl" class="chart"></div>
      </section>
      <section class="panel">
        <h2 class="section-title">订单状态</h2>
        <div ref="statusEl" class="chart"></div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { api } from '../services/api'
import { money, statusText } from '../utils'

const stats = ref({})
const categoryEl = ref(null)
const statusEl = ref(null)

async function load() {
  stats.value = await api.dashboardStats()
  await nextTick()
  renderCharts()
}

function renderCharts() {
  echarts.init(categoryEl.value).setOption({
    color: ['#b8753c', '#75866b', '#d7aa72', '#8f5128'],
    tooltip: {},
    xAxis: { type: 'category', data: (stats.value.categoryRevenue || []).map((item) => item.categoryName) },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', data: (stats.value.categoryRevenue || []).map((item) => item.amount) }]
  })
  echarts.init(statusEl.value).setOption({
    color: ['#b8753c', '#75866b', '#d7aa72', '#8f5128', '#ad4b3d'],
    tooltip: {},
    series: [{
      type: 'pie',
      radius: ['42%', '70%'],
      data: (stats.value.statusCounts || []).map((item) => ({
        name: statusText[item.status] || item.status,
        value: item.count
      }))
    }]
  })
}

onMounted(load)
</script>
