<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import StatusTag from '../components/common/StatusTag.vue'
import WorkbenchPanel from '../components/common/WorkbenchPanel.vue'
import WorkbenchShell from '../components/common/WorkbenchShell.vue'
import WorkbenchStatCard from '../components/common/WorkbenchStatCard.vue'
import { clearStaffSession, getStaffSession } from '../utils/session'
import type { WorkbenchMenuCategory, WorkbenchUserProfile } from '../types/workbench'
import type { CarFromApi } from '../types/cars'
import type { EmployeeProfileFromApi, RentOrderFromApi, ReturnRecordFromApi, ReturnSettleResult } from '../types/auth'
import { deliverOrder, fetchEmployeeMyOrderRecords, fetchEmployeeProfile, fetchEmployeeReturnRecords, fetchManagerCars, fetchOrdersByStatus, searchReturnOrder, settleReturnOrder, updateManagerCarStatus } from '../utils/api'

const router = useRouter()
const activeSection = ref('dashboard')

const categories: WorkbenchMenuCategory[] = [
  {
    title: '工作台',
    items: [{ id: 'dashboard', label: '首页', icon: '首' }],
  },
  {
    title: '订单处理',
    items: [
      { id: 'handover', label: '待交车订单', icon: '交' },
      { id: 'return', label: '待还车订单', icon: '还' },
      { id: 'records', label: '我的订单记录', icon: '记' },
    ],
  },
  {
    title: '还车登记',
    items: [
      { id: 'return-entry', label: '还车录入', icon: '录' },
      { id: 'return-log', label: '还车记录查询', icon: '查' },
    ],
  },
  {
    title: '车辆管理',
    items: [
      { id: 'car-info', label: '车辆信息查询', icon: '车' },
      { id: 'car-status', label: '车辆状态修改', icon: '修' },
    ],
  },
  {
    title: '个人',
    items: [
      { id: 'profile', label: '个人信息', icon: '我' },
      { id: 'password', label: '修改密码', icon: '锁' },
    ],
  },
]

const sectionLabelMap = Object.fromEntries(
  categories.flatMap((category) => category.items.map((item) => [item.id, item.label])),
)

const session = computed(() => getStaffSession('staff'))
const profile = computed<WorkbenchUserProfile>(() => ({
  name: `员工：${session.value?.name ?? '张三'}`,
  subtitle: session.value?.position ?? '工号：EMP001',
  avatarText: session.value?.avatarText ?? '张',
}))
const pageTitle = computed(() => sectionLabelMap[activeSection.value] ?? '工作台概览')

// 从后端动态获取的订单数据
const handoverList   = ref<RentOrderFromApi[]>([])
const returnList     = ref<RentOrderFromApi[]>([])
const ordersLoading  = ref(false)
const ordersError = ref('')
const handoverMessage = ref('')
const deliveringOrderId = ref<number | null>(null)

function formatDateTime(dt: string | null): string {
  if (!dt) return '--'
  return dt.replace('T', ' ').slice(0, 16)
}

// 转换为表格需要的格式
type OrderTableRow = { orderId: number; id: string; customer: string; car: string; plate: string; time: string; status: string }
function toTableRow(o: RentOrderFromApi, timeField: 'start' | 'end'): OrderTableRow {
  return {
    orderId:  o.orderId,
    id:       o.orderNo ?? String(o.orderId),
    customer: o.customerName ?? `用户${o.userId}`,
    car:      `${o.brand ?? ''} ${o.model ?? ''}`.trim() || '--',
    plate:    o.plateNumber ?? '--',
    time:     formatDateTime(timeField === 'start' ? o.rentStartTime : o.rentEndTime),
    status:   o.statusText ?? (o.status === 1 ? '待交车' : o.status === 2 ? '待还车' : '未知'),
  }
}

const handoverPanelKeyword = ref('')
const returnPanelKeyword = ref('')

function matchesOrderPanelKeyword(o: RentOrderFromApi, kw: string): boolean {
  const t = kw.trim().toLowerCase()
  if (!t) return true
  const no = (o.orderNo ?? '').toLowerCase()
  const plate = (o.plateNumber ?? '').replace(/\s/g, '').toLowerCase()
  const name = (o.customerName ?? '').toLowerCase()
  const q = t.replace(/\s/g, '')
  return no.includes(q) || plate.includes(q) || name.includes(t)
}

const handoverOrders = computed(() =>
  handoverList.value
    .filter((o) => matchesOrderPanelKeyword(o, handoverPanelKeyword.value))
    .map((o) => toTableRow(o, 'start')),
)
const returnOrders = computed(() =>
  returnList.value
    .filter((o) => matchesOrderPanelKeyword(o, returnPanelKeyword.value))
    .map((o) => toTableRow(o, 'end')),
)

const dashboardStats = computed(() => [
  { title: '待交车订单', value: String(handoverList.value.length), icon: '交', tone: 'blue' as const },
  { title: '待还车订单', value: String(returnList.value.length),   icon: '还', tone: 'gold' as const },
])

async function loadOrders() {
  ordersLoading.value = true
  ordersError.value = ''
  try {
    const [h, r] = await Promise.all([
      fetchOrdersByStatus(1),
      fetchOrdersByStatus(2),
    ])
    handoverList.value = h
    returnList.value = r
  } catch (e) {
    ordersError.value = e instanceof Error ? e.message : '订单数据加载失败'
  } finally {
    ordersLoading.value = false
  }
}

const myRecordsList = ref<RentOrderFromApi[]>([])
const recordsLoading = ref(false)
const recordsError = ref('')
const recordsKeyword = ref('')

async function loadMyRecords() {
  const eid = session.value?.employeeId
  if (!eid) {
    recordsError.value = '未获取到登录员工信息，请重新登录后再试'
    myRecordsList.value = []
    return
  }
  recordsLoading.value = true
  recordsError.value = ''
  try {
    myRecordsList.value = await fetchEmployeeMyOrderRecords({
      employeeId: eid,
      keyword: recordsKeyword.value.trim() || undefined,
      page: 1,
      size: 100,
    })
  } catch (e) {
    recordsError.value = e instanceof Error ? e.message : '订单记录加载失败'
    myRecordsList.value = []
  } finally {
    recordsLoading.value = false
  }
}

function resetRecordsSearch() {
  recordsKeyword.value = ''
  void loadMyRecords()
}

const returnLogList = ref<ReturnRecordFromApi[]>([])
const returnLogLoading = ref(false)
const returnLogError = ref('')
const returnLogKeyword = ref('')

async function loadReturnLogs() {
  const eid = session.value?.employeeId
  if (!eid) {
    returnLogError.value = '未获取到登录员工信息，请重新登录后再试'
    returnLogList.value = []
    return
  }
  returnLogLoading.value = true
  returnLogError.value = ''
  try {
    returnLogList.value = await fetchEmployeeReturnRecords({
      employeeId: eid,
      keyword: returnLogKeyword.value.trim() || undefined,
      page: 1,
      size: 100,
    })
  } catch (e) {
    returnLogError.value = e instanceof Error ? e.message : '还车记录加载失败'
    returnLogList.value = []
  } finally {
    returnLogLoading.value = false
  }
}

function resetReturnLogSearch() {
  returnLogKeyword.value = ''
  void loadReturnLogs()
}

function formatMileageKm(v: number): string {
  const n = Number(v)
  if (Number.isNaN(n)) return '--'
  return n.toLocaleString(undefined, { maximumFractionDigits: 1 })
}

function returnCheckSummary(damageFee: number, overdueDays: number): string {
  const d = Number(damageFee)
  const o = Number(overdueDays)
  const damagePart = d > 0 ? `车损 ¥${d.toLocaleString()}` : '无车损'
  const overduePart = o > 0 ? `逾期 ${o} 天` : '未逾期'
  return `${damagePart} · ${overduePart}`
}

function returnCheckVariant(damageFee: number, overdueDays: number): 'success' | 'danger' | 'pending' {
  const o = Number(overdueDays)
  const d = Number(damageFee)
  if (o > 0) return 'pending'
  if (d > 0) return 'danger'
  return 'success'
}

async function handleDeliverOrder(orderId: number) {
  deliveringOrderId.value = orderId
  ordersError.value = ''
  handoverMessage.value = ''
  try {
    await deliverOrder(orderId)
    handoverMessage.value = '交车确认成功，订单已进入租赁中'
    await loadOrders()
  } catch (e) {
    ordersError.value = e instanceof Error ? e.message : '确认交车失败'
  } finally {
    deliveringOrderId.value = null
  }
}

// 员工个人信息
const empProfile = ref<EmployeeProfileFromApi | null>(null)

async function loadEmployeeProfile() {
  if (!session.value?.employeeId) return
  try {
    empProfile.value = await fetchEmployeeProfile(session.value.employeeId)
  } catch {
    // 加载失败时使用 session 中的基本信息
  }
}

onMounted(() => {
  void loadOrders()
  void loadEmployeeProfile()
})

watch(
  () => activeSection.value,
  (sec) => {
    if (sec === 'handover' || sec === 'return') {
      void loadOrders()
    }
    if (sec === 'records') {
      void loadMyRecords()
    }
    if (sec === 'return-log') {
      void loadReturnLogs()
    }
    if (sec === 'car-info' || sec === 'car-status') {
      void loadCarList()
    }
  },
)

/** 从待还车列表进入还车录入并自动按订单号查询 */
async function goProcessReturn(orderNo: string) {
  returnSearchOrderNo.value = orderNo
  returnSearchPhone.value = ''
  returnSearchError.value = ''
  returnFoundOrder.value = null
  settleResult.value = null
  showSettleModal.value = false
  activeSection.value = 'return-entry'
  await nextTick()
  await doReturnSearch()
}

// ── 还车录入 ──
const returnSearchPhone   = ref('')
const returnSearchOrderNo = ref('')
const returnSearching     = ref(false)
const returnSearchError   = ref('')
const returnFoundOrder    = ref<RentOrderFromApi | null>(null)
const returnMileage       = ref('')
const returnDamageCost    = ref('')
const returnRemark        = ref('')

const settleResult   = ref<ReturnSettleResult | null>(null)
const showSettleModal = ref(false)
const settling       = ref(false)

function formatDT(dt: string | null): string {
  if (!dt) return '--'
  return dt.replace('T', ' ').slice(0, 16)
}

async function doReturnSearch() {
  const phone = returnSearchPhone.value.trim()
  const orderNo = returnSearchOrderNo.value.trim()
  if (!phone && !orderNo) {
    returnSearchError.value = '请输入用户手机号或订单号'
    return
  }
  returnSearching.value = true
  returnSearchError.value = ''
  returnFoundOrder.value = null
  try {
    returnFoundOrder.value = await searchReturnOrder({ phone: phone || undefined, orderNo: orderNo || undefined })
  } catch (e) {
    returnSearchError.value = e instanceof Error ? e.message : '未找到符合条件的订单'
  } finally {
    returnSearching.value = false
  }
}

function resetReturnForm() {
  returnSearchPhone.value = ''
  returnSearchOrderNo.value = ''
  returnFoundOrder.value = null
  returnSearchError.value = ''
  returnMileage.value = ''
  returnDamageCost.value = ''
  returnRemark.value = ''
  settleResult.value = null
  showSettleModal.value = false
}

async function doSettle() {
  if (!returnFoundOrder.value) return
  const mileage = Number(returnMileage.value)
  const damage = Number(returnDamageCost.value) || 0
  if (!mileage || mileage <= 0) {
    returnSearchError.value = '请输入有效的还车里程数'
    return
  }
  settling.value = true
  returnSearchError.value = ''
  try {
    settleResult.value = await settleReturnOrder({
      orderId: returnFoundOrder.value.orderId,
      currentMileage: mileage,
      damageCost: damage,
      remark: returnRemark.value.trim(),
    })
    showSettleModal.value = true
    if (session.value?.employeeId) {
      void loadReturnLogs()
      void loadMyRecords()
    }
  } catch (e) {
    returnSearchError.value = e instanceof Error ? e.message : '结算计算失败'
  } finally {
    settling.value = false
  }
}

function closeSettleModal() {
  showSettleModal.value = false
}

// ── 车辆列表（信息查询 + 状态修改共用）──
const carList = ref<CarFromApi[]>([])
const carListLoading = ref(false)
const carListError = ref('')
const carListKeyword = ref('')
const carStatusSaveError = ref('')
const savingCarId = ref<number | null>(null)

/** 每辆车在「状态修改」页的草稿：status + 当前里程 */
const carEditForms = reactive<Record<number, { status: number; mileage: number }>>({})

function syncCarEditForms() {
  carList.value.forEach((c) => {
    carEditForms[c.id] = {
      status: c.status,
      mileage: Number(c.currentMileage ?? 0),
    }
  })
}

async function loadCarList() {
  carListLoading.value = true
  carListError.value = ''
  try {
    carList.value = await fetchManagerCars()
    syncCarEditForms()
  } catch (e) {
    carListError.value = e instanceof Error ? e.message : '车辆列表加载失败'
    carList.value = []
  } finally {
    carListLoading.value = false
  }
}

function resetCarListKeyword() {
  carListKeyword.value = ''
}

const filteredCarList = computed(() => {
  const kw = carListKeyword.value.trim().toLowerCase().replace(/\s/g, '')
  if (!kw) return carList.value
  return carList.value.filter((c) => {
    const blob = `${c.brand ?? ''} ${c.model ?? ''} ${c.plateNumber ?? ''}`.toLowerCase().replace(/\s/g, '')
    return blob.includes(kw)
  })
})

function carStatusText(status: number): string {
  if (status === 1) return '可租'
  if (status === 2) return '已租'
  if (status === 3) return '维修中'
  return `状态${status}`
}

function carStatusTagVariant(status: number): 'success' | 'warning' | 'danger' | 'pending' | 'info' {
  if (status === 1) return 'success'
  if (status === 2) return 'warning'
  if (status === 3) return 'danger'
  return 'info'
}

async function saveCarStatus(carId: number) {
  const form = carEditForms[carId]
  if (!form) return
  carStatusSaveError.value = ''
  savingCarId.value = carId
  try {
    const mileage = Number(form.mileage)
    await updateManagerCarStatus(carId, {
      status: form.status,
      currentMileage: Number.isFinite(mileage) ? mileage : undefined,
    })
    await loadCarList()
  } catch (e) {
    carStatusSaveError.value = e instanceof Error ? e.message : '保存失败'
  } finally {
    savingCarId.value = null
  }
}

type MyRecordRow = {
  orderId: number
  orderNo: string
  customer: string
  car: string
  plate: string
  rentStart: string
  rentEnd: string
  amount: string
  status: string
}

const myRecordRows = computed<MyRecordRow[]>(() =>
  myRecordsList.value.map((o) => ({
    orderId: o.orderId,
    orderNo: o.orderNo ?? String(o.orderId),
    customer: o.customerName ?? `用户${o.userId}`,
    car: `${o.brand ?? ''} ${o.model ?? ''}`.trim() || '--',
    plate: o.plateNumber ?? '--',
    rentStart: formatDateTime(o.rentStartTime),
    rentEnd: formatDateTime(o.rentEndTime),
    amount: o.totalAmount != null ? `¥${Number(o.totalAmount).toLocaleString()}` : '--',
    status: o.statusText ?? '已完成',
  })),
)

const toStatusVariant = (label: string) => {
  if (label.includes('完好') || label.includes('空闲') || label.includes('已完成') || label.includes('可租')) {
    return 'success'
  }

  if (label.includes('划痕') || label.includes('维修')) {
    return 'danger'
  }

  if (label.includes('已租')) {
    return 'warning'
  }

  if (label.includes('待') || label.includes('处理') || label.includes('预定')) {
    return 'pending'
  }

  return 'info'
}

const jumpTo = (sectionId: string) => {
  activeSection.value = sectionId
}

const logout = async () => {
  clearStaffSession('staff')
  await router.push('/employee-login')
}
</script>

<template>
  <WorkbenchShell
    :title="pageTitle"
    :categories="categories"
    :active-section="activeSection"
    :profile="profile"
    :notification-count="3"
    @select="activeSection = $event"
    @logout="logout"
  >
    <section
      v-if="activeSection === 'dashboard'"
      class="section-stack"
    >
      <div class="dashboard-grid">
        <WorkbenchStatCard
          v-for="stat in dashboardStats"
          :key="stat.title"
          :title="stat.title"
          :value="stat.value"
          :icon="stat.icon"
          :tone="stat.tone"
          @select="jumpTo(stat.title === '待交车订单' ? 'handover' : 'return')"
        />
      </div>

      <WorkbenchPanel title="快捷操作">
        <div class="quick-actions">
          <button
            class="action-btn btn-primary"
            @click="jumpTo('return-entry')"
          >
            快速还车录入
          </button>
          <button
            class="action-btn btn-outline"
            @click="jumpTo('car-info')"
          >
            查车辆状态
          </button>
        </div>
      </WorkbenchPanel>
    </section>

    <WorkbenchPanel
      v-else-if="activeSection === 'handover'"
      title="待交车订单"
    >
      <template #actions>
        <input
          v-model="handoverPanelKeyword"
          class="search-box"
          type="text"
          placeholder="搜索订单号/车牌/客户..."
        >
        <button
          type="button"
          class="action-btn btn-outline"
          :disabled="ordersLoading"
          @click="loadOrders"
        >
          {{ ordersLoading ? '刷新中...' : '刷新' }}
        </button>
      </template>
      <div
        v-if="ordersLoading"
        class="placeholder-card"
      >
        正在加载订单数据...
      </div>
      <div
        v-else-if="ordersError"
        class="return-error"
      >
        {{ ordersError }}
      </div>
      <template v-else>
        <div
          v-if="handoverMessage"
          class="handover-success"
        >
          {{ handoverMessage }}
        </div>
        <div
          v-if="handoverList.length === 0"
          class="placeholder-card"
        >
          暂无待交车订单
        </div>
        <div
          v-else-if="handoverOrders.length === 0"
          class="placeholder-card"
        >
          无符合搜索条件的订单，请调整关键词或点击刷新
        </div>
        <table
          v-else
          class="data-table"
        >
          <thead>
            <tr>
              <th>订单号</th>
              <th>客户姓名</th>
              <th>车型</th>
              <th>车牌号</th>
              <th>取车时间</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="order in handoverOrders"
              :key="order.id"
            >
              <td>{{ order.id }}</td>
              <td>{{ order.customer }}</td>
              <td>{{ order.car }}</td>
              <td>{{ order.plate }}</td>
              <td>{{ order.time }}</td>
              <td><StatusTag :variant="toStatusVariant(order.status)" :label="order.status" /></td>
              <td>
                <button
                  class="action-btn btn-primary"
                  :disabled="deliveringOrderId === order.orderId"
                  @click="handleDeliverOrder(order.orderId)"
                >
                  {{ deliveringOrderId === order.orderId ? '处理中...' : '确认交车' }}
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </template>
    </WorkbenchPanel>

    <WorkbenchPanel
      v-else-if="activeSection === 'return'"
      title="待还车订单"
    >
      <template #actions>
        <input
          v-model="returnPanelKeyword"
          class="search-box"
          type="text"
          placeholder="搜索订单号/车牌/客户..."
        >
        <button
          type="button"
          class="action-btn btn-outline"
          :disabled="ordersLoading"
          @click="loadOrders"
        >
          {{ ordersLoading ? '刷新中...' : '刷新' }}
        </button>
      </template>
      <div
        v-if="ordersLoading"
        class="placeholder-card"
      >
        正在加载订单数据...
      </div>
      <div
        v-else-if="ordersError"
        class="return-error"
      >
        {{ ordersError }}
      </div>
      <div
        v-else-if="returnList.length === 0"
        class="placeholder-card"
      >
        暂无待还车订单
      </div>
      <div
        v-else-if="returnOrders.length === 0"
        class="placeholder-card"
      >
        无符合搜索条件的订单，请调整关键词或点击刷新
      </div>
      <table
        v-else
        class="data-table"
      >
        <thead>
          <tr>
            <th>订单号</th>
            <th>客户姓名</th>
            <th>车型</th>
            <th>车牌号</th>
            <th>应还时间</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="order in returnOrders"
            :key="order.id"
          >
            <td>{{ order.id }}</td>
            <td>{{ order.customer }}</td>
            <td>{{ order.car }}</td>
            <td>{{ order.plate }}</td>
            <td>{{ order.time }}</td>
            <td><StatusTag :variant="toStatusVariant(order.status)" :label="order.status" /></td>
            <td>
              <button
                type="button"
                class="action-btn btn-primary"
                :disabled="returnSearching"
                @click="goProcessReturn(order.id)"
              >
                办理还车
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </WorkbenchPanel>

    <WorkbenchPanel
      v-else-if="activeSection === 'return-entry'"
      title="还车信息录入"
    >
      <!-- 搜索区域 -->
      <div class="form-grid">
        <div>
          <label class="field-label">用户手机号</label>
          <input
            v-model="returnSearchPhone"
            class="search-box search-box--full"
            type="text"
            placeholder="输入用户手机号查询待还车订单"
            @keyup.enter="doReturnSearch"
          >
        </div>
        <div>
          <label class="field-label">订单号</label>
          <input
            v-model="returnSearchOrderNo"
            class="search-box search-box--full"
            type="text"
            placeholder="或直接输入订单号查询"
            @keyup.enter="doReturnSearch"
          >
        </div>
      </div>
      <div class="button-row">
        <button
          class="action-btn btn-primary"
          :disabled="returnSearching"
          @click="doReturnSearch"
        >
          {{ returnSearching ? '查询中...' : '查询订单' }}
        </button>
        <button
          class="action-btn btn-outline"
          @click="resetReturnForm"
        >
          重置
        </button>
      </div>

      <!-- 错误提示 -->
      <div
        v-if="returnSearchError"
        class="return-error"
      >
        {{ returnSearchError }}
      </div>

      <!-- 查询到的订单详情 -->
      <div
        v-if="returnFoundOrder"
        class="return-detail-section"
      >
        <div class="return-detail-title">订单详情</div>
        <table class="data-table">
          <tbody>
            <tr>
              <td class="detail-label">订单号</td>
              <td>{{ returnFoundOrder.orderNo }}</td>
              <td class="detail-label">订单状态</td>
              <td><StatusTag :variant="toStatusVariant(returnFoundOrder.statusText ?? '待还车')" :label="returnFoundOrder.statusText ?? '待还车'" /></td>
            </tr>
            <tr>
              <td class="detail-label">客户姓名</td>
              <td>{{ returnFoundOrder.customerName ?? '--' }}</td>
              <td class="detail-label">客户手机</td>
              <td>{{ returnFoundOrder.customerPhone ?? '--' }}</td>
            </tr>
            <tr>
              <td class="detail-label">车辆</td>
              <td>{{ returnFoundOrder.brand }} {{ returnFoundOrder.model }}</td>
              <td class="detail-label">车牌号</td>
              <td>{{ returnFoundOrder.plateNumber ?? '--' }}</td>
            </tr>
            <tr>
              <td class="detail-label">日租金</td>
              <td>¥{{ returnFoundOrder.dailyRent ?? '--' }}/天</td>
              <td class="detail-label">订单总额</td>
              <td class="amount-highlight">¥{{ Number(returnFoundOrder.totalAmount).toLocaleString() }}</td>
            </tr>
            <tr>
              <td class="detail-label">取车时间</td>
              <td>{{ formatDT(returnFoundOrder.rentStartTime) }}</td>
              <td class="detail-label">应还时间</td>
              <td>{{ formatDT(returnFoundOrder.rentEndTime) }}</td>
            </tr>
          </tbody>
        </table>

        <!-- 还车录入表单 -->
        <div class="return-detail-title" style="margin-top: 24px;">还车登记</div>
        <div class="form-grid">
          <div>
            <label class="field-label">已行驶里程 (km)</label>
            <input
              v-model="returnMileage"
              class="search-box search-box--full"
              type="number"
              placeholder="请输入本次还车的里程数"
            >
          </div>
          <div>
            <label class="field-label">车损赔偿 (元)</label>
            <input
              v-model="returnDamageCost"
              class="search-box search-box--full"
              type="number"
              placeholder="无车损填 0"
            >
          </div>
          <div style="grid-column: 1 / -1;">
            <label class="field-label">备注</label>
            <textarea
              v-model="returnRemark"
              class="text-area"
              placeholder="车辆状况、特殊情况等补充说明"
            ></textarea>
          </div>
        </div>
        <div class="button-row">
          <button
            class="action-btn btn-primary"
            :disabled="settling"
            @click="doSettle"
          >
            {{ settling ? '结算中...' : '确认还车' }}
          </button>
        </div>
      </div>
    </WorkbenchPanel>

    <WorkbenchPanel
      v-else-if="activeSection === 'return-log'"
      title="还车记录查询"
    >
      <template #actions>
        <input
          v-model="returnLogKeyword"
          class="search-box"
          type="text"
          placeholder="搜索订单号/车牌/客户..."
          @keyup.enter="loadReturnLogs"
        >
        <button
          type="button"
          class="action-btn btn-outline"
          :disabled="returnLogLoading"
          @click="loadReturnLogs"
        >
          {{ returnLogLoading ? '查询中...' : '搜索' }}
        </button>
        <button
          type="button"
          class="action-btn btn-outline"
          :disabled="returnLogLoading"
          @click="resetReturnLogSearch"
        >
          重置
        </button>
        <button
          type="button"
          class="action-btn btn-outline"
          :disabled="returnLogLoading"
          @click="loadReturnLogs"
        >
          {{ returnLogLoading ? '刷新中...' : '刷新' }}
        </button>
      </template>
      <p class="records-hint">
        展示您在系统中登记的还车记录（returnrecord，与订单经办 emp_id 一致）；最多显示最近 100 条。
      </p>
      <div
        v-if="returnLogLoading"
        class="placeholder-card"
      >
        正在加载还车记录...
      </div>
      <div
        v-else-if="returnLogError"
        class="return-error"
      >
        {{ returnLogError }}
      </div>
      <div
        v-else-if="returnLogList.length === 0 && !returnLogKeyword.trim()"
        class="placeholder-card"
      >
        暂无还车登记记录
      </div>
      <div
        v-else-if="returnLogList.length === 0"
        class="placeholder-card"
      >
        无符合搜索条件的记录，请调整关键词或点击重置
      </div>
      <table
        v-else
        class="data-table"
      >
        <thead>
          <tr>
            <th>记录号</th>
            <th>订单号</th>
            <th>客户</th>
            <th>车型</th>
            <th>车牌</th>
            <th>还车时间</th>
            <th>还车里程(km)</th>
            <th>车损(元)</th>
            <th>逾期(天)</th>
            <th>检查结果</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="log in returnLogList"
            :key="log.id"
          >
            <td>{{ log.id }}</td>
            <td>{{ log.orderNo ?? '--' }}</td>
            <td>{{ log.customerName ?? `用户${log.userId}` }}</td>
            <td>{{ `${log.brand ?? ''} ${log.model ?? ''}`.trim() || '--' }}</td>
            <td>{{ log.plateNumber ?? '--' }}</td>
            <td>{{ formatDateTime(log.returnTime) }}</td>
            <td>{{ formatMileageKm(log.mileage) }}</td>
            <td>{{ Number(log.damageFee) > 0 ? `¥${Number(log.damageFee).toLocaleString()}` : '—' }}</td>
            <td>{{ Number(log.overdueDays) > 0 ? log.overdueDays : '—' }}</td>
            <td>
              <StatusTag
                :variant="returnCheckVariant(log.damageFee, log.overdueDays)"
                :label="returnCheckSummary(log.damageFee, log.overdueDays)"
              />
            </td>
          </tr>
        </tbody>
      </table>
    </WorkbenchPanel>

    <WorkbenchPanel
      v-else-if="activeSection === 'car-info'"
      title="车辆信息查询"
    >
      <template #actions>
        <input
          v-model="carListKeyword"
          class="search-box"
          type="text"
          placeholder="筛选品牌/型号/车牌..."
        >
        <button
          type="button"
          class="action-btn btn-outline"
          :disabled="carListLoading"
          @click="resetCarListKeyword"
        >
          重置筛选
        </button>
        <button
          type="button"
          class="action-btn btn-outline"
          :disabled="carListLoading"
          @click="loadCarList"
        >
          {{ carListLoading ? '刷新中...' : '刷新' }}
        </button>
      </template>
      <p class="records-hint">
        数据来自接口 GET /api/cars，与库存一致；本地输入为前端筛选。
      </p>
      <div
        v-if="carListLoading"
        class="placeholder-card"
      >
        正在加载车辆信息...
      </div>
      <div
        v-else-if="carListError"
        class="return-error"
      >
        {{ carListError }}
      </div>
      <div
        v-else-if="filteredCarList.length === 0"
        class="placeholder-card"
      >
        {{ carList.length === 0 ? '暂无车辆数据' : '无符合筛选条件的车辆' }}
      </div>
      <table
        v-else
        class="data-table"
      >
        <thead>
          <tr>
            <th>车牌</th>
            <th>品牌</th>
            <th>型号</th>
            <th>日租金</th>
            <th>当前里程(km)</th>
            <th>车型</th>
            <th>能源</th>
            <th>座位</th>
            <th>状态</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="car in filteredCarList"
            :key="car.id"
          >
            <td>{{ car.plateNumber }}</td>
            <td>{{ car.brand }}</td>
            <td>{{ car.model }}</td>
            <td>¥{{ Number(car.dailyRent).toLocaleString() }}</td>
            <td>{{ car.currentMileage != null ? Number(car.currentMileage).toLocaleString() : '—' }}</td>
            <td>{{ car.carType || '—' }}</td>
            <td>{{ car.energyType || '—' }}</td>
            <td>{{ car.seatCount ?? '—' }}</td>
            <td>
              <StatusTag
                :variant="carStatusTagVariant(car.status)"
                :label="carStatusText(car.status)"
              />
            </td>
          </tr>
        </tbody>
      </table>
    </WorkbenchPanel>

    <WorkbenchPanel
      v-else-if="activeSection === 'car-status'"
      title="车辆状态修改"
    >
      <template #actions>
        <input
          v-model="carListKeyword"
          class="search-box"
          type="text"
          placeholder="筛选品牌/型号/车牌..."
        >
        <button
          type="button"
          class="action-btn btn-outline"
          :disabled="carListLoading"
          @click="resetCarListKeyword"
        >
          重置筛选
        </button>
        <button
          type="button"
          class="action-btn btn-outline"
          :disabled="carListLoading"
          @click="loadCarList"
        >
          {{ carListLoading ? '刷新中...' : '刷新' }}
        </button>
      </template>
      <p class="records-hint">
        修改车辆状态与当前里程后点击「保存」提交（PUT /api/cars/:id/status）。状态：1 可租、2 已租、3 维修中。
      </p>
      <div
        v-if="carStatusSaveError"
        class="return-error"
      >
        {{ carStatusSaveError }}
      </div>
      <div
        v-if="carListLoading"
        class="placeholder-card"
      >
        正在加载车辆信息...
      </div>
      <div
        v-else-if="carListError"
        class="return-error"
      >
        {{ carListError }}
      </div>
      <div
        v-else-if="filteredCarList.length === 0"
        class="placeholder-card"
      >
        {{ carList.length === 0 ? '暂无车辆数据' : '无符合筛选条件的车辆' }}
      </div>
      <table
        v-else
        class="data-table data-table--car-status"
      >
        <thead>
          <tr>
            <th>车牌</th>
            <th>车型</th>
            <th>当前状态</th>
            <th>新状态</th>
            <th>当前里程(km)</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <template
            v-for="car in filteredCarList"
            :key="`edit-${car.id}`"
          >
            <tr v-if="carEditForms[car.id]">
              <td>{{ car.plateNumber }}</td>
              <td>{{ car.brand }} {{ car.model }}</td>
              <td>
                <StatusTag
                  :variant="carStatusTagVariant(car.status)"
                  :label="carStatusText(car.status)"
                />
              </td>
              <td>
                <select
                  v-model.number="carEditForms[car.id].status"
                  class="search-box car-status-select"
                >
                  <option :value="1">
                    可租
                  </option>
                  <option :value="2">
                    已租
                  </option>
                  <option :value="3">
                    维修中
                  </option>
                </select>
              </td>
              <td>
                <input
                  v-model.number="carEditForms[car.id].mileage"
                  class="search-box car-mileage-input"
                  type="number"
                  min="0"
                  step="1"
                >
              </td>
              <td>
                <button
                  type="button"
                  class="action-btn btn-primary"
                  :disabled="savingCarId === car.id"
                  @click="saveCarStatus(car.id)"
                >
                  {{ savingCarId === car.id ? '保存中...' : '保存' }}
                </button>
              </td>
            </tr>
          </template>
        </tbody>
      </table>
    </WorkbenchPanel>

    <WorkbenchPanel
      v-else-if="activeSection === 'records'"
      title="我的订单记录"
    >
      <template #actions>
        <input
          v-model="recordsKeyword"
          class="search-box"
          type="text"
          placeholder="搜索订单号/车牌/客户..."
          @keyup.enter="loadMyRecords"
        >
        <button
          type="button"
          class="action-btn btn-outline"
          :disabled="recordsLoading"
          @click="loadMyRecords"
        >
          {{ recordsLoading ? '查询中...' : '搜索' }}
        </button>
        <button
          type="button"
          class="action-btn btn-outline"
          :disabled="recordsLoading"
          @click="resetRecordsSearch"
        >
          重置
        </button>
        <button
          type="button"
          class="action-btn btn-outline"
          :disabled="recordsLoading"
          @click="loadMyRecords"
        >
          {{ recordsLoading ? '刷新中...' : '刷新' }}
        </button>
      </template>
      <p class="records-hint">
        展示与您相关的已完结订单（状态为已完成，或已有还车登记）；经办以订单 emp_id 或还车记录 emp_id 为准。列表最多 100 条。
      </p>
      <div
        v-if="recordsLoading"
        class="placeholder-card"
      >
        正在加载订单记录...
      </div>
      <div
        v-else-if="recordsError"
        class="return-error"
      >
        {{ recordsError }}
      </div>
      <div
        v-else-if="myRecordRows.length === 0 && !recordsKeyword.trim()"
        class="placeholder-card"
      >
        暂无本人经办的已完成订单
      </div>
      <div
        v-else-if="myRecordRows.length === 0"
        class="placeholder-card"
      >
        无符合搜索条件的记录，请调整关键词或点击重置
      </div>
      <table
        v-else
        class="data-table"
      >
        <thead>
          <tr>
            <th>订单号</th>
            <th>客户</th>
            <th>车型</th>
            <th>车牌</th>
            <th>起租时间</th>
            <th>预计还车</th>
            <th>订单金额</th>
            <th>状态</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="record in myRecordRows"
            :key="record.orderId"
          >
            <td>{{ record.orderNo }}</td>
            <td>{{ record.customer }}</td>
            <td>{{ record.car }}</td>
            <td>{{ record.plate }}</td>
            <td>{{ record.rentStart }}</td>
            <td>{{ record.rentEnd }}</td>
            <td>{{ record.amount }}</td>
            <td><StatusTag :variant="toStatusVariant(record.status)" :label="record.status" /></td>
          </tr>
        </tbody>
      </table>
    </WorkbenchPanel>

    <WorkbenchPanel
      v-else-if="activeSection === 'profile'"
      title="个人基本信息"
    >
      <div class="profile-card">
        <div class="profile-summary">
          <div class="profile-avatar-large">{{ profile.avatarText }}</div>
          <div>
            <h4>{{ empProfile?.name ?? session?.name ?? '员工' }}</h4>
            <p>{{ empProfile?.position ?? session?.position ?? '门店员工' }}</p>
          </div>
        </div>
        <div class="form-grid">
          <div><label class="field-label">手机号</label><input class="search-box search-box--full" type="text" readonly :value="empProfile?.phone ?? session?.phone ?? '--'"></div>
          <div><label class="field-label">工号</label><input class="search-box search-box--full" type="text" readonly :value="empProfile?.empNo ?? '--'"></div>
          <div><label class="field-label">所属网点</label><input class="search-box search-box--full" type="text" readonly :value="empProfile?.branchLocation ?? '未分配网点'"></div>
          <div><label class="field-label">岗位</label><input class="search-box search-box--full" type="text" readonly :value="empProfile?.position ?? session?.position ?? '--'"></div>
        </div>
      </div>
    </WorkbenchPanel>

    <WorkbenchPanel
      v-else
      title="修改登录密码"
    >
      <div class="form-grid">
        <div><label class="field-label">当前密码</label><input class="search-box search-box--full" type="password" placeholder="请输入当前密码"></div>
        <div><label class="field-label">新密码</label><input class="search-box search-box--full" type="password" placeholder="请输入新密码"></div>
        <div><label class="field-label">确认密码</label><input class="search-box search-box--full" type="password" placeholder="请再次输入新密码"></div>
      </div>
      <div class="button-row">
        <button class="action-btn btn-primary">更新密码</button>
      </div>
    </WorkbenchPanel>
  </WorkbenchShell>

  <Teleport to="body">
    <div
      v-if="showSettleModal && settleResult"
      class="settle-backdrop"
      @click.self="closeSettleModal"
    >
      <div class="settle-modal">
        <div class="settle-header">
          <h3>还车结算单</h3>
          <button class="settle-close" @click="closeSettleModal">&times;</button>
        </div>

        <div class="settle-body">
          <div class="settle-info-section">
            <div class="settle-section-title">订单信息</div>
            <div class="settle-info-grid">
              <div class="settle-info-item">
                <span class="settle-label">订单号</span>
                <span>{{ settleResult.orderNo }}</span>
              </div>
              <div class="settle-info-item">
                <span class="settle-label">客户</span>
                <span>{{ settleResult.customerName }}</span>
              </div>
              <div class="settle-info-item">
                <span class="settle-label">车辆</span>
                <span>{{ settleResult.brand }} {{ settleResult.model }}</span>
              </div>
              <div class="settle-info-item">
                <span class="settle-label">车牌号</span>
                <span>{{ settleResult.plateNumber }}</span>
              </div>
            </div>
          </div>

          <div class="settle-info-section">
            <div class="settle-section-title">里程计算</div>
            <div class="settle-info-grid">
              <div class="settle-info-item">
                <span class="settle-label">租赁天数</span>
                <span>{{ settleResult.rentalDays }} 天</span>
              </div>
              <div class="settle-info-item">
                <span class="settle-label">每日可用里程</span>
                <span>{{ settleResult.availableMileagePerDay }} km</span>
              </div>
              <div class="settle-info-item">
                <span class="settle-label">总可用里程</span>
                <span class="settle-value-highlight">{{ settleResult.totalAllowedMileage }} km</span>
              </div>
              <div class="settle-info-item">
                <span class="settle-label">取车时里程</span>
                <span>{{ settleResult.carStoredMileage }} km</span>
              </div>
              <div class="settle-info-item">
                <span class="settle-label">还车时里程</span>
                <span>{{ settleResult.returnMileage }} km</span>
              </div>
              <div class="settle-info-item">
                <span class="settle-label">实际行驶里程</span>
                <span :class="{ 'settle-over': settleResult.overMileage > 0 }">{{ settleResult.actualDriven }} km</span>
              </div>
              <div v-if="settleResult.overMileage > 0" class="settle-info-item">
                <span class="settle-label">超出里程</span>
                <span class="settle-over">{{ settleResult.overMileage }} km</span>
              </div>
            </div>
          </div>

          <div class="settle-info-section settle-fee-section">
            <div class="settle-section-title">费用明细</div>
            <div class="settle-fee-list">
              <div class="settle-fee-row">
                <span>超里程单价</span>
                <span>¥{{ settleResult.extraMoneyPerKm }}/km</span>
              </div>
              <div class="settle-fee-row">
                <span>超里程费用 ({{ settleResult.overMileage }} km × ¥{{ settleResult.extraMoneyPerKm }})</span>
                <span :class="{ 'settle-over': settleResult.overMileageFee > 0 }">¥{{ Number(settleResult.overMileageFee).toFixed(2) }}</span>
              </div>
              <div class="settle-fee-row">
                <span>车损赔偿</span>
                <span :class="{ 'settle-over': settleResult.damageCost > 0 }">¥{{ Number(settleResult.damageCost).toFixed(2) }}</span>
              </div>
              <div class="settle-fee-row settle-fee-total">
                <span>应收取额外费用</span>
                <span>¥{{ Number(settleResult.totalExtraFee).toFixed(2) }}</span>
              </div>
            </div>
          </div>

          <div v-if="settleResult.totalExtraFee <= 0" class="settle-no-charge">
            里程未超出且无车损，无需额外收费
          </div>
        </div>

        <div class="settle-footer">
          <button class="action-btn btn-outline" @click="closeSettleModal">关闭</button>
          <button class="action-btn btn-primary">确认收款</button>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<style scoped>
.section-stack {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 25px;
}

.quick-actions {
  display: flex;
  gap: 20px;
  padding: 30px;
}

.search-box {
  width: 250px;
  padding: 8px 15px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  outline: none;
}

.search-box--full {
  width: 100%;
}

.search-box:focus {
  border-color: var(--primary-blue);
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th {
  padding: 15px 25px;
  background: #fafafa;
  color: var(--text-gray);
  font-size: 14px;
  font-weight: 600;
  text-align: left;
}

.data-table td {
  padding: 15px 25px;
  border-bottom: 1px solid #e5e7eb;
  color: var(--text-dark);
  font-size: 14px;
}

.data-table tr:hover td {
  background: #fafafa;
}

.action-btn {
  padding: 10px 16px;
  border-radius: 10px;
  border: 1px solid transparent;
  cursor: pointer;
  font-weight: 600;
}

.btn-primary {
  background: var(--primary-blue);
  color: var(--surface);
}

.btn-outline {
  background: var(--surface);
  color: var(--primary-blue);
  border-color: #cbd5e1;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20px;
  padding: 28px;
}

.field-label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
}

.text-area {
  width: 100%;
  min-height: 110px;
  padding: 12px 15px;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  resize: vertical;
}

.button-row {
  display: flex;
  gap: 10px;
  margin: 0 28px 28px;
}

.profile-card {
  padding: 28px;
}

.profile-summary {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.profile-summary h4,
.profile-summary p {
  margin: 0;
}

.profile-summary p {
  margin-top: 6px;
  color: var(--text-gray);
}

.profile-avatar-large {
  display: flex;
  width: 72px;
  height: 72px;
  align-items: center;
  justify-content: center;
  border-radius: 20px;
  background: linear-gradient(135deg, var(--primary-blue), var(--accent-gold));
  color: var(--surface);
  font-size: 28px;
  font-weight: 700;
}

/* ── 还车录入 ── */
.records-hint {
  margin: 0 28px 12px;
  font-size: 13px;
  color: var(--text-gray);
  line-height: 1.5;
}

.car-status-select {
  min-width: 100px;
}

.car-mileage-input {
  width: 120px;
}

.data-table--car-status td {
  vertical-align: middle;
}

.return-error {
  margin: 0 28px;
  padding: 12px 16px;
  border-radius: 8px;
  background: #fff1f0;
  color: #d9302d;
  font-size: 14px;
}

.handover-success {
  margin: 0 28px 16px;
  padding: 12px 16px;
  border-radius: 8px;
  background: #f0fdf4;
  color: #15803d;
  font-size: 14px;
}

.return-detail-section {
  margin: 20px 28px 28px;
  padding: 24px;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  background: #fafafa;
}

.return-detail-title {
  margin-bottom: 16px;
  padding-left: 12px;
  border-left: 4px solid var(--primary-blue);
  font-size: 16px;
  font-weight: 600;
  color: var(--text-dark);
}

.return-detail-section .data-table td {
  padding: 12px 16px;
  border-bottom: 1px solid #e5e7eb;
}

.detail-label {
  color: var(--text-gray);
  font-weight: 600;
  white-space: nowrap;
  width: 100px;
}

.amount-highlight {
  color: #e74c3c;
  font-weight: 700;
  font-size: 16px;
}


</style>

<style>
.settle-backdrop {
  position: fixed;
  inset: 0;
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.45);
  backdrop-filter: blur(4px);
}

.settle-modal {
  width: 640px;
  max-height: 90vh;
  overflow-y: auto;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
  animation: settle-in 0.25s ease-out;
}

@keyframes settle-in {
  from { opacity: 0; transform: translateY(24px) scale(0.96); }
  to   { opacity: 1; transform: translateY(0) scale(1); }
}

.settle-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24px 28px 16px;
  border-bottom: 1px solid #e5e7eb;
}

.settle-header h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
}

.settle-close {
  width: 36px;
  height: 36px;
  border: none;
  background: #f3f4f6;
  border-radius: 10px;
  font-size: 22px;
  cursor: pointer;
  color: #6b7280;
  display: flex;
  align-items: center;
  justify-content: center;
}

.settle-close:hover {
  background: #e5e7eb;
}

.settle-body {
  padding: 24px 28px;
}

.settle-info-section {
  margin-bottom: 24px;
}

.settle-section-title {
  margin-bottom: 14px;
  padding-left: 12px;
  border-left: 4px solid var(--primary-blue, #2563eb);
  font-size: 15px;
  font-weight: 600;
  color: var(--text-dark, #1f2937);
}

.settle-info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px 24px;
}

.settle-info-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 12px;
  background: #f9fafb;
  border-radius: 8px;
  font-size: 14px;
}

.settle-label {
  color: #6b7280;
  font-weight: 500;
}

.settle-value-highlight {
  color: var(--primary-blue, #2563eb);
  font-weight: 700;
}

.settle-over {
  color: #e74c3c;
  font-weight: 700;
}

.settle-fee-section {
  margin-bottom: 16px;
}

.settle-fee-list {
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  overflow: hidden;
}

.settle-fee-row {
  display: flex;
  justify-content: space-between;
  padding: 14px 20px;
  font-size: 14px;
  border-bottom: 1px solid #f3f4f6;
}

.settle-fee-row:last-child {
  border-bottom: none;
}

.settle-fee-total {
  background: linear-gradient(135deg, #1a365d 0%, #2563eb 100%);
  color: #fff;
  font-weight: 700;
  font-size: 16px;
}

.settle-no-charge {
  text-align: center;
  padding: 16px;
  background: #ecfdf5;
  color: #059669;
  border-radius: 10px;
  font-weight: 600;
  font-size: 15px;
}

.settle-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 28px 24px;
  border-top: 1px solid #e5e7eb;
}

.settle-footer .action-btn {
  padding: 10px 24px;
  border-radius: 10px;
  border: 1px solid transparent;
  cursor: pointer;
  font-weight: 600;
  font-size: 14px;
}

.settle-footer .btn-primary {
  background: var(--primary-blue, #2563eb);
  color: #fff;
}

.settle-footer .btn-outline {
  background: #fff;
  color: var(--primary-blue, #2563eb);
  border-color: #cbd5e1;
}
</style>
