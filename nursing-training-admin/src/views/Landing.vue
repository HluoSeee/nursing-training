<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useUserStore } from '@/stores/modules/user'
import { ElMessage } from 'element-plus'
import http from '@/api/index'
import { User, Lock, Phone } from '@element-plus/icons-vue'

const userStore = useUserStore()
const loading = ref(false)
const regLoading = ref(false)
const formRef = ref()
const regFormRef = ref()
const tab = ref<'login' | 'register'>('login')

// ---- Captcha ----
function genCaptcha() {
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789'
  let s = ''
  for (let i = 0; i < 5; i++) s += chars[Math.floor(Math.random() * chars.length)]
  return s
}
const captchaCode = ref(genCaptcha())
function refreshCaptcha() { captchaCode.value = genCaptcha() }

// ---- Login ----
const loginForm = reactive({ username: '', password: '', captcha: '' })
const loginRules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function handleLogin() {
  if (loginForm.captcha.toUpperCase() !== captchaCode.value) {
    ElMessage.error('验证码错误'); refreshCaptcha(); return
  }
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.login({ username: loginForm.username, password: loginForm.password })
    ElMessage.success('登录成功')
    window.location.href = '/dashboard'
  } catch (e: any) {
    ElMessage.error(e?.message || '用户名或密码错误')
    refreshCaptcha()
  } finally { loading.value = false }
}

// ---- Register ----
const regForm = reactive({ username: '', nickname: '', email: '', phone: '', password: '', confirmPwd: '' })
const regRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
}

async function handleRegister() {
  const valid = await regFormRef.value?.validate().catch(() => false)
  if (!valid) return
  if (regForm.password !== regForm.confirmPwd) { ElMessage.error('两次密码不一致'); return }
  regLoading.value = true
  try {
    await http.post('/api/v1/auth/register', {
      username: regForm.username, password: regForm.password,
      nickname: regForm.nickname || regForm.username,
      email: regForm.email, phone: regForm.phone,
    })
    ElMessage.success('注册成功！请登录')
    regForm.username = ''; regForm.password = ''; regForm.confirmPwd = ''
    regForm.nickname = ''; regForm.email = ''; regForm.phone = ''
    tab.value = 'login'
  } catch (e: any) { ElMessage.error(e?.message || '注册失败') }
  finally { regLoading.value = false }
}

const features = [
  { icon: '📚', title: '在线学习', desc: '文章/视频/PPT 多形式培训' },
  { icon: '📊', title: '进度追踪', desc: '学习时长与完成度实时统计' },
  { icon: '📝', title: '技能考核', desc: '按能级 N0-N4 阶段评估' },
  { icon: '⭐', title: '收藏管理', desc: '收藏学习资源随时回顾' },
]
</script>

<template>
  <div class="login-page">
    <!-- Left Brand Panel -->
    <div class="brand-panel">
      <div class="brand-content">
        <div class="brand-logo">
          <span class="logo-icon">🩺</span>
        </div>
        <h1>智慧护理培训系统</h1>
        <p class="brand-desc">专业 · 系统 · 规范的护理人才培养平台</p>
        <div class="brand-features">
          <div v-for="f in features" :key="f.title" class="brand-feat">
            <span class="feat-icon">{{ f.icon }}</span>
            <div>
              <div class="feat-title">{{ f.title }}</div>
              <div class="feat-desc">{{ f.desc }}</div>
            </div>
          </div>
        </div>
      </div>
      <div class="brand-footer">© 2026 智慧护理培训系统</div>
    </div>

    <!-- Right Form Panel -->
    <div class="form-panel">
      <div class="form-wrapper">
        <!-- Tab Switch -->
        <div class="tab-switch">
          <button :class="{ active: tab === 'login' }" @click="tab = 'login'">系统登录</button>
          <button :class="{ active: tab === 'register' }" @click="tab = 'register'">护士注册</button>
        </div>

        <!-- Login Form -->
        <template v-if="tab === 'login'">
          <el-form ref="formRef" :model="loginForm" :rules="loginRules" size="large" @submit.prevent="handleLogin">
            <el-form-item prop="username">
              <el-input v-model="loginForm.username" placeholder="请输入账号" :prefix-icon="User" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" show-password />
            </el-form-item>
            <el-form-item>
              <div style="display:flex;gap:10px;width:100%">
                <el-input v-model="loginForm.captcha" placeholder="验证码" style="flex:1" />
                <div class="captcha-box" @click="refreshCaptcha" title="点击刷新">{{ captchaCode }}</div>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" native-type="submit" :loading="loading" style="width:100%;height:44px;font-size:15px">登录系统</el-button>
            </el-form-item>
          </el-form>
        </template>

        <!-- Register Form -->
        <template v-if="tab === 'register'">
          <el-form ref="regFormRef" :model="regForm" :rules="regRules" size="large" @submit.prevent="handleRegister">
            <el-form-item prop="username">
              <el-input v-model="regForm.username" placeholder="用户名" :prefix-icon="User" />
            </el-form-item>
            <el-form-item>
              <el-input v-model="regForm.nickname" placeholder="昵称（选填）" />
            </el-form-item>
            <el-form-item prop="email">
              <el-input v-model="regForm.email" placeholder="邮箱" />
            </el-form-item>
            <el-form-item prop="phone">
              <el-input v-model="regForm.phone" placeholder="手机号" :prefix-icon="Phone" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="regForm.password" type="password" placeholder="密码（至少6位）" :prefix-icon="Lock" show-password />
            </el-form-item>
            <el-form-item>
              <el-input v-model="regForm.confirmPwd" type="password" placeholder="确认密码" :prefix-icon="Lock" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" native-type="submit" :loading="regLoading" style="width:100%;height:44px;font-size:15px">立即注册</el-button>
            </el-form-item>
          </el-form>
          <div class="form-tip">注册后即可开始学习培训课程</div>
        </template>
      </div>
    </div>
  </div>
</template>

<style scoped>
* { box-sizing: border-box; }

.login-page {
  display: flex;
  min-height: 100vh;
  font-family: 'PingFang SC', 'Helvetica Neue', sans-serif;
}

/* ===== Left Brand Panel ===== */
.brand-panel {
  flex: 0 0 480px;
  background: linear-gradient(160deg, #1e3a5f 0%, #2563EB 40%, #3b82f6 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 60px 48px;
  position: relative;
  overflow: hidden;
}
.brand-panel::before {
  content: '';
  position: absolute;
  width: 400px; height: 400px;
  background: rgba(255,255,255,0.04);
  border-radius: 50%;
  top: -100px; right: -100px;
}
.brand-panel::after {
  content: '';
  position: absolute;
  width: 300px; height: 300px;
  background: rgba(255,255,255,0.03);
  border-radius: 50%;
  bottom: -80px; left: -80px;
}
.brand-content {
  position: relative;
  z-index: 1;
  text-align: center;
  max-width: 360px;
}
.brand-logo {
  margin-bottom: 24px;
}
.logo-icon {
  font-size: 56px;
  display: inline-block;
  background: rgba(255,255,255,0.15);
  width: 96px; height: 96px;
  line-height: 96px;
  border-radius: 24px;
}
.brand-content h1 {
  font-size: 28px; font-weight: 700;
  margin: 0 0 8px;
  letter-spacing: 0.02em;
}
.brand-desc {
  font-size: 14px;
  color: rgba(255,255,255,0.7);
  margin: 0 0 40px;
}
.brand-features {
  display: flex;
  flex-direction: column;
  gap: 20px;
  text-align: left;
}
.brand-feat {
  display: flex;
  align-items: center;
  gap: 14px;
}
.feat-icon { font-size: 24px; width: 32px; text-align: center; }
.feat-title { font-size: 14px; font-weight: 600; color: #fff; }
.feat-desc { font-size: 12px; color: rgba(255,255,255,0.6); margin-top: 2px; }
.brand-footer {
  position: absolute;
  bottom: 24px;
  font-size: 12px;
  color: rgba(255,255,255,0.4);
}

/* ===== Right Form Panel ===== */
.form-panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  padding: 40px;
}
.form-wrapper {
  width: 100%;
  max-width: 400px;
}
.tab-switch {
  display: flex;
  margin-bottom: 28px;
  background: #e8ecf1;
  border-radius: 8px;
  padding: 3px;
}
.tab-switch button {
  flex: 1;
  padding: 10px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  background: transparent;
  color: #64748b;
  transition: all 0.2s;
}
.tab-switch button.active {
  background: #fff;
  color: #1e293b;
  font-weight: 600;
  box-shadow: 0 1px 3px rgba(0,0,0,0.08);
}
.form-tip {
  text-align: center;
  font-size: 12px;
  color: #94a3b8;
  margin-top: 16px;
  line-height: 1.8;
}

/* ===== Captcha ===== */
.captcha-box {
  width: 100px; height: 40px;
  background: linear-gradient(135deg, #eff6ff, #dbeafe);
  border-radius: 6px;
  display: flex; align-items: center; justify-content: center;
  font-family: monospace;
  font-size: 16px; font-weight: 700;
  color: #2563EB;
  letter-spacing: 0.15em;
  cursor: pointer;
  user-select: none;
  flex-shrink: 0;
}
.captcha-box:hover { background: linear-gradient(135deg, #dbeafe, #bfdbfe); }

/* ===== Responsive ===== */
@media (max-width: 800px) {
  .brand-panel { display: none; }
  .form-panel { padding: 24px; }
}
</style>
