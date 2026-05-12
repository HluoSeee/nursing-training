<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAppStore } from '@/stores/modules/app'
import { useThemeStore } from '@/stores/modules/theme'
import { useUserStore } from '@/stores/modules/user'

const router = useRouter()
const route = useRoute()
const appStore = useAppStore()
const theme = useThemeStore()
const userStore = useUserStore()

const menuRoutes = computed(() => userStore.menuItems)

const activeMenu = computed(() => route.path)

function handleSelect(index: string) {
  router.push(index)
}
</script>

<template>
  <aside class="sidebar">
    <div class="logo-area">
      <div class="logo-icon">
        <el-icon :size="24"><Plus /></el-icon>
      </div>
      <span v-show="!appStore.sidebarCollapsed" class="logo-text">护理培训</span>
    </div>
    <el-menu
      :default-active="activeMenu"
      :collapse="appStore.sidebarCollapsed"
      :collapse-transition="false"
      background-color="transparent"
      text-color="var(--color-text-secondary)"
      active-text-color="var(--color-primary)"
      @select="handleSelect"
    >
      <template v-for="item in menuRoutes" :key="item.index">
        <el-sub-menu v-if="item.children?.length" :index="item.index">
          <template #title>
            <el-icon v-if="item.icon"><component :is="item.icon" /></el-icon>
            <span>{{ item.title }}</span>
          </template>
          <el-menu-item v-for="child in item.children" :key="child.index" :index="child.index">
            <span>{{ child.title }}</span>
          </el-menu-item>
        </el-sub-menu>
        <el-menu-item v-else :index="item.index">
          <el-icon v-if="item.icon"><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </template>
    </el-menu>
    <div class="sidebar-footer">
      <el-tooltip :content="theme.isDark ? '切换浅色模式' : '切换深色模式'" placement="right">
        <button class="theme-toggle-btn" @click="theme.toggle()">
          <el-icon :size="18"><Sunny v-if="theme.isDark" /><Moon v-else /></el-icon>
        </button>
      </el-tooltip>
    </div>
  </aside>
</template>

<style scoped>
.sidebar {
  width: var(--sidebar-width);
  background: var(--color-surface);
  border-right: 1px solid var(--color-border);
  display: flex;
  flex-direction: column;
  transition: width var(--transition-base), background var(--transition-slow);
  flex-shrink: 0;
  z-index: 10;
}
.collapsed .sidebar {
  width: var(--sidebar-collapsed-width);
}
.logo-area {
  height: var(--header-height);
  display: flex;
  align-items: center;
  padding: 0 var(--space-4);
  gap: var(--space-3);
  border-bottom: 1px solid var(--color-divider);
}
.logo-icon {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, var(--color-primary), var(--color-secondary));
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}
.logo-text {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-bold);
  color: var(--color-text-primary);
  white-space: nowrap;
  overflow: hidden;
}
.el-menu {
  flex: 1;
  padding-top: var(--space-3);
  overflow-y: auto;
  overflow-x: hidden;
}
.sidebar-footer {
  padding: var(--space-3);
  border-top: 1px solid var(--color-divider);
  display: flex;
  justify-content: center;
}
.theme-toggle-btn {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-md);
  border: 1px solid var(--color-border);
  background: var(--color-surface);
  color: var(--color-text-secondary);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--transition-fast);
}
.theme-toggle-btn:hover {
  border-color: var(--color-primary);
  color: var(--color-primary);
  background: var(--color-primary-bg);
}
</style>
