export const statusText = {
  PAID: '已支付',
  PREPARING: '制作中',
  READY: '待取餐',
  COMPLETED: '已完成',
  CANCELLED: '已取消',
  ON_SALE: '上架',
  OFF_SALE: '下架',
  IN: '入库',
  OUT: '出库',
  ADJUST: '调整'
}

export const paymentText = {
  CASH: '现金',
  WECHAT: '微信',
  ALIPAY: '支付宝',
  CARD: '银行卡'
}

export function money(value) {
  return `¥${Number(value || 0).toFixed(2)}`
}

export function statusClass(status) {
  if (status === 'PAID' || status === 'PREPARING') return 'warn'
  if (status === 'CANCELLED' || status === 'OFF_SALE' || status === 'OUT') return 'danger'
  return ''
}
