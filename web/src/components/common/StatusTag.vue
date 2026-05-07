<script setup lang="ts">
import type { WorkbenchStatusVariant } from '../../types/workbench'

defineProps<{
  variant: WorkbenchStatusVariant
  label: string
}>()
</script>

<template>
  <span
    class="status-tag"
    :class="`status-${variant}`"
  >
    {{ label }}
  </span>
</template>

<style scoped>
.status-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  line-height: 1.2;
  white-space: nowrap;
}

.status-success {
  background: #d1fae5;
  color: #059669;
}

.status-warning {
  background: #fef3c7;
  color: #d97706;
}

.status-danger {
  background: #fee2e2;
  color: #dc2626;
}

.status-pending {
  background: #dbeafe;
  color: #2563eb;
}

.status-info {
  background: #e5e7eb;
  color: #4b5563;
}
</style>
