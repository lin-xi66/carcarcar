<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import type { StoreLocation } from '../../types/home'
import { loadAmap } from '../../utils/amap'

const props = defineProps<{
  city: string
  locations: StoreLocation[]
}>()

const mapId = 'index-map-container'
const mapLoaded = ref(false)

// eslint-disable-next-line @typescript-eslint/no-explicit-any
let mapInstance: any = null
// eslint-disable-next-line @typescript-eslint/no-explicit-any
let activeMarkers: any[] = []

function refreshMarkers(locations: StoreLocation[]) {
  if (!mapInstance || !window.AMap || locations.length === 0) return

  // 移除旧标记
  if (activeMarkers.length > 0) {
    mapInstance.remove(activeMarkers)
    activeMarkers = []
  }

  // 添加新标记
  activeMarkers = locations.map(
    (store) =>
      new window.AMap!.Marker({
        position: new window.AMap!.LngLat(store.lng, store.lat),
        title: store.name,
        offset: new window.AMap!.Pixel(0, -30),
      }),
  )
  mapInstance.add(activeMarkers)

  // 自动调整视野，让所有标记都在可视范围内
  mapInstance.setFitView(activeMarkers)
}

onMounted(async () => {
  try {
    await loadAmap()
    if (!window.AMap) return

    const first = props.locations[0]
    mapInstance = new window.AMap.Map(mapId, {
      zoom: 5,
      center: first ? [first.lng, first.lat] : [116.397, 39.909],
      viewMode: '2D',
      mapStyle: 'amap://styles/normal',
    })

    refreshMarkers(props.locations)
    mapLoaded.value = true
  } catch (error) {
    console.error(error)
  }
})

// locations prop 变化时（geocoding 完成后）重新打标记
watch(
  () => props.locations,
  (newLocations) => {
    if (newLocations.length > 0) {
      refreshMarkers(newLocations)
    }
  },
  { deep: true },
)
</script>

<template>
  <div class="map-shell">
    <div
      :id="mapId"
      class="map-container"
    />

    <div
      v-if="!mapLoaded"
      class="map-fallback"
    >
      <div class="fallback-title">{{ city }} 网点预览</div>

      <div class="fallback-list">
        <div
          v-for="location in locations"
          :key="location.name"
          class="fallback-item"
        >
          <span class="dot"></span>
          <span>{{ location.name }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.map-shell {
  position: relative;
}

.map-container {
  width: 80%;
  height: 400px;
  margin: 30px auto 0;
  overflow: hidden;
  border-radius: var(--radius-md);
  background: #e9ecef;
  box-shadow: inset 0 0 20px rgba(0, 0, 0, 0.05);
}

.map-fallback {
  position: absolute;
  top: 30px;
  left: 50%;
  width: 80%;
  height: 400px;
  padding: 24px;
  transform: translateX(-50%);
  border-radius: var(--radius-md);
  background:
    linear-gradient(135deg, rgba(0, 51, 102, 0.06), rgba(0, 85, 165, 0.08)),
    #e9ecef;
}

.fallback-title {
  margin-bottom: 18px;
  font-size: 18px;
  font-weight: 700;
}

.fallback-list {
  display: grid;
  gap: 12px;
  max-width: 320px;
}

.fallback-item {
  display: flex;
  gap: 10px;
  align-items: center;
  padding: 12px 14px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.88);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--primary-blue);
  box-shadow: 0 0 10px rgba(0, 51, 102, 0.45);
}

@media (max-width: 768px) {
  .map-container,
  .map-fallback {
    width: 100%;
    height: 320px;
  }
}
</style>
