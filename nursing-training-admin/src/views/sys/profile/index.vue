<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getProfile, updateProfile, changePassword, uploadAvatar, type UserProfile } from '@/api/train'

const profile = ref<UserProfile | null>(null)
const loading = ref(false)
const saving = ref(false)
const pwdSaving = ref(false)
const uploading = ref(false)

const form = reactive({ nickname: '', email: '', phone: '', level: '', department: '' })
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const levelOptions = ['N0级', 'N1级', 'N2级', 'N3级', 'N4级']
const deptOptions = ['内科', '外科', '妇产科', '儿科', '急诊科', 'ICU', '手术室', '门诊', '其他']

function isValidEmail(v: string) { return !v || /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v) }
function isValidPhone(v: string) { return !v || /^1[3-9]\d{9}$/.test(v) }

async function fetch() {
  loading.value = true
  try {
    const res = await getProfile()
    profile.value = res.data
    form.nickname = res.data.nickname || ''
    form.email = res.data.email || ''
    form.phone = res.data.phone || ''
    form.level = res.data.level || ''
    form.department = res.data.department || ''
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

async function saveProfile() {
  if (form.email && !isValidEmail(form.email)) { ElMessage.warning('邮箱格式不正确'); return }
  if (form.phone && !isValidPhone(form.phone)) { ElMessage.warning('手机号格式不正确'); return }
  saving.value = true
  try {
    await updateProfile({ ...form })
    if (profile.value) {
      profile.value.nickname = form.nickname
      profile.value.level = form.level
      profile.value.department = form.department
    }
    ElMessage.success('保存成功')
  } catch { ElMessage.error('保存失败') }
  finally { saving.value = false }
}

async function handleAvatarUpload(e: Event) {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (!file) return
  if (file.size > 2 * 1024 * 1024) { ElMessage.warning('头像不能超过2MB'); return }
  uploading.value = true
  try {
    const res = await uploadAvatar(file)
    if (profile.value) profile.value.avatar = res.data
    ElMessage.success('头像上传成功')
  } catch { ElMessage.error('上传失败') }
  finally { uploading.value = false }
}

async function savePassword() {
  if (!pwdForm.oldPassword) { ElMessage.warning('请输入旧密码'); return }
  if (pwdForm.newPassword.length < 6) { ElMessage.warning('新密码至少6位'); return }
  if (pwdForm.newPassword !== pwdForm.confirmPassword) { ElMessage.warning('两次密码不一致'); return }
  pwdSaving.value = true
  try {
    await changePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码修改成功')
    pwdForm.oldPassword = ''; pwdForm.newPassword = ''; pwdForm.confirmPassword = ''
  } catch { ElMessage.error('密码修改失败') }
  finally { pwdSaving.value = false }
}

onMounted(fetch)
</script>

<template>
  <div style="max-width:640px">
    <div style="margin-bottom:16px"><h3 style="font-size:20px;font-weight:600;margin:0">个人信息</h3></div>

    <!-- 头像区 -->
    <el-card shadow="never" style="margin-bottom:16px">
      <div style="display:flex;align-items:center;gap:24px">
        <div style="position:relative;cursor:pointer" @click="($refs.avatarInput as any).click()" v-loading="uploading">
          <el-avatar :size="72" :src="profile?.avatar">
            <el-icon :size="36"><Plus /></el-icon>
          </el-avatar>
          <div style="position:absolute;bottom:0;right:0;width:24px;height:24px;background:#409eff;border-radius:50%;display:flex;align-items:center;justify-content:center;border:2px solid #fff">
            <span style="color:#fff;font-size:14px;line-height:1">+</span>
          </div>
        </div>
        <div>
          <div style="font-size:16px;font-weight:600">{{ profile?.nickname || profile?.username }}</div>
          <div style="font-size:12px;color:#909399;margin-top:4px">点击头像上传，支持 JPG/PNG，不超过 2MB</div>
        </div>
        <input ref="avatarInput" type="file" accept="image/*" style="display:none" @change="handleAvatarUpload" />
      </div>
    </el-card>

    <!-- 基本信息 -->
    <el-card shadow="never" v-loading="loading">
      <template #header><span style="font-weight:600">基本信息</span></template>
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名"><el-input :model-value="profile?.username" disabled /></el-form-item>
        <el-form-item label="角色"><el-input :model-value="(profile?.roles||[]).join(', ')" disabled /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickname" placeholder="请输入昵称" /></el-form-item>
        <el-form-item label="能级">
          <el-select v-model="form.level" placeholder="选择能级" clearable style="width:100%">
            <el-option v-for="l in levelOptions" :key="l" :label="l" :value="l" />
          </el-select>
        </el-form-item>
        <el-form-item label="科室">
          <el-select v-model="form.department" placeholder="选择科室" clearable style="width:100%">
            <el-option v-for="d in deptOptions" :key="d" :label="d" :value="d" />
          </el-select>
        </el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" placeholder="请输入邮箱" /></el-form-item>
        <el-form-item label="电话"><el-input v-model="form.phone" placeholder="请输入手机号" /></el-form-item>
        <el-form-item><el-button type="primary" :loading="saving" @click="saveProfile">保存修改</el-button></el-form-item>
      </el-form>
    </el-card>

    <!-- 修改密码 -->
    <el-card shadow="never" style="margin-top:16px">
      <template #header><span style="font-weight:600">修改密码</span></template>
      <el-form :model="pwdForm" label-width="80px">
        <el-form-item label="旧密码"><el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="输入当前密码" /></el-form-item>
        <el-form-item label="新密码"><el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="至少6位" /></el-form-item>
        <el-form-item label="确认密码"><el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="再次输入" /></el-form-item>
        <el-form-item><el-button type="warning" :loading="pwdSaving" @click="savePassword">修改密码</el-button></el-form-item>
      </el-form>
    </el-card>

    <!-- 账户信息 -->
    <el-card shadow="never" style="margin-top:16px" v-if="profile">
      <template #header><span style="font-weight:600">账户信息</span></template>
      <div style="display:flex;flex-direction:column;gap:12px">
        <div style="display:flex;gap:16px"><span style="color:#909399;min-width:80px">用户ID</span><span>{{ profile.id }}</span></div>
        <div style="display:flex;gap:16px"><span style="color:#909399;min-width:80px">注册时间</span><span>{{ profile.createTime }}</span></div>
      </div>
    </el-card>
  </div>
</template>
