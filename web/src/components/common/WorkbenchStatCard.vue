<script setup lang="ts">
defineProps<{
  title: string
  value: string
  icon: string
  tone: 'blue' | 'gold' | 'green' | 'red'
}>()

const emit = defineEmits<{
  select: []
}>()
</script>

<template>
  <button
    type="button"
    class="stat-card"
    @click="emit('select')"
  >
    <div class="stat-info">
      <h3>{{ title }}</h3>
      <div class="number">{{ value }}</div>
    </div>
    <div
      class="stat-icon"
      :class="`icon-${tone}`"
    >
      {{ icon }}
    </div>
  </button>
</template>

<style scoped>
.stat-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 25px;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  background: var(--surface);
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  text-align: left;
  transition:
    transform 0.2s ease,
    border-color 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-5px);
  border-color: var(--accent-gold);
}

.stat-info h3 {
  margin: 0 0 10px;
  color: var(--text-gray);
  font-size: 14px;
  font-weight: 500;
}

.number {
  color: var(--primary-blue);
  font-size: 28px;
  font-weight: 800;
}

.stat-icon {
  display: flex;
  width: 60px;
  height: 60px;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  font-size: 24px;
  font-weight: 700;
}

.icon-blue {
  background: rgba(0, 51, 102, 0.1);
  color: var(--primary-blue);
}

.icon-gold {
  background: rgba(212, 175, 55, 0.15);
  color: #b8962e;
}

.icon-green {
  background: rgba(16, 185, 129, 0.14);
  color: #059669;
}

.icon-red {
  background: rgba(239, 68, 68, 0.14);
  color: #dc2626;
}
</style>
