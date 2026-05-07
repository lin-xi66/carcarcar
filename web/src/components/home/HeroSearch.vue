<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { getPCA } from 'lcn'
import { useRouter } from 'vue-router'

type RegionNode = {
  name?: string
  children?: RegionNode[]
}

const regionOptions = getPCA() as RegionNode[]

const props = defineProps<{
  province: string
  city: string
  pickupDistrict: string
}>()

const router = useRouter()

const selectedProvince = ref(props.province)
const selectedCity = ref(props.city)
const selectedPickupDistrict = ref(props.pickupDistrict)

const provinceOptions = computed(() => {
  return regionOptions.map((item) => item.name ?? '').filter(Boolean)
})

const selectedProvinceNode = computed(() => {
  return regionOptions.find((item) => item.name === selectedProvince.value)
})

const cityOptions = computed(() => {
  return (selectedProvinceNode.value?.children ?? [])
    .map((item) => item.name ?? '')
    .filter(Boolean)
})

const selectedCityNode = computed(() => {
  return selectedProvinceNode.value?.children?.find((item) => item.name === selectedCity.value)
})

const districtOptions = computed(() => {
  return (selectedCityNode.value?.children ?? [])
    .map((item) => item.name ?? '')
    .filter(Boolean)
})

watch(selectedProvince, () => {
  if (!cityOptions.value.includes(selectedCity.value)) {
    selectedCity.value = cityOptions.value[0] ?? ''
  }
}, { immediate: true })

watch(selectedCity, () => {
  if (!districtOptions.value.includes(selectedPickupDistrict.value)) {
    selectedPickupDistrict.value = districtOptions.value[0] ?? ''
  }
}, { immediate: true })

function goToSearchResults() {
  router.push({
    path: '/search-results',
    query: {
      province: selectedProvince.value,
      city: selectedCity.value,
      district: selectedPickupDistrict.value,
    },
  })
}
</script>

<template>
  <section class="hero">
    <div class="hero-overlay"></div>

    <div class="search-card">
      <div class="input-group">
        <label>取车省份</label>
        <div class="select-wrap">
          <select v-model="selectedProvince">
            <option
              v-for="province in provinceOptions"
              :key="province"
              :value="province"
            >
              {{ province }}
            </option>
          </select>
        </div>
      </div>

      <div class="input-group">
        <label>取车城市</label>
        <div class="select-wrap">
          <select v-model="selectedCity">
            <option
              v-for="option in cityOptions"
              :key="option"
              :value="option"
            >
              {{ option }}
            </option>
          </select>
        </div>
      </div>

      <div class="input-group">
        <label>取车区域</label>
        <div class="select-wrap">
          <select v-model="selectedPickupDistrict">
            <option
              v-for="district in districtOptions"
              :key="district"
              :value="district"
            >
              {{ district }}
            </option>
          </select>
        </div>
      </div>

      <button
        type="button"
        class="btn-search"
        @click="goToSearchResults"
      >
        立即查询
      </button>
    </div>
  </section>
</template>

<style scoped>
.hero {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 500px;
  margin-top: 60px;
  overflow: hidden;
  background: linear-gradient(135deg, #003366 0%, #0055a5 100%);
}

.hero::after {
  content: '';
  position: absolute;
  top: 50px;
  right: -100px;
  width: 600px;
  height: 600px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.05);
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at left top, rgba(255, 255, 255, 0.12), transparent 40%),
    linear-gradient(180deg, rgba(0, 0, 0, 0.12), rgba(0, 0, 0, 0));
}

.search-card {
  position: relative;
  z-index: 1;
  display: flex;
  gap: 15px;
  align-items: flex-end;
  width: min(1080px, calc(100% - 48px));
  padding: 30px;
  background: var(--surface);
  border-radius: var(--radius-sm);
  box-shadow: var(--shadow-md);
}

.input-group {
  flex: 1;
}

.input-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 12px;
  font-weight: 600;
  color: var(--text-gray);
}

.input-group input,
.select-wrap select {
  width: 100%;
  min-height: 46px;
  padding: 12px 14px;
  border: 1px solid #d7dfe8;
  border-radius: 10px;
  outline: none;
  font-size: 14px;
  background:
    linear-gradient(180deg, #ffffff 0%, #fbfcfe 100%);
  color: var(--text-dark);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.85),
    0 2px 6px rgba(0, 0, 0, 0.04);
  transition:
    border-color 0.25s ease,
    box-shadow 0.25s ease,
    transform 0.25s ease;
}

.input-group input:focus,
.select-wrap select:focus {
  border-color: var(--primary-blue);
  box-shadow:
    0 0 0 3px rgba(0, 51, 102, 0.12),
    0 8px 18px rgba(0, 51, 102, 0.08);
}

.select-wrap {
  position: relative;
}

.select-wrap:hover select {
  border-color: #a9bdd2;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.85),
    0 6px 16px rgba(0, 0, 0, 0.07);
}

.select-wrap::after {
  content: '';
  position: absolute;
  top: 50%;
  right: 16px;
  width: 8px;
  height: 8px;
  border-right: 2px solid #7b8897;
  border-bottom: 2px solid #7b8897;
  transform: translateY(-60%) rotate(45deg);
  pointer-events: none;
}

.select-wrap select {
  appearance: none;
  cursor: pointer;
  padding-right: 40px;
}

.select-wrap::before {
  content: '';
  position: absolute;
  top: 50%;
  right: 10px;
  width: 28px;
  height: 28px;
  border-radius: 8px;
  background: rgba(0, 51, 102, 0.05);
  transform: translateY(-50%);
  transition: background 0.25s ease;
}

.select-wrap:hover::before {
  background: rgba(0, 51, 102, 0.09);
}

.btn-search {
  padding: 12px 40px;
  border: none;
  border-radius: 4px;
  background: var(--primary-blue);
  color: var(--surface);
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  transition: background 0.25s ease;
}

.btn-search:hover {
  background: #002244;
}

@media (max-width: 768px) {
  .hero {
    min-height: 420px;
    padding: 24px 0;
  }

  .search-card {
    flex-direction: column;
    align-items: stretch;
    padding: 24px;
  }

  .btn-search {
    width: 100%;
  }
}
</style>
