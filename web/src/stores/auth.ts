import { computed, reactive } from 'vue'
import type { AuthUser } from '../types/auth'

const STORAGE_KEY = 'car-rental-auth-user'

function readStoredUser(): AuthUser | null {
  if (typeof window === 'undefined') {
    return null
  }

  const raw = window.localStorage.getItem(STORAGE_KEY)
  if (!raw) {
    return null
  }

  try {
    return JSON.parse(raw) as AuthUser
  } catch {
    window.localStorage.removeItem(STORAGE_KEY)
    return null
  }
}

const state = reactive<{ user: AuthUser | null }>({
  user: readStoredUser(),
})

function setUser(user: AuthUser) {
  state.user = user
  if (typeof window !== 'undefined') {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(user))
  }
}

function clearUser() {
  state.user = null
  if (typeof window !== 'undefined') {
    window.localStorage.removeItem(STORAGE_KEY)
  }
}

export function useAuthStore() {
  return {
    user: computed(() => state.user),
    isLoggedIn: computed(() => state.user !== null),
    setUser,
    clearUser,
  }
}
