<script setup lang="ts">
import RoleLoginPage from '../components/common/RoleLoginPage.vue'
import type { RoleLoginConfig } from '../types/auth'

const employeeLoginConfig: RoleLoginConfig = {
  role: 'staff',
  pageHighlight: '员工工作台',
  pageDescription: '门店业务快速处理\n交车、还车、验车一站式操作',
  heading: '员工登录',
  subtitle: '请输入工号或手机号登录系统',
  usernamePlaceholder: '请输入工号/手机号',
  rememberLabel: '记住账号',
  submitText: '登录工作台',
  successText: '验证成功，员工身份已确认。',
}
</script>

<template>
  <RoleLoginPage :config="employeeLoginConfig" />
</template>
