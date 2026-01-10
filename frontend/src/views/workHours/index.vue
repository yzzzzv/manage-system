<template>
  <div class="work-hours-page">
    <!-- 概览卡片 -->
    <div class="overview-cards">
      <n-card class="stat-card">
        <div class="stat-item">
          <div class="stat-value">{{ overview.totalEstimatedHours || 0 }}h</div>
          <div class="stat-label">总预估工时</div>
        </div>
      </n-card>
      <n-card class="stat-card">
        <div class="stat-item">
          <div class="stat-value">{{ overview.totalActualHours || 0 }}h</div>
          <div class="stat-label">总实际工时</div>
        </div>
      </n-card>
      <n-card class="stat-card">
        <div class="stat-item">
          <div class="stat-value" :class="{ 'text-danger': overview.hoursDifference > 0, 'text-success': overview.hoursDifference < 0 }">
            {{ overview.hoursDifference > 0 ? '+' : '' }}{{ overview.hoursDifference || 0 }}h
          </div>
          <div class="stat-label">工时偏差</div>
        </div>
      </n-card>
      <n-card class="stat-card">
        <div class="stat-item">
          <div class="stat-value">{{ overview.taskCount || 0 }}</div>
          <div class="stat-label">任务总数</div>
        </div>
      </n-card>
      <n-card class="stat-card">
        <div class="stat-item">
          <div class="stat-value text-success">{{ overview.completedTaskCount || 0 }}</div>
          <div class="stat-label">已完成任务</div>
        </div>
      </n-card>
    </div>

    <!-- 数据表格 -->
    <div class="data-section">
      <n-tabs type="card" animated>
        <n-tab-pane name="member" tab="按成员统计">
          <n-data-table
            :columns="memberColumns"
            :data="memberData"
            :loading="loading"
            :bordered="false"
          />
        </n-tab-pane>
        <n-tab-pane name="project" tab="按项目统计">
          <n-data-table
            :columns="projectColumns"
            :data="projectData"
            :loading="loading"
            :bordered="false"
          />
        </n-tab-pane>
      </n-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, h, onMounted } from 'vue'
import { NTag, NProgress } from 'naive-ui'
import { getWorkHoursOverview, getWorkHoursByMember, getWorkHoursByProject } from '@/api/statistics'

const loading = ref(false)
const overview = ref<any>({})
const memberData = ref<any[]>([])
const projectData = ref<any[]>([])

const memberColumns = [
  { title: '成员', key: 'name', width: 150 },
  { title: '任务数', key: 'taskCount', width: 100 },
  { 
    title: '预估工时', 
    key: 'estimatedHours', 
    width: 120,
    render(row: any) { return `${row.estimatedHours || 0}h` }
  },
  { 
    title: '实际工时', 
    key: 'actualHours', 
    width: 120,
    render(row: any) { return `${row.actualHours || 0}h` }
  },
  {
    title: '工时偏差',
    key: 'difference',
    width: 120,
    render(row: any) {
      const diff = row.difference || 0
      const type = diff > 0 ? 'error' : diff < 0 ? 'success' : 'default'
      return h(NTag, { type, size: 'small' }, () => `${diff > 0 ? '+' : ''}${diff}h`)
    }
  },
  {
    title: '效率',
    key: 'efficiency',
    width: 150,
    render(row: any) {
      if (!row.estimatedHours || row.estimatedHours === 0) return '-'
      const ratio = Math.min(100, Math.round((row.actualHours / row.estimatedHours) * 100))
      const status = ratio <= 100 ? 'success' : 'error'
      return h(NProgress, { 
        percentage: Math.min(ratio, 100), 
        type: 'line', 
        status,
        showIndicator: true
      })
    }
  }
]

const projectColumns = [
  { title: '项目名称', key: 'projectName', width: 200 },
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
  { title: '任务数', key: 'taskCount', width: 80 },
  { title: '已完成', key: 'completedCount', width: 80 },
  { 
    title: '预估工时', 
    key: 'estimatedHours', 
    width: 100,
    render(row: any) { return `${row.estimatedHours || 0}h` }
  },
  { 
    title: '实际工时', 
    key: 'actualHours', 
    width: 100,
    render(row: any) { return `${row.actualHours || 0}h` }
  },
  {
    title: '工时偏差',
    key: 'difference',
    width: 100,
    render(row: any) {
      const diff = row.difference || 0
      const type = diff > 0 ? 'error' : diff < 0 ? 'success' : 'default'
      return h(NTag, { type, size: 'small' }, () => `${diff > 0 ? '+' : ''}${diff}h`)
    }
  }
]

async function loadOverview() {
  try {
    const res = await getWorkHoursOverview()
    overview.value = res.data || {}
  } catch (error) {
    console.error('加载概览数据失败', error)
  }
}

async function loadMemberData() {
  try {
    const res = await getWorkHoursByMember()
    memberData.value = res.data || []
  } catch (error) {
    console.error('加载成员数据失败', error)
  }
}

async function loadProjectData() {
  try {
    const res = await getWorkHoursByProject()
    projectData.value = res.data || []
  } catch (error) {
    console.error('加载项目数据失败', error)
  }
}

async function loadData() {
  loading.value = true
  try {
    await Promise.all([loadOverview(), loadMemberData(), loadProjectData()])
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.work-hours-page {
  min-height: 100%;
}

.overview-cards {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  text-align: center;
}

.stat-item {
  padding: 8px 0;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #2563eb;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.text-danger {
  color: #ef4444 !important;
}

.text-success {
  color: #10b981 !important;
}

.data-section {
  background: white;
  border-radius: 8px;
  padding: 16px;
}

@media (max-width: 1200px) {
  .overview-cards {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .overview-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
