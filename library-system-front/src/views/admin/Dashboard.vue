<template>
  <div class="page-shell dashboard-page">
    <div class="hero-card">
      <div>
        <div class="eyebrow">Book Cafe Dashboard</div>
        <h1>书咖数据看板</h1>
        <p>快速查看馆藏库存、读者规模和借阅流转状态。</p>
      </div>
      <div class="hero-icon"><el-icon><CoffeeCup /></el-icon></div>
    </div>

    <el-row :gutter="20" class="stats-row">
      <el-col v-for="item in items" :key="item.label" :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card">
          <div class="stat-top">
            <div class="stat-label">{{ item.label }}</div>
            <div class="stat-icon"><el-icon><component :is="item.icon" /></el-icon></div>
          </div>
          <div class="stat-value">{{ item.value }}</div>
          <el-tag :type="item.type" effect="light">{{ item.tip }}</el-tag>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="content-card">
      <template #header>
        <div class="section-head">
          <strong>系统说明</strong>
          <el-tag type="primary" effect="plain">管理员 / 读者双端</el-tag>
        </div>
      </template>
      <el-timeline>
        <el-timeline-item timestamp="管理员" type="primary">
          管理读者、图书和借阅记录，同时可修改个人信息和账户密码。
        </el-timeline-item>
        <el-timeline-item timestamp="读者" type="success">
          查看当前可借图书、在线借阅图书，并查看自己的借阅记录。
        </el-timeline-item>
        <el-timeline-item timestamp="安全" type="warning">
          使用 JWT + Spring Security，根据 ADMIN / READER 角色隔离接口。
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { adminApi } from '../../api'

const stats = ref({ readers: 0, books: 0, availableBooks: 0, borrowing: 0 })
const items = computed(() => [
  { label: '读者数量', value: stats.value.readers, tip: '已注册读者', type: 'primary', icon: 'UserFilled' },
  { label: '图书种类', value: stats.value.books, tip: '馆藏条目', type: 'success', icon: 'Collection' },
  { label: '可借库存', value: stats.value.availableBooks, tip: '当前可借', type: 'info', icon: 'Reading' },
  { label: '借出中', value: stats.value.borrowing, tip: '待归还', type: 'warning', icon: 'Tickets' }
])

onMounted(async () => {
  stats.value = await adminApi.stats()
})
</script>

<style scoped>
.dashboard-page {
  display: block;
}

.hero-card {
  min-height: 172px;
  padding: 32px 36px;
  border-radius: 30px;
  color: white;
  background:
    radial-gradient(circle at 82% 20%, rgba(255,255,255,.25), transparent 24%),
    linear-gradient(135deg, #1d4ed8, #2563eb 48%, #14b8a6);
  box-shadow: 0 24px 70px rgba(37, 99, 235, .22);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.eyebrow {
  display: inline-flex;
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(255,255,255,.16);
  font-weight: 800;
  margin-bottom: 14px;
}

.hero-card h1 {
  margin: 0;
  font-size: 34px;
  letter-spacing: -0.05em;
}

.hero-card p {
  margin: 10px 0 0;
  opacity: .86;
  font-size: 16px;
}

.hero-icon {
  width: 92px;
  height: 92px;
  display: grid;
  place-items: center;
  border-radius: 30px;
  background: rgba(255,255,255,.16);
  font-size: 46px;
}

.stats-row {
  margin: 22px 0;
}

.stat-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-icon {
  width: 42px;
  height: 42px;
  display: grid;
  place-items: center;
  border-radius: 15px;
  background: #eff6ff;
  color: #2563eb;
  font-size: 20px;
}

.section-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
