<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import type { RentOrderFromApi, UserProfile } from '../types/auth'
import { fetchUserOrders, fetchUserProfile } from '../utils/api'

type OrderPageKey = 'ongoing' | 'completed' | 'canceled' | 'refund'
type MenuKey = 'profile' | 'orders' | 'favorites' | 'wallet' | 'settings'

type OrderRow = {
  id: string
  car: string
  period?: string
  amount: string
  status: string
  statusClass: string
  actions: string[]
}

const expandedMenus = ref<MenuKey[]>(['orders'])
const activeOrderPage = ref<OrderPageKey>('ongoing')

const menuGroups: Array<{
  key: MenuKey
  label: string
  icon: string
  children?: Array<{ key: string; label: string; page?: OrderPageKey }>
}> = [
  {
    key: 'profile',
    label: '个人中心',
    icon: '用户',
  },
  {
    key: 'orders',
    label: '我的订单',
    icon: '车辆',
    children: [
      { key: 'ongoing', label: '进行中订单', page: 'ongoing' },
      { key: 'completed', label: '已完成订单', page: 'completed' },
      { key: 'canceled', label: '已取消订单', page: 'canceled' },
      { key: 'refund', label: '退款/售后', page: 'refund' },
    ],
  },
  {
    key: 'favorites',
    label: '我的收藏',
    icon: '收藏',
    children: [
      { key: 'favorite-cars', label: '收藏车辆' },
      { key: 'favorite-stores', label: '收藏网点' },
      { key: 'history', label: '浏览历史' },
    ],
  },
  {
    key: 'wallet',
    label: '钱包 / 优惠券',
    icon: '钱包',
    children: [
      { key: 'balance', label: '余额明细' },
      { key: 'coupon', label: '优惠券' },
      { key: 'points', label: '积分中心' },
      { key: 'invoice', label: '发票管理' },
    ],
  },
  {
    key: 'settings',
    label: '账号设置',
    icon: '设置',
    children: [
      { key: 'profile-info', label: '个人资料' },
      { key: 'contact', label: '联系方式' },
      { key: 'verify', label: '实名认证' },
      { key: 'security', label: '登录安全' },
    ],
  },
]

// ── 从后端加载的订单数据 ──
const userOrders       = ref<RentOrderFromApi[]>([])
const ordersLoading    = ref(false)

function formatDate(dateStr: string | null): string {
  if (!dateStr) return '--'
  const d = new Date(dateStr)
  const mm = String(d.getMonth() + 1).padStart(2, '0')
  const dd = String(d.getDate()).padStart(2, '0')
  return `${mm}-${dd}`
}

function orderStatusClass(statusText: string): string {
  if (statusText === '待交车') return 'status-pending'
  if (statusText === '待还车') return 'status-active'
  if (statusText === '已完成') return 'status-completed'
  return ''
}

function toOrderRow(o: RentOrderFromApi): OrderRow {
  const text = o.statusText ?? '未知'
  return {
    id:          `#${o.orderNo ?? o.orderId}`,
    car:         `${o.brand ?? ''} ${o.model ?? ''}`.trim() || '未知车辆',
    period:      `${formatDate(o.rentStartTime)} 至 ${formatDate(o.rentEndTime)}`,
    amount:      o.totalAmount != null ? `¥${Number(o.totalAmount).toLocaleString()}` : '--',
    status:      text,
    statusClass: orderStatusClass(text),
    actions:     ['查看详细信息'],
  }
}

// 按数据库 status 数字分组：1=待交车, 2=待还车, 3=已完成
const completedRows = computed(() => userOrders.value.filter((o) => o.status === 3).map(toOrderRow))
const ongoingRows   = computed(() => userOrders.value.filter((o) => o.status === 1 || o.status === 2).map(toOrderRow))
const canceledRows  = computed(() => [] as OrderRow[])

const orderPages = computed<Record<OrderPageKey, { title: string; columns: string[]; rows: OrderRow[] }>>(() => ({
  ongoing: {
    title: '进行中订单',
    columns: ['订单号', '车辆', '租期', '金额', '状态', '操作'],
    rows: ongoingRows.value,
  },
  completed: {
    title: '已完成订单',
    columns: ['订单号', '车辆', '租期', '金额', '状态', '操作'],
    rows: completedRows.value,
  },
  canceled: {
    title: '已取消订单',
    columns: ['订单号', '车辆', '租期', '金额', '状态', '操作'],
    rows: canceledRows.value,
  },
  refund: {
    title: '退款/售后',
    columns: ['订单号', '车辆', '金额', '退款状态', '操作'],
    rows: [],
  },
}))

// 顶部统计卡片也改为动态
const stats = computed(() => [
  { value: String(ongoingRows.value.length),   label: '进行中订单' },
  { value: String(completedRows.value.length), label: '已完成订单' },
  { value: '¥0',                               label: '可用优惠券' },
])

const { user } = useAuthStore()
const profile = ref<UserProfile | null>(null)
const isLoading = ref(false)
const errorMessage = ref('')

const activeOrderContent = computed(() => orderPages.value[activeOrderPage.value])

function isExpanded(menuKey: MenuKey) {
  return expandedMenus.value.includes(menuKey)
}

function toggleMenu(menuKey: MenuKey) {
  if (menuKey === 'profile') {
    return
  }

  expandedMenus.value = isExpanded(menuKey)
    ? expandedMenus.value.filter((item) => item !== menuKey)
    : [...expandedMenus.value, menuKey]
}

function openOrderPage(page: OrderPageKey) {
  activeOrderPage.value = page

  if (!isExpanded('orders')) {
    expandedMenus.value = [...expandedMenus.value, 'orders']
  }
}

async function loadProfile() {
  if (!user.value) {
    profile.value = null
    errorMessage.value = '请先登录后查看个人中心'
    return
  }

  isLoading.value = true
  ordersLoading.value = true
  errorMessage.value = ''

  try {
    const [profileData, ordersData] = await Promise.allSettled([
      fetchUserProfile(user.value.userId),
      fetchUserOrders(user.value.userId),
    ])
    if (profileData.status === 'fulfilled') profile.value = profileData.value
    else errorMessage.value = '加载个人信息失败'

    if (ordersData.status === 'fulfilled') userOrders.value = ordersData.value
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载个人信息失败'
  } finally {
    isLoading.value = false
    ordersLoading.value = false
  }
}

onMounted(loadProfile)
</script>

<template>
  <main class="profile-page">
    <div class="container">
      <aside class="sidebar">
        <div
          v-for="group in menuGroups"
          :key="group.key"
        >
          <div
            class="menu-item"
            :class="{
              active: group.key === 'profile',
              expanded: isExpanded(group.key),
            }"
            @click="toggleMenu(group.key)"
          >
            <div class="menu-content">
              <span class="menu-icon">{{ group.icon }}</span>
              <span>{{ group.label }}</span>
            </div>
            <span
              v-if="group.children"
              class="expand-icon"
            >
              >
            </span>
          </div>

          <div
            v-if="group.children"
            class="submenu"
            :class="{ show: isExpanded(group.key) }"
          >
            <div
              v-for="child in group.children"
              :key="child.key"
              class="submenu-item"
              :class="{ active: child.page === activeOrderPage }"
              @click="child.page ? openOrderPage(child.page) : undefined"
            >
              {{ child.label }}
            </div>
          </div>
        </div>
      </aside>

      <section class="content-area">
        <div
          v-if="errorMessage && !profile"
          class="card empty-card"
        >
          <p>{{ errorMessage }}</p>
          <RouterLink
            to="/login"
            class="login-link"
          >
            去登录
          </RouterLink>
        </div>

        <div class="card profile-header">
          <div class="avatar">{{ profile?.avatarText ?? user?.avatarText ?? 'U' }}</div>

          <div class="user-info">
            <h2>{{ profile?.username ?? '未登录用户' }}</h2>
            <p>手机：{{ isLoading ? '加载中...' : (profile?.phone ?? '--') }}</p>
            <p>邮箱：{{ isLoading ? '加载中...' : (profile?.email ?? '--') }}</p>
            <span class="user-level">👑 金牌会员</span>
          </div>
        </div>

        <div class="stats-grid">
          <div
            v-for="item in stats"
            :key="item.label"
            class="stat-item"
          >
            <span class="stat-value">{{ item.value }}</span>
            <span class="stat-label">{{ item.label }}</span>
          </div>
        </div>

        <div class="card">
          <div class="section-header">
            <div class="section-title">{{ activeOrderContent.title }}</div>
          </div>

          <!-- 加载中 -->
          <div
            v-if="ordersLoading"
            class="empty-orders"
          >
            正在加载订单数据...
          </div>

          <!-- 暂无订单 -->
          <div
            v-else-if="activeOrderContent.rows.length === 0"
            class="empty-orders"
          >
            暂无历史订单信息
          </div>

          <!-- 订单表格 -->
          <div
            v-else
            class="table-wrapper"
          >
            <table class="order-table">
              <thead>
                <tr>
                  <th
                    v-for="column in activeOrderContent.columns"
                    :key="column"
                  >
                    {{ column }}
                  </th>
                </tr>
              </thead>

              <tbody>
                <tr
                  v-for="order in activeOrderContent.rows"
                  :key="order.id"
                >
                  <td>{{ order.id }}</td>
                  <td>{{ order.car }}</td>
                  <td v-if="activeOrderPage !== 'refund'">{{ order.period }}</td>
                  <td>{{ order.amount }}</td>
                  <td>
                    <span
                      class="status-badge"
                      :class="order.statusClass"
                    >
                      {{ order.status }}
                    </span>
                  </td>
                  <td>
                    <div class="action-buttons">
                      <button
                        v-for="action in order.actions"
                        :key="action"
                        type="button"
                        class="btn-action"
                      >
                        {{ action }}
                      </button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </section>
    </div>
  </main>
</template>

<style scoped>
.profile-page {
  min-height: 100vh;
  padding: 84px 20px 24px;
  background: #f2f2f7;
}

.container {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 24px;
  align-items: start;
  max-width: 1200px;
  margin: 0 auto;
}

.sidebar {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.menu-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 20px;
  border: 1px solid transparent;
  border-radius: var(--radius-md);
  background: var(--surface);
  color: var(--text-dark);
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.menu-content {
  display: flex;
  align-items: center;
}

.menu-icon {
  width: 32px;
  margin-right: 8px;
  color: inherit;
  font-size: 13px;
}

.menu-item:hover {
  background: #e6f2ff;
  color: var(--primary-blue);
}

.menu-item.active {
  background: var(--primary-blue);
  color: #ffffff;
  box-shadow: 0 4px 12px rgba(0, 51, 102, 0.3);
}

.expand-icon {
  font-size: 12px;
  transition: transform 0.3s ease;
}

.menu-item.expanded .expand-icon {
  transform: rotate(90deg);
}

.submenu {
  display: none;
  flex-direction: column;
  gap: 5px;
  margin: 5px 0 5px 20px;
  padding-left: 28px;
  border-left: 2px solid #e6f2ff;
}

.submenu.show {
  display: flex;
}

.submenu-item {
  padding: 10px 15px;
  border-radius: var(--radius-md);
  color: var(--text-dark);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.submenu-item:hover {
  padding-left: 20px;
  background: #e6f2ff;
  color: var(--primary-blue);
}

.submenu-item.active {
  background: var(--primary-blue);
  color: #ffffff;
}

.content-area {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.card {
  padding: 24px;
  border: 1px solid rgba(0, 0, 0, 0.05);
  border-radius: var(--radius-md);
  background: var(--surface);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.empty-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.login-link {
  color: var(--primary-blue);
  font-weight: 600;
}

.profile-header {
  display: flex;
  gap: 24px;
  align-items: center;
  padding: 32px;
}

.avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
  border: 2px solid var(--primary-blue);
  border-radius: 50%;
  background: #e6f2ff;
  color: var(--primary-blue);
  font-size: 32px;
  font-weight: 700;
}

.user-info h2 {
  margin: 0 0 8px;
  font-size: 24px;
}

.user-info p {
  margin: 0 0 4px;
  color: #8e8e93;
  font-size: 15px;
}

.user-level {
  display: inline-block;
  margin-top: 10px;
  padding: 4px 12px;
  border-radius: 20px;
  background: #ffd700;
  color: #5a4a00;
  font-size: 12px;
  font-weight: 700;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.stat-item {
  padding: 20px;
  border: 1px solid #d1d1d6;
  border-radius: 8px;
  background: #f9f9f9;
  text-align: center;
}

.stat-value {
  display: block;
  color: var(--primary-blue);
  font-size: 24px;
  font-weight: 700;
}

.stat-label {
  display: block;
  margin-top: 4px;
  color: #8e8e93;
  font-size: 14px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
}

.empty-orders {
  padding: 40px 20px;
  color: #8e8e93;
  font-size: 15px;
  text-align: center;
}

.table-wrapper {
  overflow-x: auto;
}

.order-table {
  width: 100%;
  border-collapse: collapse;
}

.order-table th {
  padding: 12px 16px;
  border-bottom: 1px solid #d1d1d6;
  background: #f9f9f9;
  color: #8e8e93;
  font-size: 13px;
  font-weight: 600;
  text-align: left;
}

.order-table td {
  padding: 16px;
  border-bottom: 1px solid #d1d1d6;
  color: var(--text-dark);
  font-size: 14px;
}

.order-table tr:last-child td {
  border-bottom: none;
}

.status-badge {
  display: inline-flex;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
}

.status-completed {
  background: #e6f2ff;
  color: #003366;
}

.status-pending {
  background: #fff4e5;
  color: #ff8c00;
}

.status-active {
  background: #e6fff4;
  color: #009e5f;
}

.status-canceled {
  background: #ffecec;
  color: #d9302d;
}

.status-refund {
  background: #f3e8ff;
  color: #784fd1;
}

.action-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.btn-action {
  padding: 6px 12px;
  border: 1px solid #d1d1d6;
  border-radius: 4px;
  background: #ffffff;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-action:hover {
  border-color: var(--primary-blue);
  color: var(--primary-blue);
}

@media (max-width: 768px) {
  .profile-page {
    padding: 88px 16px 20px;
  }

  .container {
    grid-template-columns: 1fr;
  }

  .sidebar {
    flex-direction: row;
    overflow-x: auto;
    padding-bottom: 10px;
  }

  .submenu {
    display: none !important;
  }

  .menu-item {
    min-width: 120px;
    text-align: center;
  }

  .profile-header {
    flex-direction: column;
    text-align: center;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
