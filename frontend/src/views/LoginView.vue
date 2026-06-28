<template>
  <div class="login-page">
    <section class="login-visual">
      <div>
        <div class="login-kicker">现代咖啡店暖色工作台</div>
        <h1>轻食咖啡店点单与库存管理系统</h1>
        <p>菜单、订单、库存和销售数据集中处理，门店状态一屏掌握。</p>
      </div>
    </section>
    <section class="login-card">
      <div class="brand">
        <div class="brand-mark">CS</div>
        <div>
          <div class="brand-title" style="color: var(--espresso)">Cafe Studio</div>
          <div class="page-note">登录后进入经营首页</div>
        </div>
      </div>
      <el-form class="login-form" :model="form" label-position="top" @submit.prevent="submit">
        <el-form-item label="账号">
          <el-input v-model="form.username" size="large" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password size="large" />
        </el-form-item>
        <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="submit">
          登录
        </el-button>
      </el-form>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useSessionStore } from '../stores/session'

const router = useRouter()
const session = useSessionStore()
const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})

async function submit() {
  loading.value = true
  try {
    await session.login(form)
    ElMessage.success('登录成功')
    router.push('/')
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  display: grid;
  grid-template-columns: minmax(0, 1.35fr) 460px;
  min-height: 100vh;
  background: var(--cream);
}

.login-visual {
  padding: 54px;
  color: #fff7eb;
  display: flex;
  align-items: end;
  background:
    linear-gradient(90deg, rgba(36, 24, 16, 0.8), rgba(36, 24, 16, 0.18)),
    url("https://images.unsplash.com/photo-1442512595331-e89e73853f31?auto=format&fit=crop&w=1800&q=85") center/cover;
}

.login-visual h1 {
  max-width: 680px;
  font-size: 54px;
  line-height: 1.05;
  margin: 14px 0;
  letter-spacing: 0;
}

.login-visual p {
  max-width: 560px;
  font-size: 17px;
  color: rgba(255, 247, 235, 0.8);
}

.login-kicker {
  font-weight: 700;
  color: #f4c89c;
}

.login-card {
  background: rgba(255, 250, 244, 0.94);
  padding: 52px 42px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  border-left: 1px solid var(--line);
}

.login-form {
  margin-top: 38px;
}

</style>
