<template>
  <div>
    <div class="page-head">
      <div>
        <h1 class="page-title">库存管理</h1>
        <p class="page-note">入库、出库和盘点调整会写入库存记录。</p>
      </div>
    </div>

    <div class="split-grid">
      <section class="panel">
        <h2 class="section-title">库存预警</h2>
        <el-table :data="warnings" height="260">
          <el-table-column prop="name" label="商品" />
          <el-table-column prop="categoryName" label="分类" width="90" />
          <el-table-column prop="stockQuantity" label="库存" width="90" />
          <el-table-column prop="warningThreshold" label="阈值" width="90" />
        </el-table>
      </section>

      <section class="panel">
        <h2 class="section-title">库存操作</h2>
        <el-form :model="form" label-position="top">
          <el-form-item label="商品">
            <el-select v-model="form.productId" filterable style="width: 100%">
              <el-option v-for="product in products" :key="product.id" :label="product.name" :value="product.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="类型">
            <el-segmented v-model="form.changeType" :options="changeOptions" />
          </el-form-item>
          <el-form-item label="数量">
            <el-input-number v-model="form.quantity" :min="1" />
          </el-form-item>
          <el-form-item label="原因">
            <el-input v-model="form.reason" />
          </el-form-item>
          <el-button type="primary" @click="submit">保存库存记录</el-button>
        </el-form>
      </section>
    </div>

    <section class="panel" style="margin-top: 18px">
      <h2 class="section-title">库存流水</h2>
      <el-table :data="records" height="360">
        <el-table-column prop="createdAt" label="时间" min-width="170" />
        <el-table-column prop="productName" label="商品" min-width="150" />
        <el-table-column label="类型" width="90">
          <template #default="{ row }">
            <span class="status-pill" :class="statusClass(row.changeType)">{{ statusText[row.changeType] }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column label="变化" width="120">
          <template #default="{ row }">{{ row.beforeQuantity }} → {{ row.afterQuantity }}</template>
        </el-table-column>
        <el-table-column prop="reason" label="原因" />
        <el-table-column prop="operatorName" label="操作员" width="100" />
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../services/api'
import { useSessionStore } from '../stores/session'
import { statusClass, statusText } from '../utils'

const session = useSessionStore()
const products = ref([])
const warnings = ref([])
const records = ref([])
const changeOptions = [
  { label: '入库', value: 'IN' },
  { label: '出库', value: 'OUT' },
  { label: '调整', value: 'ADJUST' }
]
const form = reactive({
  productId: null,
  operatorId: session.user?.id,
  changeType: 'IN',
  quantity: 5,
  reason: '门店补货'
})

async function load() {
  const [productData, warningData, recordData] = await Promise.all([
    api.products(),
    api.inventoryWarnings(),
    api.inventoryRecords()
  ])
  products.value = productData
  warnings.value = warningData
  records.value = recordData
  if (!form.productId && productData.length) form.productId = productData[0].id
}

async function submit() {
  await api.createInventoryRecord({ ...form, operatorId: session.user.id })
  ElMessage.success('库存记录已保存')
  await load()
}

onMounted(load)
</script>
