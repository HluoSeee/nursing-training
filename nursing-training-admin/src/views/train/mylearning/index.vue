<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getLearningDashboard, getFavoriteDetail, getUserSimple, type LearningDashboard, type FavoriteItem, type UserSimple } from '@/api/train'
import { useUserStore } from '@/stores/modules/user'

const userStore = useUserStore()
const isAdmin = userStore.userInfo?.roles?.includes('admin')
const router = useRouter()
const dashboard = ref<LearningDashboard | null>(null)
const favorites = ref<FavoriteItem[]>([])
const loading = ref(false)
const viewUserId = ref<number | undefined>()
const userList = ref<UserSimple[]>([])

const aggregate = computed(() => isAdmin && !viewUserId.value)

const typeMap: Record<string, string> = { article: '文章', video: '视频', ppt: 'PPT' }

async function fetchData() {
  loading.value = true
  try {
    const params: any = {}
    if (viewUserId.value) params.userId = viewUserId.value
    const dashRes = await getLearningDashboard(params)
    dashboard.value = dashRes.data
    if (!aggregate.value) {
      try { const favRes = await getFavoriteDetail(); favorites.value = favRes.data } catch {}
    } else {
      favorites.value = []
    }
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

async function loadUsers() {
  if (isAdmin) { try { const r = await getUserSimple(); userList.value = r.data } catch {} }
}

function goTo(item: any) {
  const m: Record<string, string> = { article: '/train/article', video: '/train/video', ppt: '/train/ppt' }
  router.push(m[item.type] || '/train/video')
}

function statusTag(status: number) {
  if (status === 2) return { text: '已学完', type: 'success' as const }
  if (status === 1) return { text: '学习中', type: 'warning' as const }
  return { text: '未开始', type: 'info' as const }
}

function fmtTime(s: number) {
  if (!s) return '0 分钟'
  const h = Math.floor(s / 3600), m = Math.floor((s % 3600) / 60)
  return h > 0 ? `${h}h ${m}m` : `${m} 分钟`
}

function aggProgress(items: any[]) {
  if (!items || !items.length) return 0
  const totalLearners = items.reduce((s: number, i: any) => s + (i.learnerCount || 0), 0)
  const totalCompleters = items.reduce((s: number, i: any) => s + (i.completedCount || 0), 0)
  return totalLearners > 0 ? Math.round(totalCompleters / totalLearners * 100) : 0
}

function sectionProgress(items: any[]) {
  if (!items || !items.length) return 0
  return Math.round(items.filter((i: any) => i.status === 2).length / items.length * 100)
}

onMounted(() => { loadUsers(); fetchData() })
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>{{ aggregate ? '系统学习概览' : '我的学习' }}</h3>
      <el-select v-if="isAdmin" v-model="viewUserId" placeholder="全部用户" clearable style="width:180px" @change="fetchData">
        <el-option v-for="u in userList" :key="u.id" :label="u.nickname || u.username" :value="u.id" />
      </el-select>
    </div>

    <!-- Stats -->
    <div v-if="dashboard" class="stats">
      <template v-if="aggregate">
        <div class="stat"><b>{{ dashboard.summary.total }}</b><span>内容总数</span></div>
        <div class="stat"><b>{{ dashboard.summary.completed }}</b><span>完成项次</span></div>
        <div class="stat"><b>{{ fmtTime(dashboard.summary.totalSeconds) }}</b><span>累计学习时长</span></div>
        <div class="stat"><b>{{ dashboard.summary.userCount || 0 }}</b><span>参与用户</span></div>
      </template>
      <template v-else>
        <div class="stat"><b>{{ dashboard.summary.completed }}/{{ dashboard.summary.total }}</b><span>已完成</span></div>
        <div class="stat"><b>{{ fmtTime(dashboard.summary.totalSeconds) }}</b><span>累计学习</span></div>
        <div class="stat"><b>{{ favorites.length }}</b><span>收藏内容</span></div>
        <div class="stat"><b>{{ dashboard.summary.total > 0 ? Math.round(dashboard.summary.completed / dashboard.summary.total * 100) : 0 }}%</b><span>完成率</span></div>
      </template>
    </div>

    <!-- Sections -->
    <div v-for="s in [
      { k: 'required', t: '必修内容' },
      { k: 'n0', t: 'N0级 - 新护士基础' },
      { k: 'n1', t: 'N1级 - 初级进阶' },
      { k: 'n2', t: 'N2级 - 中级提升' },
    ]" :key="s.k">
      <div v-if="dashboard && (dashboard as any)[s.k]?.length" class="section">
        <div class="section-hd"><h4>{{ s.t }}</h4><el-progress :percentage="aggregate ? aggProgress((dashboard as any)[s.k]) : sectionProgress((dashboard as any)[s.k])" :stroke-width="8" style="width:160px" /></div>
        <el-card shadow="never">
          <el-table :data="(dashboard as any)[s.k]" stripe>
            <el-table-column label="类型" width="70"><template #default="{ row }">{{ typeMap[row.type] || row.type }}</template></el-table-column>
            <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
            <!-- Aggregate: show learner counts -->
            <template v-if="aggregate">
              <el-table-column label="学习人数" width="90"><template #default="{ row }"><span style="color:#409eff;font-weight:600">{{ row.learnerCount || 0 }}</span></template></el-table-column>
              <el-table-column label="完成人数" width="90"><template #default="{ row }"><span style="color:#059669;font-weight:600">{{ row.completedCount || 0 }}</span></template></el-table-column>
            </template>
            <!-- Personal: show status + progress -->
            <template v-else>
              <el-table-column label="状态" width="90"><template #default="{ row }"><el-tag :type="statusTag(row.status).type" size="small">{{ statusTag(row.status).text }}</el-tag></template></el-table-column>
              <el-table-column label="进度" width="140"><template #default="{ row }"><el-progress :percentage="row.progress || 0" :stroke-width="6" :status="row.status === 2 ? 'success' : undefined" /></template></el-table-column>
            </template>
            <el-table-column label="操作" width="80"><template #default="{ row }"><el-button type="primary" link @click="goTo(row)">查看</el-button></template></el-table-column>
          </el-table>
        </el-card>
      </div>
    </div>

    <!-- Favorites (personal only) -->
    <div v-if="!aggregate && favorites.length" class="section">
      <div class="section-hd"><h4>我的收藏</h4><span style="font-size:12px;color:#909399">{{ favorites.length }} 条</span></div>
      <el-card shadow="never">
        <el-table :data="favorites" stripe>
          <el-table-column label="类型" width="70"><template #default="{ row }">{{ typeMap[row.type] || row.type }}</template></el-table-column>
          <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
          <el-table-column label="状态" width="90"><template #default="{ row }"><el-tag :type="statusTag(row.status).type" size="small">{{ statusTag(row.status).text }}</el-tag></template></el-table-column>
          <el-table-column label="进度" width="140"><template #default="{ row }"><el-progress :percentage="row.progress || 0" :stroke-width="6" /></template></el-table-column>
          <el-table-column label="操作" width="80"><template #default="{ row }"><el-button type="primary" link @click="goTo(row)">去学习</el-button></template></el-table-column>
        </el-table>
      </el-card>
    </div>

    <el-empty v-if="!loading && !dashboard" description="暂无数据" />
  </div>
</template>


<style scoped>
.page { max-width: 1200px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { font-size: 20px; font-weight: 600; margin: 0; }
.stats { display: flex; gap: 16px; margin-bottom: 24px; }
.stat { flex: 1; background: #fff; border-radius: 8px; padding: 20px; text-align: center; box-shadow: 0 1px 3px rgba(0,0,0,.08); }
.stat b { display: block; font-size: 28px; font-weight: 700; color: #409eff; }
.stat span { font-size: 12px; color: #909399; margin-top: 4px; display: block; }
.section { margin-bottom: 24px; }
.section-hd { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.section-hd h4 { margin: 0; font-size: 16px; font-weight: 600; }
</style>
