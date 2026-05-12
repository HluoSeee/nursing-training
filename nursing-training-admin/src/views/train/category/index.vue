<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { getCategoryTree, createCategory, updateCategory, deleteCategory, getCategoryStats, type TrainCategory, type CategoryStat } from '@/api/train'
import { useUserStore } from '@/stores/modules/user'

const userStore = useUserStore()
const canAdd = computed(() => userStore.permissions.includes('train:category:add'))
const canEdit = computed(() => userStore.permissions.includes('train:category:edit'))
const canDelete = computed(() => userStore.permissions.includes('train:category:delete'))

const treeData = ref<TrainCategory[]>([])
const statsMap = ref<Record<number, CategoryStat>>({})
const dialogVisible = ref(false)
const form = reactive<Record<string, unknown>>({ parentId: 0, name: '', icon: '', description: '', sortOrder: 0, status: 1 })

async function fetch() {
  const [catRes, statsRes] = await Promise.all([getCategoryTree(), getCategoryStats()])
  treeData.value = catRes.data
  statsMap.value = {}
  for (const s of statsRes.data) { statsMap.value[s.id] = s }
}

function openDialog(parentId = 0, row?: TrainCategory) {
  if (row) {
    Object.assign(form, { ...row })
  } else {
    Object.assign(form, { id: 0, parentId, name: '', icon: '', description: '', sortOrder: 0, status: 1 })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (form.id) {
    await updateCategory(form.id as number, form)
    ElMessage.success('修改成功')
  } else {
    await createCategory(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  fetch()
}

async function handleDelete(row: TrainCategory) {
  await import('element-plus').then(m => m.ElMessageBox.confirm('确认删除该分类？', '提示', { type: 'warning' }))
  try {
    await deleteCategory(row.id)
    ElMessage.success('删除成功')
    fetch()
  } catch {
    ElMessage.warning('存在子分类，无法删除')
  }
}

onMounted(fetch)
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>分类管理</h3>
      <el-button v-if="canAdd" type="primary" :icon="Plus" @click="openDialog()">新增分类</el-button>
    </div>
    <el-card shadow="never">
      <el-table :data="treeData" row-key="id" default-expand-all stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="名称" min-width="200">
          <template #default="{ row }">
            <el-icon v-if="row.icon" style="margin-right:6px;vertical-align:middle"><component :is="row.icon" /></el-icon>
            <span>{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="160" />
        <el-table-column label="学习进度" width="180">
          <template #default="{ row }">
            <template v-if="statsMap[row.id] && statsMap[row.id].total > 0">
              <el-progress :percentage="statsMap[row.id].total > 0 ? Math.round(statsMap[row.id].completed / statsMap[row.id].total * 100) : 0" :stroke-width="8" style="width:120px" />
              <span style="font-size:11px;color:var(--color-text-tertiary);margin-left:6px">{{ statsMap[row.id].completed }}/{{ statsMap[row.id].total }}</span>
            </template>
            <span v-else style="font-size:12px;color:var(--color-text-tertiary)">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="70" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button v-if="canAdd" type="primary" link :icon="Plus" @click="openDialog(row.id)">添加子分类</el-button>
            <el-button v-if="canEdit" type="success" link :icon="Edit" @click="openDialog(0, row)">编辑</el-button>
            <el-popconfirm v-if="canDelete" title="确认删除？" @confirm="handleDelete(row)">
              <template #reference>
                <el-button type="danger" link :icon="Delete">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="分类信息" width="480px" destroy-on-close>
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="Element Plus 图标名" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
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
</style>
