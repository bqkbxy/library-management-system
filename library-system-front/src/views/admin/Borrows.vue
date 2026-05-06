<template>
  <div class="page-shell">
    <div class="page-title">借阅管理</div>
    <div class="page-subtitle">查看所有借阅记录，并处理图书归还。</div>

    <div class="toolbar">
      <span></span>
      <el-button type="primary" icon="Refresh" @click="load">刷新记录</el-button>
    </div>

    <el-card class="content-card">
      <el-table :data="records" stripe>
        <el-table-column label="读者" min-width="150">
          <template #default="{ row }">{{ row.user?.realName }}（{{ row.user?.username }}）</template>
        </el-table-column>
        <el-table-column label="书名" min-width="180">
          <template #default="{ row }">{{ row.book?.title }}</template>
        </el-table-column>
        <el-table-column label="作者" min-width="130">
          <template #default="{ row }">{{ row.book?.author }}</template>
        </el-table-column>
        <el-table-column prop="borrowDate" label="借阅时间" min-width="170" />
        <el-table-column prop="dueDate" label="应还时间" min-width="170" />
        <el-table-column prop="returnDate" label="归还时间" min-width="170" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 'BORROWED' ? 'warning' : 'success'">{{ row.status === 'BORROWED' ? '借阅中' : '已归还' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'BORROWED'" size="small" type="success" @click="returnBook(row)">确认归还</el-button>
            <span v-else class="done">已完成</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ElMessage, ElMessageBox } from 'element-plus'
import { onMounted, ref } from 'vue'
import { adminApi } from '../../api'

const records = ref([])

async function load() {
  records.value = await adminApi.borrows()
}
async function returnBook(row) {
  await ElMessageBox.confirm(`确认归还《${row.book?.title}》吗？`, '提示', { type: 'warning' })
  await adminApi.returnBook(row.id)
  ElMessage.success('归还成功')
  load()
}
onMounted(load)
</script>

<style scoped>
.done {
  color: #94a3b8;
}
</style>
