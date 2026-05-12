<script setup lang="ts">
import { useRouter } from 'vue-router'
const router = useRouter()
</script>

<template>
  <div class="not-found">
    <h1>404</h1>
    <p>页面不存在</p>
    <el-button type="primary" @click="router.push('/dashboard')">返回工作台</el-button>
  </div>
</template>

<style scoped>
.not-found {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  gap: var(--space-4);
}
.not-found h1 {
  font-size: 72px;
  font-weight: var(--font-weight-bold);
  color: var(--color-primary);
}
.not-found p {
  font-size: var(--font-size-lg);
  color: var(--color-text-secondary);
}
</style>
