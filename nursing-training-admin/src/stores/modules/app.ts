import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref(false)
  const breadcrumbs = ref<{ title: string; path?: string }[]>([])
  const pageLoading = ref(false)

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function setBreadcrumbs(list: { title: string; path?: string }[]) {
    breadcrumbs.value = list
  }

  return { sidebarCollapsed, breadcrumbs, pageLoading, toggleSidebar, setBreadcrumbs }
})
