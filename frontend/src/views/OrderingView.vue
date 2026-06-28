<template>
  <div>
    <div class="page-head">
      <div>
        <h1 class="page-title">点单工作台</h1>
        <p class="page-note">这里有咖啡、茶饮、轻食和甜点等等。</p>
      </div>
      <el-input v-model="keyword" placeholder="搜索商品" clearable style="width: 260px" @input="loadProducts" />
    </div>

    <div class="split-grid">
      <section>
        <el-tabs v-model="activeCategory" @tab-change="loadProducts">
          <el-tab-pane label="全部" name="all" />
          <el-tab-pane v-for="category in categories" :key="category.id" :label="category.name" :name="String(category.id)" />
        </el-tabs>
        <div class="product-grid">
          <article v-for="product in products" :key="product.id" class="product-card">
            <img :src="product.imageUrl" :alt="product.name" />
            <div class="product-body">
              <div class="product-title">
                <span>{{ product.name }}</span>
                <span>{{ money(product.price) }}</span>
              </div>
              <p class="product-desc">{{ product.description }}</p>
              <div style="display: flex; justify-content: space-between; align-items: center">
                <span class="status-pill" :class="product.stockQuantity <= product.warningThreshold ? 'danger' : ''">
                  库存 {{ product.stockQuantity }}
                </span>
                <el-button type="primary" size="small" :disabled="product.stockQuantity <= 0" @click="add(product)">
                  加入
                </el-button>
              </div>
            </div>
          </article>
        </div>
      </section>

      <aside class="panel cart-panel">
        <h2 class="section-title">购物车</h2>
        <div v-if="cart.length === 0" class="empty-state">选择商品后提交订单</div>
        <div v-for="line in cart" :key="line.product.id" class="cart-line">
          <div>
            <strong>{{ line.product.name }}</strong>
            <div class="page-note">{{ money(line.product.price) }} × {{ line.quantity }}</div>
          </div>
          <el-input-number v-model="line.quantity" :min="1" :max="line.product.stockQuantity" size="small" />
        </div>

        <el-form label-position="top" style="margin-top: 18px">
          <el-form-item label="顾客备注名">
            <el-input v-model="customerName" placeholder="到店顾客" />
          </el-form-item>
          <el-form-item label="支付方式">
            <el-select v-model="paymentMethod" style="width: 100%">
              <el-option label="微信" value="WECHAT" />
              <el-option label="支付宝" value="ALIPAY" />
              <el-option label="现金" value="CASH" />
              <el-option label="银行卡" value="CARD" />
            </el-select>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="remark" placeholder="少冰、加热、打包等" />
          </el-form-item>
        </el-form>

        <div class="cart-line">
          <strong>合计</strong>
          <strong>{{ money(total) }}</strong>
        </div>
        <el-button type="primary" size="large" style="width: 100%; margin-top: 14px" :disabled="cart.length === 0" @click="submit">
          提交订单
        </el-button>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../services/api'
import { useSessionStore } from '../stores/session'
import { money } from '../utils'

const session = useSessionStore()
const categories = ref([])
const products = ref([])
const cart = ref([])
const activeCategory = ref('all')
const keyword = ref('')
const customerName = ref('')
const paymentMethod = ref('WECHAT')
const remark = ref('')

const total = computed(() =>
  cart.value.reduce((sum, line) => sum + Number(line.product.price) * line.quantity, 0)
)

async function loadProducts() {
  const params = { status: 'ON_SALE', keyword: keyword.value }
  if (activeCategory.value !== 'all') params.categoryId = activeCategory.value
  products.value = await api.products(params)
}

function add(product) {
  const line = cart.value.find((item) => item.product.id === product.id)
  if (line) {
    line.quantity = Math.min(line.quantity + 1, product.stockQuantity)
  } else {
    cart.value.push({ product, quantity: 1 })
  }
}

async function submit() {
  const payload = {
    operatorId: session.user.id,
    customerName: customerName.value || '到店顾客',
    paymentMethod: paymentMethod.value,
    remark: remark.value,
    items: cart.value.map((line) => ({ productId: line.product.id, quantity: line.quantity }))
  }
  const result = await api.createOrder(payload)
  ElMessage.success(`订单 ${result.order.orderNo} 已提交`)
  cart.value = []
  customerName.value = ''
  remark.value = ''
  await loadProducts()
}

onMounted(async () => {
  categories.value = await api.categories()
  await loadProducts()
})
</script>
