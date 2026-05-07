<script setup lang="ts">
import type { FeatureItem } from '../../types/home'

defineProps<{
  items: FeatureItem[]
}>()
</script>

<template>
  <section class="features">
    <article
      v-for="item in items"
      :key="item.title"
      class="feature-item"
    >
      <div class="feature-icon">{{ item.icon }}</div>

      <div class="feature-content">
        <h3>{{ item.title }}</h3>
        <p>{{ item.description }}</p>
      </div>
    </article>
  </section>
</template>

<style scoped>
.features {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  padding: 50px 10%;
  background: var(--surface);
}

.feature-item {
  display: flex;
  gap: 15px;
  align-items: flex-start;
  padding: 20px;
  border-right: 1px solid #eeeeee;
}

.feature-item:last-child {
  border-right: none;
}

.feature-icon {
  font-size: 32px;
  line-height: 1;
}

.feature-content h3 {
  margin: 0 0 5px;
  font-size: 16px;
}

.feature-content p {
  margin: 0;
  font-size: 12px;
  line-height: 1.5;
  color: var(--text-gray);
}

@media (max-width: 1024px) {
  .features {
    grid-template-columns: repeat(2, 1fr);
    padding-left: 24px;
    padding-right: 24px;
  }

  .feature-item:nth-child(2) {
    border-right: none;
  }
}

@media (max-width: 640px) {
  .features {
    grid-template-columns: 1fr;
  }

  .feature-item {
    border-right: none;
    border-bottom: 1px solid #eeeeee;
  }

  .feature-item:last-child {
    border-bottom: none;
  }
}
</style>
