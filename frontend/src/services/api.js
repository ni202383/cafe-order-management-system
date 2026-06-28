import axios from 'axios'

const client = axios.create({
  baseURL: '/api',
  timeout: 10000
})

client.interceptors.response.use((response) => {
  const payload = response.data
  if (payload && payload.success === false) {
    return Promise.reject(new Error(payload.message || '请求失败'))
  }
  return payload?.data ?? payload
})

export const api = {
  login: (data) => client.post('/auth/login', data),
  categories: () => client.get('/categories'),
  products: (params = {}) => client.get('/products', { params }),
  createProduct: (data) => client.post('/products', data),
  updateProduct: (id, data) => client.put(`/products/${id}`, data),
  updateProductStatus: (id, status) => client.patch(`/products/${id}/status`, null, { params: { status } }),
  deleteProduct: (id) => client.delete(`/products/${id}`),
  orders: (params = {}) => client.get('/orders', { params }),
  orderDetail: (id) => client.get(`/orders/${id}`),
  createOrder: (data) => client.post('/orders', data),
  updateOrderStatus: (id, status) => client.patch(`/orders/${id}/status`, { status }),
  inventoryRecords: () => client.get('/inventory/records'),
  inventoryWarnings: () => client.get('/inventory/warnings'),
  createInventoryRecord: (data) => client.post('/inventory/records', data),
  dashboardStats: () => client.get('/stats/dashboard')
}
