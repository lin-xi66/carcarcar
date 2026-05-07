<script setup lang="ts">
import type { QaGroup } from '../../types/home'

defineProps<{
  groups: QaGroup[]
}>()
</script>

<template>
  <section class="qa-section">
    <div class="qa-heading">
      <h2>租车 Q&A</h2>
    </div>

    <div class="qa-grid">
      <div
        v-for="group in groups"
        :key="group.title"
        class="qa-column"
      >
        <h3>{{ group.title }}</h3>

        <div
          v-for="item in group.items"
          :key="item.question"
          class="qa-item"
        >
          <h4>{{ item.question }}</h4>
          <p>{{ item.answer }}</p>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.qa-section {
  padding: 60px 10%;
  background: var(--bg-light);
}

.qa-heading {
  margin-bottom: 40px;
  text-align: center;
}

.qa-heading h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.qa-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 40px;
}

.qa-column h3 {
  margin: 0 0 20px;
  padding-left: 10px;
  border-left: 4px solid var(--accent-gold);
  color: var(--primary-blue);
  font-size: 18px;
}

.qa-item {
  margin-bottom: 15px;
}

.qa-item h4 {
  margin: 0 0 5px;
  font-size: 14px;
  font-weight: 600;
}

.qa-item p {
  margin: 0;
  font-size: 12px;
  line-height: 1.6;
  color: var(--text-gray);
}

@media (max-width: 1024px) {
  .qa-section {
    padding-left: 24px;
    padding-right: 24px;
  }

  .qa-grid {
    grid-template-columns: 1fr;
    gap: 24px;
  }
}
</style>
