import { readFileSync, existsSync } from 'node:fs'
import { join } from 'node:path'
import { fileURLToPath } from 'node:url'

const root = fileURLToPath(new URL('..', import.meta.url))
const checks = [
  ['src/App.vue', ['Cafe Studio', '点单', '库存', '统计']],
  ['src/views/LoginView.vue', ['Cafe Studio', '登录', '暖色']],
  ['src/views/DashboardView.vue', ['今日营收', '低库存', '销售趋势']],
  ['src/views/OrderingView.vue', ['加入', '购物车', '提交订单']],
  ['src/views/InventoryView.vue', ['库存预警', '入库', '出库']],
  ['src/styles.css', ['--cream', '--caramel', '--espresso', '--sage']]
]

const failures = []
for (const [file, needles] of checks) {
  const full = join(root, file)
  if (!existsSync(full)) {
    failures.push(`${file} missing`)
    continue
  }
  const content = readFileSync(full, 'utf8')
  for (const needle of needles) {
    if (!content.includes(needle)) {
      failures.push(`${file} missing "${needle}"`)
    }
  }
}

if (failures.length) {
  console.error(failures.join('\n'))
  process.exit(1)
}

console.log(`UI validation passed with ${checks.length} file groups.`)
