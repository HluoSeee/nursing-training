<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, View, Top, Star } from '@element-plus/icons-vue'
import { getVideoPage, createVideo, updateVideo, deleteVideo, publishVideo, getVideoTags, saveVideoTags, toggleFavorite, getFavoriteStatus, startLearning, completeLearning, getLearningStatus, type TrainVideo, type TrainLearningRecord } from '@/api/train'
import { getAllTags, getCategoryTree, type TrainTag, type TrainCategory } from '@/api/train'
import { useUserStore } from '@/stores/modules/user'

const userStore = useUserStore()
const canAdd = computed(() => userStore.permissions.includes('train:video:add'))
const canEdit = computed(() => userStore.permissions.includes('train:video:edit'))
const canDelete = computed(() => userStore.permissions.includes('train:video:delete'))

const learningMap = ref<Record<number, TrainLearningRecord | null>>({})
const favMap = ref<Record<number, boolean>>({})

const statusPollers = new Map<string, ReturnType<typeof setInterval>>()

function startPolling(contentType: number, row: { id: number }) {
  const key = `${contentType}_${row.id}`
  if (statusPollers.has(key)) return
  const interval = setInterval(async () => {
    try {
      const res = await getLearningStatus(contentType, row.id)
      learningMap.value[row.id] = res.data
      if (!res.data || res.data.status === 2 || (res.data.progress != null && res.data.progress >= 100)) {
        stopPolling(contentType, row)
      }
    } catch { /* ignore */ }
  }, 30000)
  statusPollers.set(key, interval)
}

function stopPolling(contentType: number, row: { id: number }) {
  const key = `${contentType}_${row.id}`
  const timer = statusPollers.get(key)
  if (timer) { clearInterval(timer); statusPollers.delete(key) }
}

async function handleFav(id: number) {
  try { const r = await toggleFavorite(2, id); favMap.value[id] = r.data.favorited } catch {}
}
function handleLearn(row: TrainVideo) {
  startLearning(2, row.id).then(res => {
    learningMap.value[row.id] = res.data
    startPolling(2, row)
  }).catch(() => {})
  row.viewCount = (row.viewCount || 0) + 1
  if (row.videoUrl) window.open(row.videoUrl, '_blank')
  else ElMessage.info('开始学习：' + row.title)
}
async function handleComplete(row: TrainVideo) {
  try {
    await completeLearning(2, row.id)
    stopPolling(2, row)
    learningMap.value[row.id] = { status: 2, progress: 100 } as any
    ElMessage.success('已标记为完成')
  } catch { ElMessage.error('操作失败') }
}
function getLearnBtn(row: TrainVideo) {
  const rec = learningMap.value[row.id]
  if (rec && (rec.progress >= 100 || rec.status === 2)) {
    return [{ text: '已学完', type: 'info', disabled: true, action: null }]
  }
  return [
    { text: '学习', type: 'primary', action: () => handleLearn(row) },
    { text: '标记完成', type: 'success', action: () => handleComplete(row) }
  ]
}

function flattenCats(cats: TrainCategory[], prefix = ''): { id: number; name: string }[] {
  return cats.flatMap(c => [{ id: c.id, name: prefix + c.name }, ...flattenCats(c.children || [], prefix + '— ')])
}

const tableData = ref<TrainVideo[]>([])
const allTags = ref<TrainTag[]>([])
const categories = ref<TrainCategory[]>([])
const selectedTags = ref<number[]>([])
const videoTagsMap = ref<Record<number, number[]>>({})

function getTagNames(tagIds: number[]) {
  return tagIds.map(id => allTags.value.find(t => t.id === id)?.tagName || '').filter(Boolean).join(', ')
}
const total = ref(0)
const pageInfo = reactive({ current: 1, size: 10 })
const loading = ref(false)
const keyword = ref('')
const queryCategoryId = ref<number | undefined>()
const queryTagId = ref<number | undefined>()
const displayData = computed(() => {
  if (!queryTagId.value) return tableData.value
  return tableData.value.filter(row => (videoTagsMap.value[row.id] || []).includes(queryTagId.value!))
})
const queryStatus = ref<number | undefined>()
const dialogVisible = ref(false)
const dialogTitle = ref('新增视频')
const form = reactive<Record<string, unknown>>({ id: 0, categoryId: 1, title: '', summary: '', videoUrl: '', duration: 0, status: 0 })

async function fetchData() {
  loading.value = true
  try {
    const [res, tagRes, catRes] = await Promise.all([getVideoPage({ current: pageInfo.current, size: pageInfo.size, keyword: keyword.value, categoryId: queryCategoryId.value, status: queryStatus.value }), getAllTags(), getCategoryTree()])
    tableData.value = res.data.records
    total.value = res.data.total
    allTags.value = tagRes.data
    categories.value = catRes.data
    for (const row of tableData.value) {
      try { const r = await getVideoTags(row.id); videoTagsMap.value[row.id] = r.data } catch { videoTagsMap.value[row.id] = [] }
      try { const f = await getFavoriteStatus(2, row.id); favMap.value[row.id] = f.data.favorited } catch { favMap.value[row.id] = false }
      try { const l = await getLearningStatus(2, row.id); learningMap.value[row.id] = l.data; if (l.data && l.data.status === 1 && (l.data.progress == null || l.data.progress < 100)) startPolling(2, row) } catch { learningMap.value[row.id] = null }
    }
  } finally { loading.value = false }
}

async function openDialog(row?: TrainVideo) {
  if (row) {
    dialogTitle.value = '编辑视频'
    Object.assign(form, { id: row.id, categoryId: row.categoryId, title: row.title, summary: row.summary, videoUrl: row.videoUrl, duration: row.duration, status: row.status })
    try { const r = await getVideoTags(row.id); selectedTags.value = r.data } catch { selectedTags.value = [] }
  } else {
    dialogTitle.value = '新增视频'
    Object.assign(form, { id: 0, categoryId: 1, title: '', summary: '', videoUrl: '', duration: 0, status: 0 })
    selectedTags.value = []
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (form.id) {
    await updateVideo(form.id as number, form)
    await saveVideoTags(form.id as number, selectedTags.value)
    ElMessage.success('修改成功')
  } else {
    await createVideo(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  fetchData()
}

async function handleDelete(row: TrainVideo) {
  await deleteVideo(row.id)
  ElMessage.success('删除成功')
  fetchData()
}

async function handlePublish(row: TrainVideo) {
  await publishVideo(row.id)
  ElMessage.success('发布成功')
  fetchData()
}

onMounted(fetchData)
onUnmounted(() => statusPollers.forEach(t => clearInterval(t)))
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>视频管理</h3>
      <el-button v-if="canAdd" type="primary" :icon="Plus" @click="openDialog()">新增视频</el-button>
    </div>
    <el-card shadow="never">
      <div class="search-bar">
        <el-input v-model="keyword" placeholder="搜索标题" :prefix-icon="Search" clearable style="width:240px" @keyup.enter="fetchData" />
        <el-tree-select v-model="queryCategoryId" :data="categories" :props="{ label: 'name', children: 'children', value: 'id' }" placeholder="分类" clearable check-strictly style="width:180px" @change="fetchData" />
        <el-select v-model="queryTagId" placeholder="标签筛选" clearable style="width:150px" @change="fetchData">
        <el-option v-for="t in allTags" :key="t.id" :label="t.tagName" :value="t.id" />
      </el-select>
      <el-select v-if="canAdd || canEdit" v-model="queryStatus" placeholder="状态" clearable style="width:120px" @change="fetchData">
          <el-option :value="undefined" label="全部" />
          <el-option :value="0" label="草稿" />
          <el-option :value="1" label="已发布" />
        </el-select>
        <el-button :icon="Refresh" @click="fetchData">刷新</el-button>
      </div>
      <el-table :data="displayData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="分类" width="110">
          <template #default="{ row }">
            <el-tag size="small">{{ flattenCats(categories).find(c => c.id === row.categoryId)?.name || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="160" show-overflow-tooltip />
        <el-table-column label="标签" min-width="120">
          <template #default="{ row }">
            <span style="font-size:12px;color:#64748b">{{ getTagNames(videoTagsMap[row.id] || []) || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="进度" width="90">
          <template #default="{ row }">
            <el-progress :percentage="learningMap[row.id]?.progress || 0" :stroke-width="6" />
          </template>
        </el-table-column>
        <el-table-column label="浏览" width="70">
          <template #default="{ row }"><span style="color:var(--color-text-tertiary);font-size:12px">{{ row.viewCount || 0 }}</span></template>
        </el-table-column>
        <el-table-column prop="duration" label="时长(秒)" width="80" />
        <el-table-column v-if="canAdd || canEdit" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '已发布' : '草稿' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <template v-for="btn in getLearnBtn(row)" :key="btn.text">
              <el-button v-if="btn.action" :type="btn.type as any" link :icon="Star" @click="btn.action()">{{ btn.text }}</el-button>
              <el-tag v-else type="info" size="small" style="cursor:default">{{ btn.text }}</el-tag>
            </template>
            <el-button type="warning" link :icon="Star" :style="{ color: favMap[row.id] ? '#f59e0b' : '' }" @click="handleFav(row.id)">{{ favMap[row.id] ? '已收藏' : '收藏' }}</el-button>
            <el-button v-if="canEdit && row.status !== 1" type="warning" link :icon="Top" @click="handlePublish(row)">发布</el-button>
            <el-button v-if="canEdit" type="success" link :icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm v-if="canDelete" title="确认删除？" @confirm="handleDelete(row)">
              <template #reference>
                <el-button type="danger" link :icon="Delete">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="pageInfo.current"
        :total="total"
        layout="total, prev, pager, next"
        @change="fetchData"
        style="margin-top:16px;justify-content:flex-end"
      />
    </el-card>
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" destroy-on-close>
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="摘要"><el-input v-model="form.summary" type="textarea" /></el-form-item>
        <el-form-item label="外部链接"><el-input v-model="form.videoUrl" placeholder="https://... 学习跳转地址" /></el-form-item>
        <el-form-item label="时长(秒)"><el-input-number v-model="form.duration" :min="0" /></el-form-item>
        <el-form-item label="标签">
          <el-select v-model="selectedTags" multiple placeholder="选择标签" style="width:100%">
            <el-option v-for="t in allTags" :key="t.id" :label="t.tagName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">草稿</el-radio>
            <el-radio :value="1">发布</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page { max-width: var(--content-max-width); }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: var(--space-4); }
.page-header h3 { font-size: var(--font-size-xl); font-weight: var(--font-weight-semibold); }
.search-bar { display: flex; flex-wrap: wrap; gap: var(--space-3); margin-bottom: var(--space-4); }
</style>
