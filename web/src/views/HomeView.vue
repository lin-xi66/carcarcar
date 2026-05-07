<script setup lang="ts">
import { ref, onMounted } from 'vue'
import SectionTitle from '../components/common/SectionTitle.vue'
import FeatureList from '../components/home/FeatureList.vue'
import HeroSearch from '../components/home/HeroSearch.vue'
import QaSection from '../components/home/QaSection.vue'
import StoreMap from '../components/home/StoreMap.vue'
import CarCard from '../components/home/CarCard.vue'
import {
  featureItems,
  heroSearch,
  popularCars as staticPopularCars,
  storeLocations as staticStoreLocations,
  qaGroups,
} from '../data/home'
import type { CarItem, PopularCarFromApi, StoreLocation } from '../types/home'
import { fetchPopularCars, fetchBranches } from '../utils/api'

const FALLBACK_IMAGE = 'https://images.unsplash.com/photo-1550355291-bbee04a92027?auto=format&fit=crop&w=900&q=80'

const BRAND_IMAGES: Record<string, string> = {
  '特斯拉': 'https://images.unsplash.com/photo-1560958089-b8a1929cea89?auto=format&fit=crop&w=900&q=80',
  '宝马':   'https://images.unsplash.com/photo-1549399542-799570f69651?auto=format&fit=crop&w=900&q=80',
  '奔驰':   'https://images.unsplash.com/photo-1617469767053-d3b523a0b982?auto=format&fit=crop&w=900&q=80',
  '奥迪':   'https://images.unsplash.com/photo-1606664515524-ed2f786a0bd6?auto=format&fit=crop&w=900&q=80',
  '丰田':   'https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=900&q=80',
  '大众':   'https://images.unsplash.com/photo-1552519507-da3b142c6e3d?auto=format&fit=crop&w=900&q=80',
  '本田':   'https://images.unsplash.com/photo-1606664515524-ed2f786a0bd6?auto=format&fit=crop&w=900&q=80',
  '别克':   'https://images.unsplash.com/photo-1609521265029-d4096e167271?auto=format&fit=crop&w=900&q=80',
}

const TYPE_IMAGES: Record<string, string> = {
  'SUV': 'https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=900&q=80',
  'MPV': 'https://images.unsplash.com/photo-1609521265029-d4096e167271?auto=format&fit=crop&w=900&q=80',
  '轿车': 'https://images.unsplash.com/photo-1550355291-bbee04a92027?auto=format&fit=crop&w=900&q=80',
}

function resolveImage(car: PopularCarFromApi): string {
  if (car.photoUrl && !car.photoUrl.includes('img.car-rental.com')) {
    return car.photoUrl
  }
  return BRAND_IMAGES[car.brand] ?? TYPE_IMAGES[car.carType] ?? FALLBACK_IMAGE
}

const TAG_COLORS: Record<string, string> = {
  SUV: '#d35400',
  MPV: '#555555',
  轿车: '#1a3a6b',
  新能源: '#28a745',
}

function buildTag(car: PopularCarFromApi): string {
  if (car.energyType && car.energyType.includes('新能源')) return '新能源热门'
  if (car.carType === 'MPV') return '多人出行'
  if (car.carType === 'SUV') return '越野首选'
  return '热门推荐'
}

function buildTagColor(car: PopularCarFromApi): string {
  if (car.energyType && car.energyType.includes('新能源')) return TAG_COLORS['新能源']
  return TAG_COLORS[car.carType] ?? '#1a3a6b'
}

function toCarItem(car: PopularCarFromApi): CarItem {
  return {
    id: car.id,
    name: `${car.brand} ${car.model}`,
    alias: car.carType ?? '或同组车型',
    spec: `${car.seatCount ?? '-'}座 | ${car.energyType ?? ''}`,
    price: car.dailyRent,
    tag: buildTag(car),
    tagColor: buildTagColor(car),
    image: resolveImage(car),
  }
}

const popularCars = ref<CarItem[]>([])
const loadingCars = ref(true)

// 先用静态数据初始化，保证地图始终可以渲染
const storeLocations = ref<StoreLocation[]>(staticStoreLocations)

onMounted(async () => {
  // 热门车型
  try {
    const data = await fetchPopularCars(9)
    popularCars.value = data.length > 0 ? data.map(toCarItem) : staticPopularCars.slice(0, 6)
  } catch {
    popularCars.value = staticPopularCars.slice(0, 6)
  } finally {
    loadingCars.value = false
  }

  // 营业网点：后端直接返回带经纬度的数据，无需前端 geocoding
  try {
    const branches = await fetchBranches()
    if (branches.length > 0) {
      storeLocations.value = branches.map((b) => ({
        name: b.location,
        lat: b.lat,
        lng: b.lng,
      }))
    }
  } catch {
    // 保持静态数据不变
  }
})
</script>

<template>
  <main>
    <HeroSearch
      :province="heroSearch.province"
      :city="heroSearch.city"
      :pickup-district="heroSearch.pickupDistrict"
    />

    <section class="section">
      <SectionTitle
        title="热门车型推荐"
        subtitle="精选高分好评车型，满足您的商务与出行需求"
      />

      <div
        v-if="loadingCars"
        class="car-grid-loading"
      >
        <div
          v-for="n in 9"
          :key="n"
          class="car-skeleton"
        />
      </div>
      <div
        v-else
        class="car-grid"
      >
        <CarCard
          v-for="car in popularCars"
          :key="car.id"
          :car="car"
        />
      </div>
    </section>

    <FeatureList :items="featureItems" />

    <section class="map-section">
      <SectionTitle
        title="营业网点"
        subtitle="全国500+服务网点，为您提供便捷服务"
      />
      <StoreMap
        city="武汉市"
        :locations="storeLocations"
      />
    </section>

    <QaSection :groups="qaGroups" />

    <footer class="site-footer">
      <p>© 2026 汽车租赁服务平台 | 鄂ICP备12345678号 | 客服电话：400-123-4567</p>
    </footer>
  </main>
</template>
