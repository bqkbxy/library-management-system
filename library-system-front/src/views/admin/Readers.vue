<template>
  <div class="page-shell">
    <div class="page-title">读者管理</div>
    <div class="page-subtitle">维护读者账户和联系信息。</div>

    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索用户名、姓名、手机号、邮箱" clearable style="max-width: 380px" @keyup.enter="load">
        <template #append><el-button icon="Search" @click="load" /></template>
      </el-input>
      <el-button type="primary" icon="Plus" @click="openDialog()">新增读者</el-button>
    </div>

    <el-card class="content-card">
      <el-table :data="readers" stripe>
        <el-table-column prop="username" label="用户名" min-width="140" />
        <el-table-column prop="realName" label="姓名" min-width="140" />
        <el-table-column prop="phone" label="手机号" min-width="140" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="createdAt" label="创建时间" min-width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="visible" :title="form.id ? '编辑读者' : '新增读者'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item v-if="!form.id" label="用户名" prop="username"><el-input v-model="form.username" /></el-form-item>
        <el-form-item v-if="!form.id" label="初始密码" prop="password"><el-input v-model="form.password" type="password" show-password /></el-form-item>
        <el-form-item label="姓名" prop="realName"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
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

const readers = ref([])
const keyword = ref('')
const visible = ref(false)
const saving = ref(false)
const formRef = ref()
const form = reactive({ id: null, username: '', password: '123456', realName: '', phone: '', email: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入初始密码', trigger: 'blur' }, { min: 6, message: '至少 6 位', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

function reset() {
  Object.assign(form, { id: null, username: '', password: '123456', realName: '', phone: '', email: '' })
}
function openDialog(row) {
  reset()
  if (row) Object.assign(form, row)
  visible.value = true
}
async function load() {
  readers.value = await adminApi.readers(keyword.value)
}
async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    form.id ? await adminApi.updateReader(form.id, form) : await adminApi.createReader(form)
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}
async function remove(row) {
  await ElMessageBox.confirm(`确定删除读者 ${row.realName} 吗？`, '提示', { type: 'warning' })
  await adminApi.deleteReader(row.id)
  ElMessage.success('删除成功')
  load()
}
onMounted(load)
</script>
