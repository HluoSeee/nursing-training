import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useUserStore } from '../stores/modules/user'
import type { RouterVO } from '../api/types'

const modules = import.meta.glob('../views/**/*.vue')

function buildRoutes(routers: RouterVO[], parentPath = '/'): RouteRecordRaw[] {
  const result: RouteRecordRaw[] = []
  for (const r of routers) {
    if (r.meta?.hidden) continue
    let relativePath = r.path
    if (relativePath.startsWith('/')) {
      relativePath = parentPath === '/' ? relativePath.slice(1) : relativePath.slice(parentPath.length + 1)
    }
    const children = r.children?.length ? buildRoutes(r.children, r.path) : []
    const component = r.component ? modules[`../views/${r.component}.vue`] : undefined
    result.push({
      path: relativePath,
      name: r.name,
      redirect: r.redirect || (!component && children.length ? children[0].path : undefined),
      meta: { title: r.meta?.title, icon: r.meta?.icon },
      component,
      children,
    })
  }
  return result
}

const staticRoutes: RouteRecordRaw[] = [
  { path: '/login', name: 'Login', component: () => import('../views/Landing.vue'), meta: { title: '登录' } },
  {
    path: '/', name: 'Layout', component: () => import('../components/layout/AppLayout.vue'), redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/dashboard/index.vue'), meta: { title: '工作台', icon: 'Odometer' } },
    ],
  },
  { path: '/:pathMatch(.*)*', name: '404', component: () => import('../views/404.vue') },
]

const router = createRouter({ history: createWebHistory(), routes: staticRoutes })

const whiteList = ['/login']
let routesLoading = false

router.beforeEach(async (to, _from, next) => {
  const userStore = useUserStore()

  if (userStore.token) {
    if (to.path === '/login') { next('/dashboard'); return }

    if (!userStore.routesLoaded && !routesLoading) {
      routesLoading = true
      try {
        await userStore.fetchUserInfo()
        const routers = await userStore.loadRoutes()
        if (routers) {
          for (const route of buildRoutes(routers)) {
            router.addRoute('Layout', route)
          }
        }
        userStore.routesLoaded = true
        routesLoading = false
        next({ path: to.path, replace: true })
      } catch {
        routesLoading = false
        userStore.resetState()
        next('/login')
      }
      return
    }
    next()
  } else {
    if (whiteList.includes(to.path)) next()
    else next('/login')
  }
})

export default router
