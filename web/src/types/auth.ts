export type RoleVariant = 'admin' | 'staff'

export interface RoleEntry {
  id: RoleVariant
  title: string
  description: string
}

export interface RoleLoginConfig {
  role: RoleVariant
  pageHighlight: string
  pageDescription: string
  heading: string
  subtitle: string
  usernamePlaceholder: string
  rememberLabel: string
  submitText: string
  successText: string
}

export interface AuthUser {
  userId: number
  username: string
  phone: string
  email: string
  avatarText: string
}

export interface LoginPayload {
  account: string
  password: string
}

export interface UserProfile {
  userId: number
  username: string
  phone: string
  email: string
  avatarText: string
}

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface ManagerUserListItemFromApi {
  userId: number
  username: string
  phone: string
  email: string | null
  createTime: string
  orderCount: number
  totalAmount: number
}

export interface StaffLoginUser {
  employeeId: number
  name: string
  phone: string
  position: string
  role: RoleVariant
  avatarText: string
}

export interface EmployeeProfileFromApi {
  employeeId: number
  empNo: string
  name: string
  position: string
  phone: string
  branchId: number | null
  branchLocation: string | null
  status?: number | null
}

export interface ReturnSettleResult {
  orderNo: string
  brand: string
  model: string
  plateNumber: string
  customerName: string
  rentalDays: number
  availableMileagePerDay: number
  totalAllowedMileage: number
  carStoredMileage: number
  returnMileage: number
  actualDriven: number
  overMileage: number
  extraMoneyPerKm: number
  overMileageFee: number
  damageCost: number
  totalExtraFee: number
}

export interface RentOrderFromApi {
  orderId: number
  orderNo: string
  carId: number
  userId: number
  branchId?: number | null
  branchLocation?: string | null
  employeeId?: number | null
  employeeName?: string | null
  customerName: string | null
  customerPhone: string | null
  brand: string
  model: string
  plateNumber: string
  dailyRent: number | null
  rentStartTime: string
  rentEndTime: string
  totalAmount: number
  status: number
  statusText: string
  photoUrl: string | null
}

/** 还车登记记录（returnrecord + 订单/车辆/用户） */
export interface ReturnRecordFromApi {
  id: number
  orderId: number
  orderNo: string | null
  carId: number
  brand: string | null
  model: string | null
  plateNumber: string | null
  userId: number
  customerName: string | null
  customerPhone: string | null
  employeeId: number
  employeeName: string | null
  returnTime: string
  mileage: number
  damageFee: number
  overdueDays: number
}

export interface DashboardStatsFromApi {
  totalCars: number
  availableCars: number
  rentedCars: number
  totalOrders: number
  activeOrders: number
  totalUsers: number
  todayRevenue: number
  totalEmployees: number
  completionRate: number
}

export interface RentOrderStatsFromApi {
  todayOrders: number
  weekOrders: number
  monthOrders: number
  pendingOrders: number
  ongoingOrders: number
  completedOrders: number
  cancelledOrders: number
  dailyOrderTrend: number[]
  statusStats: {
    pending: number
    ongoing: number
    completed: number
    cancelled: number
  }
}

export interface CarStatsFromApi {
  totalCars: number
  availableCars: number
  rentedCars: number
  maintenanceCars: number
  utilizationRate: number
  carTypeStats: Array<{
    carType: string
    count: number
    percentage: number
  }>
  brandStats: Array<{
    brandName: string
    count: number
    percentage: number
  }>
}

export interface RentalTrendPoint {
  date?: string
  week?: string
  month?: string
  orderCount?: number
  revenue?: number
  [key: string]: string | number | undefined
}

export interface RentalTrendFromApi {
  dailyData: RentalTrendPoint[]
  weeklyData: RentalTrendPoint[]
  monthlyData: RentalTrendPoint[]
  analysis: {
    growthRate: number
    trend: string
    peakDayRevenue: number
    averageDailyRevenue: number
    peakSeason: string
  }
}

export interface PopularCarReportFromApi {
  carId: number
  brand: string
  model: string
  plateNumber: string
  carType: string | null
  dailyRent: number | null
  rentCount: number
  revenue: number | null
  photoUrl: string | null
}

export interface SystemConfigFromApi {
  allowSelfPickup: boolean
  maxRentalDays: number
  minRentalDays: number
  depositAmount: number
  enableNotifications: boolean
  businessHours: string
  contactInfo: string
  maintenanceMode: boolean
  maintenanceMessage: string
  orderTimeoutMinutes: number
  enableAutoApproval: boolean
  maxDiscountRate: number
  enableLoyaltyProgram: boolean
}

export type SystemLogItemFromApi = Record<string, string | number | boolean | null>

export type SystemHealthFromApi = Record<string, string | number | boolean | null>

export type BackupItemFromApi = Record<string, string | number | boolean | null>
