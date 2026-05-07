<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { fetchRentOrderDetail, payOrder } from '../utils/api'
import type { RentOrderFromApi } from '../types/auth'

const route = useRoute()
const router = useRouter()
const selectedPayment = ref('alipay')
const order = ref<RentOrderFromApi | null>(null)
const loading = ref(false)
const paying = ref(false)
const errorMessage = ref('')

const orderId = computed(() => {
  const raw = route.params.orderId ?? route.params.id ?? route.query.orderId ?? route.query.id
  const value = Array.isArray(raw) ? raw[0] : raw
  const parsed = Number(value)
  return isFinite(parsed) && parsed > 0 ? parsed : null
})

type PaymentOption = { id: string; icon: string; iconColor: string; label: string }
type SummaryItem = { label: string; value: string }

const paymentOptions: PaymentOption[] = [
  { id: 'alipay', icon: 'Z', iconColor: '#00A0E9', label: '支付宝 (Alipay) - 推荐使用' },
  { id: 'wechat', icon: 'W', iconColor: '#07C160', label: '微信支付 (WeChat Pay)' },
  { id: 'card', icon: 'V', iconColor: '#D14328', label: 'Visa / MasterCard 信用卡' },
]

const totalAmount = computed(() => Number(order.value?.totalAmount ?? route.query.amount ?? 0))

const summaryItems = computed<SummaryItem[]>(() => [
  { label: '租赁费用', value: `¥ ${totalAmount.value.toLocaleString()}` },
  { label: '保险及服务', value: '¥ 0' },
])

onMounted(async () => {
  if (!orderId.value) {
    errorMessage.value = '缺少订单ID'
    return
  }

  loading.value = true
  errorMessage.value = ''
  try {
    order.value = await fetchRentOrderDetail(orderId.value)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '订单信息加载失败'
  } finally {
    loading.value = false
  }
})

async function confirmPay() {
  if (!orderId.value) {
    errorMessage.value = '缺少订单ID'
    return
  }

  paying.value = true
  errorMessage.value = ''
  try {
    await payOrder(orderId.value)
    await router.push('/profile')
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '支付失败'
  } finally {
    paying.value = false
  }
}
</script>

<template>
  <main class="pay-page">
    <div class="container">
      <section class="card">
        <div class="section-title">选择支付方式</div>

        <div class="payment-methods">
          <label
            v-for="option in paymentOptions"
            :key="option.id"
            class="payment-option"
            :class="{ selected: selectedPayment === option.id }"
          >
            <input
              v-model="selectedPayment"
              type="radio"
              name="payment"
              :value="option.id"
            >
            <div
              class="payment-icon"
              :style="{ color: option.iconColor }"
            >
              {{ option.icon }}
            </div>
            <span class="payment-label">{{ option.label }}</span>
          </label>
        </div>
      </section>

      <aside class="card">
        <div class="section-title">支付详情</div>

        <div
          v-if="loading"
          style="text-align:center;padding:40px 0;"
        >
          正在加载订单信息...
        </div>

        <div
          v-else-if="errorMessage && !order"
          style="text-align:center;padding:40px 0;color:#ff3b30;"
        >
          {{ errorMessage }}
        </div>

        <div
          v-else
          class="mini-car-info"
        >
          <img
            :src="order?.photoUrl || 'https://images.unsplash.com/photo-1617788138047-259a6451056b?auto=format&fit=crop&w=100&q=80'"
            :alt="order ? `${order.brand} ${order.model}` : '订单车辆'"
          >

          <div>
            <span class="name">{{ order ? `${order.brand} ${order.model}` : '订单车辆' }}</span>
            <span class="spec">{{ order?.orderNo ? `订单号：${order.orderNo}` : `订单ID：${orderId ?? '--'}` }}</span>
          </div>
        </div>

        <div
          v-for="item in summaryItems"
          :key="item.label"
          class="order-summary-item"
        >
          <span>{{ item.label }}</span>
          <span>{{ item.value }}</span>
        </div>

        <div class="order-summary-total">
          <span>实付金额</span>
          <span class="total-price">¥ {{ totalAmount.toLocaleString() }}</span>
        </div>

        <div
          v-if="errorMessage"
          class="agreement-text"
          style="color:#ff3b30;"
        >
          {{ errorMessage }}
        </div>

        <button
          type="button"
          class="pay-btn"
          :disabled="paying || loading || !orderId"
          @click="confirmPay"
        >
          {{ paying ? '支付中...' : '确认支付' }}
        </button>

        <div class="agreement-text">
          点击支付即代表同意《租赁服务协议》
        </div>
      </aside>
    </div>
  </main>
</template>

<style scoped>
.pay-page {
  min-height: 100vh;
  padding: 84px 20px 20px;
  background: #f2f2f7;
}

.container {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 24px;
  align-items: start;
  max-width: 1200px;
  margin: 0 auto;
}

.card {
  height: 100%;
  padding: 32px;
  border: 1px solid rgba(0, 0, 0, 0.05);
  border-radius: var(--radius-md);
  background: var(--surface);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.section-title {
  margin-bottom: 24px;
  padding-left: 12px;
  border-left: 4px solid var(--primary-blue);
  color: var(--text-dark);
  font-size: 18px;
  font-weight: 600;
}

.payment-methods {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.payment-option {
  display: flex;
  align-items: center;
  padding: 18px 20px;
  border: 1px solid var(--border-color);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.payment-option:hover {
  border-color: var(--primary-blue);
  background: #e6f2ff;
}

.payment-option.selected {
  border-color: var(--primary-blue);
  background: #e6f2ff;
  box-shadow: 0 0 0 2px var(--primary-blue);
}

.payment-option input {
  margin-right: 15px;
  transform: scale(1.3);
  accent-color: var(--primary-blue);
}

.payment-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  margin-right: 20px;
  border-radius: 50%;
  background: #f0f0f0;
  font-size: 18px;
  font-weight: 700;
}

.payment-label {
  font-size: 16px;
  font-weight: 500;
}

.mini-car-info {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
  padding: 16px;
  border: 1px solid #eeeeee;
  border-radius: 8px;
  background: #f9f9f9;
}

.mini-car-info img {
  width: 80px;
  height: 60px;
  border-radius: 6px;
  object-fit: cover;
}

.mini-car-info div {
  display: flex;
  flex-direction: column;
  justify-content: center;
  font-size: 14px;
}

.mini-car-info .name {
  color: var(--text-dark);
  font-size: 16px;
  font-weight: 600;
}

.mini-car-info .spec {
  margin-top: 4px;
  color: var(--text-gray);
  font-size: 13px;
}

.order-summary-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
  color: var(--text-gray);
  font-size: 15px;
}

.order-summary-total {
  display: flex;
  justify-content: space-between;
  margin-top: 24px;
  padding-top: 24px;
  border-top: 2px dashed var(--border-color);
  color: var(--text-dark);
  font-size: 18px;
  font-weight: 700;
}

.total-price {
  color: #ff3b30;
  font-size: 28px;
}

.pay-btn {
  width: 100%;
  margin-top: 24px;
  padding: 18px;
  border: none;
  border-radius: 8px;
  background: var(--primary-blue);
  color: #ffffff;
  font-size: 18px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.pay-btn:hover {
  background: #002244;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 51, 102, 0.3);
}

.agreement-text {
  margin-top: 16px;
  color: var(--text-gray);
  font-size: 12px;
  text-align: center;
}

@media (max-width: 768px) {
  .pay-page {
    padding: 88px 15px 20px;
  }

  .container {
    grid-template-columns: 1fr;
  }

  .card {
    padding: 20px;
  }
}
</style>
