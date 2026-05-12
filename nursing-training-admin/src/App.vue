<script setup lang="ts">
import { useThemeStore } from './stores/modules/theme'
const theme = useThemeStore()
</script>

<template>
  <div :class="{ dark: theme.isDark }">
    <router-view />
  </div>
</template>

<style>
#app {
  min-height: 100vh;
  background: var(--color-bg);
  color: var(--color-text-primary);
  transition: background var(--transition-slow), color var(--transition-slow);
}
</style>
