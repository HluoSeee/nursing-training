<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { User, Document, VideoCamera, Present, TrendCharts } from '@element-plus/icons-vue'
import { getDashboardStats, getDashboardTrend, type TrendItem } from '@/api/train'

const stats = ref([
  { label: '用户总数', value: 0, icon: User, color: '#2563EB' },
  { label: '培训文章', value: 0, icon: Document, color: '#059669' },
  { label: '视频课程', value: 0, icon: VideoCamera, color: '#D97706' },
  { label: 'PPT课件', value: 0, icon: Present, color: '#0891B2' },
])

const trendData = ref<TrendItem[]>([])
const trendDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
const chartLabels = computed(() => trendData.value.map(d => {
  const day = new Date(d.date).getDay()
  return trendDays[day]
}))
const chartBars = computed(() => {
  const max = Math.max(...trendData.value.map(d => d.count), 1)
  return trendData.value.map(d => Math.round(d.count / max * 100))
})

onMounted(async () => {
  try {
    const res = await getDashboardStats()
    const d = res.data
    stats.value[0].value = d.userCount || 0
    stats.value[1].value = d.articleCount || 0
    stats.value[2].value = d.videoCount || 0
    stats.value[3].value = d.pptCount || 0
    const trendRes = await getDashboardTrend()
    trendData.value = trendRes.data
  } catch {}
})
</script>

<template>
  <div class="dashboard">
    <div class="page-header">
      <h2>工作台</h2>
      <span class="subtitle">欢迎回到智慧护理培训系统</span>
    </div>

    <div class="stats-grid">
      <div v-for="s in stats" :key="s.label" class="stat-card">
        <div class="stat-icon" :style="{ background: s.color + '18', color: s.color }">
          <el-icon :size="22"><component :is="s.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-label">{{ s.label }}</span>
          <span class="stat-value">{{ s.value }}</span>
        </div>
      </div>
    </div>

    <div class="content-grid">
      <div class="card chart-card">
        <div class="card-title">
          <el-icon :size="18"><TrendCharts /></el-icon>
          <span>学习趋势</span>
        </div>
        <div class="chart-placeholder">
          <div class="chart-bars">
            <div v-for="(v, i) in chartBars" :key="i" class="bar" :style="{ height: v + '%' }">
              <span class="bar-val" v-if="trendData[i]?.count">{{ trendData[i].count }}</span>
            </div>
          </div>
          <div class="chart-labels">
            <span v-for="(d, i) in chartLabels" :key="i">{{ d }}</span>
          </div>
        </div>
      </div>
      <div class="card activity-card">
        <div class="card-title">
          <el-icon :size="18"><Clock /></el-icon>
          <span>快捷入口</span>
        </div>
        <div class="quick-links">
          <router-link to="/train/article" class="quick-link">
            <el-icon><Document /></el-icon> 文章管理
          </router-link>
          <router-link to="/train/video" class="quick-link">
            <el-icon><VideoCamera /></el-icon> 视频管理
          </router-link>
          <router-link to="/train/ppt" class="quick-link">
            <el-icon><Present /></el-icon> PPT管理
          </router-link>
          <router-link to="/train/learning" class="quick-link">
            <el-icon><TrendCharts /></el-icon> 学习记录
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.dashboard { max-width: var(--content-max-width); margin: 0 auto; }
.page-header { margin-bottom: var(--space-6); }
.page-header h2 { font-size: var(--font-size-3xl); font-weight: var(--font-weight-bold); color: var(--color-text-primary); }
.subtitle { font-size: var(--font-size-sm); color: var(--color-text-tertiary); }
.stats-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: var(--space-4); margin-bottom: var(--space-6); }
.stat-card { background: var(--color-surface); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: var(--space-5); display: flex; align-items: center; gap: var(--space-4); transition: all var(--transition-base); }
.stat-card:hover { box-shadow: var(--shadow-md); transform: translateY(-2px); }
.stat-icon { width: 48px; height: 48px; border-radius: var(--radius-lg); display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.stat-info { flex: 1; display: flex; flex-direction: column; }
.stat-label { font-size: var(--font-size-sm); color: var(--color-text-tertiary); }
.stat-value { font-size: var(--font-size-3xl); font-weight: var(--font-weight-bold); color: var(--color-text-primary); }
.content-grid { display: grid; grid-template-columns: 2fr 1fr; gap: var(--space-4); }
.card { background: var(--color-surface); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: var(--space-5); }
.card-title { display: flex; align-items: center; gap: var(--space-2); font-size: var(--font-size-lg); font-weight: var(--font-weight-semibold); color: var(--color-text-primary); margin-bottom: var(--space-5); }
.chart-bars { display: flex; align-items: flex-end; gap: var(--space-3); height: 160px; padding: 0 var(--space-2); }
.bar { flex: 1; background: linear-gradient(to top, var(--color-primary), var(--color-secondary)); border-radius: var(--radius-sm) var(--radius-sm) 0 0; opacity: 0.7; transition: opacity var(--transition-fast); }
.bar { position: relative; }
.bar:hover { opacity: 1; }
.bar-val { position: absolute; top: -18px; left: 50%; transform: translateX(-50%); font-size: 11px; color: var(--color-text-secondary); }
.chart-labels { display: flex; gap: var(--space-3); margin-top: var(--space-2); padding: 0 var(--space-2); }
.chart-labels span { flex: 1; text-align: center; font-size: var(--font-size-xs); color: var(--color-text-tertiary); }
.quick-links { display: flex; flex-direction: column; gap: var(--space-3); }
.quick-link { display: flex; align-items: center; gap: var(--space-2); padding: var(--space-3); border-radius: var(--radius-md); color: var(--color-text-secondary); text-decoration: none; transition: all var(--transition-fast); border: 1px solid var(--color-divider); }
.quick-link:hover { color: var(--color-primary); border-color: var(--color-primary); background: var(--color-primary-bg); }
</style>
