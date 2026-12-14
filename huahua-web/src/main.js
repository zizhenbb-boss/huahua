const ORDER_STATUS = {
  QUEUING: '排队中',
  UNPAID: '待支付',
  PAID: '已支付',
  CLOSED: '已关闭',
  SOLD_OUT: '已售罄',
  REJECTED: '已拒绝'
}

const state = {
  user: readJson('huahua.user'),
  token: localStorage.getItem('huahua.token') || '',
  skuId: 1001,
  idempotencyKey: ''
}

const $ = (id) => document.getElementById(id)

document.getElementById('baseUrl').value = localStorage.getItem('huahua.baseUrl') || ''
$('baseUrl').addEventListener('change', () => {
  localStorage.setItem('huahua.baseUrl', $('baseUrl').value.trim())
  checkHealth()
})

document.querySelectorAll('.nav-btn').forEach((button) => {
  button.addEventListener('click', () => showTab(button.dataset.tab))
})

$('loginForm').addEventListener('submit', (event) => {
  event.preventDefault()
  login()
})
$('meBtn').addEventListener('click', () => me())
$('logoutBtn').addEventListener('click', logout)
$('batchForm').addEventListener('submit', (event) => {
  event.preventDefault()
  batchTokens()
})
$('productRefresh').addEventListener('click', loadProducts)
$('stockViewBtn').addEventListener('click', () => stockView())
$('stockPreloadBtn').addEventListener('click', () => stockPreload())
$('createProductForm').addEventListener('submit', (event) => {
  event.preventDefault()
  createProduct()
})
$('deductBtn').addEventListener('click', () => stockChange('/product/stock/deduct'))
$('restoreBtn').addEventListener('click', () => stockChange('/product/stock/restore'))
$('newKeyBtn').addEventListener('click', () => {
  state.idempotencyKey = newKey()
  $('idempotencyKey').value = state.idempotencyKey
})
$('orderForm').addEventListener('submit', (event) => {
  event.preventDefault()
  createOrder()
})
$('pollBtn').addEventListener('click', () => pollOrder($('idempotencyKey').value.trim(), false))
$('myOrdersBtn').addEventListener('click', loadMyOrders)
$('orderDetailBtn').addEventListener('click', () => orderAction('detail'))
$('payBtn').addEventListener('click', () => orderAction('pay'))
$('couponBtn').addEventListener('click', loadCoupons)
$('previewForm').addEventListener('submit', (event) => {
  event.preventDefault()
  previewCoupon()
})
$('faultLoadBtn').addEventListener('click', loadFault)
$('faultForm').addEventListener('submit', (event) => {
  event.preventDefault()
  saveFault()
})

state.idempotencyKey = newKey()
$('idempotencyKey').value = state.idempotencyKey
paintSession()
checkHealth()

function showTab(name) {
  document.querySelectorAll('.nav-btn').forEach((button) => {
    button.classList.toggle('active', button.dataset.tab === name)
  })
  document.querySelectorAll('.view').forEach((view) => {
    const active = view.id === `view-${name}`
    view.hidden = !active
    view.classList.toggle('active', active)
  })
}

function paintSession() {
  const box = $('session')
  if (!state.token || !state.user) {
    box.textContent = '未登录'
    box.classList.remove('on')
    return
  }
  box.textContent = `${state.user.username} · ${state.user.userId}`
  box.classList.add('on')
  $('previewUserId').value = state.user.userId
}

function logout() {
  state.token = ''
  state.user = null
  localStorage.removeItem('huahua.token')
  localStorage.removeItem('huahua.user')
  paintSession()
  showTrace('本地', '退出', 200, { code: 200, message: '已清除令牌', data: null }, 0)
}

async function login() {
  const body = await call('POST', '/auth/login', {
    username: $('username').value.trim(),
    password: $('password').value
  })
  if (!body || body.code !== 200 || !body.data) return
  state.token = body.data.token
  state.user = {
    userId: body.data.userId,
    username: body.data.username,
    expireAt: body.data.expireAt
  }
  localStorage.setItem('huahua.token', state.token)
  localStorage.setItem('huahua.user', JSON.stringify(state.user))
  paintSession()
  renderAccount(body.data)
}

async function me() {
  const body = await call('GET', '/auth/me')
  if (body?.code === 200) renderAccount({ ...state.user, ...body.data })
}

async function batchTokens() {
  const count = Number($('batchCount').value || 5)
  const body = await call('POST', `/auth/token/batch?count=${encodeURIComponent(count)}`)
  if (body?.code !== 200) return
  const tokens = body.data?.tokens || []
  renderBox('accountResult', '批量令牌', [
    ['数量', body.data.count],
    ['示例', tokens.slice(0, 3).join('\n') || '无']
  ])
}

async function loadProducts() {
  const body = await call('GET', '/product/list')
  const rows = body?.code === 200 && Array.isArray(body.data) ? body.data : []
  fillRows('productBody', rows, (product) => {
    const tr = document.createElement('tr')
    if (Number(product.id) === Number(state.skuId)) tr.classList.add('selected')
    tr.append(
      cell(`${product.name}  #${product.id}`),
      cell(yuan(product.price)),
      cell(String(product.stock ?? '—')),
      cellBadge(product.status === 1 ? '上架' : '下架', product.status === 1 ? 'ok' : 'bad')
    )
    tr.addEventListener('click', () => selectSku(product.id))
    return tr
  })
  if (body?.code === 200) renderBox('productResult', `共 ${rows.length} 件商品`, [])
}

function selectSku(skuId) {
  state.skuId = skuId
  $('stockSkuId').value = skuId
  $('orderSkuId').value = skuId
  $('previewSkuId').value = skuId
  document.querySelectorAll('#productBody tr').forEach((row) => {
    row.classList.toggle('selected', row.textContent.includes(`#${skuId}`))
  })
}

async function stockView() {
  const skuId = $('stockSkuId').value
  const body = await call('GET', `/product/stock/${skuId}`)
  if (body?.code === 200) renderStock(body.data)
}

async function stockPreload() {
  const skuId = $('stockSkuId').value
  const body = await call('POST', `/product/stock/preload/${skuId}`)
  if (body?.code === 200) renderStock(body.data)
}

async function createProduct() {
  const priceYuan = Number($('productPrice').value)
  const body = await call('POST', '/product', {
    name: $('productName').value.trim(),
    price: Math.round(priceYuan * 100),
    stock: Number($('productStock').value)
  })
  if (body?.code === 200) {
    selectSku(body.data.id)
    await loadProducts()
  }
}

async function stockChange(path) {
  const body = await call('POST', path, {
    skuId: Number($('stockSkuId').value),
    quantity: Number($('stockQty').value),
    orderNo: $('stockOrderNo').value.trim() || null
  })
  if (body?.data) renderStock(body.data)
}

async function createOrder() {
  const idempotencyKey = $('idempotencyKey').value.trim()
  state.idempotencyKey = idempotencyKey
  const body = await call('POST', '/order', {
    skuId: Number($('orderSkuId').value),
    quantity: Number($('orderQty').value),
    idempotencyKey
  })
  if (body?.code !== 200) return
  renderBox('orderResult', '下单已受理', [
    ['消息', body.data.messageId],
    ['幂等键', body.data.idempotencyKey],
    ['状态', labelStatus(body.data.status)]
  ])
  await pollOrder(idempotencyKey, true)
}

async function pollOrder(idempotencyKey, automatic) {
  if (!idempotencyKey) return
  let latest = null
  const rounds = automatic ? 6 : 1
  for (let i = 0; i < rounds; i += 1) {
    latest = await call('GET', `/order/result?idempotencyKey=${encodeURIComponent(idempotencyKey)}`)
    if (latest?.data?.orderNo || latest?.code !== 200) break
    if (i < rounds - 1) await sleep(700)
  }
  if (latest?.code === 200) {
    renderOrderCard(latest.data)
    if (latest.data?.orderNo) $('orderNoInput').value = latest.data.orderNo
    await loadMyOrders()
  }
}

async function loadMyOrders() {
  const body = await call('GET', '/order/my')
  const rows = body?.code === 200 && Array.isArray(body.data) ? body.data : []
  fillRows('orderBody', rows, (order) => {
    const tr = document.createElement('tr')
    tr.append(
      cell(order.orderNo || '—'),
      cell(order.skuId ?? '—'),
      cell(order.quantity ?? '—'),
      cell(yuan(order.payAmount)),
      cell(yuan(order.discountAmount)),
      cellBadge(labelStatus(order.status), badgeKind(order.status)),
      cell(formatTime(order.createTime))
    )
    tr.addEventListener('click', () => {
      if (order.orderNo) $('orderNoInput').value = order.orderNo
      renderOrderCard(order)
    })
    return tr
  })
}

async function orderAction(kind) {
  const orderNo = $('orderNoInput').value.trim()
  if (!orderNo) return
  const path = kind === 'pay' ? `/order/${encodeURIComponent(orderNo)}/pay` : `/order/${encodeURIComponent(orderNo)}`
  const body = await call(kind === 'pay' ? 'POST' : 'GET', path)
  if (body?.code === 200) {
    renderOrderCard(body.data)
    await loadMyOrders()
  }
}

async function loadCoupons() {
  const body = await call('GET', '/marketing/coupon/available')
  const rows = body?.code === 200 && Array.isArray(body.data) ? body.data : []
  fillRows('couponBody', rows, (coupon) => {
    const tr = document.createElement('tr')
    tr.append(
      cell(coupon.name),
      cell(yuan(coupon.thresholdAmount)),
      cell(yuan(coupon.discountAmount)),
      cellBadge(coupon.status === 'AVAILABLE' ? '可用' : coupon.status, coupon.status === 'AVAILABLE' ? 'ok' : 'warn'),
      cell(coupon.userId === 0 ? '平台券' : `用户 ${coupon.userId}`)
    )
    return tr
  })
}

async function previewCoupon() {
  const body = await call('POST', '/marketing/coupon/preview', {
    userId: Number($('previewUserId').value),
    skuId: Number($('previewSkuId').value),
    amount: Math.round(Number($('previewAmount').value) * 100)
  })
  if (body?.code !== 200) return
  const data = body.data
  renderBox('marketingResult', data.degraded ? '营销已降级' : '试算结果', [
    ['券', data.couponName || '无可用券'],
    ['减免', yuan(data.discountAmount)],
    ['降级', data.degraded ? '是' : '否']
  ])
}

async function loadFault() {
  const body = await call('GET', '/marketing/fault')
  if (body?.code === 200) applyFault(body.data)
}

async function saveFault() {
  const body = await call('PUT', '/marketing/fault', {
    mode: $('faultMode').value,
    delayMs: Number($('faultDelay').value)
  })
  if (body?.code === 200) applyFault(body.data)
}

function applyFault(data) {
  $('faultMode').value = data.mode
  $('faultDelay').value = data.delayMs
  renderBox('marketingResult', '当前故障模式', [
    ['模式', data.mode],
    ['延迟', `${data.delayMs} ms`]
  ])
}

function renderAccount(data) {
  renderBox('accountResult', '登录身份', [
    ['用户', data.username],
    ['用户 ID', data.userId],
    ['过期', data.expireAt ? new Date(data.expireAt).toLocaleString() : '—']
  ])
}

function renderStock(data) {
  renderBox('productResult', `商品 ${data.skuId} 库存`, [
    ['数据库', data.dbStock ?? '—'],
    ['Redis', data.redisStock ?? data.remain ?? '未预热']
  ])
}

function renderOrderCard(order) {
  renderBox('orderResult', order.orderNo || '订单尚未落库', [
    ['状态', labelStatus(order.status)],
    ['商品', order.skuId ?? '—'],
    ['数量', order.quantity ?? '—'],
    ['原价', yuan(order.amount)],
    ['优惠', yuan(order.discountAmount)],
    ['应付', yuan(order.payAmount)],
    ['营销降级', order.marketingDegraded == null ? '—' : order.marketingDegraded ? '是' : '否'],
    ['幂等键', order.idempotencyKey || '—']
  ])
}

function renderBox(id, title, pairs) {
  const host = $(id)
  host.replaceChildren()
  const card = document.createElement('div')
  card.className = 'card'
  const heading = document.createElement('h2')
  heading.textContent = title
  card.append(heading)
  const grid = document.createElement('div')
  grid.className = 'kv'
  pairs.forEach(([name, value]) => {
    const dt = document.createElement('span')
    dt.textContent = name
    const dd = document.createElement('strong')
    dd.textContent = value == null || value === '' ? '—' : String(value)
    grid.append(dt, dd)
  })
  if (pairs.length) card.append(grid)
  host.append(card)
}

function fillRows(bodyId, rows, build) {
  const body = $(bodyId)
  body.replaceChildren(...rows.map(build))
}

function cell(text) {
  const td = document.createElement('td')
  td.textContent = text == null ? '—' : String(text)
  return td
}

function cellBadge(text, kind) {
  const td = document.createElement('td')
  const span = document.createElement('span')
  span.className = `badge ${kind}`
  span.textContent = text
  td.append(span)
  return td
}

async function call(method, path, payload) {
  const started = performance.now()
  const headers = { Accept: 'application/json' }
  if (state.token) headers.Authorization = `Bearer ${state.token}`
  const init = { method, headers }
  if (payload !== undefined) {
    headers['Content-Type'] = 'application/json'
    init.body = JSON.stringify(payload)
  }
  let response
  let body
  try {
    response = await fetch(resolveUrl(path), init)
    const text = await response.text()
    body = text ? JSON.parse(text) : { code: response.status, message: response.statusText }
  } catch (error) {
    body = { code: 0, message: error.message || '网络不可用', data: null }
    showTrace(method, path, 0, body, performance.now() - started)
    return body
  }
  if (response.status === 401) {
    state.token = ''
    state.user = null
    localStorage.removeItem('huahua.token')
    localStorage.removeItem('huahua.user')
    paintSession()
  }
  showTrace(method, path, response.status, body, performance.now() - started)
  return body
}

function showTrace(method, path, http, body, ms) {
  const ok = body?.code === 200
  $('traceMeta').textContent = `${method} ${path} · HTTP ${http} · ${Math.round(ms)} ms · ${ok ? '成功' : (body?.message || '失败')}`
  $('traceBody').textContent = JSON.stringify(body, null, 2)
}

async function checkHealth() {
  const dot = $('health')
  try {
    const response = await fetch(resolveUrl('/actuator/health'))
    const body = await response.json()
    const up = body.status === 'UP'
    dot.textContent = up ? '网关正常' : '网关异常'
    dot.className = `health ${up ? 'up' : 'down'}`
  } catch {
    dot.textContent = '网关未连接'
    dot.className = 'health down'
  }
}

function resolveUrl(path) {
  const base = $('baseUrl').value.trim().replace(/\/$/, '')
  return base ? `${base}${path}` : path
}

function yuan(cents) {
  if (cents == null || cents === '') return '—'
  return `¥${(Number(cents) / 100).toFixed(2)}`
}

function labelStatus(status) {
  return ORDER_STATUS[status] || status || '—'
}

function badgeKind(status) {
  if (status === 'PAID') return 'ok'
  if (status === 'UNPAID' || status === 'QUEUING') return 'warn'
  if (status === 'CLOSED' || status === 'SOLD_OUT' || status === 'REJECTED') return 'bad'
  return ''
}

function formatTime(value) {
  if (!value) return '—'
  return String(value).replace('T', ' ').replace(/\.\d+$/, '')
}

function newKey() {
  return `web-${Date.now().toString(36)}-${Math.random().toString(36).slice(2, 8)}`
}

function readJson(key) {
  try {
    return JSON.parse(localStorage.getItem(key) || 'null')
  } catch {
    return null
  }
}

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}
