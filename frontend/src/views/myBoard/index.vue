<template>
  <div class="my-board">
    <n-page-header title="我的看板" subtitle="查看分配给我的所有任务">
      <template #extra>
        <n-space>
          <n-select
            v-model:value="filterProject"
            :options="projectOptions"
            placeholder="筛选项目"
            clearable
            style="width: 200px;"
            @update:value="loadBoardData"
          />
        </n-space>
      </template>
    </n-page-header>

    <div class="board-container">
      <div 
        class="board-column" 
        v-for="(column, status) in filteredBoardData" 
        :key="status"
        @dragover.prevent
        @dragenter.prevent="handleDragEnter($event, Number(status))"
        @dragleave="handleDragLeave($event)"
        @drop="handleDrop($event, Number(status))"
        :class="['status-' + status, { 'drag-over': dragOverStatus === Number(status) }]"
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
            draggable="true"
            @dragstart="handleDragStart($event, task)"
            @dragend="handleDragEnd"
            @click="handleTaskClick(task)"
            :class="['priority-' + task.priority, { 'dragging': draggingTask?.id === task.id }]"
          >
            <div class="task-header">
              <div class="task-title">{{ task.title }}</div>
            </div>
            <div class="task-project" v-if="task.projectName">
              <n-tag size="tiny" :bordered="false">{{ task.projectName }}</n-tag>
            </div>
            <div class="task-desc" v-if="task.description">{{ task.description }}</div>
            <div class="task-meta">
              <n-tag :type="getPriorityType(task.priority)" size="small" :bordered="false">
                {{ task.priorityName }}
              </n-tag>
              <span class="task-hours" v-if="task.estimatedHours">
                <n-icon size="12"><TimeOutline /></n-icon>
                {{ task.estimatedHours }}h
              </span>
            </div>
            <div class="task-footer" v-if="task.endTime">
              <n-icon size="14"><CalendarOutline /></n-icon>
              <span>{{ task.endTime }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 任务详情弹窗 -->
    <n-drawer v-model:show="showDetailDrawer" :width="500" placement="right">
      <n-drawer-content :title="selectedTask?.title" closable>
        <div class="task-detail" v-if="selectedTask">
          <div class="detail-section">
            <h4>所属项目</h4>
            <n-tag>{{ selectedTask.projectName || '未知项目' }}</n-tag>
          </div>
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
      </n-drawer-content>
    </n-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useMessage } from 'naive-ui'
import { CalendarOutline, TimeOutline } from '@vicons/ionicons5'
import { getMyBoardData, updateTaskStatus } from '@/api/task'
import { getMyProjects } from '@/api/project'

const message = useMessage()

const boardData = ref<Record<number, any[]>>({})
const showDetailDrawer = ref(false)
const selectedTask = ref<any>(null)
const draggingTask = ref<any>(null)
const dragOverStatus = ref<number | null>(null)
const filterProject = ref<number | null>(null)
const projects = ref<any[]>([])

const projectOptions = computed(() => {
  return [
    { label: '全部项目', value: null },
    ...projects.value.map((p: any) => ({ label: p.name, value: p.id }))
  ]
})

const filteredBoardData = computed(() => {
  if (!filterProject.value) return boardData.value
  
  const filtered: Record<number, any[]> = {}
  for (const [status, tasks] of Object.entries(boardData.value)) {
    filtered[Number(status)] = (tasks as any[]).filter(t => t.projectId === filterProject.value)
  }
  return filtered
})

const statusOptions = [
  { label: '待处理', value: 0 },
  { label: '进行中', value: 1 },
  { label: '已完成', value: 2 },
  { label: '已延期', value: 3 }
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

async function loadProjects() {
  try {
    const res = await getMyProjects()
    projects.value = res.data || []
  } catch (error) {
    console.error('加载项目失败', error)
  }
}

async function loadBoardData() {
  try {
    const res = await getMyBoardData()
    boardData.value = res.data || {}
  } catch (error) {
    console.error('加载看板数据失败', error)
  }
}

function handleTaskClick(task: any) {
  selectedTask.value = { ...task }
  showDetailDrawer.value = true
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
  loadProjects()
  loadBoardData()
})
</script>

<style scoped>
.my-board {
  min-height: calc(100vh - 112px);
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ed 100%);
  padding: 0 0 24px 0;
  margin: -24px;
  padding: 24px;
}

.board-container {
  display: flex;
  gap: 20px;
  margin-top: 24px;
  overflow-x: auto;
  padding: 4px 4px 16px 4px;
}

.board-column {
  flex: 0 0 300px;
  background: #ffffff;
  border-radius: 12px;
  padding: 0;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
}

.board-column:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.column-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  border-radius: 12px 12px 0 0;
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
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.dot-status-0 { background: #909399; }
.dot-status-1 { background: #2563eb; }
.dot-status-2 { background: #10b981; }
.dot-status-3 { background: #f59e0b; }

.column-title {
  font-weight: 600;
  font-size: 15px;
  color: #333;
}

.column-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 400px;
  padding: 16px;
}

.task-card {
  background: white;
  border-radius: 10px;
  padding: 14px;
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
  width: 4px;
  border-radius: 10px 0 0 10px;
}

.task-card.priority-1::before { background: #10b981; }
.task-card.priority-2::before { background: #f59e0b; }
.task-card.priority-3::before { background: #ef4444; }

.task-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
  border-color: #d0d0d0;
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 6px;
}

.task-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  line-height: 1.4;
  flex: 1;
}

.task-project {
  margin-bottom: 8px;
}

.task-desc {
  font-size: 12px;
  color: #888;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
}

.task-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.task-hours {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #666;
}

.task-footer {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #999;
  padding-top: 8px;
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

/* 拖拽样式 */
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
  min-height: 450px;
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
</style>
