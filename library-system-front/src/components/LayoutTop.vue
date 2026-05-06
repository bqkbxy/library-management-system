<template>
  <el-header class="topbar">
    <div class="top-left">
      <strong>{{ title }}</strong>
      <span class="muted"> {{ subtitle }}</span>
    </div>
    <el-dropdown @command="onCommand">
      <div class="user-chip">
        <el-avatar :size="38" class="avatar">{{ user?.realName?.slice(0, 1) || '用' }}</el-avatar>
        <span>{{ user?.realName || user?.username }}</span>
        <el-icon><ArrowDown /></el-icon>
      </div>
      <template #dropdown>
        <el-dropdown-menu>
          <el-dropdown-item command="profile">个人中心</el-dropdown-item>
          <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
        </el-dropdown-menu>
      </template>
    </el-dropdown>
  </el-header>
</template>

<script setup>
import { getUser, logout } from '../utils/auth'
import { useRouter } from 'vue-router'

const props = defineProps({
  title: String,
  subtitle: String,
  profilePath: String
})

const router = useRouter()
const user = getUser()

function onCommand(command) {
  if (command === 'logout') {
    logout()
    router.replace('/login')
  }
  if (command === 'profile') {
    router.push(props.profilePath)
  }
}
</script>

<style scoped>
.top-left {
  min-width: 0;
}
.top-left strong {
  font-size: 17px;
}
.muted {
  color: #64748b;
  margin-left: 8px;
}
.user-chip {
  height: 46px;
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  font-weight: 800;
  padding: 0 12px 0 4px;
  border-radius: 999px;
  background: #f8fafc;
  box-shadow: inset 0 0 0 1px #edf2f7;
}
.avatar {
  background: linear-gradient(135deg, #3b82f6, #14b8a6);
}
@media (max-width: 720px) {
  .muted {
    display: none;
  }
}
</style>
