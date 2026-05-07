<script setup lang="ts">
import { computed } from 'vue'
import { RouterView, useRoute } from 'vue-router'
import AppHeader from './components/layout/AppHeader.vue'
import { navItems } from './data/home'

const route = useRoute()
const hiddenHeaderPaths = [
  '/login',
  '/identity-select',
  '/manager-login',
  '/employee-login',
  '/manager-workbench',
  '/employee-workbench',
]
const showHeader = computed(() => !hiddenHeaderPaths.includes(route.path))
const activePath = computed(() => {
  if (route.path === '/detail' || route.path === '/pay') {
    return '/cars'
  }

  if (route.path === '/search-results') {
    return '/'
  }

  return route.path
})
</script>

<template>
  <div class="page-shell">
    <AppHeader
      v-if="showHeader"
      :items="navItems"
      :active-path="activePath"
    />
    <RouterView />
  </div>
</template>
