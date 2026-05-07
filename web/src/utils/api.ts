import type { ApiResponse, BackupItemFromApi, CarStatsFromApi, DashboardStatsFromApi, EmployeeProfileFromApi, LoginPayload, ManagerUserListItemFromApi, PopularCarReportFromApi, RentalTrendFromApi, RentOrderFromApi, RentOrderStatsFromApi, ReturnRecordFromApi, ReturnSettleResult, RoleVariant, StaffLoginUser, SystemConfigFromApi, SystemHealthFromApi, SystemLogItemFromApi, UserProfile } from '../types/auth'
import type { BranchFromApi, PopularCarFromApi } from '../types/home'
import type { CarFromApi, CarBrandFromApi } from '../types/cars'

const API_BASE_URL = 'http://localhost:8080/api'

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(init?.headers ?? {}),
    },
    ...init,
  })

  const result = (await response.json()) as ApiResponse<T>

  if (!response.ok || result.code !== 200) {
    throw new Error(result.message || '请求失败')
  }

  return result.data
}

export function loginByAccount(payload: LoginPayload) {
  return request<UserProfile>('/auth/login', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function fetchUserProfile(userId: number) {
  return request<UserProfile>(`/users/${userId}/profile`)
}

export function loginByRole(role: RoleVariant, payload: LoginPayload) {
  const path = role === 'admin' ? '/manager-auth/login' : '/employee-auth/login'

  return request<StaffLoginUser>(path, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function fetchPopularCars(limit = 4) {
  return request<PopularCarFromApi[]>(`/cars/popular?limit=${limit}`)
}

export function fetchBranches() {
  return request<BranchFromApi[]>('/branches')
}

export function fetchBranchDetail(branchId: number) {
  return request<{ id: number; location: string }>(`/branches/${branchId}`)
}

export function createBranch(payload: { location: string }) {
  return request<{ id: number; location: string }>('/branches', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateBranch(branchId: number, payload: { location: string }) {
  return request<{ id: number; location: string }>(`/branches/${branchId}`, {
    method: 'PUT',
    body: JSON.stringify(payload),
  })
}

export function deleteBranch(branchId: number) {
  return request<string>(`/branches/${branchId}`, {
    method: 'DELETE',
  })
}

export function fetchAllCars() {
  return request<CarFromApi[]>('/cars')
}

export function fetchCarDetail(carId: number) {
  return request<CarFromApi>(`/cars/${carId}`)
}

export function fetchCarBrands() {
  return request<CarBrandFromApi[]>('/car-brands')
}

export function fetchUserOrders(userId: number) {
  return request<RentOrderFromApi[]>(`/orders/user/${userId}`)
}

export function fetchRentOrderDetail(orderId: number) {
  return request<RentOrderFromApi>(`/orders/manager/${orderId}`)
}

export function createRentOrder(payload: any) {
  return request<RentOrderFromApi>('/orders/manager', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function payOrder(orderId: number) {
  return request<RentOrderFromApi>(`/orders/manager/${orderId}`, {
    method: 'PUT',
    body: JSON.stringify({ status: 2 }),
  })
}

export function deliverOrder(orderId: number) {
  return request<RentOrderFromApi>(`/orders/employee/${orderId}/deliver`, {
    method: 'POST',
  })
}

export function fetchOrdersByStatus(status: number) {
  return request<RentOrderFromApi[]>(`/orders/status?status=${status}`)
}

/** 员工「我的订单记录」：本人 emp_id 经办且 status=3，支持关键词与分页 */
export function fetchEmployeeMyOrderRecords(params: {
  employeeId: number
  keyword?: string
  page?: number
  size?: number
}) {
  const q = new URLSearchParams()
  q.set('employeeId', String(params.employeeId))
  if (params.keyword?.trim()) q.set('keyword', params.keyword.trim())
  q.set('page', String(params.page ?? 1))
  q.set('size', String(params.size ?? 50))
  return request<RentOrderFromApi[]>(`/orders/employee/my-records?${q.toString()}`)
}

/** 员工「还车记录查询」：本人 emp_id 在 returnrecord 中的登记 */
export function fetchEmployeeReturnRecords(params: {
  employeeId: number
  keyword?: string
  page?: number
  size?: number
}) {
  const q = new URLSearchParams()
  q.set('employeeId', String(params.employeeId))
  if (params.keyword?.trim()) q.set('keyword', params.keyword.trim())
  q.set('page', String(params.page ?? 1))
  q.set('size', String(params.size ?? 50))
  return request<ReturnRecordFromApi[]>(`/orders/employee/return-records?${q.toString()}`)
}

export function fetchEmployeeProfile(employeeId: number) {
  return request<EmployeeProfileFromApi>(`/employees/${employeeId}/profile`)
}

export function fetchDashboardStats() {
  return request<DashboardStatsFromApi>('/manager/dashboard/stats')
}

export function fetchManagerOrderStats() {
  return request<RentOrderStatsFromApi>('/manager/dashboard/orders/stats')
}

export function fetchManagerCarStats() {
  return request<CarStatsFromApi>('/manager/dashboard/cars/stats')
}

export function fetchRentalTrend(startDate?: string, endDate?: string) {
  const end = new Date()
  const start = new Date()
  start.setDate(end.getDate() - 29)
  const query = new URLSearchParams({
    startDate: startDate ?? start.toISOString().slice(0, 10),
    endDate: endDate ?? end.toISOString().slice(0, 10),
  })
  return request<RentalTrendFromApi>(`/manager/reports/rental-trend?${query.toString()}`)
}

export function fetchManagerPopularCars(days = 30) {
  return request<PopularCarReportFromApi[]>(`/manager/reports/popular-cars?days=${days}`)
}

export function fetchManagerRecentOrders(size = 5) {
  return request<RentOrderFromApi[]>(`/orders/manager/list?page=1&size=${size}`)
}

export function fetchManagerUsers(params: { page?: number; size?: number; keyword?: string } = {}) {
  const query = new URLSearchParams()
  query.set('page', String(params.page ?? 1))
  query.set('size', String(params.size ?? 10))
  if (params.keyword && params.keyword.trim()) query.set('keyword', params.keyword.trim())
  return request<ManagerUserListItemFromApi[]>(`/manager/users/list?${query.toString()}`)
}

export function fetchManagerOrders(params: {
  page?: number
  size?: number
  status?: number | null
  phone?: string
  orderNo?: string
} = {}) {
  const query = new URLSearchParams()
  query.set('page', String(params.page ?? 1))
  query.set('size', String(params.size ?? 10))
  if (params.status != null) query.set('status', String(params.status))
  if (params.phone && params.phone.trim()) query.set('phone', params.phone.trim())
  if (params.orderNo && params.orderNo.trim()) query.set('orderNo', params.orderNo.trim())
  return request<RentOrderFromApi[]>(`/orders/manager/list?${query.toString()}`)
}

export function fetchManagerEmployees() {
  return request<EmployeeProfileFromApi[]>('/manager/employees')
}

export function createManagerEmployee(payload: { empNo: string; name: string; position: string; phone: string; branchId: number }) {
  return request<EmployeeProfileFromApi>('/manager/employees', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateManagerEmployee(employeeId: number, payload: { name?: string; position?: string; phone?: string; branchId?: number }) {
  return request<EmployeeProfileFromApi>(`/manager/employees/${employeeId}`, {
    method: 'PUT',
    body: JSON.stringify(payload),
  })
}

export function deleteManagerEmployee(employeeId: number) {
  return request<string>(`/manager/employees/${employeeId}`, {
    method: 'DELETE',
  })
}

export function createManagerCarBrand(brandName: string) {
  return request<CarBrandFromApi>('/manager/car-brands', {
    method: 'POST',
    body: JSON.stringify({ brandName }),
  })
}

export function deleteManagerCarBrand(id: number) {
  return request<string>(`/manager/car-brands/${id}`, { method: 'DELETE' })
}

export function fetchManagerCars() {
  return request<CarFromApi[]>('/cars')
}

export function createManagerCar(payload: {
  brand: string
  model: string
  plateNumber: string
  dailyRent: number
  seatCount?: number | null
  carType?: string | null
  energyType?: string | null
}) {
  return request<CarFromApi>('/cars', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function updateManagerCar(carId: number, payload: {
  brand: string
  model: string
  plateNumber: string
  dailyRent: number
  seatCount?: number | null
  carType?: string | null
  energyType?: string | null
  status?: number | null
}) {
  return request<CarFromApi>(`/cars/${carId}`, {
    method: 'PUT',
    body: JSON.stringify(payload),
  })
}

export function updateManagerCarStatus(carId: number, payload: { status?: number | null; currentMileage?: number | null }) {
  return request<CarFromApi>(`/cars/${carId}/status`, {
    method: 'PUT',
    body: JSON.stringify(payload),
  })
}

export function searchReturnOrder(params: { phone?: string; orderNo?: string }) {
  const query = new URLSearchParams()
  if (params.orderNo) query.set('orderNo', params.orderNo)
  else if (params.phone) query.set('phone', params.phone)
  return request<RentOrderFromApi>(`/orders/search?${query.toString()}`)
}

export function settleReturnOrder(payload: { orderId: number; currentMileage: number; damageCost: number; remark: string }) {
  return request<ReturnSettleResult>('/orders/settle', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function fetchSystemConfig() {
  return request<SystemConfigFromApi>('/manager/system/config')
}

export function updateSystemConfig(payload: SystemConfigFromApi) {
  return request<string>('/manager/system/config', {
    method: 'PUT',
    body: JSON.stringify(payload),
  })
}

export function fetchSystemLogs(limit = 20, offset = 0) {
  return request<SystemLogItemFromApi[]>(`/manager/system/logs?limit=${limit}&offset=${offset}`)
}

export function fetchSystemHealth() {
  return request<SystemHealthFromApi>('/manager/system/health')
}

export function createSystemBackup() {
  return request<string>('/manager/system/backup', {
    method: 'POST',
  })
}

export function fetchSystemBackups() {
  return request<BackupItemFromApi[]>('/manager/system/backup/list')
}

export function deleteSystemBackup(backupId: string) {
  return request<string>(`/manager/system/backup/${backupId}`, {
    method: 'DELETE',
  })
}
