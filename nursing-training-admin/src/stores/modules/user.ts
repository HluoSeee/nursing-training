import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, logout as logoutApi, getUserInfo, getRouters } from '@/api/auth'
import type { UserInfo, LoginParams, RouterVO } from '@/api/types'

export interface MenuItem {
  index: string
  title: string
  icon: string
  children?: MenuItem[]
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(null)
  const permissions = ref<string[]>([])
  const roles = ref<string[]>([])
  const routesLoaded = ref(false)
  const menuItems = ref<MenuItem[]>([])
  const rawRouters = ref<RouterVO[]>([])

  function buildMenuFromRouters(routers: RouterVO[], parentPath = '/'): MenuItem[] {
    const items: MenuItem[] = []
    for (const r of routers) {
      if (r.meta?.hidden) continue
      const fullPath = r.path
      const subMenu = r.children?.length ? buildMenuFromRouters(r.children, fullPath) : undefined
      items.push({
        index: fullPath,
        title: r.meta?.title || r.name,
        icon: r.meta?.icon || '',
        children: subMenu?.length ? subMenu : undefined,
      })
    }
    return items
  }

  async function login(params: LoginParams) {
    const res = await loginApi(params)
    token.value = res.data.token
    userInfo.value = res.data.userInfo
    permissions.value = res.data.userInfo.permissions
    roles.value = res.data.userInfo.roles
    localStorage.setItem('token', res.data.token)
    return res
  }

  async function fetchUserInfo() {
    const res = await getUserInfo()
    userInfo.value = res.data
    permissions.value = res.data.permissions
    roles.value = res.data.roles
  }

  async function fetchRouters() {
    const res = await getRouters()
    return res.data
  }

  function setMenuFromRouters(routers: RouterVO[]) {
    rawRouters.value = routers
    const dynamic = buildMenuFromRouters(routers)
    menuItems.value = [
      { index: '/dashboard', title: '工作台', icon: 'Odometer' },
      ...dynamic,
    ]
  }

  async function loadRoutes() {
    if (routesLoaded.value) return rawRouters.value
    const routers = await fetchRouters()
    setMenuFromRouters(routers)
    routesLoaded.value = true
    return routers
  }

  async function logout() {
    await logoutApi()
    resetState()
  }

  function resetState() {
    token.value = ''
    userInfo.value = null
    permissions.value = []
    roles.value = []
    routesLoaded.value = false
    menuItems.value = []
    localStorage.removeItem('token')
  }

  return { token, userInfo, permissions, roles, routesLoaded, menuItems, login, fetchUserInfo, fetchRouters, loadRoutes, setMenuFromRouters, logout, resetState }
})
