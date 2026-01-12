<template>
  <div class="role-manage">
    <n-card>
      <template #header>
        <div class="card-header">
          <span>角色管理</span>
          <n-button type="primary" @click="showCreateModal = true">新增角色</n-button>
        </div>
      </template>

      <n-data-table :columns="columns" :data="roles" :pagination="false" :loading="loading" />
    </n-card>

    <!-- 新建/编辑角色弹窗 -->
    <n-modal v-model:show="showCreateModal" preset="dialog" :title="editingRole ? '编辑角色' : '新增角色'" style="width: 500px;">
      <n-form ref="formRef" :model="roleForm" :rules="formRules" label-placement="left" label-width="80">
        <n-form-item label="角色名称" path="roleName">
          <n-input v-model:value="roleForm.roleName" placeholder="请输入角色名称" />
        </n-form-item>
        <n-form-item label="角色编码" path="roleCode">
          <n-input v-model:value="roleForm.roleCode" placeholder="请输入角色编码" :disabled="!!editingRole" />
        </n-form-item>
        <n-form-item label="描述">
          <n-input v-model:value="roleForm.description" type="textarea" placeholder="请输入描述" />
        </n-form-item>
        <n-form-item label="排序">
          <n-input-number v-model:value="roleForm.sort" :min="0" style="width: 100%;" />
        </n-form-item>
      </n-form>
      <template #action>
        <n-button @click="showCreateModal = false">取消</n-button>
        <n-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</n-button>
      </template>
    </n-modal>

    <!-- 菜单权限分配弹窗 -->
    <n-modal v-model:show="showPermModal" preset="dialog" title="分配菜单权限" style="width: 500px;">
      <div class="perm-tree">
        <n-tree
          block-line
          cascade
          checkable
          :data="menuTree"
          :checked-keys="checkedMenuIds"
          :default-expand-all="true"
          key-field="id"
          label-field="name"
          children-field="children"
          @update:checked-keys="handleMenuCheck"
        />
      </div>
      <template #action>
        <n-button @click="showPermModal = false">取消</n-button>
        <n-button type="primary" :loading="permLoading" @click="handleSavePerm">确定</n-button>
      </template>
    </n-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, h, onMounted } from 'vue'
import { NButton, NTag, NSpace, useMessage, useDialog, FormInst } from 'naive-ui'
import { getRoleList, addRole, updateRole, deleteRole, getRolePermissions, getMenuTree } from '@/api/system'

const message = useMessage()
const dialog = useDialog()

const loading = ref(false)
const roles = ref<any[]>([])
const showCreateModal = ref(false)
const editingRole = ref<any>(null)
const submitLoading = ref(false)
const formRef = ref<FormInst | null>(null)

// 菜单权限相关
const showPermModal = ref(false)
const permLoading = ref(false)
const currentRoleId = ref<number | null>(null)
const menuTree = ref<any[]>([])
const checkedMenuIds = ref<number[]>([])

const roleForm = ref({
  roleName: '',
  roleCode: '',
  description: '',
  sort: 0
})

const formRules = {
  roleName: { required: true, message: '请输入角色名称', trigger: 'blur' },
  roleCode: { required: true, message: '请输入角色编码', trigger: 'blur' }
}

const columns = [
  { title: '角色名称', key: 'roleName' },
  { title: '角色编码', key: 'roleCode' },
  { title: '描述', key: 'description' },
  { title: '排序', key: 'sort', width: 80 },
  {
    title: '状态',
    key: 'status',
    width: 100,
    render(row: any) {
      return h(NTag, { type: row.status === 1 ? 'success' : 'error', size: 'small' }, () => row.status === 1 ? '启用' : '禁用')
    }
  },
  {
    title: '操作',
    key: 'actions',
    width: 300,
    render(row: any) {
      if (row.id === 1) return null
      return h(NSpace, {}, () => [
        h(NButton, { size: 'small', type: 'info', onClick: () => handleAssignPerm(row) }, () => '分配菜单'),
        h(NButton, { size: 'small', onClick: () => handleEdit(row) }, () => '编辑'),
        h(NButton, { size: 'small', type: 'error', onClick: () => handleDelete(row) }, () => '删除')
      ])
    }
  }
]

async function loadRoles() {
  try {
    loading.value = true
    const res = await getRoleList()
    roles.value = res.data || []
  } catch (error) {
    console.error('加载角色失败', error)
  } finally {
    loading.value = false
  }
}

async function loadMenuTree() {
  try {
    const res = await getMenuTree()
    menuTree.value = res.data || []
  } catch (error) {
    console.error('加载菜单失败', error)
  }
}

function handleEdit(row: any) {
  editingRole.value = row
  roleForm.value = {
    roleName: row.roleName,
    roleCode: row.roleCode,
    description: row.description,
    sort: row.sort
  }
  showCreateModal.value = true
}

function handleDelete(row: any) {
  dialog.warning({
    title: '确认删除',
    content: `确定要删除角色"${row.roleName}"吗？`,
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await deleteRole(row.id)
        message.success('删除成功')
        loadRoles()
      } catch (error: any) {
        message.error(error.message || '删除失败')
      }
    }
  })
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
    submitLoading.value = true

    if (editingRole.value) {
      await updateRole({ ...roleForm.value, id: editingRole.value.id })
      message.success('更新成功')
    } else {
      await addRole(roleForm.value)
      message.success('创建成功')
    }

    showCreateModal.value = false
    editingRole.value = null
    roleForm.value = { roleName: '', roleCode: '', description: '', sort: 0 }
    loadRoles()
  } catch (error: any) {
    if (error.message) {
      message.error(error.message)
    }
  } finally {
    submitLoading.value = false
  }
}

// 分配菜单权限
async function handleAssignPerm(row: any) {
  currentRoleId.value = row.id
  try {
    // 先加载菜单树（如果还没加载）
    if (!menuTree.value.length) {
      await loadMenuTree()
    }
    const res = await getRolePermissions(row.id)
    // 确保转换为 number 数组
    checkedMenuIds.value = (res.data || []).map((id: any) => Number(id))
    console.log('已选中的菜单ID:', checkedMenuIds.value)
    showPermModal.value = true
  } catch (error) {
    console.error('加载角色权限失败', error)
  }
}

function handleMenuCheck(keys: (string | number)[]) {
  // 确保统一转换为 number 类型
  checkedMenuIds.value = keys.map(k => Number(k))
}

async function handleSavePerm() {
  if (!currentRoleId.value) return
  try {
    permLoading.value = true
    const role = roles.value.find(r => r.id === currentRoleId.value)
    if (role) {
      console.log('保存菜单权限 - 角色ID:', role.id)
      console.log('保存菜单权限 - 菜单ID列表:', checkedMenuIds.value)
      await updateRole({ id: role.id, roleName: role.roleName, roleCode: role.roleCode, description: role.description, sort: role.sort }, checkedMenuIds.value)
      message.success('权限分配成功')
      showPermModal.value = false
    }
  } catch (error: any) {
    console.error('分配失败:', error)
    message.error(error.message || '分配失败')
  } finally {
    permLoading.value = false
  }
}

onMounted(() => {
  loadRoles()
  loadMenuTree()
})
</script>

<style scoped>
.role-manage { min-height: 100%; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.perm-tree { max-height: 400px; overflow-y: auto; padding: 8px 0; }
</style>
