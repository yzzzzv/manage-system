<template>
  <div class="project-list">
    <n-card>
      <template #header>
        <div class="card-header">
          <span>项目列表</span>
          <n-button v-if="isAdmin" type="primary" @click="showCreateModal = true">
            <template #icon><n-icon><AddOutline /></n-icon></template>
            新建项目
          </n-button>
        </div>
      </template>
      
      <div class="search-bar">
        <n-date-picker
          v-model:value="searchMonth"
          type="month"
          placeholder="选择月份"
          clearable
          style="width: 150px;"
          @update:value="handleMonthChange"
        />
        <n-input v-model:value="searchName" placeholder="搜索项目名称" clearable style="width: 200px;" />
        <n-select v-model:value="searchStatus" :options="statusOptions" placeholder="项目状态" clearable style="width: 150px;" />
        <n-button type="primary" @click="loadProjects">搜索</n-button>
      </div>

      <n-data-table
        :columns="columns"
        :data="projects"
        :pagination="pagination"
        :loading="loading"
        :scroll-x="1200"
        @update:page="handlePageChange"
      />
    </n-card>

    <!-- 新建/编辑项目弹窗 -->
    <n-modal v-model:show="showCreateModal" preset="dialog" :title="editingProject ? '编辑项目' : '新建项目'" style="width: 600px;">
      <n-form ref="formRef" :model="projectForm" :rules="formRules" label-placement="left" label-width="80">
        <n-form-item label="项目名称" path="name">
          <n-input v-model:value="projectForm.name" placeholder="请输入项目名称" />
        </n-form-item>
        <n-form-item label="项目描述" path="description">
          <n-input v-model:value="projectForm.description" type="textarea" placeholder="请输入项目描述" />
        </n-form-item>
        <n-form-item label="优先级" path="priority">
          <n-select v-model:value="projectForm.priority" :options="priorityOptions" />
        </n-form-item>
        <n-form-item label="开始时间" path="startTime">
          <n-date-picker v-model:value="projectForm.startTime" type="date" style="width: 100%;" />
        </n-form-item>
        <n-form-item label="截止时间" path="endTime">
          <n-date-picker v-model:value="projectForm.endTime" type="date" style="width: 100%;" />
        </n-form-item>
        <n-form-item label="总金额" path="totalAmount" v-if="isAdmin">
          <n-input-number v-model:value="projectForm.totalAmount" placeholder="请输入总金额" :precision="2" style="width: 100%;">
            <template #prefix>￥</template>
          </n-input-number>
        </n-form-item>
        <n-form-item label="定金" path="deposit" v-if="isAdmin">
          <n-input-number v-model:value="projectForm.deposit" placeholder="请输入定金" :precision="2" style="width: 100%;">
            <template #prefix>￥</template>
          </n-input-number>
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
import { useRouter } from 'vue-router'
import { NButton, NTag, NProgress, NSpace, useMessage, useDialog, FormInst } from 'naive-ui'
import { AddOutline } from '@vicons/ionicons5'
import { getProjectPage, createProject, updateProject, deleteProject } from '@/api/project'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const message = useMessage()
const dialog = useDialog()
const userStore = useUserStore()

// 判断是否为管理员
const isAdmin = computed(() => userStore.hasRole('admin'))

const loading = ref(false)
const projects = ref<any[]>([])
const searchName = ref('')
const searchStatus = ref<number | null>(null)
// 默认选中当前月份
const now = new Date()
const searchMonth = ref<number>(new Date(now.getFullYear(), now.getMonth(), 1).getTime())
const showCreateModal = ref(false)
const editingProject = ref<any>(null)
const submitLoading = ref(false)
const formRef = ref<FormInst | null>(null)

const pagination = ref({
  page: 1,
  pageSize: 10,
  itemCount: 0,
  showSizePicker: true,
  pageSizes: [10, 20, 50]
})

const projectForm = ref({
  name: '',
  description: '',
  priority: 2,
  startTime: null as number | null,
  endTime: null as number | null,
  deposit: null as number | null,
  totalAmount: null as number | null
})

const formRules = {
  name: { required: true, message: '请输入项目名称', trigger: 'blur' }
}

const statusOptions = [
  { label: '未开始', value: 0 },
  { label: '进行中', value: 1 },
  { label: '已完成', value: 2 },
  { label: '已归档', value: 3 }
]

const priorityOptions = [
  { label: '低', value: 1 },
  { label: '中', value: 2 },
  { label: '高', value: 3 }
]

// 动态生成列配置
const columns = computed(() => {
  const baseColumns: any[] = [
    { title: '项目名称', key: 'name', width: 180 },
    {
      title: '状态',
      key: 'status',
      width: 100,
      render(row: any) {
        const statusMap: Record<number, { text: string; type: any }> = {
          0: { text: '未开始', type: 'default' },
          1: { text: '进行中', type: 'warning' },
          2: { text: '已完成', type: 'success' },
          3: { text: '已归档', type: 'info' }
        }
        const status = statusMap[row.status] || { text: '未知', type: 'default' }
        return h(NTag, { type: status.type, size: 'small' }, () => status.text)
      }
    },
    {
      title: '进度',
      key: 'progress',
      width: 130,
      render(row: any) {
        return h(NProgress, {
          type: 'line',
          percentage: row.progress || 0,
          indicatorPlacement: 'inside',
          processing: row.status === 1
        })
      }
    }
  ]

  // 只有管理员才能看到总金额和定金列
  if (isAdmin.value) {
    baseColumns.push(
      {
        title: '总金额',
        key: 'totalAmount',
        width: 100,
        render(row: any) {
          return row.totalAmount ? `￥${Number(row.totalAmount).toLocaleString()}` : '-'
        }
      },
      {
        title: '定金',
        key: 'deposit',
        width: 100,
        render(row: any) {
          return row.deposit ? `￥${Number(row.deposit).toLocaleString()}` : '-'
        }
      }
    )
  }

  baseColumns.push(
    { title: '负责人', key: 'ownerName', width: 90 },
    { title: '创建时间', key: 'createTime', width: 160 }
  )

  // 只有管理员才显示操作列
  if (isAdmin.value) {
    baseColumns.push({
      title: '操作',
      key: 'actions',
      width: 280,
      fixed: 'right',
      render(row: any) {
        return h(NSpace, {}, () => [
          h(NButton, { size: 'small', onClick: () => router.push(`/project/detail/${row.id}`) }, () => '详情'),
          h(NButton, { size: 'small', onClick: () => router.push(`/task/board?projectId=${row.id}`) }, () => '任务看板'),
          h(NButton, { size: 'small', type: 'warning', onClick: () => handleEdit(row) }, () => '编辑'),
          h(NButton, { size: 'small', type: 'error', onClick: () => handleDelete(row) }, () => '删除')
        ])
      }
    })
  } else {
    // 非管理员只显示详情和看板按钮
    baseColumns.push({
      title: '操作',
      key: 'actions',
      width: 150,
      fixed: 'right',
      render(row: any) {
        return h(NSpace, {}, () => [
          h(NButton, { size: 'small', onClick: () => router.push(`/project/detail/${row.id}`) }, () => '详情'),
          h(NButton, { size: 'small', onClick: () => router.push(`/task/board?projectId=${row.id}`) }, () => '任务看板')
        ])
      }
    })
  }

  return baseColumns
})

async function loadProjects() {
  try {
    loading.value = true
    const params: any = {
      current: pagination.value.page,
      size: pagination.value.pageSize,
      name: searchName.value || undefined,
      status: searchStatus.value
    }
    // 添加月份筛选参数
    if (searchMonth.value) {
      const date = new Date(searchMonth.value)
      params.year = date.getFullYear()
      params.month = date.getMonth() + 1
    }
    const res = await getProjectPage(params)
    projects.value = res.data?.records || []
    pagination.value.itemCount = res.data?.total || 0
  } catch (error) {
    console.error('加载项目失败', error)
  } finally {
    loading.value = false
  }
}

function handleMonthChange(value: number | null) {
  if (!value) {
    // 清空时默认查询当前月
    searchMonth.value = new Date(now.getFullYear(), now.getMonth(), 1).getTime()
  }
  pagination.value.page = 1
  loadProjects()
}

function handlePageChange(page: number) {
  pagination.value.page = page
  loadProjects()
}

function handleEdit(row: any) {
  editingProject.value = row
  projectForm.value = {
    name: row.name,
    description: row.description,
    priority: row.priority,
    startTime: row.startTime ? new Date(row.startTime).getTime() : null,
    endTime: row.endTime ? new Date(row.endTime).getTime() : null,
    deposit: row.deposit ? Number(row.deposit) : null,
    totalAmount: row.totalAmount ? Number(row.totalAmount) : null
  }
  showCreateModal.value = true
}

function handleDelete(row: any) {
  dialog.warning({
    title: '确认删除',
    content: `确定要删除项目"${row.name}"吗？`,
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await deleteProject(row.id)
        message.success('删除成功')
        loadProjects()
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
    
    const data = {
      ...projectForm.value,
      startTime: projectForm.value.startTime ? new Date(projectForm.value.startTime).toISOString().split('T')[0] : null,
      endTime: projectForm.value.endTime ? new Date(projectForm.value.endTime).toISOString().split('T')[0] : null,
      deposit: projectForm.value.deposit,
      totalAmount: projectForm.value.totalAmount
    }
    
    if (editingProject.value) {
      await updateProject({ ...data, id: editingProject.value.id })
      message.success('更新成功')
    } else {
      await createProject(data)
      message.success('创建成功')
    }
    
    showCreateModal.value = false
    editingProject.value = null
    projectForm.value = { name: '', description: '', priority: 2, startTime: null, endTime: null, deposit: null, totalAmount: null }
    loadProjects()
  } catch (error: any) {
    if (error.message) {
      message.error(error.message)
    }
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadProjects()
})
</script>

<style scoped>
.project-list {
  min-height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
</style>
