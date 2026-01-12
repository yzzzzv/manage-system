<template>
  <div class="task-list">
    <n-card>
      <template #header>
        <div class="card-header">
          <span>任务列表</span>
          <n-button type="primary" @click="showCreateModal = true">
            <template #icon><n-icon><AddOutline /></n-icon></template>
            新建任务
          </n-button>
        </div>
      </template>

      <div class="search-bar">
        <n-select v-model:value="searchProjectId" :options="projectOptions" placeholder="选择项目" clearable style="width: 200px;" />
        <n-select v-model:value="searchStatus" :options="statusOptions" placeholder="任务状态" clearable style="width: 150px;" />
        <n-button type="primary" @click="loadTasks">搜索</n-button>
      </div>

      <n-data-table
        :columns="columns"
        :data="tasks"
        :pagination="pagination"
        :loading="loading"
        :scroll-x="1200"
        @update:page="handlePageChange"
      />
    </n-card>

    <!-- 新建任务弹窗 -->
    <n-modal v-model:show="showCreateModal" preset="dialog" :title="editingTask ? '编辑任务' : '新建任务'" style="width: 600px;">
      <n-form ref="formRef" :model="taskForm" :rules="formRules" label-placement="left" label-width="80">
        <n-form-item label="所属项目" path="projectId">
          <n-select v-model:value="taskForm.projectId" :options="projectOptions" placeholder="选择项目" />
        </n-form-item>
        <n-form-item label="任务标题" path="title">
          <n-input v-model:value="taskForm.title" placeholder="请输入任务标题" />
        </n-form-item>
        <n-form-item label="任务描述">
          <n-input v-model:value="taskForm.description" type="textarea" placeholder="请输入任务描述" />
        </n-form-item>
        <n-form-item label="优先级">
          <n-select v-model:value="taskForm.priority" :options="priorityOptions" />
        </n-form-item>
        <n-form-item label="负责人">
          <n-select v-model:value="taskForm.assigneeId" :options="userOptions" placeholder="选择负责人" clearable />
        </n-form-item>
        <n-form-item label="截止时间">
          <n-date-picker v-model:value="taskForm.endTime" type="date" style="width: 100%;" />
        </n-form-item>
        <n-form-item label="预估工时">
          <n-input-number v-model:value="taskForm.estimatedHours" :min="0" :precision="1" placeholder="请输入预估工时" style="width: 100%;">
            <template #suffix>小时</template>
          </n-input-number>
        </n-form-item>
        <n-form-item label="实际工时">
          <n-input-number v-model:value="taskForm.actualHours" :min="0" :precision="1" placeholder="请输入实际工时" style="width: 100%;">
            <template #suffix>小时</template>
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
import { ref, h, onMounted } from 'vue'
import { NButton, NTag, NSpace, useMessage, useDialog, FormInst } from 'naive-ui'
import { AddOutline } from '@vicons/ionicons5'
import { getTaskPage, createTask, updateTask, deleteTask, updateTaskStatus } from '@/api/task'
import { getMyProjects } from '@/api/project'
import { getUserList } from '@/api/system'

const message = useMessage()
const dialog = useDialog()

const loading = ref(false)
const tasks = ref<any[]>([])
const projects = ref<any[]>([])
const users = ref<any[]>([])
const searchProjectId = ref<number | null>(null)
const searchStatus = ref<number | null>(null)
const showCreateModal = ref(false)
const editingTask = ref<any>(null)
const submitLoading = ref(false)
const formRef = ref<FormInst | null>(null)

const pagination = ref({
  page: 1,
  pageSize: 10,
  itemCount: 0
})

const taskForm = ref({
  projectId: null as number | null,
  title: '',
  description: '',
  priority: 2,
  assigneeId: null as number | null,
  endTime: null as number | null,
  estimatedHours: null as number | null,
  actualHours: null as number | null
})

const formRules = {
  projectId: { required: true, type: 'number', message: '请选择项目', trigger: 'change' },
  title: { required: true, message: '请输入任务标题', trigger: 'blur' }
}

const statusOptions = [
  { label: '待处理', value: 0 },
  { label: '进行中', value: 1 },
  { label: '已完成', value: 2 },
  { label: '已延期', value: 3 }
]

const priorityOptions = [
  { label: '低', value: 1 },
  { label: '中', value: 2 },
  { label: '高', value: 3 }
]

const projectOptions = ref<any[]>([])
const userOptions = ref<any[]>([])

const columns = [
  { title: '任务标题', key: 'title', width: 200 },
  { title: '所属项目', key: 'projectName', width: 150 },
  {
    title: '状态',
    key: 'status',
    width: 100,
    render(row: any) {
      const statusMap: Record<number, { text: string; type: any }> = {
        0: { text: '待处理', type: 'default' },
        1: { text: '进行中', type: 'warning' },
        2: { text: '已完成', type: 'success' },
        3: { text: '已延期', type: 'error' }
      }
      const status = statusMap[row.status] || { text: '未知', type: 'default' }
      return h(NTag, { type: status.type, size: 'small' }, () => status.text)
    }
  },
  {
    title: '优先级',
    key: 'priority',
    width: 80,
    render(row: any) {
      const priorityMap: Record<number, { text: string; type: any }> = {
        1: { text: '低', type: 'default' },
        2: { text: '中', type: 'warning' },
        3: { text: '高', type: 'error' }
      }
      const priority = priorityMap[row.priority] || { text: '中', type: 'warning' }
      return h(NTag, { type: priority.type, size: 'small' }, () => priority.text)
    }
  },
  { title: '负责人', key: 'assigneeName', width: 100 },
  { title: '预估工时', key: 'estimatedHours', width: 100, render(row: any) { return row.estimatedHours ? `${row.estimatedHours}h` : '-' } },
  { title: '实际工时', key: 'actualHours', width: 100, render(row: any) { return row.actualHours ? `${row.actualHours}h` : '-' } },
  { title: '截止时间', key: 'endTime', width: 120 },
  {
    title: '操作',
    key: 'actions',
    width: 200,
    fixed: 'right',
    render(row: any) {
      return h(NSpace, {}, () => [
        h(NButton, { size: 'small', onClick: () => handleStatusChange(row, 2) }, () => '完成'),
        h(NButton, { size: 'small', type: 'warning', onClick: () => handleEdit(row) }, () => '编辑'),
        h(NButton, { size: 'small', type: 'error', onClick: () => handleDelete(row) }, () => '删除')
      ])
    }
  }
]

async function loadProjects() {
  try {
    const res = await getMyProjects()
    projects.value = res.data || []
    projectOptions.value = projects.value.map((p: any) => ({ label: p.name, value: p.id }))
  } catch (error) {
    console.error('加载项目失败', error)
  }
}

async function loadUsers() {
  try {
    const res = await getUserList()
    users.value = res.data || []
    userOptions.value = users.value.map((u: any) => ({ label: u.nickname || u.username, value: u.id }))
  } catch (error) {
    console.error('加载用户失败', error)
  }
}

async function loadTasks() {
  try {
    loading.value = true
    const res = await getTaskPage({
      current: pagination.value.page,
      size: pagination.value.pageSize,
      projectId: searchProjectId.value,
      status: searchStatus.value
    })
    tasks.value = res.data?.records || []
    pagination.value.itemCount = res.data?.total || 0
  } catch (error) {
    console.error('加载任务失败', error)
  } finally {
    loading.value = false
  }
}

function handlePageChange(page: number) {
  pagination.value.page = page
  loadTasks()
}

function handleEdit(row: any) {
  editingTask.value = row
  taskForm.value = {
    projectId: row.projectId,
    title: row.title,
    description: row.description,
    priority: row.priority,
    assigneeId: row.assigneeId,
    endTime: row.endTime ? new Date(row.endTime).getTime() : null,
    estimatedHours: row.estimatedHours,
    actualHours: row.actualHours
  }
  showCreateModal.value = true
}

async function handleStatusChange(row: any, status: number) {
  try {
    await updateTaskStatus(row.id, status)
    message.success('状态更新成功')
    loadTasks()
  } catch (error: any) {
    message.error(error.message || '更新失败')
  }
}

function handleDelete(row: any) {
  dialog.warning({
    title: '确认删除',
    content: `确定要删除任务"${row.title}"吗？`,
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await deleteTask(row.id)
        message.success('删除成功')
        loadTasks()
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
      ...taskForm.value,
      endTime: taskForm.value.endTime ? new Date(taskForm.value.endTime).toISOString().split('T')[0] : null,
      estimatedHours: taskForm.value.estimatedHours,
      actualHours: taskForm.value.actualHours
    }
    
    if (editingTask.value) {
      await updateTask({ ...data, id: editingTask.value.id })
      message.success('更新成功')
    } else {
      await createTask(data)
      message.success('创建成功')
    }
    
    showCreateModal.value = false
    editingTask.value = null
    taskForm.value = { projectId: null, title: '', description: '', priority: 2, assigneeId: null, endTime: null, estimatedHours: null, actualHours: null }
    loadTasks()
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
  loadUsers()
  loadTasks()
})
</script>

<style scoped>
.task-list {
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
