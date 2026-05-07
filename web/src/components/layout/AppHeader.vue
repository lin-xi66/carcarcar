<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import type { NavItem } from '../../types/home'

defineProps<{
  items: NavItem[]
  activePath: string
}>()

const router = useRouter()
const { user, isLoggedIn, clearUser } = useAuthStore()
const avatarText = computed(() => user.value?.avatarText ?? 'U')

function goToProfile() {
  router.push('/profile')
}

function logout() {
  clearUser()
  router.push('/')
}
</script>

<template>
  <header class="header">
    <nav class="navbar">
      <div class="logo">CRE<span>RENTAL</span></div>

      <div class="nav-links">
        <template
          v-for="item in items"
          :key="item.label"
        >
          <RouterLink
            v-if="item.path"
            :to="item.path"
            :class="[
              'nav-item',
              {
                active: item.path === activePath,
              },
            ]"
          >
            {{ item.label }}
          </RouterLink>

          <span
            v-else
            class="nav-item disabled"
          >
            {{ item.label }}
          </span>
        </template>
      </div>

      <div class="action-group">
        <template v-if="!isLoggedIn">
          <button
            type="button"
            class="user-actions"
            @click="router.push('/login')"
          >
            登录 / 注册
          </button>
          <button
            type="button"
            class="user-actions"
            @click="router.push('/identity-select')"
          >
            员工登录
          </button>
        </template>

        <div
          v-else
          class="profile-entry"
        >
          <button
            type="button"
            class="avatar-trigger"
            @click="goToProfile"
          >
            <span class="avatar-circle">{{ avatarText }}</span>
            <span class="avatar-name">{{ user?.username }}</span>
          </button>

          <div class="profile-popover">
            <button
              type="button"
              class="popover-item"
              @click="goToProfile"
            >
              进入个人中心
            </button>
            <button
              type="button"
              class="popover-item"
              @click="logout"
            >
              退出登录
            </button>
          </div>
        </div>
      </div>
    </nav>
  </header>
</template>

<style scoped>
.navbar {
  position: fixed;
  top: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  height: 60px;
  padding: 0 5%;
  background: var(--primary-blue);
  color: var(--surface);
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.logo {
  display: flex;
  align-items: center;
  font-size: 24px;
  font-weight: 700;
  letter-spacing: 2px;
}

.logo span {
  margin-left: 5px;
  color: var(--accent-gold);
}

.nav-links {
  display: flex;
  gap: 30px;
  font-size: 14px;
}

.nav-item {
  color: rgba(255, 255, 255, 0.82);
  transition: color 0.25s ease;
}

.nav-item:hover,
.nav-item.active {
  color: var(--accent-gold);
}

.nav-item.disabled {
  cursor: default;
}

.nav-item.disabled:hover {
  color: rgba(255, 255, 255, 0.82);
}

.action-group {
  display: flex;
  gap: 12px;
}

.profile-entry {
  position: relative;
}

.profile-entry::after {
  content: '';
  position: absolute;
  top: 100%;
  right: 0;
  width: 100%;
  height: 16px;
}

.avatar-trigger {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 6px 12px 6px 8px;
  border: 1px solid rgba(255, 255, 255, 0.24);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.08);
  color: var(--surface);
  cursor: pointer;
  transition:
    transform 0.25s ease,
    background 0.25s ease,
    border-color 0.25s ease;
}

.profile-entry:hover .avatar-trigger {
  border-color: rgba(255, 255, 255, 0.46);
  background: rgba(255, 255, 255, 0.14);
  transform: translateY(-1px);
}

.avatar-circle {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: linear-gradient(135deg, #f4d06f 0%, #c89b2a 100%);
  color: #20324d;
  font-weight: 800;
}

.avatar-name {
  max-width: 96px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 14px;
  font-weight: 600;
}

.profile-popover {
  position: absolute;
  top: calc(100% + 6px);
  right: 0;
  display: grid;
  gap: 6px;
  min-width: 150px;
  padding: 8px;
  border: 1px solid rgba(0, 51, 102, 0.1);
  border-radius: 14px;
  background: #ffffff;
  box-shadow: 0 16px 36px rgba(0, 0, 0, 0.12);
  opacity: 0;
  visibility: hidden;
  pointer-events: none;
  transform: translateY(-4px);
  transition:
    opacity 0.18s ease,
    transform 0.18s ease,
    visibility 0.18s ease;
}

.profile-entry:hover .profile-popover,
.profile-entry:focus-within .profile-popover {
  opacity: 1;
  visibility: visible;
  pointer-events: auto;
  transform: translateY(0);
}

.popover-item {
  padding: 10px 12px;
  border: none;
  border-radius: 10px;
  background: transparent;
  color: var(--text-dark);
  font-size: 14px;
  text-align: left;
  cursor: pointer;
  transition:
    background 0.25s ease,
    color 0.25s ease;
}

.popover-item:hover {
  background: rgba(0, 51, 102, 0.08);
  color: var(--primary-blue);
}

.user-actions {
  padding: 8px 18px;
  border: 1px solid rgba(255, 255, 255, 0.28);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.08);
  color: var(--surface);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition:
    background 0.25s ease,
    border-color 0.25s ease,
    transform 0.25s ease;
}

.user-actions:hover {
  border-color: rgba(255, 255, 255, 0.5);
  background: rgba(255, 255, 255, 0.14);
  transform: translateY(-1px);
}

@media (max-width: 900px) {
  .navbar {
    padding: 0 24px;
  }

  .nav-links {
    gap: 18px;
    font-size: 13px;
  }
}

@media (max-width: 768px) {
  .navbar {
    height: 64px;
  }

  .nav-links {
    display: none;
  }

  .action-group {
    gap: 8px;
  }

  .user-actions {
    padding: 8px 14px;
    font-size: 13px;
  }

  .avatar-name {
    display: none;
  }
}
</style>
