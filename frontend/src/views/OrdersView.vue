<template>
  <div>
    <div class="page-head">
      <div>
        <h1 class="page-title">订单管理</h1>
        <p class="page-note">查看订单状态、明细和制作进度。</p>
      </div>
      <div style="display: flex; gap: 10px">
        <el-select v-model="status" clearable placeholder="状态" style="width: 150px" @change="load">
          <el-option label="已支付" value="PAID" />
          <el-option label="制作中" value="PREPARING" />
          <el-option label="待取餐" value="READY" />
          <el-option label="已完成" value="COMPLETED" />
        </el-select>
        <el-input v-model="keyword" clearable placeholder="订单号或顾客" style="width: 240px" @input="load" />
      </div>
    </div>

    <section class="panel">
      <el-table :data="orders" height="640" @row-click="openDetail">
        <el-table-column prop="orderNo" label="订单号" min-width="160" />
        <el-table-column prop="customerName" label="顾客" width="110" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <span class="status-pill" :class="statusClass(row.status)">{{ statusText[row.status] }}</span>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="110">
          <template #default="{ row }">{{ money(row.totalAmount) }}</template>
        </el-table-column>
        <el-table-column prop="operatorName" label="操作员" width="110" />
        <el-table-column prop="createdAt" label="创建时间" min-width="180" />
        <el-table-column label="操作" width="210">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PAID'" size="small" @click.stop="setStatus(row, 'PREPARING')">开始制作</el-button>
            <el-button v-if="row.status === 'PREPARING'" size="small" @click.stop="setStatus(row, 'READY')">完成制作</el-button>
            <el-button v-if="row.status === 'READY'" size="small" @click.stop="setStatus(row, 'COMPLETED')">取餐完成</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-drawer v-model="drawer" title="订单明细" size="430px">
      <template v-if="detail">
        <p><strong>{{ detail.order.orderNo }}</strong></p>
        <p class="page-note">{{ detail.order.customerName }} · {{ statusText[detail.order.status] }}</p>
        <div v-for="item in detail.items" :key="item.id" class="cart-line">
          <span>{{ item.productName }} × {{ item.quantity }}</span>
          <strong>{{ money(item.lineAmount) }}</strong>
        </div>
        <div class="cart-line">
          <strong>合计</strong>
          <strong>{{ money(detail.order.totalAmount) }}</strong>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../services/api'
import { money, statusClass, statusText } from '../utils'

const orders = ref([])
const status = ref('')
const keyword = ref('')
const drawer = ref(false)
const detail = ref(null)

async function load() {
  orders.value = await api.orders({ status: status.value, keyword: keyword.value })
}

async function openDetail(row) {
  detail.value = await api.orderDetail(row.id)
  drawer.value = true
}

async function setStatus(row, nextStatus) {
  await api.updateOrderStatus(row.id, nextStatus)
  ElMessage.success('订单状态已更新')
  await load()
}

onMounted(load)
</script>
