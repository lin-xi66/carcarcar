<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import { searchResultItems } from '../data/searchResults'

const route = useRoute()

const province = computed(() => String(route.query.province ?? '湖北省'))
const city = computed(() => String(route.query.city ?? '武汉市'))
const district = computed(() => String(route.query.district ?? '江岸区'))
</script>

<template>
  <main class="search-results-page">
    <header class="page-header">
      <div class="header-content">
        <h1>您的专属座驾推荐</h1>

        <div class="search-capsule">
          <div class="capsule-item">
            <span class="capsule-label">取车省份</span>
            <span class="capsule-value">{{ province }}</span>
          </div>
          <div class="capsule-item">
            <span class="capsule-label">取车城市</span>
            <span class="capsule-value">{{ city }}</span>
          </div>
          <div class="capsule-item">
            <span class="capsule-label">取车区域</span>
            <span class="capsule-value">{{ district }}</span>
          </div>
        </div>
      </div>
    </header>

    <section class="results-container">
      <div class="result-stats">
        <div class="result-count">
          共找到 <span>{{ searchResultItems.length }}</span> 辆符合条件的车辆
        </div>
        <div class="sort-links">
          排序：
          <a href="#">综合推荐</a>
          <span>|</span>
          <a
            href="#"
            class="muted"
          >价格从低到高</a>
        </div>
      </div>

      <div class="car-list">
        <article
          v-for="item in searchResultItems"
          :key="item.id"
          class="car-card-wide"
        >
          <div class="car-img-box">
            <img
              :src="item.image"
              :alt="item.title"
            >
            <div
              v-if="item.badge"
              class="car-badge"
              :style="{ background: item.badgeColor ?? '#D4AF37' }"
            >
              {{ item.badge }}
            </div>
          </div>

          <div class="car-info-box">
            <div>
              <div class="car-header">
                <h3 class="car-title">{{ item.title }}</h3>
                <div class="car-rating">★ {{ item.rating }}</div>
              </div>

              <div class="car-specs-row">
                <div
                  v-for="spec in item.specs"
                  :key="spec"
                  class="spec-item"
                >
                  {{ spec }}
                </div>
              </div>

              <p class="car-desc">{{ item.description }}</p>
            </div>

            <div class="car-footer">
              <div class="price-tag">
                <span class="currency">¥</span>
                <span class="price-value">{{ item.price }}</span>
                <span class="price-unit">/天</span>
              </div>

              <RouterLink
                :to="{ path: '/detail', query: { id: String(item.id) } }"
                class="btn-book"
              >
                立即预订
              </RouterLink>
            </div>
          </div>
        </article>
      </div>
    </section>
  </main>
</template>

<style scoped>
.search-results-page {
  min-height: 100vh;
  padding-top: 60px;
  background: var(--bg-light);
}

.page-header {
  padding: 30px 0;
  border-bottom: 1px solid #eeeeee;
  background: var(--surface);
}

.header-content {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 20px;
}

.header-content h1 {
  margin: 0 0 20px;
  color: var(--text-dark);
  font-size: 24px;
  font-weight: 700;
}

.search-capsule {
  display: flex;
  justify-content: space-around;
  align-items: center;
  padding: 20px 40px;
  border: 1px solid var(--primary-blue);
  border-radius: 50px;
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 15px 40px rgba(0, 51, 102, 0.1);
  backdrop-filter: blur(10px);
}

.capsule-item {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.capsule-item:not(:last-child)::after {
  content: '';
  position: absolute;
  top: 50%;
  right: -20px;
  width: 1px;
  height: 30px;
  background: #dddddd;
  transform: translateY(-50%);
}

.capsule-label {
  margin-bottom: 5px;
  color: var(--text-gray);
  font-size: 12px;
  letter-spacing: 0.5px;
  text-transform: uppercase;
}

.capsule-value {
  color: var(--primary-blue);
  font-size: 18px;
  font-weight: 700;
}

.results-container {
  max-width: 1200px;
  margin: 40px auto;
  padding: 0 20px;
}

.result-stats {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 25px;
  border-bottom: 1px solid #eeeeee;
  border-radius: 12px 12px 0 0;
  background: var(--surface);
}

.result-count {
  color: var(--text-dark);
  font-size: 16px;
  font-weight: 600;
}

.result-count span {
  margin: 0 5px;
  color: #ff8c00;
  font-size: 20px;
}

.sort-links {
  color: var(--text-gray);
  font-size: 14px;
}

.sort-links a {
  color: var(--primary-blue);
  font-weight: 700;
}

.sort-links .muted {
  color: var(--text-gray);
  font-weight: 400;
}

.sort-links span {
  margin: 0 8px;
}

.car-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.car-card-wide {
  display: flex;
  overflow: hidden;
  border: 1px solid #eeeeee;
  border-radius: 12px;
  background: var(--surface);
  box-shadow: 0 10px 30px rgba(0, 51, 102, 0.1);
  transition:
    transform 0.3s ease,
    box-shadow 0.3s ease;
}

.car-card-wide:hover {
  transform: translateY(-5px);
  box-shadow: 0 20px 40px rgba(0, 51, 102, 0.15);
}

.car-img-box {
  position: relative;
  flex-shrink: 0;
  width: 320px;
  height: 240px;
}

.car-img-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.car-badge {
  position: absolute;
  top: 15px;
  left: 15px;
  padding: 5px 12px;
  border-radius: 4px;
  color: #ffffff;
  font-size: 12px;
  font-weight: 700;
  text-transform: uppercase;
}

.car-info-box {
  display: flex;
  flex-grow: 1;
  flex-direction: column;
  justify-content: space-between;
  padding: 25px 30px;
}

.car-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
  gap: 16px;
}

.car-title {
  margin: 0;
  color: var(--primary-blue);
  font-size: 22px;
  font-weight: 700;
}

.car-rating {
  padding: 4px 10px;
  border-radius: 20px;
  background: #f0f2f5;
  color: var(--text-dark);
  font-size: 13px;
  font-weight: 600;
  white-space: nowrap;
}

.car-specs-row {
  display: flex;
  gap: 25px;
  margin-bottom: 25px;
  padding-bottom: 20px;
  border-bottom: 1px dashed #eeeeee;
  flex-wrap: wrap;
}

.spec-item {
  color: var(--text-gray);
  font-size: 14px;
}

.car-desc {
  color: var(--text-gray);
  font-size: 14px;
  line-height: 1.5;
}

.car-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 24px;
}

.price-tag {
  display: flex;
  align-items: baseline;
}

.currency {
  margin-right: 2px;
  color: var(--text-gray);
  font-size: 16px;
}

.price-value {
  color: #ff8c00;
  font-size: 28px;
  font-weight: 800;
  line-height: 1;
}

.price-unit {
  margin-left: 5px;
  color: var(--text-gray);
  font-size: 14px;
}

.btn-book {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 12px 30px;
  border-radius: 6px;
  background: var(--primary-blue);
  color: var(--surface);
  font-size: 16px;
  font-weight: 600;
  transition:
    background 0.3s ease,
    transform 0.3s ease;
}

.btn-book:hover {
  background: #ff8c00;
  transform: translateY(-1px);
}

@media (max-width: 768px) {
  .search-results-page {
    padding-top: 64px;
  }

  .search-capsule {
    flex-direction: column;
    gap: 15px;
    border-radius: 20px;
    padding: 20px;
  }

  .capsule-item:not(:last-child)::after {
    display: none;
  }

  .result-stats {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .car-card-wide {
    flex-direction: column;
  }

  .car-img-box {
    width: 100%;
    height: 220px;
  }

  .car-header,
  .car-footer {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
