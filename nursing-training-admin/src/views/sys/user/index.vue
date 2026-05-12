<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/modules/user'
import { Search, Refresh, Plus, Edit, Delete, Key, Switch } from '@element-plus/icons-vue'
import { getUserPage, createUser, updateUser, deleteUser, updateUserStatus, resetPassword, getAllRoles, type SysUser } from '@/api/sys'

const userStore = useUserStore()
const canAdd = computed(() => userStore.permissions.includes('sys:user:add'))
const canEdit = computed(() => userStore.permissions.includes('sys:user:edit'))
const canDelete = computed(() => userStore.permissions.includes('sys:user:delete'))

const loading = ref(false)
const tableData = ref<SysUser[]>([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, keyword: '', status: undefined as number | undefined })

const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const formRef = ref()
const form = reactive({ id: 0, username: '', password: '', nickname: '', email: '', phone: '', status: 1, roleIds: [] as number[] })
const roles = ref<{ id: number; roleName: string }[]>([])

async function fetchData() {
  loading.value = true
  try {
    const res = await getUserPage(query)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

async function openDialog(row?: SysUser) {
  const allRoles = await getAllRoles()
  roles.value = allRoles.data
  if (row) {
    dialogTitle.value = '编辑用户'
    Object.assign(form, { ...row, password: '', roleIds: [] })
    try {
      const detail = await import('@/api/sys').then(m => m.getUserDetail(row.id))
      form.roleIds = detail.data.roleIds
    } catch {}
  } else {
    dialogTitle.value = '新增用户'
    Object.assign(form, { id: 0, username: '', password: '', nickname: '', email: '', phone: '', status: 1, roleIds: [] })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (form.id) {
    await updateUser(form.id, form)
    ElMessage.success('修改成功')
  } else {
    await createUser(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  fetchData()
}

async function handleDelete(row: SysUser) {
  await ElMessageBox.confirm('确认删除该用户？', '提示', { type: 'warning' })
  await deleteUser(row.id)
  ElMessage.success('删除成功')
  fetchData()
}

async function handleStatus(row: SysUser) {
  const newStatus = row.status === 1 ? 0 : 1
  await updateUserStatus(row.id, newStatus)
  ElMessage.success('状态已更新')
  fetchData()
}

async function handleResetPwd(row: SysUser) {
  await ElMessageBox.confirm(`确认重置用户 ${row.username} 的密码为 123456？`, '提示', { type: 'warning' })
  await resetPassword(row.id)
  ElMessage.success('密码已重置')
}

onMounted(fetchData)
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h3>用户管理</h3>
      <el-button v-if="canAdd" type="primary" :icon="Plus" @click="openDialog()">新增用户</el-button>
    </div>
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="搜索用户名/昵称/手机号" :prefix-icon="Search" clearable style="width: 280px" @clear="fetchData" @keyup.enter="fetchData" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px" @change="fetchData">
        <el-option :value="1" label="启用" />
        <el-option :value="0" label="禁用" />
      </el-select>
      <el-button :icon="Refresh" @click="fetchData">刷新</el-button>
    </div>
    <el-card shadow="never">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button v-if="canEdit" type="primary" link :icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-button v-if="canEdit" type="warning" link :icon="Switch" @click="handleStatus(row)">{{ row.status === 1 ? '禁用' : '启用' }}</el-button>
            <el-button v-if="canEdit" type="info" link :icon="Key" @click="handleResetPwd(row)">重置密码</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" label-width="80px">
        <el-form-item label="用户名" prop="username" :rules="[{ required: true, message: '请输入用户名' }]">
          <el-input v-model="form.username" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="密码" prop="password" :rules="form.id ? [] : [{ required: true, message: '请输入密码' }]">
          <el-input v-model="form.password" :placeholder="form.id ? '留空则不修改' : ''" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.roleIds" multiple placeholder="选择角色" style="width: 100%">
            <el-option v-for="r in roles" :key="r.id" :label="r.roleName" :value="r.id" />
          </el-select>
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
