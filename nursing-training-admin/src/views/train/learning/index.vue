<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getLearningPage, getUserSimple, type TrainLearningRecord, type UserSimple } from '@/api/train'
import { useUserStore } from '@/stores/modules/user'

const userStore = useUserStore()
const isAdmin = userStore.userInfo?.roles?.includes('admin')
const router = useRouter()
const tableData = ref<TrainLearningRecord[]>([])
const total = ref(0)
const pageInfo = reactive({ current: 1, size: 10 })
const loading = ref(false)
const filterUserId = ref<number | undefined>()
const userList = ref<UserSimple[]>([])

const contentTypeMap: Record<number, string> = { 1: '文章', 2: '视频', 3: 'PPT' }
const statusMap: Record<number, string> = { 0: '未开始', 1: '学习中', 2: '已完成' }
const linkMap: Record<number, string> = { 1: '/train/article', 2: '/train/video', 3: '/train/ppt' }

async function fetchData() {
  loading.value = true
  try {
    const params: any = { current: pageInfo.current, size: pageInfo.size }
    if (filterUserId.value) params.userId = filterUserId.value
    const res = await getLearningPage(params)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

async function loadUsers() {
  if (isAdmin) {
    try { const r = await getUserSimple(); userList.value = r.data } catch {}
  }
}

function goTo(row: TrainLearningRecord) {
  const path = linkMap[row.contentType]
  if (path) router.push(path)
}

onMounted(() => { loadUsers(); fetchData() })
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>学习记录</h3>
      <div style="display:flex;gap:8px">
        <el-select v-if="isAdmin" v-model="filterUserId" placeholder="全部用户" clearable style="width:180px" @change="fetchData">
          <el-option v-for="u in userList" :key="u.id" :label="u.nickname || u.username" :value="u.id" />
        </el-select>
        <el-button :icon="Refresh" @click="fetchData">刷新</el-button>
      </div>
    </div>
    <el-card shadow="never">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="userId" label="用户ID" width="80" />
        <el-table-column label="内容类型" width="90">
          <template #default="{ row }">{{ contentTypeMap[row.contentType] || '-' }}</template>
        </el-table-column>
        <el-table-column label="内容标题" min-width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="goTo(row)">{{ row.contentTitle || '内容' + row.contentId }}</el-button>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 2 ? 'success' : row.status === 1 ? 'warning' : 'info'" size="small">
              {{ statusMap[row.status] || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="进度" width="100">
          <template #default="{ row }">
            <el-progress :percentage="row.progress || 0" :stroke-width="8" />
          </template>
        </el-table-column>
        <el-table-column prop="watchedSeconds" label="学习时长(秒)" width="110" />
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="completeTime" label="完成时间" width="160" />
      </el-table>
      <el-pagination
        v-model:current-page="pageInfo.current"
        :total="total"
        layout="total, prev, pager, next"
        @change="fetchData"
        style="margin-top:16px;justify-content:flex-end"
      />
    </el-card>
  </div>
</template>

<style scoped>
.page { max-width: var(--content-max-width); }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: var(--space-4); }
.page-header h3 { font-size: var(--font-size-xl); font-weight: var(--font-weight-semibold); }
</style>
