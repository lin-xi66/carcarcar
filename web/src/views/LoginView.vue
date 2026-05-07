<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { loginByAccount } from '../utils/api'

const activeTab = ref<'account' | 'phone' | 'sms' | 'register'>('account')
const account = ref('')
const password = ref('')
const isSubmitting = ref(false)
const errorMessage = ref('')
const router = useRouter()
const route = useRoute()
const { setUser } = useAuthStore()

const cardTitle = computed(() => {
  if (activeTab.value === 'register') {
    return '会员注册'
  }

  return '会员登录'
})

async function submitAccountLogin() {
  if (isSubmitting.value) {
    return
  }

  errorMessage.value = ''
  isSubmitting.value = true

  try {
    const user = await loginByAccount({
      account: account.value.trim(),
      password: password.value,
    })

    setUser(user)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
    await router.push(redirect && redirect.startsWith('/') ? redirect : '/')
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '登录失败，请稍后重试'
  } finally {
    isSubmitting.value = false
  }
}
</script>

<template>
  <main class="login-page">
    <section class="login-container">
      <header class="login-header">
        <h1>CRE<span>RENTAL</span></h1>
        <p>大众用车服务平台</p>
      </header>

      <div
        v-if="activeTab !== 'register'"
        class="login-nav"
      >
        <button
          type="button"
          class="nav-item"
          :class="{ active: activeTab === 'account' }"
          @click="activeTab = 'account'"
        >
          账号密码登录
        </button>
        <button
          type="button"
          class="nav-item"
          :class="{ active: activeTab === 'phone' }"
          @click="activeTab = 'phone'"
        >
          手机号密码登录
        </button>
        <button
          type="button"
          class="nav-item"
          :class="{ active: activeTab === 'sms' }"
          @click="activeTab = 'sms'"
        >
          手机验证码登录
        </button>
      </div>

      <form
        v-if="activeTab === 'account'"
        class="login-form"
        @submit.prevent="submitAccountLogin"
      >
        <div class="form-group">
          <label>账号</label>
          <input
            v-model="account"
            type="text"
            placeholder="请输入账号"
          >
        </div>

        <div class="form-group">
          <label>密码</label>
          <input
            v-model="password"
            type="password"
            placeholder="请输入密码"
          >
        </div>

        <p
          v-if="errorMessage"
          class="error-text"
        >
          {{ errorMessage }}
        </p>

        <div class="form-footer">
          <a href="#">忘记密码?</a>
          <a
            href="#"
            @click.prevent="activeTab = 'register'"
          >
            立即注册
          </a>
        </div>

        <button
          type="submit"
          class="btn-login"
          :disabled="isSubmitting"
        >
          {{ isSubmitting ? '登录中...' : '立即登录' }}
        </button>
      </form>

      <form
        v-else-if="activeTab === 'phone'"
        class="login-form"
      >
        <div class="form-group">
          <label>手机号</label>
          <input
            type="text"
            placeholder="请输入手机号"
          >
        </div>

        <div class="form-group">
          <label>密码</label>
          <input
            type="password"
            placeholder="请输入密码"
          >
        </div>

        <div class="form-footer">
          <a href="#">忘记密码?</a>
          <a
            href="#"
            @click.prevent="activeTab = 'register'"
          >
            立即注册
          </a>
        </div>

        <button
          type="button"
          class="btn-login"
        >
          立即登录
        </button>
      </form>

      <form
        v-else-if="activeTab === 'sms'"
        class="login-form"
      >
        <div class="form-group">
          <label>手机号</label>
          <div class="inline-field">
            <input
              type="text"
              placeholder="请输入手机号"
            >
            <button
              type="button"
              class="btn-code"
            >
              获取验证码
            </button>
          </div>
        </div>

        <div class="form-group">
          <label>验证码</label>
          <input
            type="text"
            placeholder="请输入6位验证码"
          >
        </div>

        <div class="form-footer">
          <a href="#">收不到验证码?</a>
          <span></span>
        </div>

        <button
          type="button"
          class="btn-login"
        >
          验证登录
        </button>
      </form>

      <form
        v-else
        class="login-form"
      >
        <div class="register-header">
          <h2>{{ cardTitle }}</h2>
          <button
            type="button"
            class="back-link"
            @click="activeTab = 'account'"
          >
            返回登录
          </button>
        </div>

        <div class="form-group">
          <label>手机号</label>
          <input
            type="text"
            placeholder="请输入手机号"
          >
        </div>

        <div class="form-group">
          <label>验证码</label>
          <div class="inline-field">
            <input
              type="text"
              placeholder="请输入验证码"
            >
            <button
              type="button"
              class="btn-code"
            >
              发送验证码
            </button>
          </div>
        </div>

        <div class="form-group">
          <label>设置密码</label>
          <input
            type="password"
            placeholder="建议使用字母+数字组合"
          >
        </div>

        <button
          type="button"
          class="btn-login"
        >
          立即注册
        </button>
      </form>

      <template v-if="activeTab !== 'register'">
        <div class="login-divider">第三方账号快捷登录</div>

        <div class="social-login">
          <button
            type="button"
            class="social-btn wechat"
            title="微信登录"
          >
            微
          </button>
          <button
            type="button"
            class="social-btn qq"
            title="QQ登录"
          >
            Q
          </button>
          <button
            type="button"
            class="social-btn alipay"
            title="支付宝登录"
          >
            支
          </button>
        </div>
      </template>
    </section>
  </main>
</template>

<style scoped>
.login-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 20px;
  background:
    linear-gradient(rgba(0, 20, 40, 0.82), rgba(0, 30, 60, 0.85)),
    url('https://images.unsplash.com/photo-1552519507-da3b142c6e3d?ixlib=rb-4.0.3&q=80&fmt=auto')
      center / cover no-repeat;
  background-attachment: fixed;
}

.login-container {
  width: 100%;
  max-width: 420px;
  overflow: hidden;
  border-radius: 16px;
  background: var(--surface);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.2);
  backdrop-filter: blur(10px);
}

.login-header {
  padding: 30px;
  background: var(--primary-blue);
  color: var(--surface);
  text-align: center;
}

.login-header h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  letter-spacing: 2px;
}

.login-header h1 span {
  color: var(--accent-gold);
}

.login-header p {
  margin: 5px 0 0;
  opacity: 0.8;
  font-size: 12px;
}

.login-nav {
  display: flex;
  border-bottom: 1px solid #dddddd;
}

.nav-item {
  position: relative;
  flex: 1;
  padding: 14px 10px;
  border: none;
  background: transparent;
  font-size: 13px;
  font-weight: 600;
  white-space: nowrap;
  cursor: pointer;
  transition: color 0.3s ease;
}

.nav-item.active {
  color: var(--primary-blue);
}

.nav-item.active::after {
  content: '';
  position: absolute;
  right: 0;
  bottom: -1px;
  left: 0;
  height: 3px;
  background: var(--accent-gold);
}

.login-form {
  padding: 30px;
}

.register-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
}

.register-header h2 {
  margin: 0;
  font-size: 20px;
}

.back-link {
  border: none;
  background: transparent;
  color: var(--primary-blue);
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: var(--text-gray);
  font-size: 12px;
  font-weight: 600;
}

.form-group input {
  width: 100%;
  padding: 12px 15px;
  border: 1px solid #dddddd;
  border-radius: 6px;
  outline: none;
  font-size: 14px;
  transition:
    border-color 0.3s ease,
    box-shadow 0.3s ease;
}

.form-group input:focus {
  border-color: var(--primary-blue);
  box-shadow: 0 0 0 2px rgba(0, 51, 102, 0.1);
}

.inline-field {
  display: flex;
  gap: 10px;
}

.inline-field input {
  flex: 1;
}

.btn-code {
  width: 100px;
  border: none;
  border-radius: 4px;
  background: #eeeeee;
  font-size: 12px;
  cursor: pointer;
}

.form-footer {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  font-size: 14px;
}

.form-footer a {
  color: var(--primary-blue);
}

.form-footer a:hover {
  text-decoration: underline;
}

.btn-login {
  width: 100%;
  padding: 14px;
  border: none;
  border-radius: 6px;
  background: var(--primary-blue);
  color: var(--surface);
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  transition:
    background 0.3s ease,
    transform 0.3s ease;
}

.btn-login:disabled {
  cursor: not-allowed;
  opacity: 0.72;
  transform: none;
}

.btn-login:hover {
  background: #002244;
  transform: translateY(-1px);
}

.error-text {
  margin: -6px 0 14px;
  color: #d14343;
  font-size: 13px;
}

.login-divider {
  position: relative;
  margin: 20px 30px;
  color: var(--text-gray);
  font-size: 12px;
  text-align: center;
}

.login-divider::before,
.login-divider::after {
  content: '';
  position: absolute;
  top: 50%;
  width: 40%;
  height: 1px;
  background: #dddddd;
}

.login-divider::before {
  left: 0;
}

.login-divider::after {
  right: 0;
}

.social-login {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 30px;
}

.social-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 50px;
  height: 50px;
  border: 1px solid #dddddd;
  border-radius: 50%;
  background: #ffffff;
  font-size: 20px;
  font-weight: 700;
  cursor: pointer;
  transition:
    transform 0.3s ease,
    background 0.3s ease;
}

.social-btn:hover {
  background: #f5f5f5;
  transform: translateY(-2px);
}

.social-btn.wechat {
  color: #28a745;
}

.social-btn.qq {
  color: #12b7f5;
}

.social-btn.alipay {
  color: #00a6f0;
}
</style>
