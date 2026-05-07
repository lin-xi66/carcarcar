import type { RoleVariant, StaffLoginUser } from '../types/auth'

const sessionKeys: Record<RoleVariant, string> = {
  admin: 'car-rental-admin-session',
  staff: 'car-rental-staff-session',
}

export function saveStaffSession(role: RoleVariant, user: StaffLoginUser) {
  localStorage.setItem(sessionKeys[role], JSON.stringify(user))
}

export function getStaffSession(role: RoleVariant) {
  const raw = localStorage.getItem(sessionKeys[role])

  if (!raw) {
    return null
  }

  try {
    return JSON.parse(raw) as StaffLoginUser
  } catch {
    return null
  }
}

export function clearStaffSession(role: RoleVariant) {
  localStorage.removeItem(sessionKeys[role])
}
