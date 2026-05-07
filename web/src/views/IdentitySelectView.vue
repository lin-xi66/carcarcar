<script setup lang="ts">
import { useRouter } from 'vue-router'
import AuthSplitLayout from '../components/common/AuthSplitLayout.vue'
import RoleEntryCard from '../components/common/RoleEntryCard.vue'
import type { RoleEntry, RoleVariant } from '../types/auth'

const router = useRouter()

const roleEntries: RoleEntry[] = [
  {
    id: 'admin',
    title: '管理员入口',
    description: '拥有系统最高权限，管理财务与人员',
  },
  {
    id: 'staff',
    title: '员工工作台',
    description: '处理车辆预订、调度与客户服务',
  },
]

const handleSelect = (role: RoleVariant) => {
  router.push(role === 'admin' ? '/manager-login' : '/employee-login')
}
</script>

<template>
  <AuthSplitLayout
    title="CAR RENTAL"
    highlight="管理系统"
    description="连接每一段旅程，管理每一次服务。请选择您的身份进入工作台。"
  >
    <div class="welcome-header">
      <h2>身份验证</h2>
      <p>请确认您的角色权限</p>
    </div>

    <div class="role-selection">
      <RoleEntryCard
        v-for="role in roleEntries"
        :key="role.id"
        :title="role.title"
        :description="role.description"
        :variant="role.id"
        @select="handleSelect(role.id)"
      />
    </div>
  </AuthSplitLayout>
</template>

<style scoped>
.welcome-header {
  margin-bottom: 60px;
}

.welcome-header h2 {
  margin: 0 0 10px;
  color: var(--text-dark);
  font-size: 36px;
  font-weight: 700;
}

.welcome-header p {
  margin: 0;
  color: var(--text-gray);
  font-size: 18px;
}

.role-selection {
  display: flex;
  flex-direction: column;
  gap: 30px;
}
</style>
