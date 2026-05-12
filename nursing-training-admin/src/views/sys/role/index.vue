<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/modules/user'

const userStore = useUserStore()
const canAdd = computed(() => userStore.permissions.includes('sys:role:add'))
const canEdit = computed(() => userStore.permissions.includes('sys:role:edit'))
const canDelete = computed(() => userStore.permissions.includes('sys:role:delete'))
import { getRolePage, createRole, updateRole, deleteRole, getMenuTree, getRoleMenus, assignRoleMenus, type SysRole } from '@/api/sys'
import type { SysMenu } from '@/api/sys'

const loading = ref(false)
const tableData = ref<SysRole[]>([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, keyword: '' })

const dialogVisible = ref(false)
const dialogTitle = ref('新增角色')
const formRef = ref()
const form = reactive({ id: 0, roleName: '', roleCode: '', description: '', sortOrder: 0, status: 1 })

const menuVisible = ref(false)
const menuRoleId = ref(0)
const menuTree = ref<SysMenu[]>([])
const checkedMenuIds = ref<number[]>([])

async function fetchData() {
  loading.value = true
  try {
    const res = await getRolePage(query)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

function openDialog(row?: SysRole) {
  if (row) {
    dialogTitle.value = '编辑角色'
    Object.assign(form, row)
  } else {
    dialogTitle.value = '新增角色'
    Object.assign(form, { id: 0, roleName: '', roleCode: '', description: '', sortOrder: 0, status: 1 })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (form.id) {
    await updateRole(form.id, form)
    ElMessage.success('修改成功')
  } else {
    await createRole(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  fetchData()
}

async function handleDelete(row: SysRole) {
  await import('element-plus').then(m => m.ElMessageBox.confirm('确认删除该角色？', '提示', { type: 'warning' }))
  await deleteRole(row.id)
  ElMessage.success('删除成功')
  fetchData()
}

async function openMenuAssign(row: SysRole) {
  menuRoleId.value = row.id
  const [treeRes, menusRes] = await Promise.all([getMenuTree(), getRoleMenus(row.id)])
  menuTree.value = treeRes.data
  checkedMenuIds.value = menusRes.data
  menuVisible.value = true
}

async function handleMenuSave() {
  await assignRoleMenus(menuRoleId.value, checkedMenuIds.value)
  ElMessage.success('权限分配成功')
  menuVisible.value = false
}

onMounted(fetchData)
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>角色管理</h3>
      <el-button v-if="canAdd" type="primary" :icon="Plus" @click="openDialog()">新增角色</el-button>
    </div>
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="搜索角色名/编码" :prefix-icon="Search" clearable style="width: 240px" @keyup.enter="fetchData" />
      <el-button :icon="Refresh" @click="fetchData">刷新</el-button>
    </div>
    <el-card shadow="never">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="roleName" label="角色名称" />
        <el-table-column prop="roleCode" label="角色编码" />
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button v-if="canEdit" type="primary" link :icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-button v-if="canEdit" type="warning" link :icon="Lock" @click="openMenuAssign(row)">分配权限</el-button>
            <el-popconfirm v-if="canDelete" title="确认删除？" @confirm="handleDelete(row)">
              <template #reference>
                <el-button type="danger" link :icon="Delete">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination v-model:current-page="query.current" :total="total" layout="total, prev, pager, next" @change="fetchData" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="480px" destroy-on-close>
      <el-form ref="formRef" :model="form" label-width="80px">
        <el-form-item label="名称" prop="roleName" :rules="[{ required: true }]">
          <el-input v-model="form.roleName" />
        </el-form-item>
        <el-form-item label="编码" prop="roleCode" :rules="[{ required: true }]">
          <el-input v-model="form.roleCode" :disabled="!!form.id" />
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

    <el-dialog v-model="menuVisible" title="分配权限" width="480px" destroy-on-close>
      <el-tree :data="menuTree" show-checkbox node-key="id" :props="{ label: 'menuName', children: 'children' }" :default-checked-keys="checkedMenuIds" @check="(_, info) => checkedMenuIds = info.checkedKeys" />
      <template #footer>
        <el-button @click="menuVisible = false">取消</el-button>
        <el-button type="primary" @click="handleMenuSave">保存</el-button>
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
