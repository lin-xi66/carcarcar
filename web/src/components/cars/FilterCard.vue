<script setup lang="ts">
defineProps<{
  title: string
}>()
</script>

<template>
  <section class="filter-card">
    <h3 class="filter-title">{{ title }}</h3>
    <slot />
  </section>
</template>

<style scoped>
.filter-card {
  padding: 24px;
  border: 1px solid rgba(0, 0, 0, 0.03);
  border-radius: var(--radius-md);
  background: var(--surface);
  box-shadow: var(--shadow-sm);
}

.filter-title {
  margin: 0 0 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
  font-size: 16px;
  font-weight: 600;
}
</style>
