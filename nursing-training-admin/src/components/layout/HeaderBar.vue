<script setup lang="ts">
import { useAppStore } from '@/stores/modules/app'
import { useUserStore } from '@/stores/modules/user'
import { useRouter } from 'vue-router'

const appStore = useAppStore()
const userStore = useUserStore()
const router = useRouter()

function goProfile() {
  router.push('/sys/profile')
}

async function handleLogout() {
  await userStore.logout()
  router.push('/login')
}
</script>

<template>
  <header class="header-bar">
    <div class="header-left">
      <button class="collapse-btn" @click="appStore.toggleSidebar()">
        <el-icon :size="18">
          <Fold v-if="!appStore.sidebarCollapsed" />
          <Expand v-else />
        </el-icon>
      </button>
      <el-breadcrumb separator="/">
        <el-breadcrumb-item
          v-for="(item, idx) in appStore.breadcrumbs"
          :key="idx"
          :to="item.path ? { path: item.path } : undefined"
        >
          {{ item.title }}
        </el-breadcrumb-item>
      </el-breadcrumb>
    </div>
    <div class="header-right">
      <span class="greeting">你好，{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
      <el-dropdown trigger="click">
        <div class="avatar-box">
          <el-avatar :size="32" :src="userStore.userInfo?.avatar" />
          <el-icon class="arrow" :size="12"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="goProfile">
              <el-icon><User /></el-icon>个人信息
            </el-dropdown-item>
            <el-dropdown-item divided @click="handleLogout">
              <el-icon><SwitchButton /></el-icon>退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<style scoped>
.header-bar {
  height: var(--header-height);
  background: var(--color-surface);
  border-bottom: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 var(--space-6);
  transition: background var(--transition-slow);
  position: sticky;
  top: 0;
  z-index: 9;
}
.header-left {
  display: flex;
  align-items: center;
  gap: var(--space-4);
}
.collapse-btn {
  width: 32px;
  height: 32px;
  border-radius: var(--radius-md);
  border: none;
  background: transparent;
  color: var(--color-text-secondary);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--transition-fast);
}
.collapse-btn:hover {
  background: var(--color-bg-alt);
  color: var(--color-text-primary);
}
.header-right {
  display: flex;
  align-items: center;
  gap: var(--space-4);
}
.greeting {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}
.avatar-box {
  display: flex;
  align-items: center;
  gap: var(--space-1);
  cursor: pointer;
  padding: 2px;
  border-radius: var(--radius-full);
  transition: background var(--transition-fast);
}
.avatar-box:hover {
  background: var(--color-bg-alt);
}
.arrow {
  color: var(--color-text-tertiary);
}
</style>
