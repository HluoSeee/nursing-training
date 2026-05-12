<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, View, Top, Star } from '@element-plus/icons-vue'
import { getArticlePage, createArticle, updateArticle, deleteArticle, publishArticle, getArticleTags, saveArticleTags, type TrainArticle } from '@/api/train'
import { getCategoryTree, getAllTags, getLearningStatus, startLearning, completeLearning, toggleFavorite, getFavoriteStatus, type TrainCategory, type TrainTag, type TrainLearningRecord } from '@/api/train'
import { useUserStore } from '@/stores/modules/user'

const userStore = useUserStore()
const canAdd = computed(() => userStore.permissions.includes('train:article:add'))
const canEdit = computed(() => userStore.permissions.includes('train:article:edit'))
const canDelete = computed(() => userStore.permissions.includes('train:article:delete'))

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
  try {
    const res = await toggleFavorite(1, id)
    favMap.value[id] = res.data.favorited
    ElMessage.success(res.data.favorited ? '已收藏' : '已取消收藏')
  } catch { ElMessage.error('操作失败') }
}

function handleLearn(article: TrainArticle) {
  startLearning(1, article.id).then(res => {
    learningMap.value[article.id] = res.data
    startPolling(1, article)
  }).catch(() => {})
  article.viewCount = (article.viewCount || 0) + 1
  if (article.contentUrl) window.open(article.contentUrl, '_blank')
}

async function handleComplete(row: TrainArticle) {
  try {
    await completeLearning(1, row.id)
    stopPolling(1, row)
    learningMap.value[row.id] = { status: 2, progress: 100 } as any
    ElMessage.success('已标记为完成')
  } catch { ElMessage.error('操作失败') }
}

async function fetchLearningStatus() {
  for (const row of tableData.value) {
    try {
      const res = await getLearningStatus(1, row.id)
      learningMap.value[row.id] = res.data
      if (res.data && res.data.status === 1 && (res.data.progress == null || res.data.progress < 100)) startPolling(1, row)
    } catch { learningMap.value[row.id] = null }
  }
}

function getLearnBtn(row: TrainArticle) {
  const rec = learningMap.value[row.id]
  if (rec && (rec.progress >= 100 || rec.status === 2)) {
    return [{ text: '已学完', type: 'info', disabled: true, action: null }]
  }
  return [
    { text: '学习', type: 'primary', action: () => handleLearn(row) },
    { text: '标记完成', type: 'success', action: () => handleComplete(row) }
  ]
}

const loading = ref(false)
const tableData = ref<TrainArticle[]>([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, keyword: '', categoryId: undefined as number | undefined, status: undefined as number | undefined, tagId: undefined as number | undefined })
const displayData = computed(() => {
  if (!query.tagId) return tableData.value
  return tableData.value.filter(row => (articleTagsMap.value[row.id] || []).includes(query.tagId!))
})
const categories = ref<TrainCategory[]>([])
const allTags = ref<TrainTag[]>([])
const selectedTags = ref<number[]>([])
const articleTagsMap = ref<Record<number, number[]>>({})

function getTagNames(tagIds: number[]) {
  return tagIds.map(id => allTags.value.find(t => t.id === id)?.tagName || '').filter(Boolean).join(', ')
}

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const form = reactive({ id: 0, categoryId: 0, title: '', summary: '', coverImage: '', content: '', contentUrl: '', source: '', author: '' })
const detailVisible = ref(false)
const detailArticle = ref<TrainArticle | null>(null)

async function fetch() {
  loading.value = true
  try {
    const [res, catRes, tagRes] = await Promise.all([getArticlePage(query), getCategoryTree(), getAllTags()])
    tableData.value = res.data.records
    total.value = res.data.total
    categories.value = catRes.data
    allTags.value = tagRes.data
    for (const row of tableData.value) {
      try { const r = await getArticleTags(row.id); articleTagsMap.value[row.id] = r.data } catch { articleTagsMap.value[row.id] = [] }
      try { const f = await getFavoriteStatus(1, row.id); favMap.value[row.id] = f.data.favorited } catch { favMap.value[row.id] = false }
    }
    fetchLearningStatus()
  } finally { loading.value = false }
}

async function openDialog(row?: TrainArticle) {
  isEdit.value = !!row
  if (row) {
    Object.assign(form, row)
    try { const r = await getArticleTags(row.id); selectedTags.value = r.data } catch { selectedTags.value = [] }
  } else {
    Object.assign(form, { id: 0, categoryId: 0, title: '', summary: '', coverImage: '', content: '', source: '', author: '' })
    selectedTags.value = []
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) {
    await updateArticle(form.id, form)
    await saveArticleTags(form.id, selectedTags.value)
    ElMessage.success('修改成功')
  } else {
    const res = await createArticle(form)
    // For new articles, we need the id - simplest: refresh and let user edit tags
    ElMessage.success('新增成功，请编辑以添加标签')
  }
  dialogVisible.value = false
  fetch()
}

async function handlePublish(row: TrainArticle) {
  await publishArticle(row.id)
  ElMessage.success('发布成功')
  fetch()
}

async function handleDelete(row: TrainArticle) {
  await import('element-plus').then(m => m.ElMessageBox.confirm('确认删除该文章？', '提示', { type: 'warning' }))
  await deleteArticle(row.id)
  ElMessage.success('删除成功')
  fetch()
}

function flattenCats(cats: TrainCategory[], prefix = ''): { id: number; name: string }[] {
  return cats.flatMap(c => [
    { id: c.id, name: prefix + c.name },
    ...flattenCats(c.children || [], prefix + '— ')
  ])
}

onMounted(fetch)
onUnmounted(() => statusPollers.forEach(t => clearInterval(t)))
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>文章管理</h3>
      <el-button v-if="canAdd" type="primary" :icon="Plus" @click="openDialog()">新增文章</el-button>
    </div>
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="搜索标题/摘要" :prefix-icon="Search" clearable style="width: 240px" @keyup.enter="fetch" />
      <el-tree-select
        v-model="query.categoryId"
        :data="categories"
        :props="{ label: 'name', children: 'children', value: 'id' }"
        placeholder="分类"
        clearable
        check-strictly
        style="width: 180px"
        @change="fetch"
      />
      <el-select v-if="canAdd || canEdit" v-model="query.status" placeholder="状态" clearable style="width: 120px" @change="fetch">
        <el-option :value="undefined" label="全部" />
        <el-option :value="0" label="草稿" />
        <el-option :value="1" label="已发布" />
      </el-select>
      <el-select v-model="query.tagId" placeholder="标签筛选" clearable style="width: 150px" @change="fetch">
        <el-option v-for="t in allTags" :key="t.id" :label="t.tagName" :value="t.id" />
      </el-select>
      <el-button :icon="Refresh" @click="fetch">刷新</el-button>
    </div>
    <el-card shadow="never">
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
            <span style="font-size:12px;color:#64748b">{{ getTagNames(articleTagsMap[row.id] || []) || '-' }}</span>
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
        <el-table-column v-if="canAdd || canEdit" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '已发布' : '草稿' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <template v-for="btn in getLearnBtn(row)" :key="btn.text">
              <el-button
                v-if="btn.action"
                :type="btn.type as any"
                link
                :icon="Star"
                @click="btn.action()"
              >{{ btn.text }}</el-button>
              <el-tag v-else type="info" size="small" style="cursor:default">{{ btn.text }}</el-tag>
            </template>
            <el-button
              type="warning" link
              :icon="Star"
              :style="{ color: favMap[row.id] ? '#f59e0b' : '' }"
              @click="handleFav(row.id)"
            >{{ favMap[row.id] ? '已收藏' : '收藏' }}</el-button>
            <el-button v-if="canEdit" type="primary" link :icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-button v-if="canEdit && row.status === 0" type="success" link @click="handlePublish(row)">发布</el-button>
            <el-popconfirm v-if="canDelete" title="确认删除？" @confirm="handleDelete(row)">
              <template #reference>
                <el-button type="danger" link :icon="Delete">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination v-model:current-page="query.current" :total="total" layout="total, prev, pager, next" @change="fetch" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑文章' : '新增文章'" width="700px" destroy-on-close>
      <el-form ref="formRef" :model="form" label-width="80px">
        <el-form-item label="标题" required>
          <el-input v-model="form.title" placeholder="文章标题" />
        </el-form-item>
        <el-form-item label="分类">
          <el-tree-select v-model="form.categoryId" :data="categories" :props="{ label: 'name', children: 'children', value: 'id' }" check-strictly style="width: 100%" />
        </el-form-item>
        <el-form-item label="摘要">
          <el-input v-model="form.summary" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="封面图">
          <el-input v-model="form.coverImage" placeholder="图片URL" />
        </el-form-item>
        <el-form-item label="作者">
          <el-input v-model="form.author" style="width: 200px" />
        </el-form-item>
        <el-form-item label="来源">
          <el-input v-model="form.source" style="width: 200px" />
        </el-form-item>
        <el-form-item label="外部链接">
          <el-input v-model="form.contentUrl" placeholder="https://... 学习跳转地址" />
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="selectedTags" multiple placeholder="选择标签" style="width:100%">
            <el-option v-for="t in allTags" :key="t.id" :label="t.tagName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="正文">
          <el-input v-model="form.content" type="textarea" :rows="12" placeholder="富文本内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="文章详情" width="800px">
      <template v-if="detailArticle">
        <h2 style="margin-bottom:8px">{{ detailArticle.title }}</h2>
        <div style="color:var(--color-text-tertiary);margin-bottom:16px;font-size:13px">
          分类：{{ flattenCats(categories).find(c => c.id === detailArticle.categoryId)?.name || '-' }}
          &nbsp;|&nbsp; 作者：{{ detailArticle.author || '-' }}
          &nbsp;|&nbsp; 来源：{{ detailArticle.source || '-' }}
          &nbsp;|&nbsp; 浏览：{{ detailArticle.viewCount }}
        </div>
        <div v-if="detailArticle.summary" style="background:var(--color-bg-alt);padding:12px;border-radius:8px;margin-bottom:16px;color:var(--color-text-secondary)">
          {{ detailArticle.summary }}
        </div>
        <div class="article-content" v-html="detailArticle.content" />
      </template>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page { max-width: var(--content-max-width); }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: var(--space-4); }
.page-header h3 { font-size: var(--font-size-xl); font-weight: var(--font-weight-semibold); }
.search-bar { display: flex; flex-wrap: wrap; gap: var(--space-3); margin-bottom: var(--space-4); }
.pagination { margin-top: var(--space-4); display: flex; justify-content: flex-end; }
</style>
