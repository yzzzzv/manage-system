<template>
  <div class="task-board">
    <n-page-header title="任务看板" @back="$router.push('/project/list')">
      <template #subtitle>
        {{ projectName }}
      </template>
      <template #extra>
        <n-button type="primary" @click="handleShowCreateModal">新建任务</n-button>
      </template>
    </n-page-header>

    <div class="board-container">
      <div 
        class="board-column" 
        v-for="(column, status) in boardData" 
        :key="status"
        :class="['status-' + status]"
      >
        <div class="column-header" :class="'header-status-' + status">
          <div class="column-title-wrap">
            <span class="status-dot" :class="'dot-status-' + status"></span>
            <span class="column-title">{{ getStatusName(Number(status)) }}</span>
          </div>
          <n-badge :value="column.length" :max="99" :color="getStatusColor(Number(status))" />
        </div>
        <div class="column-content">
          <n-empty v-if="column.length === 0" description="暂无任务" size="small" />
          <div
            class="task-card"
            v-for="task in column"
            :key="task.id"
            @click="handleTaskClick(task)"
            :class="['priority-' + task.priority]"
          >
            <div class="task-title">{{ task.title }}</div>
            <div class="task-desc" v-if="task.description">{{ task.description }}</div>
            <div class="task-meta">
              <n-tag :type="getPriorityType(task.priority)" size="small" :bordered="false">
                {{ task.priorityName }}
              </n-tag>
              <n-avatar v-if="task.assigneeName" round size="small" class="task-avatar" :title="task.assigneeName">
                {{ task.assigneeName?.charAt(0) }}
              </n-avatar>
              <span v-else class="no-assignee">未分配</span>
            </div>
            <div class="task-footer" v-if="task.endTime">
              <n-icon size="14"><CalendarOutline /></n-icon>
              <span>{{ task.endTime }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 新建任务弹窗 -->
    <n-modal v-model:show="showCreateModal" preset="dialog" title="新建任务" style="width: 500px;">
      <n-form ref="formRef" :model="taskForm" :rules="formRules" label-placement="left" label-width="80">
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
      </n-form>
      <template #action>
        <n-button @click="showCreateModal = false">取消</n-button>
        <n-button type="primary" @click="handleCreateTask">确定</n-button>
      </template>
    </n-modal>

    <!-- 任务详情弹窗 -->
    <n-drawer v-model:show="showDetailDrawer" :width="500" placement="right">
      <n-drawer-content :title="selectedTask?.title" closable>
        <div class="task-detail" v-if="selectedTask">
          <div class="detail-section">
            <h4>状态</h4>
            <n-select
              v-model:value="selectedTask.status"
              :options="statusOptions"
              @update:value="handleStatusUpdate"
            />
          </div>
          <div class="detail-section">
            <h4>优先级</h4>
            <n-tag :type="getPriorityType(selectedTask.priority)">{{ selectedTask.priorityName }}</n-tag>
          </div>
          <div class="detail-section">
            <h4>负责人</h4>
            <span>{{ selectedTask.assigneeName || '未分配' }}</span>
          </div>
          <div class="detail-section">
            <h4>截止时间</h4>
            <span>{{ selectedTask.endTime || '未设置' }}</span>
          </div>
          <div class="detail-section">
            <h4>预估工时</h4>
            <span>{{ selectedTask.estimatedHours ? selectedTask.estimatedHours + '小时' : '未设置' }}</span>
          </div>
          <div class="detail-section">
            <h4>实际工时</h4>
            <span>{{ selectedTask.actualHours ? selectedTask.actualHours + '小时' : '未设置' }}</span>
          </div>
          <div class="detail-section">
            <h4>描述</h4>
            <p>{{ selectedTask.description || '暂无描述' }}</p>
          </div>
        </div>
        <template #footer>
          <n-button type="error" @click="handleDeleteTask">删除任务</n-button>
        </template>
      </n-drawer-content>
    </n-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useMessage, useDialog, FormInst } from 'naive-ui'
import { CalendarOutline } from '@vicons/ionicons5'
import { getBoardData, createTask, updateTaskStatus, deleteTask } from '@/api/task'
import { getProjectDetail } from '@/api/project'
import { getUserList } from '@/api/system'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const message = useMessage()
const dialog = useDialog()
const userStore = useUserStore()

// 判断是否为管理员
const isAdmin = computed(() => userStore.hasRole('admin'))

// 获取项目 ID，如果不存在则跳转回项目列表
const projectIdParam = route.query.projectId || route.params.projectId
if (!projectIdParam || isNaN(Number(projectIdParam))) {
  message.error('项目 ID 不存在，将跳转回项目列表')
  router.push('/project/list')
}
const projectId = Number(projectIdParam)
const projectName = ref('')
const boardData = ref<Record<number, any[]>>({})
const showCreateModal = ref(false)
const showDetailDrawer = ref(false)
const selectedTask = ref<any>(null)
const formRef = ref<FormInst | null>(null)
const draggingTask = ref<any>(null)
const dragOverStatus = ref<number | null>(null)
const users = ref<any[]>([])
const userOptions = ref<any[]>([])

const taskForm = ref({
  title: '',
  description: '',
  priority: 2,
  assigneeId: null as number | null,
  endTime: null as number | null,
  estimatedHours: null as number | null
})

const formRules = {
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

function getStatusName(status: number) {
  const names: Record<number, string> = {
    0: '待处理',
    1: '进行中',
    2: '已完成',
    3: '已延期'
  }
  return names[status] || '未知'
}

function getPriorityType(priority: number) {
  const types: Record<number, any> = { 1: 'default', 2: 'warning', 3: 'error' }
  return types[priority] || 'warning'
}

function getStatusColor(status: number) {
  const colors: Record<number, string> = {
    0: '#909399',
    1: '#2563eb',
    2: '#10b981',
    3: '#f59e0b'
  }
  return colors[status] || '#909399'
}

async function loadProject() {
  try {
    const res = await getProjectDetail(projectId)
    projectName.value = res.data?.name || ''
  } catch (error) {
    console.error('加载项目失败', error)
  }
}

async function loadBoardData() {
  try {
    const res = await getBoardData(projectId)
    boardData.value = res.data || {}
  } catch (error) {
    console.error('加载看板数据失败', error)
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

function handleTaskClick(task: any) {
  selectedTask.value = { ...task }
  showDetailDrawer.value = true
}

function handleShowCreateModal() {
  // 非管理员默认设置负责人为当前用户
  if (!isAdmin.value) {
    const currentUserId = userStore.userInfo?.id
    if (currentUserId) {
      taskForm.value.assigneeId = currentUserId
    }
  }
  showCreateModal.value = true
}

async function handleCreateTask() {
  try {
    await formRef.value?.validate()
    await createTask({
      projectId,
      title: taskForm.value.title,
      description: taskForm.value.description,
      priority: taskForm.value.priority,
      assigneeId: taskForm.value.assigneeId,
      endTime: taskForm.value.endTime ? new Date(taskForm.value.endTime).toISOString().split('T')[0] : null,
      estimatedHours: taskForm.value.estimatedHours
    })
    message.success('创建成功')
    showCreateModal.value = false
    taskForm.value = { title: '', description: '', priority: 2, assigneeId: null, endTime: null, estimatedHours: null }
    loadBoardData()
  } catch (error: any) {
    if (error.message) {
      message.error(error.message)
    }
  }
}

async function handleStatusUpdate(status: number) {
  try {
    await updateTaskStatus(selectedTask.value.id, status)
    message.success('状态更新成功')
    loadBoardData()
  } catch (error: any) {
    message.error(error.message || '更新失败')
  }
}

function handleDeleteTask() {
  dialog.warning({
    title: '确认删除',
    content: '确定要删除这个任务吗？',
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await deleteTask(selectedTask.value.id)
        message.success('删除成功')
        showDetailDrawer.value = false
        loadBoardData()
      } catch (error: any) {
        message.error(error.message || '删除失败')
      }
    }
  })
}

// 拖拽相关方法
function handleDragStart(event: DragEvent, task: any) {
  draggingTask.value = task
  if (event.dataTransfer) {
    event.dataTransfer.effectAllowed = 'move'
    event.dataTransfer.setData('text/plain', task.id.toString())
  }
}

function handleDragEnd() {
  draggingTask.value = null
  dragOverStatus.value = null
}

function handleDragEnter(event: DragEvent, status: number) {
  if (draggingTask.value && draggingTask.value.status !== status) {
    dragOverStatus.value = status
  }
}

function handleDragLeave(event: DragEvent) {
  const relatedTarget = event.relatedTarget as HTMLElement
  const currentTarget = event.currentTarget as HTMLElement
  if (!currentTarget.contains(relatedTarget)) {
    dragOverStatus.value = null
  }
}

async function handleDrop(event: DragEvent, targetStatus: number) {
  event.preventDefault()
  dragOverStatus.value = null
  
  if (!draggingTask.value) return
  
  const task = draggingTask.value
  if (task.status === targetStatus) return
  
  try {
    await updateTaskStatus(task.id, targetStatus)
    message.success('任务状态更新成功')
    loadBoardData()
  } catch (error: any) {
    message.error(error.message || '状态更新失败')
  }
}

onMounted(() => {
  loadProject()
  loadUsers()
  loadBoardData()
})
</script>

<style scoped>
.task-board {
  height: 100%;
  background: #f8f9fa;
  padding: 24px;
  margin: -24px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.board-container {
  display: flex;
  gap: 20px;
  margin-top: 20px;
  overflow-x: auto;
  overflow-y: hidden;
  padding: 4px 4px 4px 4px;
  flex: 1;
  min-height: 0;
}

.board-column {
  flex: 0 0 260px;
  background: #ffffff;
  border-radius: 10px;
  padding: 0;
  box-shadow: 0 1px 8px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.board-column:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.column-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 14px;
  border-bottom: 1px solid #f0f0f0;
  border-radius: 10px 10px 0 0;
}

.header-status-0 { background: linear-gradient(135deg, #f8f9fa 0%, #f1f3f4 100%); }
.header-status-1 { background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%); }
.header-status-2 { background: linear-gradient(135deg, #ecfdf5 0%, #d1fae5 100%); }
.header-status-3 { background: linear-gradient(135deg, #fffbeb 0%, #fef3c7 100%); }

.column-title-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.dot-status-0 { background: #909399; }
.dot-status-1 { background: #2563eb; }
.dot-status-2 { background: #10b981; }
.dot-status-3 { background: #f59e0b; }

.column-title {
  font-weight: 600;
  font-size: 14px;
  color: #333;
}

.column-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex: 1;
  padding: 12px;
  overflow-y: auto;
  overflow-x: hidden;
}

.task-card {
  background: white;
  border-radius: 8px;
  padding: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
  border: 1px solid #eee;
  position: relative;
  overflow: hidden;
}

.task-card::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  border-radius: 8px 0 0 8px;
}

.task-card.priority-1::before { background: #10b981; }
.task-card.priority-2::before { background: #f59e0b; }
.task-card.priority-3::before { background: #ef4444; }

.task-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border-color: #d0d0d0;
}

.task-title {
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 6px;
  color: #333;
  line-height: 1.4;
  word-break: break-word;
}

.task-desc {
  font-size: 12px;
  color: #888;
  margin-bottom: 6px;
  line-height: 1.4;
  word-break: break-word;
  overflow-wrap: break-word;
}

.task-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
  gap: 8px;
}

.no-assignee {
  font-size: 12px;
  color: #999;
}

.task-avatar {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
  color: white;
  font-size: 12px;
}

.task-footer {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: #999;
  padding-top: 4px;
  border-top: 1px dashed #f0f0f0;
}

.task-detail .detail-section {
  margin-bottom: 20px;
}

.task-detail .detail-section h4 {
  margin-bottom: 8px;
  font-size: 13px;
  color: #666;
}

/* 拖拽样式 - 已禁用 */
.task-card.dragging {
  opacity: 0.6;
  transform: rotate(3deg) scale(1.02);
  box-shadow: 0 12px 28px rgba(37, 99, 235, 0.25);
}

.board-column.drag-over {
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.05) 0%, rgba(37, 99, 235, 0.1) 100%);
  border: 2px dashed #2563eb;
  box-shadow: 0 0 20px rgba(37, 99, 235, 0.15);
}

.board-column.drag-over .column-content {
  flex: 1;
}

.task-card[draggable="true"] {
  cursor: grab;
}

.task-card[draggable="true"]:active {
  cursor: grabbing;
}

/* 空状态样式 */
:deep(.n-empty) {
  padding: 40px 0;
}

/* 自定义滚动条样式 */
.column-content::-webkit-scrollbar {
  width: 6px;
}

.column-content::-webkit-scrollbar-track {
  background: transparent;
}

.column-content::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.1);
  border-radius: 3px;
}

.column-content::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.2);
}

.board-container::-webkit-scrollbar {
  height: 0;
  display: none;
}

.board-container::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.05);
  border-radius: 4px;
}

.board-container::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.15);
  border-radius: 4px;
}

.board-container::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.25);
}
</style>
