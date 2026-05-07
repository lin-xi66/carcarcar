<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import type { WorkbenchMenuCategory, WorkbenchUserProfile } from '../../types/workbench'

const props = defineProps<{
  title: string
  categories: WorkbenchMenuCategory[]
  activeSection: string
  profile: WorkbenchUserProfile
  notificationCount?: number
}>()

const emit = defineEmits<{
  select: [id: string]
  logout: []
}>()

const expandedGroups = ref<string[]>([])

const activeGroupTitle = computed(() => {
  for (const category of props.categories) {
    if (category.items.some((item) => item.id === props.activeSection)) {
      return category.title
    }
  }
  return props.categories[0]?.title ?? ''
})

watch(
  () => [props.categories, activeGroupTitle.value],
  () => {
    const current = activeGroupTitle.value
    if (current && !expandedGroups.value.includes(current)) {
      expandedGroups.value = [...expandedGroups.value, current]
    }
  },
  { immediate: true },
)

function toggleGroup(title: string) {
  if (expandedGroups.value.includes(title)) {
    expandedGroups.value = expandedGroups.value.filter((item) => item !== title)
    return
  }
  expandedGroups.value = [...expandedGroups.value, title]
}

function isGroupExpanded(title: string) {
  return expandedGroups.value.includes(title)
}
</script>

<template>
  <div class="workbench-shell">
    <nav class="sidebar">
      <div class="brand">
        <div class="brand-icon">C</div>
        <span>CAR RENTAL OPS</span>
      </div>

      <div class="menu">
        <div
          v-for="category in categories"
          :key="category.title"
          class="menu-group"
        >
          <button
            type="button"
            class="menu-category menu-category-btn"
            :class="{ expanded: isGroupExpanded(category.title) }"
            @click="toggleGroup(category.title)"
          >
            <span>{{ category.title }}</span>
            <span
              class="group-caret"
              :class="{ rotated: isGroupExpanded(category.title) }"
            >
              >
            </span>
          </button>
          <Transition name="submenu">
            <div
              v-if="isGroupExpanded(category.title)"
              class="submenu"
            >
              <button
                v-for="item in category.items"
                :key="item.id"
                type="button"
                class="menu-item"
                :class="{ active: item.id === activeSection }"
                @click="emit('select', item.id)"
              >
                <span class="menu-icon">{{ item.icon }}</span>
                <span>{{ item.label }}</span>
              </button>
            </div>
          </Transition>
        </div>
      </div>

      <div class="user-profile">
        <div class="user-avatar">{{ profile.avatarText }}</div>
        <div class="user-info">
          <h4>{{ profile.name }}</h4>
          <p>{{ profile.subtitle }}</p>
        </div>
      </div>
    </nav>

    <main class="main-content">
      <header class="top-bar">
        <div class="page-title">{{ title }}</div>
        <div class="top-actions">
          <button
            type="button"
            class="icon-btn"
            title="Messages"
          >
            <span>MSG</span>
            <span
              v-if="notificationCount"
              class="badge"
            >
              {{ notificationCount }}
            </span>
          </button>
          <button
            type="button"
            class="icon-btn"
            title="Settings"
          >
            <span>CFG</span>
          </button>
          <button
            type="button"
            class="icon-btn"
            title="Logout"
            @click="emit('logout')"
          >
            <span>OUT</span>
          </button>
        </div>
      </header>

      <div class="content-body">
        <slot />
      </div>
    </main>
  </div>
</template>

<style scoped>
.workbench-shell {
  display: flex;
  height: 100vh;
  overflow: hidden;
  background: #f3f4f6;
}

.sidebar {
  z-index: 1;
  display: flex;
  width: 272px;
  min-height: 0;
  flex-direction: column;
  background: #0f2742;
  color: var(--surface);
  box-shadow: 4px 0 18px rgba(15, 39, 66, 0.16);
}

.brand {
  display: flex;
  height: 72px;
  align-items: center;
  padding: 0 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.brand-icon {
  display: flex;
  width: 36px;
  height: 36px;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  border-radius: 10px;
  background: rgba(212, 175, 55, 0.18);
  color: #f6d778;
  font-weight: 700;
}

.brand span {
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 0.04em;
}

.menu {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 18px 0;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.menu::-webkit-scrollbar {
  width: 0;
  height: 0;
}

.menu-category {
  margin-top: 8px;
  padding: 14px 24px 10px;
  color: rgba(255, 255, 255, 0.45);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.04em;
}

.menu-category-btn {
  display: flex;
  width: 100%;
  align-items: center;
  justify-content: space-between;
  border: 0;
  background: transparent;
  cursor: pointer;
  text-align: left;
  transition: color 0.24s ease;
}

.menu-category-btn.expanded {
  color: rgba(255, 255, 255, 0.82);
}

.group-caret {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 16px;
  font-size: 13px;
  font-weight: 700;
  line-height: 1;
  transform: rotate(0deg);
  transform-origin: center;
  transition: transform 0.24s ease, color 0.24s ease;
}

.group-caret.rotated {
  transform: rotate(90deg);
}

.submenu {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.menu-item {
  display: flex;
  width: 100%;
  align-items: center;
  gap: 10px;
  padding: 11px 24px 11px 28px;
  border: 0;
  border-left: 4px solid transparent;
  background: transparent;
  color: rgba(255, 255, 255, 0.82);
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  text-align: left;
  transition:
    background 0.2s ease,
    border-color 0.2s ease,
    color 0.2s ease;
}

.menu-item:hover {
  background: rgba(255, 255, 255, 0.05);
  color: var(--surface);
}

.menu-item.active {
  border-left-color: #d4af37;
  background: rgba(212, 175, 55, 0.14);
  color: #f5d77a;
}

.menu-icon {
  display: inline-flex;
  width: 28px;
  justify-content: center;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.04em;
  opacity: 0.78;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px 22px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.user-avatar {
  display: flex;
  width: 44px;
  height: 44px;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: #d4af37;
  color: #0f2742;
  font-size: 18px;
  font-weight: 700;
}

.user-info h4 {
  margin: 0 0 4px;
  font-size: 14px;
}

.user-info p {
  margin: 0;
  color: rgba(255, 255, 255, 0.62);
  font-size: 12px;
}

.main-content {
  display: flex;
  min-width: 0;
  min-height: 0;
  flex: 1;
  flex-direction: column;
  overflow: hidden;
}

.top-bar {
  display: flex;
  flex-shrink: 0;
  height: 72px;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  background: var(--surface);
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.page-title {
  color: var(--text-dark);
  font-size: 24px;
  font-weight: 700;
  letter-spacing: 0.01em;
}

.top-actions {
  display: flex;
  gap: 12px;
}

.icon-btn {
  position: relative;
  display: inline-flex;
  min-width: 46px;
  height: 40px;
  align-items: center;
  justify-content: center;
  padding: 0 12px;
  border: 1px solid #dbe2ea;
  border-radius: 999px;
  background: var(--surface);
  color: #5b6472;
  cursor: pointer;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.04em;
  transition:
    background 0.2s ease,
    border-color 0.2s ease,
    color 0.2s ease;
}

.icon-btn:hover {
  border-color: #c7d2df;
  background: #f8fafc;
  color: #0f2742;
}

.badge {
  position: absolute;
  top: -4px;
  right: -4px;
  border-radius: 999px;
  background: #ef4444;
  color: #fff;
  font-size: 10px;
  padding: 2px 5px;
}

.content-body {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 28px;
}

.submenu-enter-active,
.submenu-leave-active {
  transition:
    max-height 0.28s ease,
    opacity 0.22s ease,
    transform 0.22s ease;
}

.submenu-enter-from,
.submenu-leave-to {
  max-height: 0;
  opacity: 0;
  transform: translateY(-6px);
}

.submenu-enter-to,
.submenu-leave-from {
  max-height: 240px;
  opacity: 1;
  transform: translateY(0);
}

@media (max-width: 1180px) {
  .sidebar {
    width: 236px;
  }

  .page-title {
    font-size: 20px;
  }
}
</style>
