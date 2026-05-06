<template>
  <div class="login-page">
    <section class="brand-panel">
      <div class="brand-badge">
        <el-icon><CoffeeCup /></el-icon>
        Book Cafe Library
      </div>
      <h1>书咖图书管理系统</h1>
      <p>让图书借阅像点一杯咖啡一样轻松：管理员维护馆藏与借阅，读者快速查找可借图书并管理个人借阅。</p>
      <div class="feature-grid">
        <div class="feature-card">
          <el-icon><Collection /></el-icon>
          <b>馆藏管理</b>
          <span>图书、库存、分类一站式维护</span>
        </div>
        <div class="feature-card">
          <el-icon><Tickets /></el-icon>
          <b>借阅流转</b>
          <span>借书、归还、记录清晰可查</span>
        </div>
        <div class="feature-card">
          <el-icon><UserFilled /></el-icon>
          <b>双端入口</b>
          <span>管理员与读者角色分离</span>
        </div>
      </div>
    </section>

    <section class="auth-panel">
      <el-card class="login-card glass">
        <div class="login-title">
          <div>
            <h2>欢迎登录</h2>
            <span>{{ activeRole === 'ADMIN' ? '管理员进入后台工作台' : '读者进入个人借阅中心' }}</span>
          </div>
          <div class="title-icon"><el-icon><Reading /></el-icon></div>
        </div>

        <el-tabs v-model="activeRole" stretch class="role-tabs">
          <el-tab-pane label="管理员登录" name="ADMIN" />
          <el-tab-pane label="读者登录" name="READER" />
        </el-tabs>

        <el-form ref="loginRef" :model="loginForm" :rules="loginRules" label-position="top" size="large" class="login-form">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="loginForm.username" prefix-icon="User" :placeholder="activeRole === 'ADMIN' ? '默认 admin' : '默认 reader'" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="loginForm.password" type="password" show-password prefix-icon="Lock" placeholder="默认 123456" />
          </el-form-item>
          <el-button type="primary" class="login-button" :loading="loading" @click="handleLogin">
            {{ activeRole === 'ADMIN' ? '管理员登录' : '读者登录' }}
          </el-button>
        </el-form>

        <div class="register-entry">
          <span>还没有读者账号？</span>
          <el-button link type="primary" @click="registerVisible = true">立即注册读者</el-button>
        </div>
      </el-card>
    </section>

    <el-dialog v-model="registerVisible" title="读者注册" width="520px" class="register-dialog">
      <el-form ref="registerRef" :model="registerForm" :rules="registerRules" label-position="top" size="large">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="registerForm.username" prefix-icon="User" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="registerForm.realName" prefix-icon="Avatar" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="registerForm.password" type="password" show-password prefix-icon="Lock" placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="registerForm.phone" prefix-icon="Phone" placeholder="选填" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="registerForm.email" prefix-icon="Message" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="registerVisible = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="handleRegister">注册并进入读者系统</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'
import { setAuth } from '../utils/auth'
import { useRouter } from 'vue-router'

const router = useRouter()
const activeRole = ref('ADMIN')
const loading = ref(false)
const registerVisible = ref(false)
const loginRef = ref()
const registerRef = ref()

const loginForm = reactive({ username: 'admin', password: '123456' })
const registerForm = reactive({ username: '', password: '', realName: '', phone: '', email: '' })

watch(activeRole, role => {
  loginForm.username = role === 'ADMIN' ? 'admin' : 'reader'
  loginForm.password = '123456'
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const registerRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '至少 6 位', trigger: 'blur' }]
}

async function handleLogin() {
  await loginRef.value.validate()
  loading.value = true
  try {
    const data = await authApi.login({ ...loginForm, role: activeRole.value })
    setAuth(data.token, data.user)
    ElMessage.success('登录成功')
    router.replace(data.user.role === 'ADMIN' ? '/admin/dashboard' : '/reader/books')
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  await registerRef.value.validate()
  loading.value = true
  try {
    const data = await authApi.register(registerForm)
    setAuth(data.token, data.user)
    ElMessage.success('注册成功')
    registerVisible.value = false
    router.replace('/reader/books')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  width: 100vw;
  display: grid;
  grid-template-columns: minmax(420px, 1fr) minmax(420px, 560px);
  align-items: center;
  gap: clamp(32px, 5vw, 80px);
  padding: clamp(28px, 5vw, 72px) clamp(24px, 8vw, 120px);
  background:
    radial-gradient(circle at 10% 15%, rgba(96,165,250,.42), transparent 28%),
    radial-gradient(circle at 92% 12%, rgba(45,212,191,.30), transparent 26%),
    linear-gradient(135deg, rgba(15,23,42,.92), rgba(29,78,216,.82)),
    url('https://images.unsplash.com/photo-1521587760476-6c12a4b040da?auto=format&fit=crop&w=1800&q=85') center/cover;
  overflow: hidden;
  position: relative;
}

.login-page::after {
  content: "";
  position: absolute;
  inset: auto -120px -160px auto;
  width: 460px;
  height: 460px;
  border-radius: 50%;
  background: rgba(255,255,255,.12);
  filter: blur(2px);
}

.brand-panel,
.auth-panel {
  position: relative;
  z-index: 1;
}

.brand-panel {
  color: white;
  max-width: 780px;
}

.brand-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  border-radius: 999px;
  background: rgba(255,255,255,.16);
  border: 1px solid rgba(255,255,255,.22);
  font-weight: 850;
  margin-bottom: 24px;
  backdrop-filter: blur(14px);
}

.brand-panel h1 {
  margin: 0;
  font-size: clamp(48px, 6.5vw, 82px);
  line-height: 1.02;
  letter-spacing: -0.07em;
}

.brand-panel p {
  max-width: 680px;
  margin: 24px 0 0;
  font-size: 20px;
  line-height: 1.85;
  opacity: .9;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
  margin-top: 40px;
}

.feature-card {
  min-height: 134px;
  padding: 22px;
  border-radius: 24px;
  background: rgba(255,255,255,.13);
  border: 1px solid rgba(255,255,255,.20);
  backdrop-filter: blur(16px);
}

.feature-card .el-icon {
  font-size: 26px;
  margin-bottom: 14px;
}

.feature-card b,
.feature-card span {
  display: block;
}

.feature-card b {
  font-size: 18px;
  margin-bottom: 8px;
}

.feature-card span {
  line-height: 1.55;
  opacity: .78;
}

.auth-panel {
  width: 100%;
}

.login-card {
  width: 100%;
  border-radius: 32px !important;
  padding: 30px 34px 26px;
}

.login-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 22px;
}

.login-title h2 {
  margin: 0;
  font-size: 34px;
  font-weight: 950;
  letter-spacing: -0.05em;
  color: #1f2937;
}

.login-title span {
  display: block;
  margin-top: 8px;
  color: #64748b;
  font-size: 16px;
}

.title-icon {
  width: 56px;
  height: 56px;
  display: grid;
  place-items: center;
  border-radius: 20px;
  background: linear-gradient(135deg, #eff6ff, #e0f2fe);
  color: #1d4ed8;
  font-size: 28px;
}

.role-tabs {
  margin-bottom: 8px;
}

.role-tabs :deep(.el-tabs__item) {
  height: 50px;
  font-size: 17px;
  font-weight: 850;
}

.role-tabs :deep(.el-tabs__active-bar) {
  height: 3px;
  border-radius: 999px;
}

.login-form {
  margin-top: 22px;
}

.login-button {
  width: 100%;
  height: 52px;
  margin-top: 8px;
  font-size: 17px;
  font-weight: 850;
  border: 0;
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  box-shadow: 0 14px 30px rgba(37, 99, 235, .28);
}

.register-entry {
  margin-top: 22px;
  padding: 16px 18px;
  border-radius: 18px;
  background: #f8fbff;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  color: #64748b;
  font-weight: 650;
}

@media (max-width: 1100px) {
  .login-page {
    grid-template-columns: 1fr;
    overflow: auto;
  }

  .brand-panel {
    max-width: none;
  }

  .feature-grid {
    grid-template-columns: 1fr;
  }

  .auth-panel {
    max-width: 560px;
  }
}

@media (max-width: 560px) {
  .login-page {
    padding: 20px 14px;
  }

  .login-card {
    padding: 24px 18px;
    border-radius: 24px !important;
  }

  .login-title h2 {
    font-size: 28px;
  }
}
</style>
