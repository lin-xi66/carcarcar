<script setup lang="ts">
import { RouterLink } from 'vue-router'
import type { CarListItem } from '../../types/cars'

defineProps<{
  car: CarListItem
}>()
</script>

<template>
  <article class="car-card">
    <div class="car-image-wrapper">
      <span
        v-if="car.tag"
        class="tag"
        :style="{ background: car.tagColor ?? 'rgba(0, 0, 0, 0.6)' }"
      >
        {{ car.tag }}
      </span>
      <img
        :src="car.image"
        :alt="car.model"
        class="car-image"
      >
    </div>

    <div class="car-details">
      <div class="car-header">
        <div class="car-brand">{{ car.brand }}</div>
        <div class="car-model">{{ car.model }}</div>
      </div>

      <div class="specs-grid">
        <div class="spec-item">
          <span>车牌</span>
          <span class="spec-value">{{ car.plate }}</span>
        </div>
        <div class="spec-item">
          <span>颜色</span>
          <span class="spec-value">{{ car.color }}</span>
        </div>
        <div class="spec-item">
          <span>能源</span>
          <span class="spec-value">{{ car.energy }}</span>
        </div>
        <div class="spec-item">
          <span>座位</span>
          <span class="spec-value">{{ car.seats }}</span>
        </div>
      </div>

      <div class="car-footer">
        <div class="price-tag">
          <span class="price-amount">{{ car.price }}</span>
          <span class="price-unit">/天</span>
        </div>
        <RouterLink
          :to="{ path: '/detail', query: { id: String(car.id) } }"
          class="btn-book"
        >
          立即预订
        </RouterLink>
      </div>
    </div>
  </article>
</template>

<style scoped>
.car-card {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid transparent;
  border-radius: var(--radius-md);
  background: var(--surface);
  box-shadow: var(--shadow-sm);
  transition:
    transform 0.3s ease,
    box-shadow 0.3s ease,
    border-color 0.3s ease;
}

.car-card:hover {
  transform: translateY(-6px);
  border-color: #e6f2ff;
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.12);
}

.car-image-wrapper {
  position: relative;
  height: 200px;
  overflow: hidden;
  background: #f0f0f0;
}

.car-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.car-card:hover .car-image {
  transform: scale(1.05);
}

.tag {
  position: absolute;
  top: 12px;
  left: 12px;
  z-index: 1;
  padding: 4px 10px;
  border-radius: 4px;
  color: #ffffff;
  font-size: 12px;
  font-weight: 500;
  backdrop-filter: blur(4px);
}

.car-details {
  display: flex;
  flex: 1;
  flex-direction: column;
  padding: 20px;
}

.car-header {
  margin-bottom: 15px;
}

.car-brand {
  color: var(--primary-blue);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.5px;
  text-transform: uppercase;
}

.car-model {
  margin-top: 4px;
  font-size: 18px;
  font-weight: 700;
}

.specs-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px dashed var(--border-color);
}

.spec-item {
  display: flex;
  align-items: center;
  font-size: 13px;
  color: var(--text-gray);
}

.spec-value {
  margin-left: auto;
  color: var(--text-dark);
  font-weight: 600;
}

.car-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
}

.price-tag {
  text-align: right;
}

.price-amount {
  color: var(--price-orange);
  font-size: 22px;
  font-weight: 800;
}

.price-unit {
  color: var(--text-gray);
  font-size: 12px;
}

.btn-book {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 10px 24px;
  border-radius: 8px;
  background: var(--primary-blue);
  color: #ffffff;
  font-size: 14px;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(0, 51, 102, 0.2);
  transition:
    background 0.25s ease,
    transform 0.25s ease;
}

.btn-book:hover {
  background: #002244;
  transform: translateY(-2px);
}
</style>
