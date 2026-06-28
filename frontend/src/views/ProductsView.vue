<template>
  <div>
    <div class="page-head">
      <div>
        <h1 class="page-title">商品管理</h1>
        <p class="page-note">维护可点咖啡、轻食和甜点，低库存阈值会用于库存预警。</p>
      </div>
      <el-button type="primary" @click="openCreate">新增商品</el-button>
    </div>

    <section class="panel">
      <el-table :data="products" height="640">
        <el-table-column label="图片" width="88">
          <template #default="{ row }">
            <img :src="row.imageUrl" :alt="row.name" style="width: 56px; height: 42px; object-fit: cover; border-radius: 6px" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品" min-width="150" />
        <el-table-column prop="categoryName" label="分类" width="90" />
        <el-table-column label="价格" width="90">
          <template #default="{ row }">{{ money(row.price) }}</template>
        </el-table-column>
        <el-table-column label="库存" width="110">
          <template #default="{ row }">
            <span class="status-pill" :class="row.stockQuantity <= row.warningThreshold ? 'danger' : ''">
              {{ row.stockQuantity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <span class="status-pill" :class="statusClass(row.status)">{{ statusText[row.status] }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="说明" min-width="220" />
        <el-table-column label="操作" width="190">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" @click="toggle(row)">{{ row.status === 'ON_SALE' ? '下架' : '上架' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="dialog" :title="editingId ? '编辑商品' : '新增商品'" width="620px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" style="width: 100%">
            <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="form.description" /></el-form-item>
        <el-form-item label="图片"><el-input v-model="form.imageUrl" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="form.stockQuantity" :min="0" /></el-form-item>
        <el-form-item label="预警阈值"><el-input-number v-model="form.warningThreshold" :min="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../services/api'
import { money, statusClass, statusText } from '../utils'

const products = ref([])
const categories = ref([])
const dialog = ref(false)
const editingId = ref(null)
const form = reactive(defaultForm())

function defaultForm() {
  return {
    categoryId: 1,
    name: '',
    description: '',
    price: 28,
    imageUrl: 'https://images.unsplash.com/photo-1509042239860-f550ce710b93?auto=format&fit=crop&w=600&q=80',
    stockQuantity: 10,
    warningThreshold: 5,
    status: 'ON_SALE'
  }
}

function assignForm(data) {
  Object.assign(form, data)
}

async function load() {
  const [categoryData, productData] = await Promise.all([api.categories(), api.products()])
  categories.value = categoryData
  products.value = productData
}

function openCreate() {
  editingId.value = null
  assignForm(defaultForm())
  dialog.value = true
}

function openEdit(row) {
  editingId.value = row.id
  assignForm({
    categoryId: row.categoryId,
    name: row.name,
    description: row.description,
    price: Number(row.price),
    imageUrl: row.imageUrl,
    stockQuantity: row.stockQuantity,
    warningThreshold: row.warningThreshold,
    status: row.status
  })
  dialog.value = true
}

async function save() {
  if (editingId.value) {
    await api.updateProduct(editingId.value, form)
  } else {
    await api.createProduct(form)
  }
  ElMessage.success('商品已保存')
  dialog.value = false
  await load()
}

async function toggle(row) {
  await api.updateProductStatus(row.id, row.status === 'ON_SALE' ? 'OFF_SALE' : 'ON_SALE')
  ElMessage.success('状态已更新')
  await load()
}

onMounted(load)
</script>
