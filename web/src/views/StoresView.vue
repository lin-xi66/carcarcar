<script setup lang="ts">
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import type { StoreBranch } from '../types/stores'
import { fetchBranches } from '../utils/api'
import { loadAmap } from '../utils/amap'

// ── 全国城市列表（按大区分组）──────────────────────────────
const allCitiesByRegion = [
  { region: '华北', cities: ['北京市', '天津市', '石家庄市', '太原市', '呼和浩特市', '保定市', '邯郸市', '唐山市', '秦皇岛市', '张家口市'] },
  { region: '东北', cities: ['沈阳市', '大连市', '长春市', '吉林市', '哈尔滨市', '齐齐哈尔市', '大庆市', '牡丹江市', '鞍山市', '抚顺市'] },
  { region: '华东', cities: ['上海市', '南京市', '杭州市', '宁波市', '苏州市', '无锡市', '南通市', '合肥市', '福州市', '厦门市', '泉州市', '济南市', '青岛市', '烟台市', '温州市', '嘉兴市', '绍兴市', '台州市'] },
  { region: '华中', cities: ['武汉市', '长沙市', '郑州市', '洛阳市', '南昌市', '九江市', '株洲市', '湘潭市', '岳阳市', '开封市', '新乡市'] },
  { region: '华南', cities: ['广州市', '深圳市', '珠海市', '佛山市', '东莞市', '中山市', '惠州市', '汕头市', '海口市', '三亚市', '南宁市', '桂林市', '柳州市'] },
  { region: '西南', cities: ['重庆市', '成都市', '贵阳市', '遵义市', '昆明市', '大理市', '丽江市', '拉萨市', '绵阳市', '宜宾市'] },
  { region: '西北', cities: ['西安市', '咸阳市', '宝鸡市', '兰州市', '西宁市', '银川市', '乌鲁木齐市', '喀什市', '延安市'] },
]

// ── 数据 ──────────────────────────────────────────────────
const allBranches = ref<StoreBranch[]>([])
const hotCities   = ref<string[]>([])

const cityCenters: Record<string, [number, number]> = {
  北京市: [116.407, 39.904], 上海市: [121.473, 31.230],
  广州市: [113.264, 23.129], 深圳市: [114.057, 22.543],
  武汉市: [114.305, 30.593], 杭州市: [120.155, 30.274],
  成都市: [104.066, 30.572], 南京市: [118.797, 32.060],
  重庆市: [106.551, 29.563], 西安市: [108.940, 34.342],
  天津市: [117.362, 39.343], 苏州市: [120.585, 31.299],
  长沙市: [112.939, 28.228], 郑州市: [113.625, 34.747],
  沈阳市: [123.432, 41.806], 青岛市: [120.383, 36.067],
  合肥市: [117.227, 31.821], 福州市: [119.297, 26.075],
}

// ── 状态 ──────────────────────────────────────────────────
const selectedCity     = ref('')
const selectedDistrict = ref('all')
const activeStoreId    = ref<number | null>(null)
const showAllCities    = ref(false)
const allCitiesRef     = ref<HTMLElement | null>(null)

// ── 计算属性 ──────────────────────────────────────────────
const cityStores = computed(() =>
  allBranches.value.filter((s) => s.city === selectedCity.value),
)

const districtOptions = computed(() => [
  'all',
  ...Array.from(new Set(cityStores.value.map((s) => s.district))),
])

const filteredStores = computed(() =>
  cityStores.value.filter((s) =>
    selectedDistrict.value === 'all' ? true : s.district === selectedDistrict.value,
  ),
)

const groupedStores = computed(() =>
  filteredStores.value.reduce<Record<string, StoreBranch[]>>((acc, s) => {
    ;(acc[s.district] ??= []).push(s)
    return acc
  }, {}),
)

// ── 操作 ──────────────────────────────────────────────────
function setDistrict(d: string) {
  selectedDistrict.value = d
  activeStoreId.value = null
}

function switchCity(city: string) {
  selectedCity.value     = city
  selectedDistrict.value = 'all'
  activeStoreId.value    = null
  showAllCities.value    = false

  if (mapInstance.value) {
    const center = cityCenters[city]
    if (center) {
      mapInstance.value.setZoom(11)
      mapInstance.value.setCenter(center)
    }
  }
}

function toggleAllCities() {
  showAllCities.value = !showAllCities.value
}

function onClickOutside(e: MouseEvent) {
  if (allCitiesRef.value && !allCitiesRef.value.contains(e.target as Node)) {
    showAllCities.value = false
  }
}

// ── 地图 ──────────────────────────────────────────────────
const mapId = 'stores-map-container'
const mapLoaded = ref(false)

type MapInstance = {
  add: (overlays: unknown[]) => void
  remove: (overlays: unknown[]) => void
  setZoom: (zoom: number) => void
  setCenter: (center: [number, number]) => void
  getZoom: () => number
}
type InfoWindowInstance = {
  setContent: (content: string) => void
  open: (map: unknown, center: [number, number]) => void
}

const mapInstance       = ref<MapInstance | null>(null)
const markers           = ref<unknown[]>([])
const infoWindowInstance = ref<InfoWindowInstance | null>(null)

function flyToStore(store: StoreBranch) {
  if (!mapInstance.value || !window.AMap) return
  const target: [number, number] = [store.lng, store.lat]
  if (mapInstance.value.getZoom() !== 15) mapInstance.value.setZoom(15)
  mapInstance.value.setCenter(target)

  if (!infoWindowInstance.value) {
    infoWindowInstance.value = new window.AMap.InfoWindow({
      offset: new window.AMap.Pixel(0, -30),
    }) as unknown as InfoWindowInstance
  }
  infoWindowInstance.value.setContent(
    `<div style="padding:10px;max-width:200px"><strong>${store.name}</strong><br><span style="color:#666;font-size:12px">${store.address}</span></div>`,
  )
  infoWindowInstance.value.open(mapInstance.value, target)
  window.requestAnimationFrame(() => { activeStoreId.value = store.id })
}

function renderMarkers() {
  if (!mapInstance.value || !window.AMap) return
  if (markers.value.length > 0) {
    mapInstance.value.remove(markers.value)
    markers.value = []
  }
  // 地图始终显示所有网点，城市/区域筛选只影响左侧列表
  markers.value = allBranches.value.map((store) => {
    const isActive = store.city === selectedCity.value
    const m = new window.AMap!.Marker({
      position: new window.AMap!.LngLat(store.lng, store.lat),
      title: store.name,
      // 当前城市的网点用醒目颜色，其他城市半透明
      opacity: isActive ? 1 : 0.4,
    })
    m.on?.('click', () => flyToStore(store))
    return m
  })
  mapInstance.value.add(markers.value)
}

// ── 挂载 ──────────────────────────────────────────────────
onMounted(async () => {
  // 获取网点数据
  try {
    const data = await fetchBranches()
    allBranches.value = data.map((b) => ({
      id:       b.id,
      city:     b.city,
      district: b.district,
      name:     b.district + '服务网点',
      address:  b.location,
      tags:     [],
      lat:      b.lat,
      lng:      b.lng,
    }))

    // 从返回数据中提取热门城市（去重，保持顺序）
    const seen = new Set<string>()
    hotCities.value = data
      .map((b) => b.city)
      .filter((c) => { if (seen.has(c)) return false; seen.add(c); return true })

    selectedCity.value = hotCities.value[0] ?? '北京市'
  } catch {
    selectedCity.value = '北京市'
  }

  // 初始化地图
  await nextTick()
  try {
    await loadAmap()
    if (!window.AMap) return

    const center = cityCenters[selectedCity.value] ?? [116.407, 39.904]
    mapInstance.value = new window.AMap.Map(mapId, {
      zoom: 11,
      center,
      viewMode: '2D',
      mapStyle: 'amap://styles/normal',
      animateEnable: true,
    }) as unknown as MapInstance

    renderMarkers()
    mapLoaded.value = true
  } catch (e) {
    console.error(e)
  }

  document.addEventListener('click', onClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', onClickOutside)
})

// allBranches 加载完成后首次渲染，selectedCity 切换时更新高亮
watch([allBranches, selectedCity], () => { renderMarkers() }, { deep: true })
</script>

<template>
  <main class="stores-page">
    <!-- 顶部栏 -->
    <section class="stores-header">
      <div class="top-bar">
        <div class="logo-area">
          <span class="marker-icon">📍</span>
          <span>全国服务网点查询</span>
        </div>
        <div class="city-selector">
          <span>{{ selectedCity }}</span>
          <span class="chevron">▼</span>
        </div>
      </div>

      <!-- 热门城市 + 全部城市 -->
      <div class="hot-cities">
        <span class="hot-cities-label">热门城市：</span>
        <button
          v-for="city in hotCities"
          :key="city"
          type="button"
          class="city-tag"
          :class="{ active: city === selectedCity }"
          @click="switchCity(city)"
        >
          {{ city }}
        </button>

        <!-- 全部城市入口 -->
        <div
          ref="allCitiesRef"
          class="all-cities-wrapper"
        >
          <button
            type="button"
            class="city-tag all-cities-btn"
            :class="{ active: showAllCities }"
            @click.stop="toggleAllCities"
          >
            全部城市 ▾
          </button>

          <!-- 下拉面板 -->
          <div
            v-if="showAllCities"
            class="all-cities-panel"
          >
            <div
              v-for="group in allCitiesByRegion"
              :key="group.region"
              class="region-group"
            >
              <div class="region-label">{{ group.region }}</div>
              <div class="region-cities">
                <button
                  v-for="city in group.cities"
                  :key="city"
                  type="button"
                  class="panel-city-btn"
                  :class="{ active: city === selectedCity }"
                  @click="switchCity(city)"
                >
                  {{ city.replace('市', '') }}
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 主体 -->
    <section class="main-container">
      <!-- 侧边栏 -->
      <aside class="sidebar">
        <div class="district-tabs">
          <button
            v-for="d in districtOptions"
            :key="d"
            type="button"
            class="district-tab"
            :class="{ active: d === selectedDistrict }"
            @click="setDistrict(d)"
          >
            {{ d === 'all' ? '全部区域' : d }}
          </button>
        </div>

        <div class="store-list-container">
          <div class="stats">
            为您找到 <span>{{ filteredStores.length }}</span> 家网点
          </div>

          <template
            v-for="(items, district) in groupedStores"
            :key="district"
          >
            <div class="group-title">{{ district }}</div>
            <div
              v-for="store in items"
              :key="store.id"
              class="store-item"
              :class="{ active: store.id === activeStoreId }"
              @click="flyToStore(store)"
            >
              <div class="store-info">
                <div class="store-name">{{ store.name }}</div>
                <div class="store-addr">{{ store.address }}</div>
                <div
                  v-if="store.tags.length"
                  class="store-tags"
                >
                  <span
                    v-for="tag in store.tags"
                    :key="tag"
                    class="store-tag"
                  >{{ tag }}</span>
                </div>
              </div>
            </div>
          </template>

          <div
            v-if="filteredStores.length === 0"
            class="empty-tip"
          >
            该城市暂无网点数据
          </div>
        </div>
      </aside>

      <!-- 地图 -->
      <div class="map-panel">
        <div
          :id="mapId"
          class="map-container"
        />
        <div
          v-if="!mapLoaded"
          class="map-fallback"
        >
          <h3>{{ selectedCity }} 网点预览</h3>
          <p>正在加载地图服务，请稍候...</p>
        </div>
      </div>
    </section>
  </main>
</template>

<style scoped>
.stores-page {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 60px);
  margin-top: 60px;
  overflow: hidden;
  background: #f0f2f5;
}

/* ── 顶部 ── */
.stores-header {
  padding: 0 30px;
  background: var(--primary-blue);
  color: #ffffff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.top-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 60px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.logo-area {
  display: flex;
  gap: 10px;
  align-items: center;
  font-size: 20px;
  font-weight: 600;
}

.city-selector {
  display: flex;
  gap: 6px;
  align-items: center;
  padding: 5px 15px;
  border-radius: 4px;
  background: rgba(255, 255, 255, 0.1);
  font-size: 16px;
}

.chevron { font-size: 12px; }

.hot-cities {
  position: relative;
  display: flex;
  align-items: center;
  gap: 18px;
  min-height: 40px;
  padding: 8px 0;
  overflow-x: visible;
  font-size: 13px;
}

.hot-cities-label {
  color: #8fa1b8;
  white-space: nowrap;
}

.city-tag {
  padding: 0;
  border: none;
  border-bottom: 2px solid transparent;
  background: transparent;
  color: #ffffff;
  cursor: pointer;
  opacity: 0.8;
  white-space: nowrap;
  font-size: 13px;
}

.city-tag:hover,
.city-tag.active {
  opacity: 1;
}

.city-tag.active {
  border-bottom-color: #40a9ff;
  font-weight: 700;
}

/* ── 全部城市按钮 ── */
.all-cities-wrapper {
  position: relative;
  margin-left: 4px;
}

.all-cities-btn {
  padding: 3px 10px;
  border: 1px solid rgba(255, 255, 255, 0.4) !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.4) !important;
  border-radius: 4px;
  opacity: 1;
  font-size: 12px;
}

.all-cities-btn.active {
  background: rgba(255, 255, 255, 0.15);
  border-color: rgba(255, 255, 255, 0.8) !important;
}

/* ── 全部城市下拉面板 ── */
.all-cities-panel {
  position: absolute;
  top: calc(100% + 10px);
  left: 0;
  z-index: 999;
  width: 540px;
  max-height: 380px;
  overflow-y: auto;
  padding: 16px;
  border-radius: 8px;
  background: #ffffff;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.18);
  color: var(--text-dark);
}

.region-group {
  margin-bottom: 14px;
}

.region-label {
  margin-bottom: 8px;
  padding-bottom: 4px;
  border-bottom: 1px solid #f0f0f0;
  color: #999;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 1px;
}

.region-cities {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.panel-city-btn {
  padding: 4px 12px;
  border: 1px solid #e8e8e8;
  border-radius: 4px;
  background: #fafafa;
  color: var(--text-dark);
  cursor: pointer;
  font-size: 13px;
  transition: all 0.15s;
}

.panel-city-btn:hover {
  border-color: var(--primary-blue);
  background: #e6f2ff;
  color: var(--primary-blue);
}

.panel-city-btn.active {
  border-color: var(--primary-blue);
  background: var(--primary-blue);
  color: #ffffff;
}

/* ── 主体布局 ── */
.main-container {
  display: flex;
  flex: 1;
  overflow: hidden;
  min-height: 0;
}

.sidebar {
  z-index: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
  width: 380px;
  margin: 20px;
  background: var(--surface);
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);
}

.district-tabs {
  display: flex;
  gap: 10px;
  overflow-x: auto;
  padding: 15px 20px;
  border-bottom: 1px solid #f0f0f0;
  background: #ffffff;
}

.district-tab {
  padding: 6px 16px;
  border: 1px solid transparent;
  border-radius: 20px;
  background: #e6f2ff;
  color: var(--text-dark);
  cursor: pointer;
  white-space: nowrap;
}

.district-tab:hover { color: var(--primary-blue); }

.district-tab.active {
  background: var(--primary-blue);
  color: #ffffff;
  box-shadow: 0 2px 4px rgba(0, 51, 102, 0.2);
}

.store-list-container {
  flex: 1;
  overflow-y: auto;
  padding: 0 20px 20px;
}

.stats {
  margin: 15px 0 5px;
  color: #8e8e93;
  font-size: 14px;
}

.stats span {
  margin-right: 5px;
  color: var(--primary-blue);
  font-size: 18px;
  font-weight: 700;
}

.group-title {
  margin: 20px 0 15px;
  padding-left: 10px;
  border-left: 4px solid var(--primary-blue);
  color: var(--text-dark);
  font-size: 16px;
  font-weight: 600;
}

.store-item {
  margin-bottom: 10px;
  padding: 15px;
  border: 1px solid rgba(0, 0, 0, 0.03);
  border-radius: var(--radius-md);
  background: var(--surface);
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s, background 0.2s;
}

.store-item:hover {
  transform: translateY(-2px);
  background: #e6f2ff;
  box-shadow: 0 4px 12px rgba(0, 51, 102, 0.1);
}

.store-item.active {
  border-color: var(--primary-blue);
  background: #e6f7ff;
}

.store-name {
  margin-bottom: 5px;
  color: var(--text-dark);
  font-size: 16px;
  font-weight: 500;
}

.store-addr {
  color: #8e8e93;
  font-size: 13px;
  line-height: 1.5;
}

.store-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
}

.store-tag {
  display: inline-block;
  padding: 1px 5px;
  border: 1px solid var(--primary-blue);
  border-radius: 2px;
  color: var(--primary-blue);
  font-size: 12px;
}

.empty-tip {
  margin-top: 40px;
  color: #aaa;
  font-size: 14px;
  text-align: center;
}

/* ── 地图 ── */
.map-panel {
  position: relative;
  flex: 1;
  min-height: 0;
  margin: 20px 20px 20px 0;
}

.map-container {
  width: 100%;
  height: 100%;
  min-height: 640px;
  overflow: hidden;
  border-radius: var(--radius-md);
  background: #eef1f6;
}

.map-fallback {
  position: absolute;
  inset: 0;
  display: grid;
  place-content: center;
  border-radius: var(--radius-md);
  background: linear-gradient(135deg, rgba(0, 51, 102, 0.08), rgba(64, 169, 255, 0.12)), #eef1f6;
  color: var(--text-dark);
  text-align: center;
}

.map-fallback h3 { margin: 0 0 8px; }
.map-fallback p  { margin: 0; color: var(--text-gray); }

/* ── 响应式 ── */
@media (max-width: 1024px) {
  .main-container { flex-direction: column; overflow-y: auto; }
  .sidebar { width: auto; margin-right: 20px; }
  .map-panel { margin-left: 20px; }
  .map-container { min-height: 420px; }
  .all-cities-panel { width: 360px; }
}

@media (max-width: 768px) {
  .stores-page { height: calc(100vh - 64px); margin-top: 64px; }
  .stores-header { padding: 0 16px; }
  .top-bar { height: auto; gap: 12px; padding: 12px 0; align-items: flex-start; flex-direction: column; }
  .sidebar, .map-panel { margin: 16px; }
  .sidebar { margin-bottom: 0; }
  .all-cities-panel { width: 280px; }
}
</style>
