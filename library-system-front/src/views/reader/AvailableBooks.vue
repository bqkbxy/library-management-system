<template>
  <div class="page-shell">
    <div class="page-title">可借图书</div>
    <div class="page-subtitle">展示当前仍有空余库存、可以借阅的书籍。</div>

    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索书名、作者、分类、ISBN" clearable style="max-width: 380px" @keyup.enter="load">
        <template #append><el-button icon="Search" @click="load" /></template>
      </el-input>
      <el-button icon="Refresh" @click="load">刷新</el-button>
    </div>

    <el-row :gutter="20">
      <el-col v-for="book in books" :key="book.id" :xs="24" :sm="12" :lg="8" :xl="6">
        <el-card class="book-card content-card">
          <div class="cover-wrap">
            <img :src="book.coverUrl || defaultCover" />
            <el-tag class="stock" type="success">可借 {{ book.availableCount }}</el-tag>
          </div>
          <div class="book-title">{{ book.title }}</div>
          <div class="book-meta">{{ book.author }} · {{ book.category || '未分类' }}</div>
          <p>{{ book.description || '暂无简介' }}</p>
          <el-button type="primary" class="borrow" :loading="borrowingId === book.id" @click="borrow(book)">立即借阅</el-button>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-if="!books.length" description="暂无可借图书" />
  </div>
</template>

<script setup>
import { ElMessage, ElMessageBox } from 'element-plus'
import { onMounted, ref } from 'vue'
import { readerApi } from '../../api'

const books = ref([])
const keyword = ref('')
const borrowingId = ref(null)
const defaultCover = 'https://images.unsplash.com/photo-1543002588-bfa74002ed7e?auto=format&fit=crop&w=900&q=80'

async function load() {
  books.value = await readerApi.books(keyword.value)
}

async function borrow(book) {
  await ElMessageBox.confirm(`确定借阅《${book.title}》吗？借期默认 30 天。`, '确认借阅', { type: 'info' })
  borrowingId.value = book.id
  try {
    await readerApi.borrow(book.id)
    ElMessage.success('借阅成功')
    books.value = books.value.filter(item => item.id !== book.id)
    await load()
  } finally {
    borrowingId.value = null
  }
}

onMounted(load)
</script>

<style scoped>
.book-card {
  margin-bottom: 20px;
  transition: transform .2s ease;
}
.book-card:hover {
  transform: translateY(-4px);
}
.cover-wrap {
  height: 190px;
  border-radius: 22px;
  overflow: hidden;
  position: relative;
  background: #e2e8f0;
}
.cover-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform .28s ease;
}
.book-card:hover .cover-wrap img {
  transform: scale(1.05);
}
.stock {
  position: absolute;
  right: 12px;
  top: 12px;
}
.book-title {
  margin-top: 16px;
  font-size: 18px;
  font-weight: 900;
}
.book-meta {
  color: #64748b;
  margin-top: 6px;
}
p {
  color: #64748b;
  min-height: 48px;
  line-height: 1.6;
}
.borrow {
  width: 100%;
}
</style>
