<script setup lang="ts">
defineProps<{
  title: string
  subtitle?: string
}>()
</script>

<template>
  <div class="section-title-wrap">
    <h2 class="section-title">{{ title }}</h2>
    <p
      v-if="subtitle"
      class="section-subtitle"
    >
      {{ subtitle }}
    </p>
  </div>
</template>

<style scoped>
.section-title-wrap {
  margin-bottom: 40px;
  text-align: center;
}

.section-title {
  margin: 0 0 10px;
  font-size: 28px;
  font-weight: 600;
  color: var(--text-dark);
}

.section-subtitle {
  margin: 0;
  font-size: 14px;
  color: var(--text-gray);
}
</style>
