<script setup lang="ts">
defineProps<{
  title: string
  description: string
  variant: 'admin' | 'staff'
}>()

defineEmits<{
  select: []
}>()
</script>

<template>
  <button
    type="button"
    class="role-card"
    :class="`role-${variant}`"
    @click="$emit('select')"
  >
    <div class="role-icon">
      <svg
        v-if="variant === 'admin'"
        xmlns="http://www.w3.org/2000/svg"
        width="32"
        height="32"
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        stroke-width="2.5"
        stroke-linecap="round"
        stroke-linejoin="round"
      >
        <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
        <path d="M9 12l2 2 4-4" />
      </svg>
      <svg
        v-else
        xmlns="http://www.w3.org/2000/svg"
        width="32"
        height="32"
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        stroke-width="2.5"
        stroke-linecap="round"
        stroke-linejoin="round"
      >
        <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
        <circle
          cx="12"
          cy="7"
          r="4"
        />
      </svg>
    </div>

    <div class="role-info">
      <h3>{{ title }}</h3>
      <p>{{ description }}</p>
    </div>

    <div class="role-arrow">→</div>
  </button>
</template>

<style scoped>
.role-card {
  position: relative;
  display: flex;
  width: 100%;
  align-items: center;
  overflow: hidden;
  padding: 30px 35px;
  border: 2px solid transparent;
  border-radius: 20px;
  background: var(--surface);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.03);
  cursor: pointer;
  text-align: left;
  transition:
    transform 0.3s cubic-bezier(0.25, 0.46, 0.45, 0.94),
    box-shadow 0.3s ease,
    border-color 0.3s ease;
}

.role-card:hover {
  transform: translateY(-8px);
  border-color: var(--primary-blue);
  box-shadow: 0 20px 40px rgba(0, 51, 102, 0.12);
}

.role-card:active {
  transform: translateY(-3px);
}

.role-icon {
  display: flex;
  width: 70px;
  height: 70px;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  margin-right: 30px;
  border-radius: 18px;
  font-size: 32px;
  transition:
    background 0.3s ease,
    color 0.3s ease;
}

.role-admin .role-icon {
  background: rgba(0, 51, 102, 0.08);
  color: var(--primary-blue);
}

.role-admin:hover .role-icon {
  background: var(--primary-blue);
  color: var(--surface);
}

.role-staff .role-icon {
  background: rgba(212, 175, 55, 0.15);
  color: #b8962e;
}

.role-staff:hover .role-icon {
  background: var(--accent-gold);
  color: var(--primary-blue);
}

.role-info h3 {
  margin: 0 0 8px;
  color: var(--text-dark);
  font-size: 24px;
  font-weight: 700;
}

.role-info p {
  margin: 0;
  color: var(--text-gray);
  font-size: 15px;
}

.role-arrow {
  margin-left: auto;
  color: #dddddd;
  font-size: 28px;
  transition:
    color 0.3s ease,
    transform 0.3s ease;
}

.role-card:hover .role-arrow {
  color: var(--primary-blue);
  transform: translateX(8px);
}

@media (max-width: 900px) {
  .role-card {
    padding: 24px;
  }

  .role-icon {
    width: 60px;
    height: 60px;
    margin-right: 20px;
  }

  .role-info h3 {
    font-size: 20px;
  }
}
</style>
