<template>
  <div class="menu-manage">
    <n-card>
      <template #header>
        <div class="card-header">
          <span>菜单管理</span>
          <n-button type="primary" @click="handleAdd(null)">新增菜单</n-button>
        </div>
      </template>

      <n-data-table :columns="columns" :data="menuTree" :row-key="(row) => row.id" :pagination="false" :loading="loading" />
    </n-card>

    <n-modal v-model:show="showCreateModal" preset="dialog" :title="editingMenu ? '编辑菜单' : '新增菜单'" style="width: 500px;">
      <n-form ref="formRef" :model="menuForm" :rules="formRules" label-placement="left" label-width="80">
        <n-form-item label="上级菜单">
          <n-tree-select v-model:value="menuForm.parentId" :options="parentOptions" placeholder="选择上级菜单" clearable />
        </n-form-item>
        <n-form-item label="菜单名称" path="name">
          <n-input v-model:value="menuForm.name" placeholder="请输入菜单名称" />
        </n-form-item>
        <n-form-item label="类型" path="type">
          <n-radio-group v-model:value="menuForm.type">
            <n-radio :value="1">目录</n-radio>
            <n-radio :value="2">菜单</n-radio>
            <n-radio :value="3">按钮</n-radio>
          </n-radio-group>
        </n-form-item>
        <n-form-item label="路由路径" v-if="menuForm.type !== 3">
          <n-input v-model:value="menuForm.path" placeholder="请输入路由路径" />
        </n-form-item>
        <n-form-item label="组件路径" v-if="menuForm.type === 2">
          <n-input v-model:value="menuForm.component" placeholder="请输入组件路径" />
        </n-form-item>
        <n-form-item label="权限编码">
          <n-input v-model:value="menuForm.permissionCode" placeholder="请输入权限编码" />
        </n-form-item>
        <n-form-item label="图标" v-if="menuForm.type !== 3">
          <n-input v-model:value="menuForm.icon" placeholder="请输入图标名称" />
        </n-form-item>
        <n-form-item label="排序">
          <n-input-number v-model:value="menuForm.sort" :min="0" style="width: 100%;" />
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
import { ref, h, onMounted, computed } from 'vue'
import { NButton, NTag, NSpace, useMessage, useDialog, FormInst } from 'naive-ui'
import { getMenuTree, addMenu, updateMenu, deleteMenu } from '@/api/system'

const message = useMessage()
const dialog = useDialog()

const loading = ref(false)
const menuTree = ref<any[]>([])
const showCreateModal = ref(false)
const editingMenu = ref<any>(null)
const submitLoading = ref(false)
const formRef = ref<FormInst | null>(null)

const menuForm = ref({
  parentId: null as number | null,
  name: '',
  type: 2,
  path: '',
  component: '',
  permissionCode: '',
  icon: '',
  sort: 0
})

const formRules = {
  name: { required: true, message: '请输入菜单名称', trigger: 'blur' },
  type: { required: true, type: 'number', message: '请选择类型', trigger: 'change' }
}

const typeMap: Record<number, { text: string; type: any }> = {
  1: { text: '目录', type: 'info' },
  2: { text: '菜单', type: 'success' },
  3: { text: '按钮', type: 'warning' }
}

const columns = [
  { title: '菜单名称', key: 'name', width: 200 },
  {
    title: '类型',
    key: 'type',
    width: 100,
    render(row: any) {
      const t = typeMap[row.type] || { text: '未知', type: 'default' }
      return h(NTag, { type: t.type, size: 'small' }, () => t.text)
    }
  },
  { title: '路由路径', key: 'path', width: 200 },
  { title: '权限编码', key: 'permissionCode', width: 150 },
  { title: '排序', key: 'sort', width: 80 },
  {
    title: '操作',
    key: 'actions',
    width: 200,
    render(row: any) {
      return h(NSpace, {}, () => [
        h(NButton, { size: 'small', onClick: () => handleAdd(row.id) }, () => '新增子级'),
        h(NButton, { size: 'small', onClick: () => handleEdit(row) }, () => '编辑'),
        h(NButton, { size: 'small', type: 'error', onClick: () => handleDelete(row) }, () => '删除')
      ])
    }
  }
]

const parentOptions = computed(() => {
  const convert = (items: any[]): any[] => {
    return items.map(item => ({
      key: item.id,
      label: item.name,
      children: item.children?.length ? convert(item.children) : undefined
    }))
  }
  return [{ key: 0, label: '根目录' }, ...convert(menuTree.value)]
})

async function loadMenuTree() {
  try {
    loading.value = true
    const res = await getMenuTree()
    menuTree.value = res.data || []
  } catch (error) {
    console.error('加载菜单失败', error)
  } finally {
    loading.value = false
  }
}

function handleAdd(parentId: number | null) {
  editingMenu.value = null
  menuForm.value = {
    parentId: parentId || 0,
    name: '',
    type: 2,
    path: '',
    component: '',
    permissionCode: '',
    icon: '',
    sort: 0
  }
  showCreateModal.value = true
}

function handleEdit(row: any) {
  editingMenu.value = row
  menuForm.value = {
    parentId: row.parentId,
    name: row.name,
    type: row.type,
    path: row.path,
    component: row.component,
    permissionCode: row.permissionCode,
    icon: row.icon,
    sort: row.sort
  }
  showCreateModal.value = true
}

function handleDelete(row: any) {
  dialog.warning({
    title: '确认删除',
    content: `确定要删除菜单"${row.name}"吗？`,
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await deleteMenu(row.id)
        message.success('删除成功')
        loadMenuTree()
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
    
    if (editingMenu.value) {
      await updateMenu({ ...menuForm.value, id: editingMenu.value.id })
      message.success('更新成功')
    } else {
      await addMenu(menuForm.value)
      message.success('创建成功')
    }
    
    showCreateModal.value = false
    editingMenu.value = null
    loadMenuTree()
  } catch (error: any) {
    if (error.message) {
      message.error(error.message)
    }
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadMenuTree()
})
</script>

<style scoped>
.menu-manage { min-height: 100%; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
