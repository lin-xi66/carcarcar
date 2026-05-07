<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { createRentOrder, fetchCarDetail } from '../utils/api'
import type { CarFromApi } from '../types/cars'

const route = useRoute()
const router = useRouter()
const { isLoggedIn, user } = useAuthStore()
const showLoginModal = ref(false)
const car = ref<CarFromApi | null>(null)
const loading = ref(false)
const submitting = ref(false)
const errorMessage = ref('')
const rentStartDate = ref('')
const rentEndDate = ref('')

const defaultImage = 'https://images.unsplash.com/photo-1618843479313-40f8afb868d7?q=80&w=2070&auto=format&fit=crop'

/** 详情主图：空串或无效前缀时用默认图，避免 img 裂图 */
const detailPhotoUrl = computed(() => {
  const u = car.value?.photoUrl?.trim()
  if (!u) return defaultImage
  if (u.startsWith('http://') || u.startsWith('https://') || u.startsWith('/')) return u
  return defaultImage
})

const carId = computed(() => {
  const raw = route.params.id ?? route.params.carId ?? route.query.id ?? route.query.carId
  const value = Array.isArray(raw) ? raw[0] : raw
  const parsed = Number(value)
  return isFinite(parsed) && parsed > 0 ? parsed : null
})

const rentalDays = computed(() => {
  if (!rentStartDate.value || !rentEndDate.value) return 0
  const start = new Date(rentStartDate.value).getTime()
  const end = new Date(rentEndDate.value).getTime()
  return Math.max(1, Math.ceil((end - start) / 86400000))
})

const totalAmount = computed(() => {
  if (!car.value || rentalDays.value <= 0) return 0
  return Number(car.value.dailyRent) * rentalDays.value
})

type SpecItem = { label: string; value: string; mono?: boolean }

const specItems = computed<SpecItem[]>(() => {
  if (!car.value) return []
  return [
    { label: '车牌号码', value: car.value.plateNumber ?? '--', mono: true },
    { label: '车辆类型', value: car.value.carType ?? '--' },
    { label: '能源类型', value: car.value.energyType ?? '--' },
    { label: '座位数', value: car.value.seatCount ? `${car.value.seatCount}座` : '--' },
    { label: '租赁次数', value: `${(car.value as any).rentCount ?? 0}次` },
    { label: '可用状态', value: car.value.status === 1 ? '可租' : car.value.status === 2 ? '已租' : '维修中' },
  ]
})

onMounted(async () => {
  if (!carId.value) {
    errorMessage.value = '缺少车辆ID'
    return
  }

  loading.value = true
  errorMessage.value = ''
  try {
    car.value = await fetchCarDetail(carId.value)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '车辆信息加载失败'
  } finally {
    loading.value = false
  }
})

async function onPayClick() {
  if (!isLoggedIn.value) {
    showLoginModal.value = true
    return
  }

  if (!car.value || !user.value) return

  if (!rentStartDate.value || !rentEndDate.value) {
    errorMessage.value = '请选择完整租期'
    return
  }

  if (new Date(rentEndDate.value).getTime() <= new Date(rentStartDate.value).getTime()) {
    errorMessage.value = '还车日期必须晚于取车日期'
    return
  }

  submitting.value = true
  errorMessage.value = ''
  try {
    const order = await createRentOrder({
      carId: car.value.id,
      userId: user.value.userId,
      rentStartTime: `${rentStartDate.value}T10:00:00`,
      rentEndTime: `${rentEndDate.value}T10:00:00`,
      totalAmount: totalAmount.value,
    })
    await router.push({ path: '/pay', query: { orderId: String(order.orderId) } })
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '创建订单失败'
  } finally {
    submitting.value = false
  }
}

function goLogin() {
  showLoginModal.value = false
  const redirect = carId.value ? `/detail?id=${carId.value}` : '/detail'
  void router.push({ path: '/login', query: { redirect } })
}

const featureTags = ['全额保险', '极速提车', '信用免押']

const bookingFeatures = [
  '24小时道路救援',
  '车辆全面消毒',
  '免费取消 (取车前24h)',
]
</script>

<template>
  <main class="detail-page">
    <div
      v-if="loading"
      class="container"
      style="display:block;text-align:center;padding:120px 20px;"
    >
      正在加载车辆信息...
    </div>
    <div
      v-else-if="errorMessage && !car"
      class="container"
      style="display:block;text-align:center;padding:120px 20px;color:#ff3b30;"
    >
      {{ errorMessage }}
    </div>
    <div
      v-else
      class="container"
    >
      <section class="left-section">
        <div class="image-gallery">
          <span class="image-badge">现车可租</span>
          <img
            :src="detailPhotoUrl"
            :alt="car ? `${car.brand} ${car.model}` : '车辆图片'"
            referrerpolicy="no-referrer"
            @error="($event.target as HTMLImageElement).src = defaultImage"
          >
        </div>

        <div class="vehicle-info">
          <div class="vehicle-header">
            <div class="vehicle-title">
              <h1>{{ car ? `${car.brand} ${car.model}` : '车辆详情' }}</h1>
              <p class="subtitle">{{ car?.carType ?? '车型' }} · {{ car?.seatCount ?? '--' }}座 · {{ car?.energyType ?? '--' }}</p>
            </div>

            <div class="vehicle-score">
              <div class="score-num">4.9</div>
              <div class="score-text">用户评分 (128单)</div>
            </div>
          </div>

          <div class="tags">
            <span
              v-for="tag in featureTags"
              :key="tag"
              class="tag"
            >
              {{ tag }}
            </span>
          </div>

          <div class="specs-table">
            <div
              v-for="item in specItems"
              :key="item.label"
              class="spec-item"
            >
              <span class="spec-label">{{ item.label }}</span>
              <span
                class="spec-value"
                :class="{ mono: item.mono }"
              >
                {{ item.value }}
              </span>
            </div>
          </div>
        </div>

        <div class="description-box">
          <div class="section-title">车辆介绍</div>
          <div class="desc-content">
            <p>
              {{ car ? `${car.brand} ${car.model} 是一款适合多场景出行的优质车辆，车辆类型为 ${car.carType ?? '未分类'}，能源类型为 ${car.energyType ?? '--'}。` : '请选择车辆查看详细介绍。' }}
            </p>
            <p>
              平台提供基础保险、快速取车与道路救援服务，帮助您更安心地完成租车出行。
            </p>
          </div>
        </div>
      </section>

      <aside class="right-section">
        <div class="booking-card">
          <div class="price-section">
            <span class="currency">¥</span>
            <span class="amount">{{ car?.dailyRent ?? '--' }}</span>
            <span class="period">/ 天</span>
          </div>

          <div class="guarantee-text">芝麻信用免押金 · 含基础保险</div>

          <div class="date-group">
            <label class="date-label">选择租期</label>
            <div class="date-inputs">
              <div class="date-input-wrapper">
                <input
                  v-model="rentStartDate"
                  type="date"
                >
              </div>
              <div class="date-input-wrapper">
                <input
                  v-model="rentEndDate"
                  type="date"
                >
              </div>
            </div>
          </div>

          <div
            v-if="rentalDays > 0"
            class="guarantee-text"
          >
            共 {{ rentalDays }} 天，预计 ¥{{ totalAmount.toLocaleString() }}
          </div>

          <div
            v-if="errorMessage"
            class="guarantee-text"
            style="color:#ff3b30;"
          >
            {{ errorMessage }}
          </div>

          <button
            type="button"
            class="btn-book"
            :disabled="submitting || loading || !car"
            @click="onPayClick"
          >
            {{ submitting ? '正在创建订单...' : '立即预订' }}
          </button>

          <div class="features-list">
            <div
              v-for="item in bookingFeatures"
              :key="item"
              class="feature-item"
            >
              <span class="feature-icon">✓</span>
              <span>{{ item }}</span>
            </div>
          </div>
        </div>
      </aside>
    </div>

    <footer class="footer">
      <div class="footer-content">
        <div class="footer-brand">
          <h3>CAR RENTAL</h3>
          <p>致力于为大众提供极致的出行体验。专业、安全、尊贵。</p>
        </div>

        <div class="footer-col">
          <h4>平台</h4>
          <ul>
            <li><a href="#">关于我们</a></li>
            <li><a href="#">加入我们</a></li>
            <li><a href="#">新闻中心</a></li>
          </ul>
        </div>

        <div class="footer-col">
          <h4>服务</h4>
          <ul>
            <li><a href="#">长租服务</a></li>
            <li><a href="#">企业用车</a></li>
            <li><a href="#">接送机服务</a></li>
          </ul>
        </div>

        <div class="footer-col">
          <h4>支持</h4>
          <ul>
            <li><a href="#">帮助中心</a></li>
            <li><a href="#">用户协议</a></li>
            <li><a href="#">隐私政策</a></li>
          </ul>
        </div>
      </div>
    </footer>

    <!-- 未登录时提示登录 -->
    <Teleport to="body">
      <div
        v-if="showLoginModal"
        class="login-modal-backdrop"
        role="dialog"
        aria-modal="true"
        aria-labelledby="login-modal-title"
        @click.self="showLoginModal = false"
      >
        <div class="login-modal">
          <h2
            id="login-modal-title"
            class="login-modal-title"
          >
            需要登录
          </h2>
          <p class="login-modal-desc">
            请先登录会员账号后再进行支付，以保障您的订单与资金安全。
          </p>
          <div class="login-modal-actions">
            <button
              type="button"
              class="login-modal-btn secondary"
              @click="showLoginModal = false"
            >
              取消
            </button>
            <button
              type="button"
              class="login-modal-btn primary"
              @click="goLogin"
            >
              去登录
            </button>
          </div>
        </div>
      </div>
    </Teleport>
  </main>
</template>

<style scoped>
.detail-page {
  padding-top: 64px;
  background: #f2f2f7;
}

.container {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 32px;
  max-width: 1200px;
  margin: 32px auto;
  padding: 0 20px;
}

.left-section {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.image-gallery,
.vehicle-info,
.description-box,
.booking-card {
  background: var(--surface);
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.image-gallery {
  position: relative;
  overflow: hidden;
  height: 500px;
}

.image-gallery img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-badge {
  position: absolute;
  top: 24px;
  left: 24px;
  padding: 6px 16px;
  border-radius: 20px;
  background: rgba(0, 0, 0, 0.6);
  color: #ffffff;
  font-size: 14px;
}

.vehicle-info,
.description-box {
  padding: 32px;
}

.vehicle-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--border-color);
}

.vehicle-title h1 {
  margin: 0 0 8px;
  font-size: 28px;
}

.subtitle {
  margin: 0;
  color: #8e8e93;
  font-size: 15px;
}

.vehicle-score {
  text-align: right;
}

.score-num {
  color: #ffd700;
  font-size: 24px;
  font-weight: 800;
}

.score-text {
  color: #8e8e93;
  font-size: 12px;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 24px;
}

.tag {
  padding: 6px 16px;
  border-radius: 8px;
  background: #f2f2f7;
  font-size: 13px;
  font-weight: 500;
}

.specs-table {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.spec-item {
  display: flex;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px dashed var(--border-color);
  font-size: 15px;
}

.spec-label,
.desc-content {
  color: #8e8e93;
}

.spec-value {
  font-weight: 600;
}

.spec-value.mono {
  font-family: ui-monospace, Consolas, monospace;
  font-size: 18px;
  letter-spacing: 2px;
}

.section-title {
  margin-bottom: 20px;
  font-size: 20px;
  font-weight: 700;
}

.desc-content p {
  margin: 0 0 16px;
  line-height: 1.8;
}

.desc-content p:last-child {
  margin-bottom: 0;
}

.right-section {
  position: sticky;
  top: 96px;
  height: fit-content;
}

.booking-card {
  padding: 32px;
  border: 1px solid var(--border-color);
}

.price-section {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 8px;
}

.currency,
.period,
.guarantee-text {
  color: #8e8e93;
}

.currency {
  font-size: 18px;
  font-weight: 600;
}

.amount {
  color: var(--price-orange);
  font-size: 42px;
  font-weight: 800;
  letter-spacing: -2px;
}

.period {
  font-size: 14px;
}

.guarantee-text {
  margin-bottom: 24px;
  font-size: 13px;
}

.date-group {
  margin-bottom: 24px;
}

.date-label {
  display: block;
  margin-bottom: 12px;
  font-size: 14px;
  font-weight: 600;
}

.date-inputs {
  display: flex;
  gap: 12px;
}

.date-input-wrapper {
  flex: 1;
}

.date-input-wrapper input {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid var(--border-color);
  border-radius: 8px;
  background: #f2f2f7;
  color: var(--text-dark);
}

.btn-book {
  display: block;
  width: 100%;
  padding: 16px;
  border: none;
  border-radius: 8px;
  background: var(--primary-blue);
  color: #ffffff;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  transition:
    transform 0.2s ease,
    background 0.2s ease;
  text-transform: uppercase;
  letter-spacing: 1px;
  box-shadow: 0 4px 12px rgba(0, 51, 102, 0.3);
  text-align: center;
  text-decoration: none;
}

.btn-book:hover {
  background: #00254d;
  transform: translateY(-2px);
}

.features-list {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid var(--border-color);
}

.feature-item {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 16px;
  font-size: 14px;
}

.feature-item:last-child {
  margin-bottom: 0;
}

.feature-icon {
  color: var(--primary-blue);
  font-weight: 700;
}

.footer {
  margin-top: 64px;
  padding: 64px 0;
  background: var(--primary-blue);
  color: #ffffff;
}

.footer-content {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr;
  gap: 40px;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.footer-brand h3,
.footer-col h4 {
  margin: 0 0 16px;
}

.footer-brand p,
.footer-col a {
  color: rgba(255, 255, 255, 0.72);
  font-size: 14px;
  line-height: 1.7;
}

.footer-col ul {
  margin: 0;
  padding: 0;
  list-style: none;
}

.footer-col li {
  margin-bottom: 12px;
}

@media (max-width: 1024px) {
  .container {
    grid-template-columns: 1fr;
  }

  .right-section {
    position: static;
  }

  .footer-content {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 768px) {
  .detail-page {
    padding-top: 72px;
  }

  .container {
    gap: 20px;
    margin: 20px auto;
    padding: 0 16px;
  }

  .image-gallery {
    height: 300px;
  }

  .vehicle-header,
  .date-inputs {
    flex-direction: column;
  }

  .specs-table,
  .footer-content {
    grid-template-columns: 1fr;
  }

  .vehicle-info,
  .description-box,
  .booking-card {
    padding: 24px;
  }
}

/* 登录提示弹窗 */
.login-modal-backdrop {
  position: fixed;
  inset: 0;
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background: rgba(0, 0, 0, 0.45);
  backdrop-filter: blur(2px);
}

.login-modal {
  width: 100%;
  max-width: 400px;
  padding: 28px 28px 24px;
  border-radius: 16px;
  background: #fff;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
}

.login-modal-title {
  margin: 0 0 12px;
  font-size: 20px;
  font-weight: 700;
  color: var(--text-dark);
}

.login-modal-desc {
  margin: 0 0 24px;
  font-size: 14px;
  line-height: 1.65;
  color: #636366;
}

.login-modal-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.login-modal-btn {
  min-width: 96px;
  padding: 10px 18px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  border: none;
  transition: background 0.2s, color 0.2s;
}

.login-modal-btn.secondary {
  background: #f2f2f7;
  color: var(--text-dark);
}

.login-modal-btn.secondary:hover {
  background: #e5e5ea;
}

.login-modal-btn.primary {
  background: var(--primary-blue);
  color: #fff;
}

.login-modal-btn.primary:hover {
  background: #00254d;
}
</style>
