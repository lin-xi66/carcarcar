<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import CarListCard from '../components/cars/CarListCard.vue'
import FilterCard from '../components/cars/FilterCard.vue'
import { cars as staticCars, energyOptions } from '../data/cars'

// 覆盖为指定的三个车型
const typeOptions = ['轿车', 'SUV', 'MPV']
// 覆盖为指定的三个座位数
const seatOptions = ['5座', '6座', '7座']
import type { CarBrandFromApi, CarFromApi, CarListItem, SortKey } from '../types/cars'
import { fetchAllCars, fetchCarBrands } from '../utils/api'

// ── 图片映射（DB 里的路径无法直接访问，按品牌/车型兜底）──────
const BRAND_IMAGES: Record<string, string> = {
  特斯拉: 'https://images.unsplash.com/photo-1560958089-b8a1929cea89?auto=format&fit=crop&w=900&q=80',
  宝马:   'https://images.unsplash.com/photo-1549399542-799570f69651?auto=format&fit=crop&w=900&q=80',
  奔驰:   'https://images.unsplash.com/photo-1617469767053-d3b523a0b982?auto=format&fit=crop&w=900&q=80',
  奥迪:   'https://images.unsplash.com/photo-1606664515524-ed2f786a0bd6?auto=format&fit=crop&w=900&q=80',
  丰田:   'https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=900&q=80',
  大众:   'https://images.unsplash.com/photo-1552519507-da3b142c6e3d?auto=format&fit=crop&w=900&q=80',
  本田:   'https://images.unsplash.com/photo-1606664515524-ed2f786a0bd6?auto=format&fit=crop&w=900&q=80',
  别克:   'https://images.unsplash.com/photo-1609521265029-d4096e167271?auto=format&fit=crop&w=900&q=80',
  吉利:   'https://images.unsplash.com/photo-1550355291-bbee04a92027?auto=format&fit=crop&w=900&q=80',
}
const TYPE_IMAGES: Record<string, string> = {
  SUV:  'https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=900&q=80',
  MPV:  'https://images.unsplash.com/photo-1609521265029-d4096e167271?auto=format&fit=crop&w=900&q=80',
  轿车: 'https://images.unsplash.com/photo-1550355291-bbee04a92027?auto=format&fit=crop&w=900&q=80',
}
const FALLBACK_IMAGE = 'https://images.unsplash.com/photo-1550355291-bbee04a92027?auto=format&fit=crop&w=900&q=80'

// 判断数据库里的 photoUrl 是否可用（排除已知假域名）
const FAKE_DOMAINS = ['img.car-rental.com', 'example.com', 'placeholder']
function resolveImage(c: CarFromApi): string {
  if (c.photoUrl && c.photoUrl.startsWith('http') && !FAKE_DOMAINS.some((d) => c.photoUrl!.includes(d))) {
    return c.photoUrl
  }
  return BRAND_IMAGES[c.brand] ?? TYPE_IMAGES[c.carType] ?? FALLBACK_IMAGE
}

// 标准化字符串：去首尾空格 + 转小写，用于不区分大小写的比较
function norm(s: string | undefined | null): string {
  return (s ?? '').trim().toLowerCase()
}

function toCarListItem(c: CarFromApi): CarListItem {
  const statusTag = c.status === 2 ? '已租出' : c.status === 3 ? '维修中' : undefined
  return {
    id:       c.id,
    brand:    (c.brand ?? '').trim(),
    model:    (c.model ?? '').trim(),
    plate:    (c.plateNumber ?? '').trim(),
    color:    '-',
    energy:   (c.energyType ?? '').trim(),
    seats:    c.seatCount != null ? `${c.seatCount}座` : '-',
    type:     (c.carType ?? '').trim(),
    price:    Number(c.dailyRent),
    image:    resolveImage(c),
    tag:      statusTag,
    tagColor: statusTag === '已租出' ? '#d35400' : statusTag === '维修中' ? '#999' : undefined,
  }
}

// ── 数据 ──────────────────────────────────────────────────
const allCars        = ref<CarListItem[]>([])            // 从 API 加载，初始为空（骨架屏）
const allBrands      = ref<CarBrandFromApi[]>([])        // carbrand 表全部品牌
const isLoading      = ref(true)

// 从已加载车辆中动态提取唯一品牌（已排序）
const allDynamicBrands = computed(() =>
  [...new Set(allCars.value.map((c) => c.brand).filter(Boolean))].sort(),
)
// 左侧品牌筛选只展示前5条
const dynamicBrands = computed(() => allDynamicBrands.value.slice(0, 5))

// 从已加载车辆中动态提取唯一能源类型
const dynamicEnergies = computed(() =>
  [...new Set(allCars.value.map((c) => c.energy).filter((e) => e && e !== '-'))].sort(),
)

// ── 筛选状态 ──────────────────────────────────────────────
const selectedBrands   = ref<string[]>([])
const selectedTypes    = ref<string[]>([])
const selectedSeats    = ref<string[]>([])
const selectedEnergies = ref<string[]>([])
const searchKeyword    = ref('')
const minPrice         = ref('')
const maxPrice         = ref('')
const activeSort       = ref<SortKey>('default')
const showAllBrands    = ref(false)
const allBrandsRef     = ref<HTMLElement | null>(null)

function toggleSelection(list: string[], value: string) {
  return list.includes(value) ? list.filter((i) => i !== value) : [...list, value]
}
const toggleBrand  = (v: string) => { selectedBrands.value   = toggleSelection(selectedBrands.value, v) }
const toggleType   = (v: string) => { selectedTypes.value    = toggleSelection(selectedTypes.value, v) }
const toggleSeat   = (v: string) => { selectedSeats.value    = toggleSelection(selectedSeats.value, v) }
const toggleEnergy = (v: string) => { selectedEnergies.value = toggleSelection(selectedEnergies.value, v) }

function selectBrandFromPanel(name: string) {
  if (!selectedBrands.value.includes(name)) {
    selectedBrands.value = [...selectedBrands.value, name]
  }
  showAllBrands.value = false
}

function resetFilters() {
  selectedBrands.value   = []
  selectedTypes.value    = []
  selectedSeats.value    = []
  selectedEnergies.value = []
  searchKeyword.value    = ''
  minPrice.value         = ''
  maxPrice.value         = ''
  activeSort.value       = 'default'
}

function onClickOutside(e: MouseEvent) {
  if (allBrandsRef.value && !allBrandsRef.value.contains(e.target as Node)) {
    showAllBrands.value = false
  }
}

// ── 过滤 + 排序 ────────────────────────────────────────────
const filteredCars = computed(() => {
  const kw  = searchKeyword.value.trim().toLowerCase()
  const min = minPrice.value === '' ? null : Number(minPrice.value)
  const max = maxPrice.value === '' ? null : Number(maxPrice.value)

  // 提前把选中项标准化，减少循环内重复计算
  const selBrands   = selectedBrands.value.map(norm)
  const selTypes    = selectedTypes.value.map(norm)
  const selSeats    = selectedSeats.value.map(norm)
  const selEnergies = selectedEnergies.value.map(norm)

  let result = allCars.value.filter((car) => {
    // 品牌：忽略大小写精确匹配
    const brandOk   = selBrands.length   === 0 || selBrands.includes(norm(car.brand))
    // 车型：忽略大小写精确匹配（轿车/SUV/MPV）
    const typeOk    = selTypes.length    === 0 || selTypes.includes(norm(car.type))
    // 座位数：忽略大小写（"5座" === "5座"）
    const seatsOk   = selSeats.length    === 0 || selSeats.includes(norm(car.seats))
    // 能源类型：忽略大小写
    const energyOk  = selEnergies.length === 0 || selEnergies.includes(norm(car.energy))
    // 日租金区间
    const priceOk   = (min === null || car.price >= min) && (max === null || car.price <= max)
    // 关键词搜索（品牌 + 车型 + 车牌）
    const kwOk      = kw.length === 0 || `${car.brand} ${car.model} ${car.plate}`.toLowerCase().includes(kw)

    return brandOk && typeOk && seatsOk && energyOk && priceOk && kwOk
  })

  if (activeSort.value === 'price-asc')  result = [...result].sort((a, b) => a.price - b.price)
  if (activeSort.value === 'price-desc') result = [...result].sort((a, b) => b.price - a.price)
  if (activeSort.value === 'latest')     result = [...result].sort((a, b) => b.id - a.id)
  return result
})

const sortOptions: Array<{ label: string; value: SortKey }> = [
  { label: '综合排序',   value: 'default' },
  { label: '价格从低到高', value: 'price-asc' },
  { label: '价格从高到低', value: 'price-desc' },
  { label: '最新发布',   value: 'latest' },
]

// ── 挂载 ──────────────────────────────────────────────────
onMounted(async () => {
  try {
    const [carsData, brandsData] = await Promise.all([fetchAllCars(), fetchCarBrands()])
    allCars.value   = carsData.length > 0 ? carsData.map(toCarListItem) : staticCars
    allBrands.value = brandsData
  } catch {
    allCars.value = staticCars   // 后端不通时降级到静态数据
  } finally {
    isLoading.value = false
  }
  document.addEventListener('click', onClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', onClickOutside)
})
</script>

<template>
  <main class="cars-page">
    <div class="main-container">
      <!-- 左侧筛选 -->
      <aside class="filter-sidebar">

        <!-- 品牌 -->
        <FilterCard title="品牌">
          <ul class="filter-options">
            <li
              v-for="brand in dynamicBrands"
              :key="brand"
            >
              <label>
                <input
                  type="checkbox"
                  :checked="selectedBrands.includes(brand)"
                  @change="toggleBrand(brand)"
                >
                {{ brand }}
              </label>
            </li>
          </ul>

          <!-- 查看所有品牌按钮 -->
          <div
            ref="allBrandsRef"
            class="all-brands-wrapper"
          >
            <button
              type="button"
              class="btn-all-brands"
              @click.stop="showAllBrands = !showAllBrands"
            >
              查看所有品牌 ▾
            </button>

            <div
              v-if="showAllBrands"
              class="brands-panel"
            >
              <div class="brands-panel-title">carbrand 表全部品牌</div>
              <div class="brands-panel-grid">
                <button
                  v-for="brand in allBrands"
                  :key="brand.id"
                  type="button"
                  class="brand-chip"
                  :class="{ active: selectedBrands.includes(brand.brandName) }"
                  @click="selectBrandFromPanel(brand.brandName)"
                >
                  {{ brand.brandName }}
                </button>
              </div>
              <p
                v-if="allBrands.length === 0"
                class="brands-empty"
              >
                暂无品牌数据
              </p>
            </div>
          </div>
        </FilterCard>

        <!-- 车型 -->
        <FilterCard title="车型">
          <ul class="filter-options">
            <li
              v-for="type in typeOptions"
              :key="type"
            >
              <label>
                <input
                  type="checkbox"
                  :checked="selectedTypes.includes(type)"
                  @change="toggleType(type)"
                >
                {{ type }}
              </label>
            </li>
          </ul>
        </FilterCard>

        <!-- 座位数 -->
        <FilterCard title="座位数">
          <ul class="filter-options">
            <li
              v-for="seat in seatOptions"
              :key="seat"
            >
              <label>
                <input
                  type="checkbox"
                  :checked="selectedSeats.includes(seat)"
                  @change="toggleSeat(seat)"
                >
                {{ seat }}
              </label>
            </li>
          </ul>
        </FilterCard>

        <!-- 能源类型（从已加载车辆中动态获取，后端未就绪时用静态兜底） -->
        <FilterCard title="能源类型">
          <ul class="filter-options">
            <li
              v-for="energy in (dynamicEnergies.length ? dynamicEnergies : energyOptions)"
              :key="energy"
            >
              <label>
                <input
                  type="checkbox"
                  :checked="selectedEnergies.includes(energy)"
                  @change="toggleEnergy(energy)"
                >
                {{ energy }}
              </label>
            </li>
          </ul>
        </FilterCard>

        <!-- 日租金 -->
        <FilterCard title="日租金 (元)">
          <div class="price-inputs">
            <input
              v-model="minPrice"
              type="number"
              placeholder="最低价"
            >
            <span>-</span>
            <input
              v-model="maxPrice"
              type="number"
              placeholder="最高价"
            >
          </div>
        </FilterCard>

        <!-- 重置按钮 -->
        <button
          type="button"
          class="btn-reset-filters"
          @click="resetFilters"
        >
          重置所有筛选条件
        </button>
      </aside>

      <!-- 右侧内容 -->
      <section class="content-area">
        <div class="search-sort-bar">
          <div class="search-box">
            <input
              v-model="searchKeyword"
              type="text"
              placeholder="搜索车牌号、品牌、车型..."
            >
          </div>
          <div class="sort-options">
            <button
              v-for="option in sortOptions"
              :key="option.value"
              type="button"
              class="sort-item"
              :class="{ active: activeSort === option.value }"
              @click="activeSort = option.value"
            >
              {{ option.label }}
            </button>
          </div>
        </div>

        <div class="result-summary">
          共找到 <span>{{ filteredCars.length }}</span> 辆可租车辆
        </div>

        <div class="car-grid-list">
          <CarListCard
            v-for="car in filteredCars"
            :key="car.id"
            :car="car"
          />
        </div>

        <div
          v-if="filteredCars.length === 0"
          class="empty-state"
        >
          当前筛选条件下暂无车辆，请调整筛选条件后重试。
        </div>
      </section>
    </div>
  </main>
</template>

<style scoped>
.cars-page {
  /* 整页不再滚动，由内部两栏各自滚动 */
  display: flex;
  flex-direction: column;
  height: calc(100vh - 60px);
  margin-top: 60px;
  padding: 20px;
  overflow: hidden;
  background: var(--bg-light);
}

.main-container {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 30px;
  flex: 1;
  min-height: 0;           /* 关键：允许子元素在 flex 里缩小 */
  max-width: 1440px;
  width: 100%;
  margin: 0 auto;
}

.filter-sidebar {
  display: flex;
  flex-direction: column;
  gap: 20px;
  height: 100%;
  overflow-y: auto;        /* 左侧独立滚动 */
  padding-right: 4px;
  padding-bottom: 20px;
  /* 自定义滚动条 */
  scrollbar-width: thin;
  scrollbar-color: #d0d7e3 transparent;
}

.filter-sidebar::-webkit-scrollbar { width: 4px; }
.filter-sidebar::-webkit-scrollbar-track { background: transparent; }
.filter-sidebar::-webkit-scrollbar-thumb { background: #d0d7e3; border-radius: 4px; }

/* ── 筛选选项 ── */
.filter-options {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.filter-options li { font-size: 14px; }

.filter-options label {
  display: flex;
  align-items: center;
  cursor: pointer;
  transition: color 0.25s, transform 0.25s;
}

.filter-options label:hover {
  color: var(--primary-blue);
  transform: translateX(4px);
}

.filter-options input {
  width: 16px;
  height: 16px;
  margin-right: 8px;
  accent-color: var(--primary-blue);
}

.price-inputs {
  display: flex;
  gap: 10px;
  align-items: center;
}

.price-inputs input {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid var(--border-color);
  border-radius: 6px;
  outline: none;
  font-size: 13px;
}

.price-inputs input:focus {
  border-color: var(--primary-blue);
  box-shadow: 0 0 0 2px rgba(0, 51, 102, 0.08);
}

/* ── 重置按钮 ── */
.btn-reset-filters {
  width: 100%;
  padding: 10px 0;
  background: #fff;
  color: #e74c3c;
  border: 1.5px solid #e74c3c;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s, color 0.2s, transform 0.15s;
  letter-spacing: 0.5px;
}

.btn-reset-filters:hover {
  background: #e74c3c;
  color: #fff;
  transform: translateY(-1px);
}

.btn-reset-filters:active {
  transform: translateY(0);
}

/* ── 查看所有品牌 ── */
.all-brands-wrapper {
  position: relative;
  margin-top: 12px;
}

.btn-all-brands {
  width: 100%;
  padding: 8px 0;
  border: 1px dashed var(--primary-blue);
  border-radius: 6px;
  background: transparent;
  color: var(--primary-blue);
  cursor: pointer;
  font-size: 13px;
  transition: background 0.2s;
}

.btn-all-brands:hover {
  background: #e6f2ff;
}

.brands-panel {
  position: absolute;
  top: calc(100% + 6px);
  left: 0;
  z-index: 200;
  width: 280px;
  max-height: 320px;
  overflow-y: auto;
  padding: 14px;
  border-radius: 8px;
  background: #ffffff;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.16);
}

.brands-panel-title {
  margin-bottom: 10px;
  padding-bottom: 6px;
  border-bottom: 1px solid #f0f0f0;
  color: #999;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 1px;
  text-transform: uppercase;
}

.brands-panel-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.brand-chip {
  padding: 4px 10px;
  border: 1px solid #e8e8e8;
  border-radius: 4px;
  background: #fafafa;
  color: var(--text-dark);
  cursor: pointer;
  font-size: 12px;
  transition: all 0.15s;
}

.brand-chip:hover {
  border-color: var(--primary-blue);
  background: #e6f2ff;
  color: var(--primary-blue);
}

.brand-chip.active {
  border-color: var(--primary-blue);
  background: var(--primary-blue);
  color: #ffffff;
}

.brands-empty {
  color: #aaa;
  font-size: 13px;
  text-align: center;
}

/* ── 右侧内容 ── */
.content-area {
  display: flex;
  flex-direction: column;
  gap: 24px;
  height: 100%;
  overflow-y: auto;        /* 右侧独立滚动 */
  padding-bottom: 20px;
  scrollbar-width: thin;
  scrollbar-color: #d0d7e3 transparent;
}

.content-area::-webkit-scrollbar { width: 4px; }
.content-area::-webkit-scrollbar-track { background: transparent; }
.content-area::-webkit-scrollbar-thumb { background: #d0d7e3; border-radius: 4px; }

.search-sort-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  padding: 20px 24px;
  border-radius: var(--radius-md);
  background: var(--surface);
  box-shadow: var(--shadow-sm);
}

.search-box { width: 320px; }

.search-box input {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid var(--border-color);
  border-radius: 8px;
  background: var(--bg-light);
  outline: none;
  font-size: 14px;
}

.search-box input:focus {
  border-color: var(--primary-blue);
  background: #ffffff;
}

.sort-options {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.sort-item {
  padding: 6px 12px;
  border: none;
  border-radius: 20px;
  background: transparent;
  color: var(--text-gray);
  cursor: pointer;
  transition: background 0.25s, color 0.25s;
}

.sort-item:hover,
.sort-item.active {
  background: #e6f2ff;
  color: var(--primary-blue);
  font-weight: 500;
}

.result-summary {
  color: var(--text-gray);
  font-size: 14px;
}

.result-summary span {
  color: var(--primary-blue);
  font-size: 20px;
  font-weight: 700;
}

.car-grid-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
}

.empty-state {
  padding: 36px 20px;
  border-radius: var(--radius-md);
  background: var(--surface);
  box-shadow: var(--shadow-sm);
  color: var(--text-gray);
  text-align: center;
}

@media (max-width: 1024px) {
  .cars-page {
    height: auto;
    overflow: visible;
  }

  .main-container {
    grid-template-columns: 1fr;
    min-height: unset;
  }

  .filter-sidebar,
  .content-area {
    height: auto;
    overflow: visible;
  }

  .search-sort-bar { flex-direction: column; align-items: stretch; }
  .search-box { width: 100%; }
}

@media (max-width: 768px) {
  .cars-page { padding: 16px; margin-top: 64px; }
  .car-grid-list { grid-template-columns: 1fr; }
}
</style>
