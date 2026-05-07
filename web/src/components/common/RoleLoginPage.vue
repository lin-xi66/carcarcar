<script setup lang="ts">
import { computed, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { useRouter } from 'vue-router'
import AuthSplitLayout from './AuthSplitLayout.vue'
import type { RoleLoginConfig } from '../../types/auth'
import { loginByRole } from '../../utils/api'
import { saveStaffSession } from '../../utils/session'

const props = defineProps<{
  config: RoleLoginConfig
}>()

const router = useRouter()
const username = ref('')
const password = ref('')
const remember = ref(false)
const showPassword = ref(false)
const loading = ref(false)
const errorMessage = ref('')
const successMessage = ref('')

const roleTagClass = computed(() => `role-tag ${props.config.role}`)
const loginButtonClass = computed(() => ['login-btn', props.config.role, { loading: loading.value }])

const togglePassword = () => {
  showPassword.value = !showPassword.value
}

const toggleRemember = () => {
  remember.value = !remember.value
}

const resetMessages = () => {
  errorMessage.value = ''
  successMessage.value = ''
}

const handleLogin = async () => {
  resetMessages()

  if (loading.value) {
    return
  }

  if (!username.value.trim() || !password.value.trim()) {
    errorMessage.value = '请输入账号和密码'
    return
  }

  loading.value = true

  try {
    const result = await loginByRole(props.config.role, {
      account: username.value.trim(),
      password: password.value,
    })

    saveStaffSession(props.config.role, result)
    successMessage.value = `${props.config.successText} 当前登录：${result.name}`
    await router.push(props.config.role === 'admin' ? '/manager-workbench' : '/employee-workbench')
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '登录失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

const handleEnter = (event: KeyboardEvent) => {
  if (event.key === 'Enter') {
    event.preventDefault()
    handleLogin()
  }
}
</script>

<template>
  <AuthSplitLayout
    title="CAR RENTAL"
    :highlight="config.pageHighlight"
    :description="config.pageDescription"
  >
    <section
      class="login-form"
      @keydown="handleEnter"
    >
      <div class="login-header">
        <h2>
          {{ config.heading }}
          <span :class="roleTagClass">{{ config.role === 'admin' ? '管理员' : '员工' }}</span>
        </h2>
        <p>{{ config.subtitle }}</p>
      </div>

      <div class="login-form-container">
        <div class="form-group">
          <input
            v-model="username"
            type="text"
            class="form-input"
            :placeholder="config.usernamePlaceholder"
          >
          <span class="input-icon">
            <svg
              xmlns="http://www.w3.org/2000/svg"
              width="20"
              height="20"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
            >
              <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
              <circle
                cx="12"
                cy="7"
                r="4"
              />
            </svg>
          </span>
        </div>

        <div class="form-group">
          <input
            v-model="password"
            :type="showPassword ? 'text' : 'password'"
            class="form-input"
            placeholder="请输入密码"
          >
          <button
            type="button"
            class="input-icon icon-button"
            @click="togglePassword"
          >
            <svg
              v-if="!showPassword"
              xmlns="http://www.w3.org/2000/svg"
              width="20"
              height="20"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
            >
              <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7Z" />
              <circle
                cx="12"
                cy="12"
                r="3"
              />
            </svg>
            <svg
              v-else
              xmlns="http://www.w3.org/2000/svg"
              width="20"
              height="20"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
            >
              <path d="M3 3l18 18" />
              <path d="M10.72 10.72a4 4 0 0 1 5.66 0" />
              <path d="M14.34 14.34a6 6 0 0 1-8.48 0" />
              <path d="M15.5 8.5l-.71.71" />
              <path d="M8.5 15.5l.71-.71" />
              <path d="M7.7 7.7l1.42 1.42" />
              <path d="M14.9 14.9l-1.42-1.42" />
            </svg>
          </button>
          <div
            v-if="errorMessage"
            class="error-message"
          >
            <svg
              xmlns="http://www.w3.org/2000/svg"
              width="16"
              height="16"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
            >
              <circle
                cx="12"
                cy="12"
                r="10"
              />
              <line
                x1="12"
                y1="8"
                x2="12"
                y2="12"
              />
              <line
                x1="12"
                y1="16"
                x2="12.01"
                y2="16"
              />
            </svg>
            {{ errorMessage }}
          </div>
          <div
            v-if="successMessage"
            class="success-message"
          >
            {{ successMessage }}
          </div>
        </div>

        <div class="form-actions">
          <button
            type="button"
            class="remember-me"
            @click="toggleRemember"
          >
            <span
              class="checkbox"
              :class="{ checked: remember }"
            >
              <svg
                v-if="remember"
                xmlns="http://www.w3.org/2000/svg"
                width="12"
                height="12"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="2"
                stroke-linecap="round"
                stroke-linejoin="round"
              >
                <polyline points="20 6 9 17 4 12" />
              </svg>
            </span>
            <span>{{ config.rememberLabel }}</span>
          </button>
          <a
            href="#"
            class="forgot-password"
            @click.prevent
          >
            忘记密码？
          </a>
        </div>

        <button
          type="button"
          :class="loginButtonClass"
          @click="handleLogin"
        >
          <span
            v-if="loading"
            class="loading-spinner"
          ></span>
          {{ loading ? '登录中...' : config.submitText }}
        </button>
      </div>

      <div class="login-footer">
        <span>
          返回身份选择？
          <RouterLink
            to="/identity-select"
            class="back-to-selection"
          >
            返回身份选择
          </RouterLink>
        </span>
      </div>
    </section>
  </AuthSplitLayout>
</template>

<style scoped>
.login-form {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.login-header {
  margin-bottom: 40px;
}

.login-header h2 {
  display: flex;
  align-items: center;
  margin: 0 0 8px;
  color: var(--text-dark);
  font-size: 36px;
  font-weight: 700;
}

.role-tag {
  display: inline-block;
  margin-left: 12px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
}

.role-tag.admin {
  background: rgba(0, 51, 102, 0.1);
  color: var(--primary-blue);
}

.role-tag.staff {
  background: rgba(212, 175, 55, 0.15);
  color: #b8962e;
}

.login-header p {
  margin: 0;
  color: var(--text-gray);
  font-size: 18px;
}

.login-form-container {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.form-group {
  position: relative;
}

.form-input {
  width: 100%;
  padding: 20px 24px;
  border: 2px solid #e5e7eb;
  border-radius: 16px;
  background: var(--surface);
  color: var(--text-dark);
  font-size: 16px;
  transition:
    border-color 0.3s ease,
    box-shadow 0.3s ease;
}

.form-input:focus {
  outline: none;
  border-color: var(--primary-blue);
  box-shadow: 0 0 0 4px rgba(0, 51, 102, 0.08);
}

.form-input::placeholder {
  color: #9ca3af;
}

.input-icon {
  position: absolute;
  top: 50%;
  right: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  transform: translateY(-50%);
}

.icon-button {
  border: 0;
  background: transparent;
  cursor: pointer;
}

.error-message,
.success-message {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 8px;
  font-size: 14px;
}

.error-message {
  color: #ef4444;
}

.success-message {
  color: #10b981;
}

.form-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
}

.remember-me {
  display: flex;
  align-items: center;
  gap: 8px;
  border: 0;
  background: transparent;
  color: var(--text-gray);
  cursor: pointer;
  font-size: 14px;
}

.checkbox {
  display: flex;
  width: 18px;
  height: 18px;
  align-items: center;
  justify-content: center;
  border: 2px solid #e5e7eb;
  border-radius: 4px;
  transition:
    background 0.2s ease,
    border-color 0.2s ease;
}

.checkbox.checked {
  border-color: var(--primary-blue);
  background: var(--primary-blue);
  color: var(--surface);
}

.forgot-password {
  color: var(--primary-blue);
  font-size: 14px;
  transition: color 0.2s ease;
}

.forgot-password:hover {
  color: var(--accent-gold);
}

.login-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  width: 100%;
  margin-top: 10px;
  padding: 20px;
  border: 0;
  border-radius: 16px;
  color: var(--surface);
  cursor: pointer;
  font-size: 18px;
  font-weight: 600;
  transition:
    background 0.3s ease,
    transform 0.3s ease,
    box-shadow 0.3s ease;
}

.login-btn.admin {
  background: var(--primary-blue);
}

.login-btn.admin:hover {
  background: #002855;
}

.login-btn.staff {
  background: var(--accent-gold);
}

.login-btn.staff:hover {
  background: #b8962e;
}

.login-btn:hover {
  transform: translateY(-4px);
  box-shadow: 0 20px 40px rgba(0, 51, 102, 0.12);
}

.login-btn.loading {
  opacity: 0.8;
  cursor: not-allowed;
}

.login-btn.loading:hover {
  transform: none;
  box-shadow: none;
}

.loading-spinner {
  width: 20px;
  height: 20px;
  border: 2px solid var(--surface);
  border-top-color: transparent;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

.login-footer {
  margin-top: 40px;
  color: var(--text-gray);
  font-size: 14px;
  text-align: center;
}

.back-to-selection {
  color: var(--primary-blue);
  font-weight: 500;
  transition: color 0.2s ease;
}

.back-to-selection:hover {
  color: var(--accent-gold);
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }

  100% {
    transform: rotate(360deg);
  }
}

@media (max-width: 900px) {
  .login-header h2 {
    font-size: 28px;
  }

  .form-input {
    padding: 16px 20px;
  }

  .login-btn {
    padding: 16px;
    font-size: 16px;
  }
}
</style>
