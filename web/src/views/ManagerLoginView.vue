<script setup lang="ts">
import RoleLoginPage from '../components/common/RoleLoginPage.vue'
import type { RoleLoginConfig } from '../types/auth'

const managerLoginConfig: RoleLoginConfig = {
  role: 'admin',
  pageHighlight: '管理系统',
  pageDescription: '安全验证身份信息，\n进入专属工作台开始高效工作。',
  heading: '管理员登录',
  subtitle: '请输入您的账号信息完成验证',
  usernamePlaceholder: '请输入账号/手机号',
  rememberLabel: '记住密码',
  submitText: '登录系统',
  successText: '验证成功，管理员身份已确认。',
}
</script>

<template>
  <RoleLoginPage :config="managerLoginConfig" />
</template>
