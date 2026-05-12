<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/modules/user'

const userStore = useUserStore()
const canAdd = computed(() => userStore.permissions.includes('sys:menu:add'))
const canEdit = computed(() => userStore.permissions.includes('sys:menu:edit'))
const canDelete = computed(() => userStore.permissions.includes('sys:menu:delete'))
import { getMenuTree, createMenu, updateMenu, deleteMenu, type SysMenu } from '@/api/sys'

const treeData = ref<SysMenu[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增菜单')
const formRef = ref()
const form = reactive<Record<string, unknown>>({ id: 0, parentId: 0, menuName: '', menuType: 2, path: '', component: '', icon: '', permission: '', sortOrder: 0, visible: 1, status: 1 })

async function fetchTree() {
  const res = await getMenuTree()
  treeData.value = res.data
}

function openDialog(row?: SysMenu, parentId = 0) {
  if (row) {
    dialogTitle.value = '编辑菜单'
    Object.assign(form, { ...row })
  } else {
    dialogTitle.value = '新增菜单'
    Object.assign(form, { id: 0, parentId, menuName: '', menuType: 2, path: '', component: '', icon: '', permission: '', sortOrder: 0, visible: 1, status: 1 })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (form.id) {
    await updateMenu(form.id as number, form)
    ElMessage.success('修改成功')
  } else {
    await createMenu(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  fetchTree()
}

async function handleDelete(row: SysMenu) {
  await import('element-plus').then(m => m.ElMessageBox.confirm('确认删除该菜单？', '提示', { type: 'warning' }))
  try {
    await deleteMenu(row.id)
    ElMessage.success('删除成功')
    fetchTree()
  } catch {
    ElMessage.warning('存在子菜单，无法删除')
  }
}

onMounted(fetchTree)
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>菜单管理</h3>
      <el-button v-if="canAdd" type="primary" :icon="Plus" @click="openDialog()">新增菜单</el-button>
    </div>
    <el-card shadow="never">
      <el-table :data="treeData" row-key="id" default-expand-all stripe>
        <el-table-column prop="menuName" label="名称" min-width="200" />
        <el-table-column prop="icon" label="图标" width="80" />
        <el-table-column label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.menuType === 1 ? '' : row.menuType === 2 ? 'success' : 'info'" size="small">{{ row.menuType === 1 ? '目录' : row.menuType === 2 ? '菜单' : '按钮' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由" />
        <el-table-column prop="component" label="组件" />
        <el-table-column prop="permission" label="权限标识" />
        <el-table-column prop="sortOrder" label="排序" width="70" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button v-if="canAdd && row.menuType !== 3" type="primary" link :icon="Plus" @click="openDialog(undefined, row.id)">添加子项</el-button>
            <el-button v-if="canEdit" type="success" link :icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm v-if="canDelete" title="确认删除？" @confirm="handleDelete(row)">
              <template #reference>
                <el-button type="danger" link :icon="Delete">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" label-width="80px">
        <el-form-item label="类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio :value="1">目录</el-radio>
            <el-radio :value="2">菜单</el-radio>
            <el-radio :value="3">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="名称" prop="menuName" :rules="[{ required: true }]">
          <el-input v-model="form.menuName" />
        </el-form-item>
        <el-form-item v-if="(form.menuType as number) !== 3" label="图标">
          <el-input v-model="form.icon" placeholder="Element Plus 图标名" />
        </el-form-item>
        <el-form-item v-if="(form.menuType as number) !== 3" label="路由路径">
          <el-input v-model="form.path" />
        </el-form-item>
        <el-form-item v-if="(form.menuType as number) === 2" label="组件路径">
          <el-input v-model="form.component" placeholder="sys/user/index" />
        </el-form-item>
        <el-form-item v-if="(form.menuType as number) === 3" label="权限标识" prop="permission" :rules="[{ required: true }]">
          <el-input v-model="form.permission" placeholder="sys:user:add" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" />
        </el-form-item>
        <el-form-item label="可见">
          <el-switch v-model="form.visible" :active-value="1" :inactive-value="0" />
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
