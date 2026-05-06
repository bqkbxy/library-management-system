<template>
  <el-row :gutter="20">
    <el-col :xs="24" :lg="12">
      <el-card class="content-card">
        <template #header><strong>个人信息</strong></template>
        <el-form ref="profileRef" :model="profile" :rules="profileRules" label-width="90px">
          <el-form-item label="用户名">
            <el-input :model-value="user?.username" disabled />
          </el-form-item>
          <el-form-item label="姓名" prop="realName">
            <el-input v-model="profile.realName" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="profile.phone" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="profile.email" />
          </el-form-item>
          <el-button type="primary" :loading="savingProfile" @click="saveProfile">保存信息</el-button>
        </el-form>
      </el-card>
    </el-col>

    <el-col :xs="24" :lg="12">
      <el-card class="content-card">
        <template #header><strong>账户密码</strong></template>
        <el-form ref="passwordRef" :model="passwordForm" :rules="passwordRules" label-width="90px">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="passwordForm.oldPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="passwordForm.newPassword" type="password" show-password />
          </el-form-item>
          <el-button type="warning" :loading="savingPassword" @click="savePassword">修改密码</el-button>
        </el-form>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { profileApi } from '../api'
import { getUser, logout, setUser } from '../utils/auth'
import { useRouter } from 'vue-router'

const router = useRouter()
const user = ref(getUser())
const profileRef = ref()
const passwordRef = ref()
const savingProfile = ref(false)
const savingPassword = ref(false)

const profile = reactive({ realName: '', phone: '', email: '' })
const passwordForm = reactive({ oldPassword: '', newPassword: '' })

const profileRules = {
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}
const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '至少 6 位', trigger: 'blur' }]
}

async function load() {
  const data = await profileApi.me()
  user.value = data
  setUser(data)
  Object.assign(profile, { realName: data.realName, phone: data.phone, email: data.email })
}

async function saveProfile() {
  await profileRef.value.validate()
  savingProfile.value = true
  try {
    const data = await profileApi.update(profile)
    user.value = data
    setUser(data)
    ElMessage.success('保存成功')
  } finally {
    savingProfile.value = false
  }
}

async function savePassword() {
  await passwordRef.value.validate()
  savingPassword.value = true
  try {
    await profileApi.password(passwordForm)
    ElMessage.success('密码已修改，请重新登录')
    logout()
    router.replace('/login')
  } finally {
    savingPassword.value = false
  }
}

onMounted(load)
</script>
