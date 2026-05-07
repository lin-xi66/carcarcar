<script setup lang="ts">
import { RouterLink } from 'vue-router'

const props = withDefaults(
  defineProps<{
    title: string
    highlight: string
    description: string
    backgroundImage?: string
  }>(),
  {
    backgroundImage:
      'https://images.unsplash.com/photo-1492144534655-ae79c964c9d7?auto=format&fit=crop&w=1600&q=80',
  },
)
</script>

<template>
  <main class="auth-page">
    <section class="auth-layout">
      <RouterLink
        to="/"
        class="back-home"
      >
        返回首页
      </RouterLink>

      <div
        class="auth-visual"
        :style="{ backgroundImage: `url(${props.backgroundImage})` }"
      >
        <div class="visual-overlay"></div>
        <div class="visual-content">
          <h1 class="brand-title">
            {{ props.title }}<br>
            <span>{{ props.highlight }}</span>
          </h1>
          <p class="brand-desc">
            {{ props.description }}
          </p>
        </div>
      </div>

      <div class="auth-panel">
        <slot />
      </div>
    </section>
  </main>
</template>

<style scoped>
.auth-page {
  min-height: 100vh;
  background: #f0f2f5;
}

.auth-layout {
  position: relative;
  display: flex;
  min-height: 100vh;
  background: var(--surface);
}

.back-home {
  position: absolute;
  top: 28px;
  right: 32px;
  z-index: 2;
  padding: 10px 18px;
  border: 1px solid rgba(0, 51, 102, 0.14);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.82);
  box-shadow: 0 10px 24px rgba(0, 51, 102, 0.08);
  color: var(--primary-blue);
  font-size: 14px;
  font-weight: 600;
  backdrop-filter: blur(8px);
  transition:
    transform 0.25s ease,
    box-shadow 0.25s ease,
    border-color 0.25s ease,
    background 0.25s ease;
}

.back-home:hover {
  border-color: rgba(0, 51, 102, 0.28);
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 14px 30px rgba(0, 51, 102, 0.12);
  transform: translateY(-1px);
}

.auth-visual {
  position: relative;
  display: flex;
  flex: 1.1;
  align-items: center;
  padding: 60px;
  background-position: center;
  background-size: cover;
  background-repeat: no-repeat;
}

.visual-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(0, 51, 102, 0.95) 0%, rgba(0, 51, 102, 0.7) 100%);
}

.visual-content {
  position: relative;
  z-index: 1;
  max-width: 500px;
  color: var(--surface);
}

.brand-title {
  margin: 0 0 20px;
  font-size: 48px;
  font-weight: 800;
  line-height: 1.2;
  letter-spacing: -1px;
}

.brand-title span {
  color: var(--accent-gold);
}

.brand-desc {
  margin: 0;
  font-size: 18px;
  line-height: 1.8;
  opacity: 0.92;
  white-space: pre-line;
}

.auth-panel {
  display: flex;
  flex: 1;
  flex-direction: column;
  justify-content: center;
  padding: 80px 60px;
  background-image: radial-gradient(#e0e0e0 1px, transparent 1px);
  background-size: 20px 20px;
}

@media (max-width: 900px) {
  .back-home {
    top: 20px;
    right: 20px;
  }

  .auth-layout {
    flex-direction: column;
  }

  .auth-visual {
    min-height: 300px;
    padding: 40px;
  }

  .brand-title {
    font-size: 36px;
  }

  .auth-panel {
    padding: 40px;
  }
}
</style>
