<template>
  <div class="page-shell">
    <div class="page-title">图书管理</div>
    <div class="page-subtitle">维护图书信息、封面、分类和库存。</div>

    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索书名、作者、分类、ISBN" clearable style="max-width: 380px" @keyup.enter="load">
        <template #append><el-button icon="Search" @click="load" /></template>
      </el-input>
      <el-button type="primary" icon="Plus" @click="openDialog()">新增图书</el-button>
    </div>

    <el-card class="content-card">
      <el-table :data="books" stripe>
        <el-table-column label="封面" width="92">
          <template #default="{ row }"><img :src="row.coverUrl || defaultCover" class="book-cover" /></template>
        </el-table-column>
        <el-table-column prop="title" label="书名" min-width="180" />
        <el-table-column prop="author" label="作者" width="140" />
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column prop="publisher" label="出版社" min-width="150" />
        <el-table-column prop="totalCount" label="总库存" width="90" />
        <el-table-column label="可借" width="90">
          <template #default="{ row }"><el-tag :type="row.availableCount > 0 ? 'success' : 'danger'">{{ row.availableCount }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="visible" :title="form.id ? '编辑图书' : '新增图书'" width="620px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="ISBN"><el-input v-model="form.isbn" /></el-form-item>
        <el-form-item label="书名" prop="title"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="作者" prop="author"><el-input v-model="form.author" /></el-form-item>
        <el-form-item label="出版社"><el-input v-model="form.publisher" /></el-form-item>
        <el-form-item label="分类"><el-input v-model="form.category" /></el-form-item>
        <el-form-item label="总库存" prop="totalCount"><el-input-number v-model="form.totalCount" :min="1" /></el-form-item>
        <el-form-item label="封面URL"><el-input v-model="form.coverUrl" /></el-form-item>
        <el-form-item label="简介"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ElMessage, ElMessageBox } from 'element-plus'
import { onMounted, reactive, ref } from 'vue'
import { adminApi } from '../../api'

const books = ref([])
const keyword = ref('')
const visible = ref(false)
const saving = ref(false)
const formRef = ref()
const defaultCover = 'https://images.unsplash.com/photo-1543002588-bfa74002ed7e?auto=format&fit=crop&w=900&q=80'

const form = reactive({ id: null, isbn: '', title: '', author: '', publisher: '', category: '', totalCount: 1, coverUrl: '', description: '' })
const rules = {
  title: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
  totalCount: [{ required: true, message: '请输入库存', trigger: 'change' }]
}

function reset() {
  Object.assign(form, { id: null, isbn: '', title: '', author: '', publisher: '', category: '', totalCount: 1, coverUrl: '', description: '' })
}
function openDialog(row) {
  reset()
  if (row) Object.assign(form, row)
  visible.value = true
}
async function load() {
  books.value = await adminApi.books(keyword.value)
}
async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    form.id ? await adminApi.updateBook(form.id, form) : await adminApi.createBook(form)
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}
async function remove(row) {
  await ElMessageBox.confirm(`确定删除《${row.title}》吗？`, '提示', { type: 'warning' })
  await adminApi.deleteBook(row.id)
  ElMessage.success('删除成功')
  load()
}
onMounted(load)
</script>
