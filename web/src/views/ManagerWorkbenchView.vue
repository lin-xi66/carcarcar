<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import StatusTag from '../components/common/StatusTag.vue'
import WorkbenchPanel from '../components/common/WorkbenchPanel.vue'
import WorkbenchShell from '../components/common/WorkbenchShell.vue'
import WorkbenchStatCard from '../components/common/WorkbenchStatCard.vue'
import { clearStaffSession, getStaffSession } from '../utils/session'
import {
  createBranch,
  createManagerCar,
  createManagerCarBrand,
  createManagerEmployee,
  createSystemBackup,
  deleteBranch,
  deleteManagerEmployee,
  deleteManagerCarBrand,
  deleteSystemBackup,
  fetchBranchDetail,
  fetchBranches,
  fetchCarBrands,
  fetchDashboardStats,
  fetchManagerCarStats,
  fetchManagerCars,
  fetchManagerEmployees,
  fetchManagerOrderStats,
  fetchManagerOrders,
  fetchManagerPopularCars,
  fetchManagerRecentOrders,
  fetchManagerUsers,
  fetchRentOrderDetail,
  fetchRentalTrend,
  fetchSystemBackups,
  fetchSystemConfig,
  fetchSystemHealth,
  fetchSystemLogs,
  fetchUserOrders,
  fetchUserProfile,
  searchReturnOrder,
  settleReturnOrder,
  updateBranch,
  updateManagerCar,
  updateManagerCarStatus,
  updateManagerEmployee,
  updateSystemConfig,
} from '../utils/api'
import type {
  BackupItemFromApi,
  CarStatsFromApi,
  DashboardStatsFromApi,
  EmployeeProfileFromApi,
  ManagerUserListItemFromApi,
  PopularCarReportFromApi,
  RentOrderFromApi,
  RentOrderStatsFromApi,
  ReturnSettleResult,
  RoleVariant,
  SystemConfigFromApi,
  SystemHealthFromApi,
  SystemLogItemFromApi,
  UserProfile,
} from '../types/auth'
import type { CarBrandFromApi, CarFromApi } from '../types/cars'
import type { BranchFromApi } from '../types/home'
import type { WorkbenchMenuCategory, WorkbenchStatusVariant, WorkbenchUserProfile } from '../types/workbench'

type ManagerSection =
  | 'dashboard-revenue'
  | 'dashboard-trends'
  | 'dashboard-recent-orders'
  | 'dashboard-popular-cars'
  | 'users-list'
  | 'users-profile'
  | 'staff-list'
  | 'staff-editor'
  | 'cars-list'
  | 'cars-editor'
  | 'brands-management'
  | 'branches-management'
  | 'orders-list'
  | 'orders-settlement'
  | 'reports-operations'
  | 'reports-hot-cars'
  | 'system-config'
  | 'system-health'
  | 'system-logs'
  | 'system-backups'

type StaffFormState = {
  empNo: string
  name: string
  position: string
  phone: string
  branchId: number | null
}

type CarFormState = {
  brand: string
  model: string
  plateNumber: string
  dailyRent: string
  seatCount: string
  carType: string
  energyType: string
}

type BranchSummary = {
  employeeCount: number
  totalOrders: number
  todayOrders: number
  todayRevenue: number
  activeOrders: number
}

const router = useRouter()
const activeSection = ref<ManagerSection>('dashboard-revenue')

const categories: WorkbenchMenuCategory[] = [
  {
    title: '仪表盘',
    items: [
      { id: 'dashboard-revenue', label: '营收概览', icon: 'REV' },
      { id: 'dashboard-trends', label: '经营趋势', icon: 'TRD' },
      { id: 'dashboard-recent-orders', label: '最近订单', icon: 'ORD' },
      { id: 'dashboard-popular-cars', label: '热门车辆排行', icon: 'HOT' },
    ],
  },
  {
    title: '用户管理',
    items: [
      { id: 'users-list', label: '用户列表', icon: 'LST' },
      { id: 'users-profile', label: '用户详情', icon: 'PRF' },
    ],
  },
  {
    title: '员工管理',
    items: [
      { id: 'staff-list', label: '员工列表', icon: 'LST' },
      { id: 'staff-editor', label: '新增/编辑员工', icon: 'EDT' },
    ],
  },
  {
    title: '车辆管理',
    items: [
      { id: 'cars-list', label: '车辆列表', icon: 'CAR' },
      { id: 'cars-editor', label: '新增/编辑车辆', icon: 'EDT' },
      { id: 'brands-management', label: '品牌管理', icon: 'BRD' },
      { id: 'branches-management', label: '网点管理', icon: 'BCH' },
    ],
  },
  {
    title: '订单管理',
    items: [
      { id: 'orders-list', label: '订单列表', icon: 'ORD' },
      { id: 'orders-settlement', label: '还车结算', icon: 'SET' },
    ],
  },
  {
    title: '报表中心',
    items: [
      { id: 'reports-operations', label: '营运报表', icon: 'RPT' },
      { id: 'reports-hot-cars', label: '热门车辆排行', icon: 'HOT' },
    ],
  },
  {
    title: '系统设置',
    items: [
      { id: 'system-config', label: '系统配置', icon: 'CFG' },
      { id: 'system-health', label: '系统健康', icon: 'HLT' },
      { id: 'system-logs', label: '系统日志', icon: 'LOG' },
      { id: 'system-backups', label: '数据备份', icon: 'BKP' },
    ],
  },
]

const sectionLabelMap = Object.fromEntries(
  categories.flatMap((category) => category.items.map((item) => [item.id, item.label])),
) as Record<ManagerSection, string>

const session = computed(() => getStaffSession('admin'))
const profile = computed<WorkbenchUserProfile>(() => ({
  name: `${session.value?.name ?? '管理员'}`
    .replace(/^\s+|\s+$/g, ''),
  subtitle: session.value?.position ?? '平台管理员',
  avatarText: session.value?.avatarText ?? 'AD',
}))
const pageTitle = computed(() => sectionLabelMap[activeSection.value])

const dashboardLoading = ref(false)
const dashboardError = ref('')
const dashboardData = ref<DashboardStatsFromApi | null>(null)
const orderStats = ref<RentOrderStatsFromApi | null>(null)
const carStats = ref<CarStatsFromApi | null>(null)
const rentalTrend = ref<any | null>(null)
const popularCars = ref<PopularCarReportFromApi[]>([])
const recentOrders = ref<RentOrderFromApi[]>([])

const userKeyword = ref('')
const userLoading = ref(false)
const userError = ref('')
const userList = ref<ManagerUserListItemFromApi[]>([])
const selectedUserId = ref<number | null>(null)
const selectedUserProfile = ref<UserProfile | null>(null)
const selectedUserOrders = ref<RentOrderFromApi[]>([])
const selectedUserLoading = ref(false)
const userOrdersExpanded = ref(true)
const selectedOrderDetail = ref<RentOrderFromApi | null>(null)
const selectedOrderDetailLoading = ref(false)
const selectedOrderDetailError = ref('')

const staffLoading = ref(false)
const staffError = ref('')
const staffList = ref<EmployeeProfileFromApi[]>([])
const staffMode = ref<'create' | 'edit'>('create')
const editingEmployeeId = ref<number | null>(null)
const staffForm = ref<StaffFormState>({
  empNo: '',
  name: '',
  position: '',
  phone: '',
  branchId: null,
})
const staffSaving = ref(false)
const staffMessage = ref('')
const staffSaveError = ref('')
const deleteCandidate = ref<EmployeeProfileFromApi | null>(null)
const staffDeleting = ref(false)
const staffDeleteError = ref('')
const staffDeleteMessage = ref('')

const branchesLoading = ref(false)
const branchesError = ref('')
const branches = ref<BranchFromApi[]>([])
const branchDetail = ref<{ id: number; location: string } | null>(null)
const selectedBranchId = ref<number | null>(null)
const branchMode = ref<'create' | 'edit'>('create')
const editingBranchId = ref<number | null>(null)
const branchForm = ref({ location: '' })
const branchSaving = ref(false)
const branchMessage = ref('')
const branchSaveError = ref('')
const branchOrderSnapshot = ref<RentOrderFromApi[]>([])

const carLoading = ref(false)
const carError = ref('')
const carList = ref<CarFromApi[]>([])
const carMode = ref<'create' | 'edit'>('create')
const editingCarId = ref<number | null>(null)
const carForm = ref<CarFormState>({
  brand: '',
  model: '',
  plateNumber: '',
  dailyRent: '',
  seatCount: '',
  carType: '',
  energyType: '',
})
const carSaving = ref(false)
const carSaveMessage = ref('')
const carSaveError = ref('')
const carStatusDraft = ref<Record<number, { status: number }>>({})
const carStatusSavingId = ref<number | null>(null)
const carStatusError = ref('')

const brandLoading = ref(false)
const brandError = ref('')
const brandList = ref<CarBrandFromApi[]>([])
const brandNewName = ref('')
const brandSaving = ref(false)

const ordersLoading = ref(false)
const ordersError = ref('')
const ordersList = ref<RentOrderFromApi[]>([])
const orderFilters = ref({
  phone: '',
  orderNo: '',
  status: '',
})

const settlementQuery = ref({
  mode: 'orderNo' as 'orderNo' | 'phone',
  keyword: '',
})
const settlementLoading = ref(false)
const settlementError = ref('')
const settlementOrder = ref<RentOrderFromApi | null>(null)
const settlementForm = ref({
  currentMileage: '',
  damageCost: '0',
  remark: '',
})
const settlementResult = ref<ReturnSettleResult | null>(null)

const systemLoading = ref(false)
const systemError = ref('')
const systemConfig = ref<SystemConfigFromApi | null>(null)
const systemHealth = ref<SystemHealthFromApi | null>(null)
const systemLogs = ref<SystemLogItemFromApi[]>([])
const systemBackups = ref<BackupItemFromApi[]>([])
const systemSaving = ref(false)
const systemMessage = ref('')

const carTypeOptions = ['轿车', 'SUV', 'MPV']
const energyTypeOptions = ['燃油', '新能源', '混合动力']
const carStatusOptions = [
  { value: 1, label: '空闲待租' },
  { value: 2, label: '已出租' },
  { value: 3, label: '维修保养中' },
]

const branchById = computed(() => {
  const map = new Map<number, BranchFromApi>()
  for (const branch of branches.value) {
    map.set(branch.id, branch)
  }
  return map
})

const selectedBranch = computed(() => {
  if (selectedBranchId.value == null) return null
  return branchById.value.get(selectedBranchId.value) ?? null
})

const selectedBranchOrders = computed(() => {
  if (selectedBranchId.value == null) return []
  return branchOrderSnapshot.value
    .filter((order) => Number(order.branchId ?? -1) === selectedBranchId.value)
    .sort((a, b) => new Date(b.rentStartTime).getTime() - new Date(a.rentStartTime).getTime())
})

const selectedBranchSummary = computed<BranchSummary>(() => {
  if (selectedBranchId.value == null) {
    return {
      employeeCount: 0,
      totalOrders: 0,
      todayOrders: 0,
      todayRevenue: 0,
      activeOrders: 0,
    }
  }

  const employeeCount = staffList.value.filter((staff) => staff.branchId === selectedBranchId.value).length
  const branchOrders = selectedBranchOrders.value
  const todayKey = new Date().toISOString().slice(0, 10)

  return {
    employeeCount,
    totalOrders: branchOrders.length,
    todayOrders: branchOrders.filter((order) => order.rentStartTime.slice(0, 10) === todayKey).length,
    todayRevenue: branchOrders
      .filter((order) => order.rentStartTime.slice(0, 10) === todayKey)
      .reduce((sum, order) => sum + Number(order.totalAmount ?? 0), 0),
    activeOrders: branchOrders.filter((order) => [1, 2].includes(Number(order.status))).length,
  }
})

const sortedBrandList = computed(() => {
  const collator = new Intl.Collator('zh-Hans', { sensitivity: 'base' })
  return [...brandList.value].sort((a, b) => collator.compare(a.brandName, b.brandName))
})

const dashboardCards = computed(() => [
  {
    title: '今日营收',
    value: formatCurrency(dashboardData.value?.todayRevenue),
    icon: 'REV',
    tone: 'green' as const,
  },
  {
    title: '今日订单',
    value: String(orderStats.value?.todayOrders ?? 0),
    icon: 'ORD',
    tone: 'blue' as const,
  },
  {
    title: '在租订单',
    value: String(dashboardData.value?.activeOrders ?? 0),
    icon: 'ACT',
    tone: 'gold' as const,
  },
  {
    title: '车辆利用率',
    value: `${Number(carStats.value?.utilizationRate ?? 0).toFixed(1)}%`,
    icon: 'CAR',
    tone: 'red' as const,
  },
])

const trendHighlights = computed(() => [
  {
    label: '近 30 天增长率',
    value: `${Number(rentalTrend.value?.analysis?.growthRate ?? 0).toFixed(1)}%`,
  },
  {
    label: '平均日营收',
    value: formatCurrency(rentalTrend.value?.analysis?.averageDailyRevenue),
  },
  {
    label: '峰值日营收',
    value: formatCurrency(rentalTrend.value?.analysis?.peakDayRevenue),
  },
  {
    label: '趋势判断',
    value: normalizeTrendLabel(rentalTrend.value?.analysis?.trend),
  },
])

const ordersSummary = computed(() => ({
  count: ordersList.value.length,
  total: ordersList.value.reduce((sum, order) => sum + Number(order.totalAmount ?? 0), 0),
}))

const reportCards = computed(() => [
  {
    title: '本月订单',
    value: String(orderStats.value?.monthOrders ?? 0),
    icon: 'MON',
    tone: 'blue' as const,
  },
  {
    title: '待交付订单',
    value: String(orderStats.value?.pendingOrders ?? 0),
    icon: 'PND',
    tone: 'gold' as const,
  },
  {
    title: '已完成订单',
    value: String(orderStats.value?.completedOrders ?? 0),
    icon: 'CMP',
    tone: 'green' as const,
  },
  {
    title: '维护中车辆',
    value: String(carStats.value?.maintenanceCars ?? 0),
    icon: 'FIX',
    tone: 'red' as const,
  },
])

function buildEmptySystemConfig(): SystemConfigFromApi {
  return {
    allowSelfPickup: true,
    maxRentalDays: 30,
    minRentalDays: 1,
    depositAmount: 1000,
    enableNotifications: true,
    businessHours: '09:00-21:00',
    contactInfo: '400-000-0000',
    maintenanceMode: false,
    maintenanceMessage: '',
    orderTimeoutMinutes: 30,
    enableAutoApproval: false,
    maxDiscountRate: 0.15,
    enableLoyaltyProgram: true,
  }
}

function formatCurrency(value?: number | null) {
  return `¥${Number(value ?? 0).toLocaleString('zh-CN', {
    minimumFractionDigits: 0,
    maximumFractionDigits: 2,
  })}`
}

function formatDateTime(value?: string | null) {
  if (!value) return '--'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  })
}

function normalizeTrendLabel(value?: string) {
  if (value === 'rising') return '上升'
  if (value === 'falling') return '下降'
  if (value === 'stable') return '平稳'
  return value ?? '--'
}

function statusVariant(status: number | string): WorkbenchStatusVariant {
  const value = Number(status)
  if (value === 1) return 'warning'
  if (value === 2) return 'info'
  if (value === 3) return 'success'
  return 'pending'
}

function statusLabel(status: number | string) {
  const value = Number(status)
  if (value === 1) return '待交车'
  if (value === 2) return '待还车'
  if (value === 3) return '已完成'
  return String(status)
}

function closeOrderDetail() {
  selectedOrderDetail.value = null
  selectedOrderDetailError.value = ''
}

function carStatusLabel(status: number) {
  if (status === 1) return '空闲待租'
  if (status === 2) return '已出租'
  return '维修保养中'
}

function carStatusVariant(status: number): WorkbenchStatusVariant {
  if (status === 1) return 'success'
  if (status === 2) return 'warning'
  return 'danger'
}

function getBackupIdentifier(item: BackupItemFromApi) {
  return String(item.backupId ?? item.id ?? item.fileName ?? item.name ?? '')
}

async function loadDashboard() {
  dashboardLoading.value = true
  dashboardError.value = ''
  try {
    const today = new Date()
    const start = new Date()
    start.setDate(today.getDate() - 29)
    const [stats, orderData, carData, trendData, carRank, recent] = await Promise.all([
      fetchDashboardStats(),
      fetchManagerOrderStats(),
      fetchManagerCarStats(),
      fetchRentalTrend(start.toISOString().slice(0, 10), today.toISOString().slice(0, 10)),
      fetchManagerPopularCars(30),
      fetchManagerRecentOrders(6),
    ])
    dashboardData.value = stats
    orderStats.value = orderData
    carStats.value = carData
    rentalTrend.value = trendData
    popularCars.value = carRank
    recentOrders.value = recent
  } catch (error) {
    dashboardError.value = error instanceof Error ? error.message : '经营数据加载失败'
  } finally {
    dashboardLoading.value = false
  }
}

async function loadUserList() {
  userLoading.value = true
  userError.value = ''
  try {
    userList.value = await fetchManagerUsers({
      page: 1,
      size: 20,
      keyword: userKeyword.value.trim() || undefined,
    })
    if (userList.value.length > 0 && selectedUserId.value == null) {
      selectedUserId.value = userList.value[0].userId
    }
  } catch (error) {
    userError.value = error instanceof Error ? error.message : '用户列表加载失败'
  } finally {
    userLoading.value = false
  }
}

async function loadSelectedUser(userId: number) {
  selectedUserLoading.value = true
  try {
    const [profileData, orders] = await Promise.all([
      fetchUserProfile(userId),
      fetchUserOrders(userId),
    ])
    selectedUserProfile.value = profileData
    selectedUserOrders.value = orders
    userOrdersExpanded.value = true
    selectedOrderDetail.value = null
    selectedOrderDetailError.value = ''
  } catch (error) {
    userError.value = error instanceof Error ? error.message : '用户详情加载失败'
  } finally {
    selectedUserLoading.value = false
  }
}

async function openOrderDetail(orderId: number) {
  selectedOrderDetailLoading.value = true
  selectedOrderDetailError.value = ''
  try {
    selectedOrderDetail.value = await fetchRentOrderDetail(orderId)
  } catch (error) {
    selectedOrderDetailError.value = error instanceof Error ? error.message : '订单详情加载失败'
    selectedOrderDetail.value = null
  } finally {
    selectedOrderDetailLoading.value = false
  }
}

async function loadStaffList() {
  staffLoading.value = true
  staffError.value = ''
  try {
    staffList.value = await fetchManagerEmployees()
  } catch (error) {
    staffError.value = error instanceof Error ? error.message : '员工列表加载失败'
  } finally {
    staffLoading.value = false
  }
}

function resetStaffForm() {
  staffMode.value = 'create'
  editingEmployeeId.value = null
  staffForm.value = {
    empNo: '',
    name: '',
    position: '',
    phone: '',
    branchId: null,
  }
  staffSaveError.value = ''
  staffMessage.value = ''
}

function editStaff(staff: EmployeeProfileFromApi) {
  staffMode.value = 'edit'
  editingEmployeeId.value = staff.employeeId
  staffForm.value = {
    empNo: staff.empNo,
    name: staff.name,
    position: staff.position,
    phone: staff.phone,
    branchId: staff.branchId ?? null,
  }
  staffSaveError.value = ''
  staffMessage.value = ''
}

function prepareDeleteStaff(staff: EmployeeProfileFromApi) {
  deleteCandidate.value = staff
  staffDeleteError.value = ''
  staffDeleteMessage.value = ''
}

function syncDeleteCandidate(value: string) {
  const employeeId = Number(value)
  if (!employeeId) {
    resetDeleteStaff()
    return
  }

  const target = staffList.value.find((staff) => staff.employeeId === employeeId) ?? null
  deleteCandidate.value = target
  staffDeleteError.value = ''
  staffDeleteMessage.value = ''
}

function resetDeleteStaff() {
  deleteCandidate.value = null
  staffDeleteError.value = ''
  staffDeleteMessage.value = ''
}

async function saveStaff() {
  staffSaving.value = true
  staffSaveError.value = ''
  staffMessage.value = ''
  try {
    if (staffMode.value === 'create') {
      if (!staffForm.value.branchId) {
        throw new Error('请选择所属网点')
      }
      await createManagerEmployee({
        empNo: staffForm.value.empNo.trim(),
        name: staffForm.value.name.trim(),
        position: staffForm.value.position.trim(),
        phone: staffForm.value.phone.trim(),
        branchId: staffForm.value.branchId,
      })
      staffMessage.value = '员工已创建'
    } else {
      if (!editingEmployeeId.value) {
        throw new Error('缺少待编辑员工')
      }
      await updateManagerEmployee(editingEmployeeId.value, {
        name: staffForm.value.name.trim(),
        position: staffForm.value.position.trim(),
        phone: staffForm.value.phone.trim(),
        branchId: staffForm.value.branchId ?? undefined,
      })
      staffMessage.value = '员工信息已更新'
    }
    await loadStaffList()
    resetStaffForm()
  } catch (error) {
    staffSaveError.value = error instanceof Error ? error.message : '员工信息保存失败'
  } finally {
    staffSaving.value = false
  }
}

async function confirmDeleteStaff() {
  if (!deleteCandidate.value) {
    staffDeleteError.value = '请先选择要删除的员工'
    return
  }

  staffDeleting.value = true
  staffDeleteError.value = ''
  staffDeleteMessage.value = ''

  try {
    await deleteManagerEmployee(deleteCandidate.value.employeeId)
    if (editingEmployeeId.value === deleteCandidate.value.employeeId) {
      resetStaffForm()
    }
    const deletedName = deleteCandidate.value.name
    resetDeleteStaff()
    await loadStaffList()
    staffDeleteMessage.value = `${deletedName} 已删除`
  } catch (error) {
    staffDeleteError.value = error instanceof Error ? error.message : '删除员工失败'
  } finally {
    staffDeleting.value = false
  }
}

async function loadBranchesList() {
  branchesLoading.value = true
  branchesError.value = ''
  try {
    branches.value = await fetchBranches()
    if (branches.value.length > 0 && selectedBranchId.value == null) {
      await selectBranch(branches.value[0].id)
    }
  } catch (error) {
    branchesError.value = error instanceof Error ? error.message : '网点数据加载失败'
  } finally {
    branchesLoading.value = false
  }
}

async function loadBranchAnalytics() {
  try {
    branchOrderSnapshot.value = await fetchManagerOrders({ page: 1, size: 300 })
  } catch {
    branchOrderSnapshot.value = []
  }
}

async function selectBranch(branchId: number) {
  selectedBranchId.value = branchId
  try {
    branchDetail.value = await fetchBranchDetail(branchId)
  } catch {
    branchDetail.value = selectedBranch.value ? { id: selectedBranch.value.id, location: selectedBranch.value.location } : null
  }
}

function resetBranchForm() {
  branchMode.value = 'create'
  editingBranchId.value = null
  branchForm.value = { location: '' }
  branchSaveError.value = ''
  branchMessage.value = ''
}

function editBranch(branch: BranchFromApi) {
  branchMode.value = 'edit'
  editingBranchId.value = branch.id
  branchForm.value = { location: branch.location }
  branchSaveError.value = ''
  branchMessage.value = ''
}

async function saveBranch() {
  branchSaving.value = true
  branchSaveError.value = ''
  branchMessage.value = ''
  try {
    const payload = { location: branchForm.value.location.trim() }
    if (!payload.location) {
      throw new Error('请输入网点位置')
    }
    if (branchMode.value === 'create') {
      const created = await createBranch(payload)
      branchMessage.value = '网点已创建'
      await loadBranchesList()
      await selectBranch(created.id)
    } else {
      if (!editingBranchId.value) {
        throw new Error('缺少待编辑网点')
      }
      await updateBranch(editingBranchId.value, payload)
      branchMessage.value = '网点信息已更新'
      await loadBranchesList()
      await selectBranch(editingBranchId.value)
    }
    resetBranchForm()
  } catch (error) {
    branchSaveError.value = error instanceof Error ? error.message : '网点保存失败'
  } finally {
    branchSaving.value = false
  }
}

async function removeBranch(branchId: number) {
  const target = branchById.value.get(branchId)
  if (!target) return
  if (!window.confirm(`确认删除网点“${target.location}”吗？`)) return
  branchSaving.value = true
  branchSaveError.value = ''
  try {
    await deleteBranch(branchId)
    await loadBranchesList()
    await loadBranchAnalytics()
    if (selectedBranchId.value === branchId) {
      selectedBranchId.value = branches.value[0]?.id ?? null
      if (selectedBranchId.value != null) {
        await selectBranch(selectedBranchId.value)
      } else {
        branchDetail.value = null
      }
    }
  } catch (error) {
    branchSaveError.value = error instanceof Error ? error.message : '网点删除失败'
  } finally {
    branchSaving.value = false
  }
}

async function loadCars() {
  carLoading.value = true
  carError.value = ''
  try {
    carList.value = await fetchManagerCars()
    const draft: Record<number, { status: number }> = {}
    for (const car of carList.value) {
      draft[car.id] = {
        status: car.status,
      }
    }
    carStatusDraft.value = draft
  } catch (error) {
    carError.value = error instanceof Error ? error.message : '车辆列表加载失败'
  } finally {
    carLoading.value = false
  }
}

function resetCarForm() {
  carMode.value = 'create'
  editingCarId.value = null
  carForm.value = {
    brand: '',
    model: '',
    plateNumber: '',
    dailyRent: '',
    seatCount: '',
    carType: '',
    energyType: '',
  }
  carSaveMessage.value = ''
  carSaveError.value = ''
}

function editCar(car: CarFromApi) {
  carMode.value = 'edit'
  editingCarId.value = car.id
  carForm.value = {
    brand: car.brand,
    model: car.model,
    plateNumber: car.plateNumber,
    dailyRent: String(car.dailyRent),
    seatCount: car.seatCount == null ? '' : String(car.seatCount),
    carType: car.carType ?? '',
    energyType: car.energyType ?? '',
  }
  carSaveMessage.value = ''
  carSaveError.value = ''
}

async function saveCar() {
  carSaving.value = true
  carSaveError.value = ''
  carSaveMessage.value = ''
  try {
    const payload = {
      brand: carForm.value.brand.trim(),
      model: carForm.value.model.trim(),
      plateNumber: carForm.value.plateNumber.trim(),
      dailyRent: Number(carForm.value.dailyRent),
      seatCount: carForm.value.seatCount.trim() ? Number(carForm.value.seatCount) : null,
      carType: carForm.value.carType.trim() || null,
      energyType: carForm.value.energyType.trim() || null,
    }
    if (!payload.brand || !payload.model || !payload.plateNumber || Number.isNaN(payload.dailyRent)) {
      throw new Error('请完整填写车辆基础信息')
    }
    if (carMode.value === 'create') {
      await createManagerCar(payload)
      carSaveMessage.value = '车辆已新增'
    } else {
      if (!editingCarId.value) {
        throw new Error('缺少待编辑车辆')
      }
      await updateManagerCar(editingCarId.value, payload)
      carSaveMessage.value = '车辆信息已更新'
    }
    await loadCars()
    resetCarForm()
  } catch (error) {
    carSaveError.value = error instanceof Error ? error.message : '车辆保存失败'
  } finally {
    carSaving.value = false
  }
}

async function saveCarStatus(carId: number) {
  carStatusSavingId.value = carId
  carStatusError.value = ''
  try {
    const draft = carStatusDraft.value[carId]
    await updateManagerCarStatus(carId, {
      status: draft.status,
    })
    await loadCars()
  } catch (error) {
    carStatusError.value = error instanceof Error ? error.message : '车辆状态更新失败'
  } finally {
    carStatusSavingId.value = null
  }
}

async function loadBrands() {
  brandLoading.value = true
  brandError.value = ''
  try {
    brandList.value = await fetchCarBrands()
  } catch (error) {
    brandError.value = error instanceof Error ? error.message : '品牌列表加载失败'
  } finally {
    brandLoading.value = false
  }
}

async function addBrand() {
  if (!brandNewName.value.trim()) return
  brandSaving.value = true
  brandError.value = ''
  try {
    await createManagerCarBrand(brandNewName.value.trim())
    brandNewName.value = ''
    await loadBrands()
  } catch (error) {
    brandError.value = error instanceof Error ? error.message : '品牌新增失败'
  } finally {
    brandSaving.value = false
  }
}

async function removeBrand(id: number) {
  if (!window.confirm('确认删除该品牌吗？')) return
  brandSaving.value = true
  brandError.value = ''
  try {
    await deleteManagerCarBrand(id)
    await loadBrands()
  } catch (error) {
    brandError.value = error instanceof Error ? error.message : '品牌删除失败'
  } finally {
    brandSaving.value = false
  }
}

async function loadOrders() {
  ordersLoading.value = true
  ordersError.value = ''
  try {
    ordersList.value = await fetchManagerOrders({
      page: 1,
      size: 20,
      phone: orderFilters.value.phone.trim() || undefined,
      orderNo: orderFilters.value.orderNo.trim() || undefined,
      status: orderFilters.value.status ? Number(orderFilters.value.status) : null,
    })
  } catch (error) {
    ordersError.value = error instanceof Error ? error.message : '订单数据加载失败'
  } finally {
    ordersLoading.value = false
  }
}

async function lookupSettlementOrder() {
  if (!settlementQuery.value.keyword.trim()) {
    settlementError.value = '请输入订单号或手机号'
    return
  }
  settlementLoading.value = true
  settlementError.value = ''
  settlementResult.value = null
  try {
    settlementOrder.value = await searchReturnOrder({
      [settlementQuery.value.mode]: settlementQuery.value.keyword.trim(),
    })
  } catch (error) {
    settlementOrder.value = null
    settlementError.value = error instanceof Error ? error.message : '未找到待处理订单'
  } finally {
    settlementLoading.value = false
  }
}

async function submitSettlement() {
  if (!settlementOrder.value) return
  settlementLoading.value = true
  settlementError.value = ''
  try {
    settlementResult.value = await settleReturnOrder({
      orderId: settlementOrder.value.orderId,
      currentMileage: Number(settlementForm.value.currentMileage),
      damageCost: Number(settlementForm.value.damageCost || 0),
      remark: settlementForm.value.remark.trim(),
    })
    await Promise.all([loadOrders(), loadDashboard(), loadBranchAnalytics()])
  } catch (error) {
    settlementError.value = error instanceof Error ? error.message : '还车结算失败'
  } finally {
    settlementLoading.value = false
  }
}

async function loadSystemCenter() {
  systemLoading.value = true
  systemError.value = ''
  try {
    const [config, health, logs, backups] = await Promise.all([
      fetchSystemConfig(),
      fetchSystemHealth(),
      fetchSystemLogs(20, 0),
      fetchSystemBackups(),
    ])
    systemConfig.value = config
    systemHealth.value = health
    systemLogs.value = logs
    systemBackups.value = backups
  } catch (error) {
    systemError.value = error instanceof Error ? error.message : '系统中心加载失败'
    if (!systemConfig.value) {
      systemConfig.value = buildEmptySystemConfig()
    }
  } finally {
    systemLoading.value = false
  }
}

async function saveSystemConfigForm() {
  if (!systemConfig.value) return
  systemSaving.value = true
  systemError.value = ''
  systemMessage.value = ''
  try {
    await updateSystemConfig(systemConfig.value)
    systemMessage.value = '系统配置已保存'
    await loadSystemCenter()
  } catch (error) {
    systemError.value = error instanceof Error ? error.message : '系统配置保存失败'
  } finally {
    systemSaving.value = false
  }
}

async function runBackup() {
  systemSaving.value = true
  systemError.value = ''
  try {
    systemMessage.value = await createSystemBackup()
    systemBackups.value = await fetchSystemBackups()
  } catch (error) {
    systemError.value = error instanceof Error ? error.message : '备份创建失败'
  } finally {
    systemSaving.value = false
  }
}

async function removeBackup(item: BackupItemFromApi) {
  const backupId = getBackupIdentifier(item)
  if (!backupId) return
  if (!window.confirm(`确认删除备份 ${backupId} 吗？`)) return
  systemSaving.value = true
  systemError.value = ''
  try {
    await deleteSystemBackup(backupId)
    systemBackups.value = await fetchSystemBackups()
  } catch (error) {
    systemError.value = error instanceof Error ? error.message : '备份删除失败'
  } finally {
    systemSaving.value = false
  }
}

function logout() {
  clearStaffSession('admin' as RoleVariant)
  router.push('/manager-login')
}

watch(selectedUserId, (userId) => {
  if (userId != null) {
    void loadSelectedUser(userId)
  }
})

watch(activeSection, (section) => {
  if (section.startsWith('system-') && !systemConfig.value && !systemLoading.value) {
    void loadSystemCenter()
  }
})

onMounted(async () => {
  await Promise.all([
    loadDashboard(),
    loadUserList(),
    loadStaffList(),
    loadBranchesList(),
    loadBranchAnalytics(),
    loadCars(),
    loadBrands(),
    loadOrders(),
  ])
})
</script>

<template>
  <WorkbenchShell
    :title="pageTitle"
    :categories="categories"
    :active-section="activeSection"
    :profile="profile"
    :notification-count="orderStats?.pendingOrders ?? 0"
    @select="activeSection = $event as ManagerSection"
    @logout="logout"
  >
    <section
      v-if="activeSection === 'dashboard-revenue'"
      class="section-stack"
    >
      <p
        v-if="dashboardError"
        class="page-error"
      >
        {{ dashboardError }}
      </p>
      <div class="stats-grid stats-grid--four">
        <WorkbenchStatCard
          v-for="card in dashboardCards"
          :key="card.title"
          :title="card.title"
          :value="card.value"
          :icon="card.icon"
          :tone="card.tone"
        />
      </div>

      <WorkbenchPanel title="营收概览">
        <div class="panel-pad">
          <div class="summary-grid">
            <div class="summary-card">
              <span>今日营收</span>
              <strong>{{ formatCurrency(dashboardData?.todayRevenue) }}</strong>
            </div>
            <div class="summary-card">
              <span>总订单数</span>
              <strong>{{ dashboardData?.totalOrders ?? 0 }}</strong>
            </div>
            <div class="summary-card">
              <span>总用户数</span>
              <strong>{{ dashboardData?.totalUsers ?? 0 }}</strong>
            </div>
            <div class="summary-card">
              <span>订单完成率</span>
              <strong>{{ Number(dashboardData?.completionRate ?? 0).toFixed(1) }}%</strong>
            </div>
          </div>
        </div>
      </WorkbenchPanel>
    </section>

    <section
      v-else-if="activeSection === 'dashboard-trends'"
      class="section-stack"
    >
      <WorkbenchPanel title="经营趋势">
        <div class="panel-pad">
          <div class="summary-grid">
            <div
              v-for="item in trendHighlights"
              :key="item.label"
              class="summary-card"
            >
              <span>{{ item.label }}</span>
              <strong>{{ item.value }}</strong>
            </div>
          </div>
        </div>
      </WorkbenchPanel>

      <WorkbenchPanel title="车辆类型占比">
        <table class="data-table data-table--compact">
          <thead>
            <tr>
              <th>车型</th>
              <th>数量</th>
              <th>占比</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="item in carStats?.carTypeStats ?? []"
              :key="item.carType"
            >
              <td>{{ item.carType || '--' }}</td>
              <td>{{ item.count }}</td>
              <td>{{ item.percentage.toFixed(1) }}%</td>
            </tr>
          </tbody>
        </table>
      </WorkbenchPanel>
    </section>

    <section
      v-else-if="activeSection === 'dashboard-recent-orders'"
      class="section-stack"
    >
      <WorkbenchPanel title="最近订单">
        <table class="data-table">
          <thead>
            <tr>
              <th>订单号</th>
              <th>客户</th>
              <th>车辆</th>
              <th>金额</th>
              <th>状态</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="order in recentOrders"
              :key="order.orderId"
            >
              <td class="mono">{{ order.orderNo }}</td>
              <td>{{ order.customerName ?? '--' }}</td>
              <td>{{ order.brand }} {{ order.model }}</td>
              <td class="mono">{{ formatCurrency(order.totalAmount) }}</td>
              <td>
                <StatusTag
                  :variant="statusVariant(order.status)"
                  :label="order.statusText || statusLabel(order.status)"
                />
              </td>
            </tr>
          </tbody>
        </table>
      </WorkbenchPanel>
    </section>

    <section
      v-else-if="activeSection === 'dashboard-popular-cars'"
      class="section-stack"
    >
      <WorkbenchPanel title="热门车辆排行">
        <table class="data-table">
          <thead>
            <tr>
              <th>车辆</th>
              <th>车牌号</th>
              <th>近 30 天订单</th>
              <th>近 30 天营收</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="car in popularCars"
              :key="car.carId"
            >
              <td>{{ car.brand }} {{ car.model }}</td>
              <td class="mono">{{ car.plateNumber }}</td>
              <td>{{ car.rentCount }}</td>
              <td class="mono">{{ formatCurrency(car.revenue) }}</td>
            </tr>
          </tbody>
        </table>
      </WorkbenchPanel>
    </section>

    <section
      v-else-if="activeSection === 'users-list'"
      class="section-stack"
    >
      <WorkbenchPanel title="用户列表">
        <template #actions>
          <input
            v-model="userKeyword"
            class="input"
            type="search"
            placeholder="搜索用户名或手机号"
            @keyup.enter="loadUserList"
          >
          <button
            class="action-btn btn-primary"
            @click="loadUserList"
          >
            查询
          </button>
        </template>
        <table class="data-table">
          <thead>
            <tr>
              <th>用户名</th>
              <th>手机号</th>
              <th>订单数</th>
              <th>累计消费</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="userLoading">
              <td colspan="4">正在加载用户...</td>
            </tr>
            <tr v-else-if="userError">
              <td
                colspan="4"
                class="page-error"
              >
                {{ userError }}
              </td>
            </tr>
            <tr
              v-for="user in userList"
              :key="user.userId"
              class="clickable-row"
              :class="{ selected: selectedUserId === user.userId }"
              @click="selectedUserId = user.userId"
            >
              <td>{{ user.username }}</td>
              <td class="mono">{{ user.phone }}</td>
              <td>{{ user.orderCount }}</td>
              <td class="mono">{{ formatCurrency(user.totalAmount) }}</td>
            </tr>
          </tbody>
        </table>
      </WorkbenchPanel>
    </section>

    <section
      v-else-if="activeSection === 'users-profile'"
      class="section-stack"
    >
      <div class="content-grid content-grid--split users-workspace">
        <WorkbenchPanel
          title="用户列表"
          class="users-panel users-panel--list"
        >
          <template #actions>
            <input
              v-model="userKeyword"
              class="input"
              type="search"
              placeholder="搜索用户名或手机号"
              @keyup.enter="loadUserList"
            >
            <button
              class="action-btn btn-primary"
              @click="loadUserList"
            >
              查询
            </button>
          </template>
          <table class="data-table">
            <thead>
              <tr>
                <th>用户名</th>
                <th>手机号</th>
                <th>订单数</th>
                <th>累计消费</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="userLoading">
                <td colspan="4">正在加载用户...</td>
              </tr>
              <tr v-else-if="userError">
                <td
                  colspan="4"
                  class="page-error"
                >
                  {{ userError }}
                </td>
              </tr>
              <tr
                v-for="user in userList"
                :key="user.userId"
                class="clickable-row"
                :class="{ selected: selectedUserId === user.userId }"
                @click="selectedUserId = user.userId"
              >
                <td>{{ user.username }}</td>
                <td class="mono">{{ user.phone }}</td>
                <td>{{ user.orderCount }}</td>
                <td class="mono">{{ formatCurrency(user.totalAmount) }}</td>
              </tr>
            </tbody>
          </table>
        </WorkbenchPanel>

        <WorkbenchPanel
          title="用户详情"
          class="users-panel users-panel--detail"
        >
          <div class="panel-pad users-detail-body">
            <div
              v-if="selectedUserLoading"
              class="empty-state"
            >
              正在加载用户详情...
            </div>
            <template v-else-if="selectedUserProfile">
              <div class="detail-grid">
                <div class="detail-item">
                  <span>用户名</span>
                  <strong>{{ selectedUserProfile.username }}</strong>
                </div>
                <div class="detail-item">
                  <span>手机号</span>
                  <strong class="mono">{{ selectedUserProfile.phone }}</strong>
                </div>
                <div class="detail-item">
                  <span>邮箱</span>
                  <strong>{{ selectedUserProfile.email || '--' }}</strong>
                </div>
                <div class="detail-item">
                  <span>订单数</span>
                  <strong>{{ selectedUserOrders.length }}</strong>
                </div>
              </div>

              <div class="section-toggle-row">
                <h4 class="subheading subheading--compact">该用户所有订单</h4>
                <button
                  type="button"
                  class="action-btn btn-outline toggle-btn"
                  @click="userOrdersExpanded = !userOrdersExpanded"
                >
                  {{ userOrdersExpanded ? '收起订单' : '展开订单' }}
                </button>
              </div>
              <Transition name="panel-drop">
                <div
                  v-if="userOrdersExpanded"
                  class="orders-expand-area"
                >
                  <div class="orders-scroll-shell">
                    <table class="data-table data-table--compact">
                      <thead>
                        <tr>
                          <th>订单号</th>
                          <th>车辆</th>
                          <th>时间</th>
                          <th>金额</th>
                          <th>状态</th>
                          <th>操作</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr
                          v-for="order in selectedUserOrders"
                          :key="order.orderId"
                        >
                          <td class="mono">{{ order.orderNo }}</td>
                          <td>{{ order.brand }} {{ order.model }}</td>
                          <td class="mono">{{ formatDateTime(order.rentStartTime) }}</td>
                          <td class="mono">{{ formatCurrency(order.totalAmount) }}</td>
                          <td>
                            <StatusTag
                              :variant="statusVariant(order.status)"
                              :label="order.statusText || statusLabel(order.status)"
                            />
                          </td>
                          <td>
                            <button
                              class="action-btn btn-outline"
                              @click="openOrderDetail(order.orderId)"
                            >
                              详细
                            </button>
                          </td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                </div>
              </Transition>
            </template>
            <div
              v-else
              class="empty-state"
            >
              选择左侧用户后，这里会展示资料和订单。
            </div>
          </div>
        </WorkbenchPanel>
      </div>

    </section>

    <section
      v-else-if="activeSection === 'staff-list'"
      class="section-stack"
    >
      <WorkbenchPanel title="员工列表">
        <template #actions>
          <button
            class="action-btn btn-outline"
            @click="loadStaffList"
          >
            刷新
          </button>
          <button
            class="action-btn btn-primary"
            @click="activeSection = 'staff-editor'"
          >
            新增员工
          </button>
        </template>
        <table class="data-table">
          <thead>
            <tr>
              <th>工号</th>
              <th>姓名</th>
              <th>岗位</th>
              <th>所属网点</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="staffLoading">
              <td colspan="5">正在加载员工...</td>
            </tr>
            <tr v-else-if="staffError">
              <td
                colspan="5"
                class="page-error"
              >
                {{ staffError }}
              </td>
            </tr>
            <tr
              v-for="staff in staffList"
              :key="staff.employeeId"
            >
              <td class="mono">{{ staff.empNo }}</td>
              <td>{{ staff.name }}</td>
              <td>{{ staff.position }}</td>
              <td>{{ staff.branchLocation ?? '--' }}</td>
              <td>
                <button
                  class="action-btn btn-outline"
                  @click="
                    editStaff(staff);
                    activeSection = 'staff-editor'
                  "
                >
                  编辑
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </WorkbenchPanel>
    </section>

    <section
      v-else-if="activeSection === 'staff-editor'"
      class="section-stack"
    >
      <div class="content-grid content-grid--split staff-workspace">
        <WorkbenchPanel
          title="员工列表"
          class="staff-panel staff-panel--list"
        >
          <template #actions>
            <button
              class="action-btn btn-outline"
              @click="loadStaffList"
            >
              刷新
            </button>
          </template>
          <div class="staff-list-scroll">
            <table class="data-table">
              <thead>
                <tr>
                  <th>工号</th>
                  <th>姓名</th>
                  <th>岗位</th>
                  <th>所属网点</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="staffLoading">
                  <td colspan="5">正在加载员工...</td>
                </tr>
                <tr v-else-if="staffError">
                  <td
                    colspan="5"
                    class="page-error"
                  >
                    {{ staffError }}
                  </td>
                </tr>
                <tr
                  v-for="staff in staffList"
                  :key="staff.employeeId"
                >
                  <td class="mono">{{ staff.empNo }}</td>
                  <td>{{ staff.name }}</td>
                  <td>{{ staff.position }}</td>
                  <td>{{ staff.branchLocation ?? '--' }}</td>
                  <td>
                    <div class="action-row">
                      <button
                        class="action-btn btn-outline"
                        @click="editStaff(staff)"
                      >
                        编辑
                      </button>
                      <button
                        class="action-btn btn-outline danger"
                        @click="prepareDeleteStaff(staff)"
                      >
                        删除
                      </button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </WorkbenchPanel>

        <div class="panel-stack staff-side-stack">
          <WorkbenchPanel
            :title="staffMode === 'create' ? '新增员工' : '编辑员工'"
            class="staff-panel staff-panel--detail"
          >
            <div class="form-pad">
              <div class="form-grid">
                <label class="field">
                  <span>工号</span>
                  <input
                    v-model="staffForm.empNo"
                    class="input"
                    :disabled="staffMode === 'edit'"
                    type="text"
                    placeholder="例如 EMP1008"
                  >
                </label>
                <label class="field">
                  <span>姓名</span>
                  <input
                    v-model="staffForm.name"
                    class="input"
                    type="text"
                    placeholder="输入员工姓名"
                  >
                </label>
                <label class="field">
                  <span>岗位</span>
                  <input
                    v-model="staffForm.position"
                    class="input"
                    type="text"
                    placeholder="例如 门店经理"
                  >
                </label>
                <label class="field">
                  <span>手机号</span>
                  <input
                    v-model="staffForm.phone"
                    class="input"
                    type="text"
                    placeholder="输入手机号"
                  >
                </label>
                <label class="field field--full">
                  <span>所属网点</span>
                  <select
                    v-model="staffForm.branchId"
                    class="input"
                  >
                    <option :value="null">请选择网点</option>
                    <option
                      v-for="branch in branches"
                      :key="branch.id"
                      :value="branch.id"
                    >
                      {{ branch.location }}
                    </option>
                  </select>
                </label>
              </div>
              <p
                v-if="staffSaveError"
                class="page-error"
              >
                {{ staffSaveError }}
              </p>
              <p
                v-else-if="staffMessage"
                class="page-success"
              >
                {{ staffMessage }}
              </p>
              <div class="button-row">
                <button
                  class="action-btn btn-primary"
                  :disabled="staffSaving"
                  @click="saveStaff"
                >
                  {{ staffSaving ? '保存中...' : '保存员工' }}
                </button>
                <button
                  class="action-btn btn-outline"
                  @click="resetStaffForm"
                >
                  重置
                </button>
              </div>
            </div>
          </WorkbenchPanel>

          <WorkbenchPanel
            title="删除员工"
            class="staff-panel staff-panel--detail"
          >
            <div class="form-pad">
              <div class="form-grid">
                <label class="field field--full">
                  <span>选择员工</span>
                  <select
                    class="input"
                    :value="deleteCandidate?.employeeId ?? ''"
                    @change="syncDeleteCandidate(($event.target as HTMLSelectElement).value)"
                  >
                    <option value="">请选择要删除的员工</option>
                    <option
                      v-for="staff in staffList"
                      :key="`delete-${staff.employeeId}`"
                      :value="staff.employeeId"
                    >
                      {{ staff.empNo }} - {{ staff.name }}
                    </option>
                  </select>
                </label>
              </div>

              <div
                v-if="deleteCandidate"
                class="delete-card"
              >
                <div class="detail-grid">
                  <div class="detail-item">
                    <span>员工编号</span>
                    <strong class="mono">{{ deleteCandidate.empNo }}</strong>
                  </div>
                  <div class="detail-item">
                    <span>员工姓名</span>
                    <strong>{{ deleteCandidate.name }}</strong>
                  </div>
                  <div class="detail-item">
                    <span>岗位</span>
                    <strong>{{ deleteCandidate.position }}</strong>
                  </div>
                  <div class="detail-item">
                    <span>所属网点</span>
                    <strong>{{ deleteCandidate.branchLocation ?? '--' }}</strong>
                  </div>
                </div>
                <p class="delete-hint">
                  删除后会将该员工的 `status` 从 `0` 更新为 `1`，不会物理删除数据。
                </p>
                <p
                  v-if="staffDeleteError"
                  class="page-error"
                >
                  {{ staffDeleteError }}
                </p>
                <p
                  v-else-if="staffDeleteMessage"
                  class="page-success"
                >
                  {{ staffDeleteMessage }}
                </p>
                <div class="button-row">
                  <button
                    class="action-btn btn-outline danger"
                    :disabled="staffDeleting"
                    @click="confirmDeleteStaff"
                  >
                    {{ staffDeleting ? '删除中...' : '确认删除员工' }}
                  </button>
                  <button
                    class="action-btn btn-outline"
                    :disabled="staffDeleting"
                    @click="resetDeleteStaff"
                  >
                    取消选择
                  </button>
                </div>
              </div>

              <div
                v-else
                class="empty-state empty-state--compact"
              >
                请选择一位员工，再执行删除。
              </div>
            </div>
          </WorkbenchPanel>
        </div>
      </div>
    </section>

    <section
      v-else-if="activeSection === 'branches-management'"
      class="section-stack"
    >
      <div class="content-grid content-grid--split branch-workspace">
        <WorkbenchPanel
          title="网点列表"
          class="branch-panel branch-panel--list"
        >
          <template #actions>
            <button
              class="action-btn btn-outline"
              @click="loadBranchesList"
            >
              刷新
            </button>
            <button
              class="action-btn btn-primary"
              @click="resetBranchForm"
            >
              新增网点
            </button>
          </template>
          <div class="branch-list-scroll">
            <table class="data-table">
              <thead>
                <tr>
                  <th>网点</th>
                  <th>员工数</th>
                  <th>今日订单</th>
                  <th>今日营收</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="branchesLoading">
                  <td colspan="5">正在加载网点...</td>
                </tr>
                <tr v-else-if="branchesError">
                  <td
                    colspan="5"
                    class="page-error"
                  >
                    {{ branchesError }}
                  </td>
                </tr>
                <tr
                  v-for="branch in branches"
                  :key="branch.id"
                  class="clickable-row"
                  :class="{ selected: selectedBranchId === branch.id }"
                  @click="selectBranch(branch.id)"
                >
                  <td>{{ branch.location }}</td>
                  <td>{{ staffList.filter((staff) => staff.branchId === branch.id).length }}</td>
                  <td>{{ branchOrderSnapshot.filter((order) => Number(order.branchId ?? -1) === branch.id && order.rentStartTime.slice(0, 10) === new Date().toISOString().slice(0, 10)).length }}</td>
                  <td class="mono">
                    {{ formatCurrency(branchOrderSnapshot.filter((order) => Number(order.branchId ?? -1) === branch.id && order.rentStartTime.slice(0, 10) === new Date().toISOString().slice(0, 10)).reduce((sum, order) => sum + Number(order.totalAmount ?? 0), 0)) }}
                  </td>
                  <td class="action-row">
                    <button
                      class="action-btn btn-outline"
                      @click.stop="editBranch(branch)"
                    >
                      编辑
                    </button>
                    <button
                      class="action-btn btn-outline danger"
                      @click.stop="removeBranch(branch.id)"
                    >
                      删除
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </WorkbenchPanel>

        <WorkbenchPanel
          :title="branchMode === 'create' ? '新增网点' : '编辑网点'"
          class="branch-panel branch-panel--detail"
        >
          <div class="form-pad">
            <label class="field">
              <span>网点位置</span>
              <input
                v-model="branchForm.location"
                class="input"
                type="text"
                placeholder="例如 上海市浦东新区机场大道店"
              >
            </label>
            <p
              v-if="branchSaveError"
              class="page-error"
            >
              {{ branchSaveError }}
            </p>
            <p
              v-else-if="branchMessage"
              class="page-success"
            >
              {{ branchMessage }}
            </p>
            <div class="button-row">
              <button
                class="action-btn btn-primary"
                :disabled="branchSaving"
                @click="saveBranch"
              >
                {{ branchSaving ? '保存中...' : '保存网点' }}
              </button>
              <button
                class="action-btn btn-outline"
                @click="resetBranchForm"
              >
                重置
              </button>
            </div>

            <div
              v-if="selectedBranch"
              class="branch-summary"
            >
              <h4 class="subheading">网点详情</h4>
              <div class="detail-grid">
                <div class="detail-item">
                  <span>网点编号</span>
                  <strong class="mono">{{ selectedBranch.id }}</strong>
                </div>
                <div class="detail-item">
                  <span>所属城市</span>
                  <strong>{{ selectedBranch.city || '--' }}</strong>
                </div>
                <div class="detail-item">
                  <span>行政区</span>
                  <strong>{{ selectedBranch.district || '--' }}</strong>
                </div>
                <div class="detail-item">
                  <span>定位坐标</span>
                  <strong class="mono">{{ selectedBranch.lat }}, {{ selectedBranch.lng }}</strong>
                </div>
              </div>

              <div class="stats-grid stats-grid--two compact-top">
                <WorkbenchStatCard
                  title="员工数"
                  :value="String(selectedBranchSummary.employeeCount)"
                  icon="EMP"
                  tone="blue"
                />
                <WorkbenchStatCard
                  title="今日营收"
                  :value="formatCurrency(selectedBranchSummary.todayRevenue)"
                  icon="REV"
                  tone="green"
                />
                <WorkbenchStatCard
                  title="今日订单"
                  :value="String(selectedBranchSummary.todayOrders)"
                  icon="TOD"
                  tone="gold"
                />
                <WorkbenchStatCard
                  title="进行中订单"
                  :value="String(selectedBranchSummary.activeOrders)"
                  icon="RUN"
                  tone="red"
                />
              </div>

              <h4 class="subheading">该网点最近订单</h4>
              <table class="data-table data-table--compact">
                <thead>
                  <tr>
                    <th>订单号</th>
                    <th>客户</th>
                    <th>金额</th>
                    <th>状态</th>
                  </tr>
                </thead>
                <tbody>
                  <tr
                    v-for="order in selectedBranchOrders.slice(0, 6)"
                    :key="order.orderId"
                  >
                    <td class="mono">{{ order.orderNo }}</td>
                    <td>{{ order.customerName ?? '--' }}</td>
                    <td class="mono">{{ formatCurrency(order.totalAmount) }}</td>
                    <td>
                      <StatusTag
                        :variant="statusVariant(order.status)"
                        :label="order.statusText || statusLabel(order.status)"
                      />
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </WorkbenchPanel>
      </div>
    </section>

    <section
      v-else-if="activeSection === 'cars-list'"
      class="section-stack"
    >
      <WorkbenchPanel title="车辆列表">
        <template #actions>
          <button
            class="action-btn btn-outline"
            @click="loadCars"
          >
            刷新
          </button>
          <button
            class="action-btn btn-primary"
            @click="
              resetCarForm();
              activeSection = 'cars-editor'
            "
          >
            新增车辆
          </button>
        </template>
        <p
          v-if="carStatusError"
          class="page-error panel-inline-message"
        >
          {{ carStatusError }}
        </p>
        <table class="data-table">
          <thead>
            <tr>
              <th>车牌号</th>
              <th>车型</th>
              <th>状态</th>
              <th>里程</th>
              <th>日租金</th>
              <th>车辆状态维护</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="carLoading">
              <td colspan="6">正在加载车辆...</td>
            </tr>
            <tr v-else-if="carError">
              <td
                colspan="6"
                class="page-error"
              >
                {{ carError }}
              </td>
            </tr>
            <tr
              v-for="car in carList"
              :key="car.id"
            >
              <td class="mono">{{ car.plateNumber }}</td>
              <td>{{ car.brand }} {{ car.model }}</td>
              <td>
                <StatusTag
                  :variant="carStatusVariant(car.status)"
                  :label="carStatusLabel(car.status)"
                />
              </td>
              <td class="mono">{{ car.currentMileage ?? '--' }} km</td>
              <td class="mono">{{ formatCurrency(car.dailyRent) }}</td>
              <td class="status-actions">
                <select
                  v-model="carStatusDraft[car.id].status"
                  class="input input--compact"
                >
                  <option
                    v-for="option in carStatusOptions"
                    :key="option.value"
                    :value="option.value"
                  >
                    {{ option.label }}
                  </option>
                </select>
                <button
                  class="action-btn btn-outline"
                  :disabled="carStatusSavingId === car.id"
                  @click="saveCarStatus(car.id)"
                >
                  {{ carStatusSavingId === car.id ? '保存中' : '保存状态' }}
                </button>
                <button
                  class="action-btn btn-outline"
                  @click="
                    editCar(car);
                    activeSection = 'cars-editor'
                  "
                >
                  编辑车辆
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </WorkbenchPanel>
    </section>

    <section
      v-else-if="activeSection === 'cars-editor'"
      class="section-stack"
    >
      <div class="content-grid content-grid--split car-workspace">
        <WorkbenchPanel
          title="车辆列表"
          class="car-panel car-panel--list"
        >
          <template #actions>
            <button
              class="action-btn btn-outline"
              @click="loadCars"
            >
              刷新
            </button>
            <button
              class="action-btn btn-primary"
              @click="resetCarForm"
            >
              新增车辆
            </button>
          </template>
          <p
            v-if="carStatusError"
            class="page-error panel-inline-message"
          >
            {{ carStatusError }}
          </p>
          <div class="car-list-scroll">
            <table class="data-table">
              <thead>
                <tr>
                  <th>车牌号</th>
                  <th>车型</th>
                  <th>状态</th>
                  <th>里程</th>
                  <th>日租金</th>
                  <th>车辆状态维护</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="carLoading">
                  <td colspan="6">正在加载车辆...</td>
                </tr>
                <tr v-else-if="carError">
                  <td
                    colspan="6"
                    class="page-error"
                  >
                    {{ carError }}
                  </td>
                </tr>
                <tr
                  v-for="car in carList"
                  :key="car.id"
                >
                  <td class="mono">{{ car.plateNumber }}</td>
                  <td>{{ car.brand }} {{ car.model }}</td>
                  <td>
                    <StatusTag
                      :variant="carStatusVariant(car.status)"
                      :label="carStatusLabel(car.status)"
                    />
                  </td>
                  <td class="mono">{{ car.currentMileage ?? '--' }} km</td>
                  <td class="mono">{{ formatCurrency(car.dailyRent) }}</td>
                  <td class="status-actions">
                    <select
                      v-model="carStatusDraft[car.id].status"
                      class="input input--compact"
                    >
                      <option
                        v-for="option in carStatusOptions"
                        :key="option.value"
                        :value="option.value"
                      >
                        {{ option.label }}
                      </option>
                    </select>
                    <button
                      class="action-btn btn-outline"
                      :disabled="carStatusSavingId === car.id"
                      @click="saveCarStatus(car.id)"
                    >
                      {{ carStatusSavingId === car.id ? '保存中' : '保存状态' }}
                    </button>
                    <button
                      class="action-btn btn-outline"
                      @click="editCar(car)"
                    >
                      编辑车辆
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </WorkbenchPanel>

        <WorkbenchPanel
          :title="carMode === 'create' ? '新增车辆' : '编辑车辆'"
          class="car-panel car-panel--detail"
        >
          <div class="form-pad">
            <div class="form-grid">
              <label class="field">
                <span>品牌</span>
                <input
                  v-model="carForm.brand"
                  class="input"
                  type="text"
                  placeholder="例如 比亚迪"
                >
              </label>
              <label class="field">
                <span>型号</span>
                <input
                  v-model="carForm.model"
                  class="input"
                  type="text"
                  placeholder="例如 海豹 DM-i"
                >
              </label>
              <label class="field">
                <span>车牌号</span>
                <input
                  v-model="carForm.plateNumber"
                  class="input"
                  type="text"
                  placeholder="例如 沪A12345"
                >
              </label>
              <label class="field">
                <span>日租金</span>
                <input
                  v-model="carForm.dailyRent"
                  class="input"
                  type="number"
                  placeholder="输入日租金"
                >
              </label>
              <label class="field">
                <span>座位数</span>
                <input
                  v-model="carForm.seatCount"
                  class="input"
                  type="number"
                  placeholder="输入座位数"
                >
              </label>
              <label class="field">
                <span>车型</span>
                <select
                  v-model="carForm.carType"
                  class="input"
                >
                  <option value="">请选择车型</option>
                  <option
                    v-for="option in carTypeOptions"
                    :key="option"
                    :value="option"
                  >
                    {{ option }}
                  </option>
                </select>
              </label>
              <label class="field field--full">
                <span>能源类型</span>
                <select
                  v-model="carForm.energyType"
                  class="input"
                >
                  <option value="">请选择能源类型</option>
                  <option
                    v-for="option in energyTypeOptions"
                    :key="option"
                    :value="option"
                  >
                    {{ option }}
                  </option>
                </select>
              </label>
            </div>
            <p
              v-if="carSaveError"
              class="page-error"
            >
              {{ carSaveError }}
            </p>
            <p
              v-else-if="carSaveMessage"
              class="page-success"
            >
              {{ carSaveMessage }}
            </p>
            <div class="button-row">
              <button
                class="action-btn btn-primary"
                :disabled="carSaving"
                @click="saveCar"
              >
                {{ carSaving ? '保存中...' : '保存车辆' }}
              </button>
              <button
                class="action-btn btn-outline"
                @click="resetCarForm"
              >
                重置
              </button>
            </div>
          </div>
        </WorkbenchPanel>
      </div>
    </section>

    <section
      v-else-if="activeSection === 'brands-management'"
      class="section-stack"
    >
      <div class="content-grid content-grid--split">
        <WorkbenchPanel title="新增品牌">
          <div class="form-pad brand-form-pad">
            <div class="brand-form-intro">
              <span class="brand-form-eyebrow">车辆品牌库</span>
              <strong>{{ sortedBrandList.length }} 个品牌</strong>
            </div>
            <div class="form-grid form-grid--single">
              <label class="field field--full">
                <span>品牌名称</span>
                <input
                  v-model="brandNewName"
                  class="input"
                  type="text"
                  placeholder="输入品牌名称"
                  @keyup.enter="addBrand"
                >
              </label>
            </div>
            <p
              v-if="brandError"
              class="page-error"
            >
              {{ brandError }}
            </p>
            <div class="button-row">
              <button
                class="action-btn btn-primary"
                :disabled="brandSaving"
                @click="addBrand"
              >
                {{ brandSaving ? '保存中...' : '新增品牌' }}
              </button>
            </div>
          </div>
        </WorkbenchPanel>

        <WorkbenchPanel title="品牌列表">
          <div class="brand-list-shell">
            <table class="data-table data-table--compact">
              <thead>
                <tr>
                  <th>品牌名称</th>
                  <th>编号</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="brandLoading">
                  <td colspan="3">正在加载品牌...</td>
                </tr>
                <tr v-else-if="brandError">
                  <td
                    colspan="3"
                    class="page-error"
                  >
                    {{ brandError }}
                  </td>
                </tr>
                <tr
                  v-for="brand in sortedBrandList"
                  :key="brand.id"
                >
                  <td>{{ brand.brandName }}</td>
                  <td class="mono">#{{ brand.id }}</td>
                  <td>
                    <button
                      class="action-btn btn-outline danger"
                      type="button"
                      @click="removeBrand(brand.id)"
                    >
                      删除
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </WorkbenchPanel>
      </div>
    </section>

    <section
      v-else-if="activeSection === 'orders-list'"
      class="section-stack"
    >
      <WorkbenchPanel title="订单列表">
        <template #actions>
          <input
            v-model="orderFilters.phone"
            class="input"
            type="text"
            placeholder="手机号"
          >
          <input
            v-model="orderFilters.orderNo"
            class="input"
            type="text"
            placeholder="订单号"
          >
          <select
            v-model="orderFilters.status"
            class="input"
          >
            <option value="">全部状态</option>
            <option value="1">待交车</option>
            <option value="2">待还车</option>
            <option value="3">已完成</option>
          </select>
          <button
            class="action-btn btn-primary"
            @click="loadOrders"
          >
            查询
          </button>
        </template>
        <div class="summary-strip">
          <div class="summary-inline">
            <span>当前结果</span>
            <strong>{{ ordersSummary.count }} 笔</strong>
          </div>
          <div class="summary-inline">
            <span>订单金额合计</span>
            <strong>{{ formatCurrency(ordersSummary.total) }}</strong>
          </div>
        </div>
        <table class="data-table">
          <thead>
            <tr>
              <th>订单号</th>
              <th>客户</th>
              <th>车辆</th>
              <th>取车时间</th>
              <th>金额</th>
              <th>状态</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="ordersLoading">
              <td colspan="6">正在加载订单...</td>
            </tr>
            <tr v-else-if="ordersError">
              <td
                colspan="6"
                class="page-error"
              >
                {{ ordersError }}
              </td>
            </tr>
            <tr
              v-for="order in ordersList"
              :key="order.orderId"
            >
              <td class="mono">{{ order.orderNo }}</td>
              <td>
                <div>{{ order.customerName ?? '--' }}</div>
                <div class="muted mono">{{ order.customerPhone ?? '--' }}</div>
              </td>
              <td>{{ order.brand }} {{ order.model }}</td>
              <td class="mono">{{ formatDateTime(order.rentStartTime) }}</td>
              <td class="mono">{{ formatCurrency(order.totalAmount) }}</td>
              <td>
                <StatusTag
                  :variant="statusVariant(order.status)"
                  :label="order.statusText || statusLabel(order.status)"
                />
              </td>
            </tr>
          </tbody>
        </table>
      </WorkbenchPanel>
    </section>

    <section
      v-else-if="activeSection === 'orders-settlement'"
      class="section-stack"
    >
      <WorkbenchPanel title="还车结算">
        <template #actions>
          <select
            v-model="settlementQuery.mode"
            class="input"
          >
            <option value="orderNo">按订单号</option>
            <option value="phone">按手机号</option>
          </select>
          <input
            v-model="settlementQuery.keyword"
            class="input"
            type="text"
            :placeholder="settlementQuery.mode === 'orderNo' ? '输入订单号' : '输入手机号'"
            @keyup.enter="lookupSettlementOrder"
          >
          <button
            class="action-btn btn-primary"
            :disabled="settlementLoading"
            @click="lookupSettlementOrder"
          >
            查询订单
          </button>
        </template>
        <div class="panel-pad">
          <p
            v-if="settlementError"
            class="page-error"
          >
            {{ settlementError }}
          </p>
          <template v-if="settlementOrder">
            <div class="detail-grid">
              <div class="detail-item">
                <span>订单号</span>
                <strong class="mono">{{ settlementOrder.orderNo }}</strong>
              </div>
              <div class="detail-item">
                <span>客户</span>
                <strong>{{ settlementOrder.customerName ?? '--' }}</strong>
              </div>
              <div class="detail-item">
                <span>车辆</span>
                <strong>{{ settlementOrder.brand }} {{ settlementOrder.model }}</strong>
              </div>
              <div class="detail-item">
                <span>基础租金</span>
                <strong>{{ formatCurrency(settlementOrder.totalAmount) }}</strong>
              </div>
            </div>

            <div class="form-grid compact-top">
              <label class="field">
                <span>当前里程</span>
                <input
                  v-model="settlementForm.currentMileage"
                  class="input"
                  type="number"
                  placeholder="输入当前里程"
                >
              </label>
              <label class="field">
                <span>车损费用</span>
                <input
                  v-model="settlementForm.damageCost"
                  class="input"
                  type="number"
                  placeholder="默认为 0"
                >
              </label>
              <label class="field field--full">
                <span>备注</span>
                <textarea
                  v-model="settlementForm.remark"
                  class="input textarea"
                  placeholder="填写验车说明"
                ></textarea>
              </label>
            </div>

            <div class="button-row">
              <button
                class="action-btn btn-primary"
                :disabled="settlementLoading"
                @click="submitSettlement"
              >
                {{ settlementLoading ? '结算中...' : '提交结算' }}
              </button>
            </div>

            <div
              v-if="settlementResult"
              class="result-card"
            >
              <h4 class="subheading">结算结果</h4>
              <div class="detail-grid">
                <div class="detail-item">
                  <span>超里程</span>
                  <strong>{{ settlementResult.overMileage }} km</strong>
                </div>
                <div class="detail-item">
                  <span>超里程费用</span>
                  <strong>{{ formatCurrency(settlementResult.overMileageFee) }}</strong>
                </div>
                <div class="detail-item">
                  <span>车损费用</span>
                  <strong>{{ formatCurrency(settlementResult.damageCost) }}</strong>
                </div>
                <div class="detail-item">
                  <span>额外费用合计</span>
                  <strong>{{ formatCurrency(settlementResult.totalExtraFee) }}</strong>
                </div>
              </div>
            </div>
          </template>
          <div
            v-else
            class="empty-state"
          >
            输入订单号或手机号后，可以在这里完成还车结算。
          </div>
        </div>
      </WorkbenchPanel>
    </section>

    <section
      v-else-if="activeSection === 'reports-operations'"
      class="section-stack"
    >
      <div class="stats-grid stats-grid--four">
        <WorkbenchStatCard
          v-for="card in reportCards"
          :key="card.title"
          :title="card.title"
          :value="card.value"
          :icon="card.icon"
          :tone="card.tone"
        />
      </div>

      <div class="content-grid content-grid--main">
        <WorkbenchPanel title="营收趋势摘要">
          <div class="panel-pad">
            <div class="summary-grid">
              <div
                v-for="item in trendHighlights"
                :key="item.label"
                class="summary-card"
              >
                <span>{{ item.label }}</span>
                <strong>{{ item.value }}</strong>
              </div>
            </div>
          </div>
        </WorkbenchPanel>

        <WorkbenchPanel title="车辆类型占比">
          <table class="data-table data-table--compact">
            <thead>
              <tr>
                <th>车型</th>
                <th>数量</th>
                <th>占比</th>
              </tr>
            </thead>
            <tbody>
              <tr
                v-for="item in carStats?.carTypeStats ?? []"
                :key="item.carType"
              >
                <td>{{ item.carType || '--' }}</td>
                <td>{{ item.count }}</td>
                <td>{{ item.percentage.toFixed(1) }}%</td>
              </tr>
            </tbody>
          </table>
        </WorkbenchPanel>
      </div>

      <WorkbenchPanel title="热门车辆排行">
        <table class="data-table">
          <thead>
            <tr>
              <th>排名</th>
              <th>车辆</th>
              <th>近 30 天订单</th>
              <th>近 30 天营收</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="(car, index) in popularCars"
              :key="car.carId"
            >
              <td>{{ index + 1 }}</td>
              <td>{{ car.brand }} {{ car.model }}</td>
              <td>{{ car.rentCount }}</td>
              <td class="mono">{{ formatCurrency(car.revenue) }}</td>
            </tr>
          </tbody>
        </table>
      </WorkbenchPanel>
    </section>

    <section
      v-else-if="activeSection === 'reports-hot-cars'"
      class="section-stack"
    >
      <WorkbenchPanel title="热门车辆排行">
        <table class="data-table">
          <thead>
            <tr>
              <th>排名</th>
              <th>车辆</th>
              <th>近 30 天订单</th>
              <th>近 30 天营收</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="(car, index) in popularCars"
              :key="car.carId"
            >
              <td>{{ index + 1 }}</td>
              <td>{{ car.brand }} {{ car.model }}</td>
              <td>{{ car.rentCount }}</td>
              <td class="mono">{{ formatCurrency(car.revenue) }}</td>
            </tr>
          </tbody>
        </table>
      </WorkbenchPanel>
    </section>

    <section
      v-else-if="activeSection === 'system-config'"
      class="section-stack"
    >
      <WorkbenchPanel title="系统配置">
        <div class="form-pad">
          <div
            v-if="systemLoading && !systemConfig"
            class="empty-state"
          >
            正在加载系统配置...
          </div>
          <template v-else-if="systemConfig">
            <div class="form-grid">
                <label class="field">
                  <span>营业时间</span>
                  <input
                    v-model="systemConfig.businessHours"
                    class="input"
                    type="text"
                  >
                </label>
                <label class="field">
                  <span>联系电话</span>
                  <input
                    v-model="systemConfig.contactInfo"
                    class="input"
                    type="text"
                  >
                </label>
                <label class="field">
                  <span>最短租期</span>
                  <input
                    v-model.number="systemConfig.minRentalDays"
                    class="input"
                    type="number"
                  >
                </label>
                <label class="field">
                  <span>最长租期</span>
                  <input
                    v-model.number="systemConfig.maxRentalDays"
                    class="input"
                    type="number"
                  >
                </label>
                <label class="field">
                  <span>押金金额</span>
                  <input
                    v-model.number="systemConfig.depositAmount"
                    class="input"
                    type="number"
                  >
                </label>
                <label class="field">
                  <span>订单超时分钟</span>
                  <input
                    v-model.number="systemConfig.orderTimeoutMinutes"
                    class="input"
                    type="number"
                  >
                </label>
                <label class="field">
                  <span>最大折扣率</span>
                  <input
                    v-model.number="systemConfig.maxDiscountRate"
                    class="input"
                    type="number"
                    step="0.01"
                  >
                </label>
                <label class="field field--toggle">
                  <input
                    v-model="systemConfig.allowSelfPickup"
                    type="checkbox"
                  >
                  <span>允许自助取车</span>
                </label>
                <label class="field field--toggle">
                  <input
                    v-model="systemConfig.enableNotifications"
                    type="checkbox"
                  >
                  <span>启用通知</span>
                </label>
                <label class="field field--toggle">
                  <input
                    v-model="systemConfig.enableAutoApproval"
                    type="checkbox"
                  >
                  <span>启用自动审批</span>
                </label>
                <label class="field field--toggle">
                  <input
                    v-model="systemConfig.enableLoyaltyProgram"
                    type="checkbox"
                  >
                  <span>启用会员计划</span>
                </label>
                <label class="field field--toggle">
                  <input
                    v-model="systemConfig.maintenanceMode"
                    type="checkbox"
                  >
                  <span>维护模式</span>
                </label>
                <label class="field field--full">
                  <span>维护提示</span>
                  <textarea
                    v-model="systemConfig.maintenanceMessage"
                    class="input textarea"
                  ></textarea>
                </label>
            </div>
            <p
              v-if="systemMessage"
              class="page-success"
            >
              {{ systemMessage }}
            </p>
            <div class="button-row">
              <button
                class="action-btn btn-primary"
                :disabled="systemSaving"
                @click="saveSystemConfigForm"
              >
                {{ systemSaving ? '保存中...' : '保存配置' }}
              </button>
            </div>
          </template>
        </div>
      </WorkbenchPanel>
    </section>

    <section
      v-else-if="activeSection === 'system-health'"
      class="section-stack"
    >
      <WorkbenchPanel title="系统健康">
        <div class="panel-pad">
          <div class="detail-grid">
            <div
              v-for="(value, key) in systemHealth ?? {}"
              :key="String(key)"
              class="detail-item"
            >
              <span>{{ key }}</span>
              <strong>{{ value }}</strong>
            </div>
          </div>
        </div>
      </WorkbenchPanel>
    </section>

    <section
      v-else-if="activeSection === 'system-logs'"
      class="section-stack"
    >
      <WorkbenchPanel title="操作日志">
        <table class="data-table data-table--compact">
          <thead>
            <tr>
              <th>字段</th>
              <th>值</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="(log, index) in systemLogs.slice(0, 8)"
              :key="index"
            >
              <td class="mono">log_{{ index + 1 }}</td>
              <td>{{ JSON.stringify(log) }}</td>
            </tr>
          </tbody>
        </table>
      </WorkbenchPanel>
    </section>

    <section
      v-else
      class="section-stack"
    >
      <WorkbenchPanel title="数据备份">
        <template #actions>
          <button
            class="action-btn btn-primary"
            :disabled="systemSaving"
            @click="runBackup"
          >
            {{ systemSaving ? '处理中...' : '立即备份' }}
          </button>
        </template>
        <table class="data-table data-table--compact">
          <thead>
            <tr>
              <th>备份标识</th>
              <th>内容</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="item in systemBackups"
              :key="getBackupIdentifier(item)"
            >
              <td class="mono">{{ getBackupIdentifier(item) || '--' }}</td>
              <td>{{ JSON.stringify(item) }}</td>
              <td>
                <button
                  class="action-btn btn-outline danger"
                  @click="removeBackup(item)"
                >
                  删除
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </WorkbenchPanel>
    </section>

    <Transition name="modal-fade">
      <div
        v-if="selectedOrderDetail || selectedOrderDetailLoading || selectedOrderDetailError"
        class="modal-backdrop"
        @click.self="closeOrderDetail"
      >
        <div class="modal-card">
          <div class="modal-header">
            <div>
              <h3>订单详细信息</h3>
              <p>查看订单基础信息、车辆、网点与处理员工。</p>
            </div>
            <button
              type="button"
              class="modal-close"
              @click="closeOrderDetail"
            >
              CLOSE
            </button>
          </div>

          <div class="modal-body">
            <div
              v-if="selectedOrderDetailLoading"
              class="empty-state modal-empty"
            >
              正在加载订单详情...
            </div>
            <p
              v-else-if="selectedOrderDetailError"
              class="page-error"
            >
              {{ selectedOrderDetailError }}
            </p>
            <template v-else-if="selectedOrderDetail">
              <div class="order-hero">
                <div>
                  <span class="hero-label">订单号</span>
                  <strong class="mono">{{ selectedOrderDetail.orderNo }}</strong>
                </div>
                <StatusTag
                  :variant="statusVariant(selectedOrderDetail.status)"
                  :label="selectedOrderDetail.statusText || statusLabel(selectedOrderDetail.status)"
                />
              </div>

              <div class="detail-grid detail-grid--modal">
                <div class="detail-item">
                  <span>取车时间</span>
                  <strong class="mono">{{ formatDateTime(selectedOrderDetail.rentStartTime) }}</strong>
                </div>
                <div class="detail-item">
                  <span>还车时间</span>
                  <strong class="mono">{{ formatDateTime(selectedOrderDetail.rentEndTime) }}</strong>
                </div>
                <div class="detail-item">
                  <span>客户姓名</span>
                  <strong>{{ selectedOrderDetail.customerName ?? '--' }}</strong>
                </div>
                <div class="detail-item">
                  <span>联系电话</span>
                  <strong class="mono">{{ selectedOrderDetail.customerPhone ?? '--' }}</strong>
                </div>
                <div class="detail-item">
                  <span>车辆信息</span>
                  <strong>{{ selectedOrderDetail.brand }} {{ selectedOrderDetail.model }}</strong>
                </div>
                <div class="detail-item">
                  <span>车牌号</span>
                  <strong class="mono">{{ selectedOrderDetail.plateNumber }}</strong>
                </div>
                <div class="detail-item">
                  <span>订单金额</span>
                  <strong>{{ formatCurrency(selectedOrderDetail.totalAmount) }}</strong>
                </div>
                <div class="detail-item">
                  <span>取车网点</span>
                  <strong>{{ selectedOrderDetail.branchLocation || (selectedOrderDetail.branchId ? `网点 #${selectedOrderDetail.branchId}` : '--') }}</strong>
                </div>
                <div class="detail-item">
                  <span>处理员工</span>
                  <strong>{{ selectedOrderDetail.employeeName || '--' }}</strong>
                </div>
                <div class="detail-item">
                  <span>员工编号</span>
                  <strong class="mono">{{ selectedOrderDetail.employeeId ?? '--' }}</strong>
                </div>
              </div>
            </template>
          </div>
        </div>
      </div>
    </Transition>
  </WorkbenchShell>
</template>

<style scoped>
.section-stack {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.stats-grid {
  display: grid;
  gap: 18px;
}

.stats-grid--four {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.stats-grid--two {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.content-grid {
  display: grid;
  gap: 24px;
}

.content-grid--main {
  grid-template-columns: 1.4fr 1fr;
}

.content-grid--split {
  grid-template-columns: 1.2fr 1fr;
}

.users-workspace {
  height: calc(100vh - 128px);
  min-height: 0;
  align-items: start;
}

.staff-workspace {
  height: calc(100vh - 128px);
  min-height: 0;
  align-items: start;
}

.car-workspace {
  height: calc(100vh - 128px);
  min-height: 0;
  align-items: start;
}

.branch-workspace {
  height: calc(100vh - 128px);
  min-height: 0;
  align-items: start;
}

.panel-stack {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.staff-side-stack {
  height: 100%;
  min-height: 0;
  overflow-y: auto;
  padding-right: 2px;
}

.users-panel {
  display: flex;
  height: 100%;
  min-height: 0;
  flex-direction: column;
  overflow: hidden;
}

.staff-panel {
  display: flex;
  height: 100%;
  min-height: 0;
  flex-direction: column;
  overflow: hidden;
}

.car-panel {
  display: flex;
  height: 100%;
  min-height: 0;
  flex-direction: column;
  overflow: hidden;
}

.branch-panel {
  display: flex;
  height: 100%;
  min-height: 0;
  flex-direction: column;
  overflow: hidden;
}

.staff-list-scroll {
  height: 100%;
  min-height: 0;
  overflow-y: auto;
}

.staff-list-scroll .data-table thead th {
  position: sticky;
  top: 0;
  z-index: 1;
}

.car-list-scroll {
  height: 100%;
  min-height: 0;
  overflow-y: auto;
}

.car-list-scroll .data-table thead th {
  position: sticky;
  top: 0;
  z-index: 1;
}

.branch-list-scroll {
  height: 100%;
  min-height: 0;
  overflow-y: auto;
}

.branch-list-scroll .data-table thead th {
  position: sticky;
  top: 0;
  z-index: 1;
}

.users-detail-body {
  display: flex;
  min-height: 0;
  flex-direction: column;
  gap: 18px;
}

.section-toggle-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.subheading--compact {
  margin: 0;
}

.toggle-btn {
  flex-shrink: 0;
}

.orders-expand-area {
  overflow: visible;
}

.orders-scroll-shell {
  min-height: 240px;
  max-height: 560px;
  overflow: auto;
  resize: vertical;
  border: 1px solid #e6ebf2;
  border-radius: 14px;
  background: #fff;
}

.orders-scroll-shell .data-table {
  margin: 0;
}

.orders-scroll-shell .data-table thead th {
  position: sticky;
  top: 0;
  z-index: 1;
}

.panel-pad,
.form-pad {
  padding: 24px;
}

.summary-grid,
.detail-grid {
  display: grid;
  gap: 14px;
}

.summary-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.summary-card,
.detail-item {
  display: flex;
  min-height: 84px;
  flex-direction: column;
  justify-content: center;
  gap: 8px;
  padding: 16px 18px;
  border: 1px solid #e6ebf2;
  border-radius: 12px;
  background: #f8fafc;
}

.summary-card span,
.detail-item span {
  color: #64748b;
  font-size: 13px;
}

.summary-card strong,
.detail-item strong {
  color: #0f172a;
  font-size: 18px;
  font-weight: 700;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.form-grid--single {
  grid-template-columns: minmax(0, 1fr);
}

.field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.field span {
  color: #334155;
  font-size: 13px;
  font-weight: 600;
}

.field--full {
  grid-column: 1 / -1;
}

.field--toggle {
  flex-direction: row;
  align-items: center;
  padding-top: 8px;
}

.input {
  width: 100%;
  min-width: 0;
  height: 42px;
  padding: 0 14px;
  border: 1px solid #d7deea;
  border-radius: 10px;
  background: #fff;
  color: #0f172a;
  outline: none;
}

.input:focus {
  border-color: #0f4c81;
  box-shadow: 0 0 0 3px rgba(15, 76, 129, 0.1);
}

.input--compact {
  min-width: 108px;
  height: 38px;
}

.textarea {
  min-height: 92px;
  padding: 12px 14px;
  resize: vertical;
}

.button-row,
.action-row,
.status-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.button-row {
  margin-top: 18px;
}

.action-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 38px;
  padding: 0 15px;
  border: 1px solid transparent;
  border-radius: 10px;
  cursor: pointer;
  font-size: 13px;
  font-weight: 700;
  transition:
    border-color 0.2s ease,
    background 0.2s ease,
    color 0.2s ease;
}

.btn-primary {
  background: #0f4c81;
  color: #fff;
}

.btn-primary:hover {
  background: #0d416d;
}

.btn-outline {
  border-color: #cfd8e3;
  background: #fff;
  color: #0f4c81;
}

.btn-outline:hover {
  border-color: #0f4c81;
}

.btn-outline.danger {
  color: #dc2626;
  border-color: #fecaca;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th {
  padding: 14px 18px;
  border-bottom: 1px solid #e5e7eb;
  background: #f8fafc;
  color: #64748b;
  font-size: 13px;
  font-weight: 700;
  text-align: left;
}

.data-table td {
  padding: 14px 18px;
  border-bottom: 1px solid #eef2f7;
  color: #0f172a;
  font-size: 14px;
  vertical-align: top;
}

.data-table--compact th,
.data-table--compact td {
  padding: 12px 16px;
}

.mono {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, 'Liberation Mono', 'Courier New', monospace;
}

.muted {
  color: #64748b;
}

.page-error {
  margin: 0;
  color: #dc2626;
}

.page-success {
  margin: 0;
  color: #0f766e;
}

.panel-inline-message {
  padding: 16px 18px 0;
}

.empty-state {
  display: flex;
  min-height: 160px;
  align-items: center;
  justify-content: center;
  border: 1px dashed #d7deea;
  border-radius: 12px;
  color: #64748b;
  text-align: center;
}

.empty-state--compact {
  min-height: 120px;
}

.clickable-row {
  cursor: pointer;
}

.clickable-row:hover td {
  background: #f8fafc;
}

.clickable-row.selected td {
  background: #eef6fb;
}

.subheading {
  margin: 22px 0 14px;
  color: #0f172a;
  font-size: 15px;
}

.compact-top {
  margin-top: 18px;
}

.branch-summary {
  margin-top: 24px;
}

.brand-form-pad {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.brand-form-intro {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 16px 18px;
  border: 1px solid #e6ebf2;
  border-radius: 12px;
  background: #f8fafc;
}

.brand-form-intro strong {
  color: #0f172a;
  font-size: 24px;
  font-weight: 700;
}

.brand-form-eyebrow {
  color: #64748b;
  font-size: 12px;
  font-weight: 600;
}

.brand-list-shell {
  max-height: 560px;
  overflow: auto;
}

.brand-list-shell .data-table thead th {
  position: sticky;
  top: 0;
  z-index: 1;
}

.summary-strip {
  display: flex;
  gap: 24px;
  padding: 16px 18px;
  border-bottom: 1px solid #eef2f7;
  background: #fbfdff;
}

.summary-inline {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.summary-inline span {
  color: #64748b;
  font-size: 12px;
}

.summary-inline strong {
  color: #0f172a;
  font-size: 16px;
}

.result-card {
  margin-top: 22px;
  padding: 20px;
  border: 1px solid #dce8f3;
  border-radius: 14px;
  background: #f8fbfe;
}

.delete-card {
  margin-top: 18px;
}

.delete-hint {
  margin: 16px 0 0;
  color: #7c2d12;
  font-size: 13px;
  line-height: 1.6;
}

.modal-backdrop {
  position: fixed;
  inset: 0;
  z-index: 40;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 28px;
  background: rgba(15, 23, 42, 0.56);
  backdrop-filter: blur(4px);
}

.modal-card {
  width: min(960px, 100%);
  max-height: min(88vh, 920px);
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 22px;
  background: #ffffff;
  box-shadow: 0 30px 80px rgba(15, 23, 42, 0.28);
}

.modal-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  padding: 24px 28px;
  border-bottom: 1px solid #e9eef5;
}

.modal-header h3 {
  margin: 0;
  color: #0f172a;
  font-size: 24px;
}

.modal-header p {
  margin: 8px 0 0;
  color: #64748b;
  font-size: 13px;
}

.modal-close {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 76px;
  height: 38px;
  padding: 0 14px;
  border: 1px solid #d7deea;
  border-radius: 999px;
  background: #fff;
  color: #334155;
  cursor: pointer;
  font-size: 12px;
  font-weight: 700;
}

.modal-body {
  overflow-y: auto;
  padding: 28px;
}

.modal-empty {
  min-height: 240px;
}

.order-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 22px;
  padding: 20px 22px;
  border: 1px solid #e6ebf2;
  border-radius: 16px;
  background: linear-gradient(180deg, #fbfdff 0%, #f5f8fc 100%);
}

.hero-label {
  display: block;
  margin-bottom: 8px;
  color: #64748b;
  font-size: 12px;
}

.detail-grid--modal {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.modal-fade-enter-active,
.modal-fade-leave-active {
  transition: opacity 0.22s ease;
}

.modal-fade-enter-active .modal-card,
.modal-fade-leave-active .modal-card {
  transition:
    transform 0.24s ease,
    opacity 0.24s ease;
}

.modal-fade-enter-from,
.modal-fade-leave-to {
  opacity: 0;
}

.modal-fade-enter-from .modal-card,
.modal-fade-leave-to .modal-card {
  transform: translateY(14px) scale(0.98);
  opacity: 0;
}

:deep(.users-panel > .panel-body) {
  min-height: 0;
}

:deep(.users-panel--list > .panel-body) {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

:deep(.users-panel--detail > .panel-body) {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

:deep(.staff-panel > .panel-body) {
  min-height: 0;
}

:deep(.staff-panel--list > .panel-body) {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

:deep(.staff-panel--detail > .panel-body) {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

:deep(.car-panel > .panel-body) {
  min-height: 0;
}

:deep(.car-panel--list > .panel-body) {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

:deep(.car-panel--detail > .panel-body) {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

:deep(.branch-panel > .panel-body) {
  min-height: 0;
}

:deep(.branch-panel--list > .panel-body) {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

:deep(.branch-panel--detail > .panel-body) {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

.panel-drop-enter-active,
.panel-drop-leave-active {
  transition:
    opacity 0.22s ease,
    transform 0.22s ease,
    max-height 0.28s ease;
}

.panel-drop-enter-from,
.panel-drop-leave-to {
  max-height: 0;
  opacity: 0;
  transform: translateY(-8px);
}

.panel-drop-enter-to,
.panel-drop-leave-from {
  max-height: 2000px;
  opacity: 1;
  transform: translateY(0);
}

@media (max-width: 1360px) {
  .stats-grid--four,
  .content-grid--main,
  .content-grid--split {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 960px) {
  .stats-grid--four,
  .stats-grid--two,
  .content-grid--main,
  .content-grid--split,
  .summary-grid,
  .form-grid,
  .detail-grid--modal {
    grid-template-columns: minmax(0, 1fr);
  }

  .modal-backdrop {
    padding: 16px;
  }

  .modal-header,
  .modal-body {
    padding: 20px;
  }

  .order-hero {
    align-items: flex-start;
    flex-direction: column;
  }

  .users-workspace {
    height: auto;
  }

  .staff-workspace {
    height: auto;
  }

  .car-workspace {
    height: auto;
  }

  .branch-workspace {
    height: auto;
  }

  .staff-side-stack {
    height: auto;
    overflow: visible;
    padding-right: 0;
  }
}
</style>
