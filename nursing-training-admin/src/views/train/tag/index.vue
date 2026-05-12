<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import { getTagPage, createTag, updateTag, deleteTag, getTagStats, type TrainTag, type TagStat } from '@/api/train'
import { useUserStore } from '@/stores/modules/user'

const userStore = useUserStore()
const canAdd = computed(() => userStore.permissions.includes('train:tag:add'))
const canEdit = computed(() => userStore.permissions.includes('train:tag:edit'))
const canDelete = computed(() => userStore.permissions.includes('train:tag:delete'))

const loading = ref(false)
const tableData = ref<TrainTag[]>([])
const statsMap = ref<Record<number, TagStat>>({})
const total = ref(0)
const query = reactive({ current: 1, size: 10, keyword: '' })
const dialogVisible = ref(false)
const form = reactive({ id: 0, tagName: '', color: '#2563EB' })

async function fetch() {
  loading.value = true
  try {
    const [res, statsRes] = await Promise.all([getTagPage(query), getTagStats()])
    tableData.value = res.data.records
    total.value = res.data.total
    statsMap.value = {}
    for (const s of statsRes.data) { statsMap.value[s.id] = s }
  } finally { loading.value = false }
}

function openDialog(row?: TrainTag) {
  Object.assign(form, row ? { ...row } : { id: 0, tagName: '', color: '#2563EB' })
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!form.tagName) { ElMessage.warning('请输入标签名'); return }
  if (form.id) { await updateTag(form.id, form); ElMessage.success('修改成功') }
  else { await createTag(form); ElMessage.success('新增成功') }
  dialogVisible.value = false
  fetch()
}

async function handleDelete(row: TrainTag) {
  await import('element-plus').then(m => m.ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' }))
  await deleteTag(row.id)
  ElMessage.success('删除成功')
  fetch()
}

onMounted(fetch)
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>标签管理</h3>
      <el-button v-if="canAdd" type="primary" :icon="Plus" @click="openDialog()">新增标签</el-button>
    </div>
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="搜索标签名" :prefix-icon="Search" clearable style="width: 240px" @keyup.enter="fetch" />
      <el-button :icon="Refresh" @click="fetch">刷新</el-button>
    </div>
    <el-card shadow="never">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="tagName" label="标签名" min-width="120" />
        <el-table-column label="学习进度" width="180">
          <template #default="{ row }">
            <template v-if="statsMap[row.id] && statsMap[row.id].total > 0">
              <el-progress :percentage="Math.round(statsMap[row.id].completed / statsMap[row.id].total * 100)" :stroke-width="8" style="width:120px" />
              <span style="font-size:11px;color:var(--color-text-tertiary);margin-left:6px">{{ statsMap[row.id].completed }}/{{ statsMap[row.id].total }}</span>
            </template>
            <span v-else style="font-size:12px;color:var(--color-text-tertiary)">-</span>
          </template>
        </el-table-column>
        <el-table-column label="颜色" width="120">
          <template #default="{ row }">
            <div style="display:flex;align-items:center;gap:8px">
              <span :style="{ width:'20px',height:'20px',borderRadius:'4px',background:row.color,display:'inline-block' }" />
              {{ row.color }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button v-if="canEdit" type="primary" link :icon="Edit" @click="openDialog(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" title="标签信息" width="420px" destroy-on-close>
      <el-form :model="form" label-width="80px">
        <el-form-item label="标签名" required>
          <el-input v-model="form.tagName" />
        </el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="form.color" />
          <span style="margin-left:8px;font-size:12px;color:var(--color-text-secondary)">{{ form.color }}</span>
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
.search-bar { display: flex; gap: var(--space-3); margin-bottom: var(--space-4); }
.pagination { margin-top: var(--space-4); display: flex; justify-content: flex-end; }
</style>
