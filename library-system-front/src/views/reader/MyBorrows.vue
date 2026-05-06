<template>
  <div class="page-shell">
    <div class="page-title">我的借阅</div>
    <div class="page-subtitle">查看自己已借阅书籍、应还日期与归还状态。</div>

    <div class="toolbar">
      <span></span>
      <el-button icon="Refresh" @click="load">刷新</el-button>
    </div>

    <el-card class="content-card">
      <el-table :data="records" stripe>
        <el-table-column label="封面" width="92">
          <template #default="{ row }"><img :src="row.book?.coverUrl || defaultCover" class="book-cover" /></template>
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
            <el-button v-if="row.status === 'BORROWED'" size="small" type="success" @click="returnBook(row)">归还</el-button>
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
import { readerApi } from '../../api'

const records = ref([])
const defaultCover = 'https://images.unsplash.com/photo-1543002588-bfa74002ed7e?auto=format&fit=crop&w=900&q=80'

async function load() {
  records.value = await readerApi.borrowed()
}

async function returnBook(row) {
  await ElMessageBox.confirm(`确认归还《${row.book?.title}》吗？`, '提示', { type: 'warning' })
  await readerApi.returnBook(row.id)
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
