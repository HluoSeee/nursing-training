<script setup lang="ts">
import Sidebar from './Sidebar.vue'
import HeaderBar from './HeaderBar.vue'
import { useAppStore } from '@/stores/modules/app'
import { useRoute } from 'vue-router'
import { computed, watch } from 'vue'

const appStore = useAppStore()
const route = useRoute()

const breadcrumbs = computed(() => {
  const matched = route.matched.filter((r) => r.meta?.title)
  return matched.map((r) => ({ title: r.meta.title as string, path: r.path }))
})

watch(
  () => route.path,
  () => {
    appStore.setBreadcrumbs(breadcrumbs.value)
  },
  { immediate: true }
)
</script>

<template>
  <div class="app-layout" :class="{ collapsed: appStore.sidebarCollapsed }">
    <Sidebar />
    <div class="main-area">
      <HeaderBar />
      <div class="page-container">
        <transition name="slide-fade" mode="out-in">
          <router-view />
        </transition>
      </div>
    </div>
  </div>
</template>

<style scoped>
.app-layout {
  display: flex;
  min-height: 100vh;
  background: var(--color-bg);
  transition: background var(--transition-slow);
}
.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}
.page-container {
  flex: 1;
  padding: var(--space-6);
  overflow-y: auto;
}
</style>
