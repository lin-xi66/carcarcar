<script setup lang="ts">
import { RouterLink } from 'vue-router'
import type { CarItem } from '../../types/home'

defineProps<{
  car: CarItem
}>()
</script>

<template>
  <article class="car-card">
    <div
      class="car-tag"
      :style="{ background: car.tagColor ?? 'rgba(0, 0, 0, 0.6)' }"
    >
      <span class="star">★</span>
      {{ car.tag }}
    </div>

    <div class="car-image-box">
      <img
        :src="car.image"
        :alt="car.name"
        @error="(e) => ((e.target as HTMLImageElement).src = 'https://images.unsplash.com/photo-1550355291-bbee04a92027?auto=format&fit=crop&w=900&q=80')"
      >
    </div>

    <div class="car-info">
      <div class="car-name">
        {{ car.name }}
        <span>{{ car.alias }}</span>
      </div>

      <div class="car-spec">{{ car.spec }}</div>

      <div class="car-price">
        ¥{{ car.price }}
        <span>/天</span>
      </div>

      <RouterLink
        :to="{ path: '/detail', query: { id: String(car.id) } }"
        class="btn-rent"
      >
        立即预订
      </RouterLink>
    </div>
  </article>
</template>

<style scoped>
.car-card {
  position: relative;
  overflow: hidden;
  background: var(--surface);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  transition:
    transform 0.3s ease,
    box-shadow 0.3s ease;
}

.car-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.1);
}

.car-tag {
  position: absolute;
  top: 15px;
  left: 15px;
  z-index: 1;
  display: inline-flex;
  gap: 6px;
  align-items: center;
  padding: 4px 10px;
  border-radius: 20px;
  color: var(--surface);
  font-size: 12px;
}

.star {
  color: var(--accent-gold);
}

.car-image-box {
  height: 180px;
  overflow: hidden;
  background: #f0f0f0;
}

.car-image-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.car-card:hover .car-image-box img {
  transform: scale(1.08);
}

.car-info {
  padding: 20px;
}

.car-name {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 5px;
  font-size: 18px;
  font-weight: 700;
}

.car-name span {
  font-size: 12px;
  font-weight: 400;
  color: #999999;
}

.car-spec {
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eeeeee;
  font-size: 12px;
  color: var(--text-gray);
}

.car-price {
  color: var(--price-orange);
  font-size: 20px;
  font-weight: 700;
}

.car-price span {
  font-size: 12px;
  font-weight: 400;
  color: var(--text-gray);
}

.btn-rent {
  display: block;
  margin-top: 15px;
  padding: 8px;
  border-radius: 4px;
  background: var(--bg-light);
  color: var(--text-dark);
  text-align: center;
  font-size: 14px;
  transition:
    background 0.25s ease,
    color 0.25s ease;
}

.btn-rent:hover {
  background: var(--primary-blue);
  color: var(--surface);
}
</style>
