<template>
  <div class="user-manage">
    <n-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <n-button type="primary" @click="showCreateModal = true">新增用户</n-button>
        </div>
      </template>

      <div class="search-bar">
        <n-input v-model:value="searchUsername" placeholder="搜索用户名" clearable style="width: 200px;" />
        <n-select v-model:value="searchStatus" :options="statusOptions" placeholder="状态" clearable style="width: 120px;" />
        <n-button type="primary" @click="loadUsers">搜索</n-button>
      </div>

      <n-data-table :columns="columns" :data="users" :pagination="pagination" :loading="loading" @update:page="handlePageChange" />
    </n-card>

    <n-modal v-model:show="showCreateModal" preset="dialog" :title="editingUser ? '编辑用户' : '新增用户'" style="width: 500px;">
      <n-form ref="formRef" :model="userForm" :rules="formRules" label-placement="left" label-width="80">
        <n-form-item label="用户名" path="username">
          <n-input v-model:value="userForm.username" placeholder="请输入用户名" :disabled="!!editingUser" />
        </n-form-item>
        <n-form-item label="密码" :path="editingUser ? '' : 'password'">
          <n-input v-model:value="userForm.password" type="password" :placeholder="editingUser ? '不修改请留空' : '请输入密码'" />
        </n-form-item>
        <n-form-item label="昵称">
          <n-input v-model:value="userForm.nickname" placeholder="请输入昵称" />
        </n-form-item>
        <n-form-item label="邮箱">
          <n-input v-model:value="userForm.email" placeholder="请输入邮箱" />
        </n-form-item>
        <n-form-item label="手机号">
          <n-input v-model:value="userForm.phone" placeholder="请输入手机号" />
        </n-form-item>
        <n-form-item label="角色">
          <n-select v-model:value="userForm.roleId" :options="roleOptions" placeholder="选择角色" />
        </n-form-item>
      </n-form>
      <template #action>
        <n-button @click="showCreateModal = false">取消</n-button>
        <n-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</n-button>
      </template>
    </n-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, h, onMounted } from 'vue'
import { NButton, NTag, NSwitch, NSpace, useMessage, useDialog, FormInst } from 'naive-ui'
import { getUserPage, addUser, updateUser, deleteUser, updateUserStatus, getRoleList } from '@/api/system'

const message = useMessage()
const dialog = useDialog()

const loading = ref(false)
const users = ref<any[]>([])
const roles = ref<any[]>([])
const searchUsername = ref('')
const searchStatus = ref<number | null>(null)
const showCreateModal = ref(false)
const editingUser = ref<any>(null)
const submitLoading = ref(false)
const formRef = ref<FormInst | null>(null)

const pagination = ref({ page: 1, pageSize: 10, itemCount: 0 })

const userForm = ref({
  username: '',
  password: '',
  nickname: '',
  email: '',
  phone: '',
  roleId: null as number | null
})

const formRules = {
  username: { required: true, message: '请输入用户名', trigger: 'blur' },
  password: { required: true, message: '请输入密码', trigger: 'blur' }
}

const statusOptions = [
  { label: '启用', value: 1 },
  { label: '禁用', value: 0 }
]

const roleOptions = ref<any[]>([])

const columns = [
  { title: '用户名', key: 'username', width: 120 },
  { title: '昵称', key: 'nickname', width: 120 },
  { title: '邮箱', key: 'email', width: 180 },
  { title: '手机号', key: 'phone', width: 120 },
  {
    title: '状态',
    key: 'status',
    width: 100,
    render(row: any) {
      return h(NSwitch, {
        value: row.status === 1,
        onUpdateValue: (value: boolean) => handleStatusChange(row, value ? 1 : 0)
      })
    }
  },
  { title: '创建时间', key: 'createTime', width: 160 },
  {
    title: '操作',
    key: 'actions',
    width: 150,
    render(row: any) {
      return h(NSpace, {}, () => [
        h(NButton, { size: 'small', onClick: () => handleEdit(row) }, () => '编辑'),
        h(NButton, { size: 'small', type: 'error', onClick: () => handleDelete(row) }, () => '删除')
      ])
    }
  }
]

async function loadRoles() {
  try {
    const res = await getRoleList()
    roles.value = res.data || []
    roleOptions.value = roles.value.map((r: any) => ({ label: r.roleName, value: r.id }))
  } catch (error) {
    console.error('加载角色失败', error)
  }
}

async function loadUsers() {
  try {
    loading.value = true
    const res = await getUserPage({
      current: pagination.value.page,
      size: pagination.value.pageSize,
      username: searchUsername.value || undefined,
      status: searchStatus.value
    })
    users.value = res.data?.records || []
    pagination.value.itemCount = res.data?.total || 0
  } catch (error) {
    console.error('加载用户失败', error)
  } finally {
    loading.value = false
  }
}

function handlePageChange(page: number) {
  pagination.value.page = page
  loadUsers()
}

function handleEdit(row: any) {
  editingUser.value = row
  userForm.value = {
    username: row.username,
    password: '',
    nickname: row.nickname,
    email: row.email,
    phone: row.phone,
    roleId: null
  }
  showCreateModal.value = true
}

async function handleStatusChange(row: any, status: number) {
  try {
    await updateUserStatus(row.id, status)
    message.success('状态更新成功')
    loadUsers()
  } catch (error: any) {
    message.error(error.message || '更新失败')
  }
}

function handleDelete(row: any) {
  dialog.warning({
    title: '确认删除',
    content: `确定要删除用户"${row.username}"吗？`,
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await deleteUser(row.id)
        message.success('删除成功')
        loadUsers()
      } catch (error: any) {
        message.error(error.message || '删除失败')
      }
    }
  })
}

async function handleSubmit() {
  try {
    if (!editingUser.value) {
      await formRef.value?.validate()
    }
    submitLoading.value = true
    
    if (editingUser.value) {
      await updateUser({ ...userForm.value, id: editingUser.value.id }, userForm.value.roleId || undefined)
      message.success('更新成功')
    } else {
      await addUser(userForm.value, userForm.value.roleId || undefined)
      message.success('创建成功')
    }
    
    showCreateModal.value = false
    editingUser.value = null
    userForm.value = { username: '', password: '', nickname: '', email: '', phone: '', roleId: null }
    loadUsers()
  } catch (error: any) {
    if (error.message) {
      message.error(error.message)
    }
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadRoles()
  loadUsers()
})
</script>

<style scoped>
.user-manage { min-height: 100%; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-bar { display: flex; gap: 12px; margin-bottom: 16px; }
</style>
