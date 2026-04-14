<template>
  <div class="dashboard">

    <n-grid :cols="4" :x-gap="16" :y-gap="16">
      <n-gi>
        <n-card class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <span class="stat-label">项目总数</span>
              <span class="stat-value">{{ dashboardData.projectCount || 0 }}</span>
            </div>
            <div class="stat-icon" style="background: #2563eb;">
              <n-icon size="24"><FolderOutline /></n-icon>
            </div>
          </div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <span class="stat-label">进行中项目</span>
              <span class="stat-value">{{ dashboardData.projectInProgress || 0 }}</span>
            </div>
            <div class="stat-icon" style="background: #f59e0b;">
              <n-icon size="24"><TimeOutline /></n-icon>
            </div>
          </div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <span class="stat-label">我的任务</span>
              <span class="stat-value">{{ dashboardData.taskTotal || 0 }}</span>
            </div>
            <div class="stat-icon" style="background: #10b981;">
              <n-icon size="24"><ListOutline /></n-icon>
            </div>
          </div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <span class="stat-label">待处理任务</span>
              <span class="stat-value">{{ dashboardData.taskPending || 0 }}</span>
            </div>
            <div class="stat-icon" style="background: #ef4444;">
              <n-icon size="24"><AlertCircleOutline /></n-icon>
            </div>
          </div>
        </n-card>
      </n-gi>
    </n-grid>

    <!-- 非管理员收益统计卡片 -->
    <n-grid v-if="!isAdmin" :cols="4" :x-gap="16" :y-gap="16" class="mb-16">
      <n-gi>
        <n-card class="stat-card income-card">
          <div class="stat-content">
            <div class="stat-info">
              <span class="stat-label">总收益</span>
              <span class="stat-value income-value">¥{{ dashboardData.totalIncome ? Number(dashboardData.totalIncome).toLocaleString() : '0.00' }}</span>
            </div>
            <div class="stat-icon" style="background: #ef4444;">
              <n-icon size="24"><WalletOutline /></n-icon>
            </div>
          </div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card class="stat-card income-card">
          <div class="stat-content">
            <div class="stat-info">
              <span class="stat-label">已结算</span>
              <span class="stat-value income-value">¥{{ dashboardData.settledIncome ? Number(dashboardData.settledIncome).toLocaleString() : '0.00' }}</span>
            </div>
            <div class="stat-icon" style="background: #10b981;">
              <n-icon size="24"><CheckmarkCircleOutline /></n-icon>
            </div>
          </div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card class="stat-card income-card">
          <div class="stat-content">
            <div class="stat-info">
              <span class="stat-label">待结算</span>
              <span class="stat-value income-value">¥{{ dashboardData.pendingIncome ? Number(dashboardData.pendingIncome).toLocaleString() : '0.00' }}</span>
            </div>
            <div class="stat-icon" style="background: #f59e0b;">
              <n-icon size="24"><TimeOutline /></n-icon>
            </div>
          </div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card class="stat-card income-card">
          <div class="stat-content">
            <div class="stat-info">
              <span class="stat-label">本月收益</span>
              <span class="stat-value income-value">¥{{ dashboardData.monthIncome ? Number(dashboardData.monthIncome).toLocaleString() : '0.00' }}</span>
            </div>
            <div class="stat-icon" style="background: #8b5cf6;">
              <n-icon size="24"><CalendarOutline /></n-icon>
            </div>
          </div>
        </n-card>
      </n-gi>
    </n-grid>

    <!-- 消息通知卡片 -->
    <n-card title="最新消息" class="mt-16">
      <template #header-extra>
        <n-button text type="primary" @click="showAllNotices">查看全部</n-button>
      </template>
      <n-spin :show="noticeLoading">
        <n-empty v-if="notices.length === 0" description="暂无消息" />
        <div v-else class="notice-list">
          <div
            v-for="notice in notices.slice(0, 5)"
            :key="notice.id"
            class="notice-item"
            :class="{ 'is-unread': notice.isRead === 0 }"
            @click="handleMarkAsRead(notice.id)"
          >
            <div class="notice-title">
              <n-tag :type="getNoticeType(notice.type)" size="small">
                {{ getNoticeTypeName(notice.type) }}
              </n-tag>
              <span class="notice-text">{{ notice.title }}</span>
            </div>
            <div class="notice-content">{{ notice.content }}</div>
            <div class="notice-meta">
              <span class="notice-time">{{ formatTime(notice.createTime) }}</span>
              <n-tag v-if="notice.isRead === 0" type="success" size="small">未读</n-tag>
            </div>
          </div>
        </div>
      </n-spin>
    </n-card>

    <n-grid :cols="2" :x-gap="16" :y-gap="16" class="mt-16">
      <n-gi>
        <n-card title="任务状态分布">
          <div ref="taskChartRef" style="height: 300px;"></div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card title="项目状态分布">
          <div ref="projectChartRef" style="height: 300px;"></div>
        </n-card>
      </n-gi>
    </n-grid>

    <n-card title="我的任务" class="mt-16">
      <n-data-table
        :columns="taskColumns"
        :data="myTasks"
        :pagination="false"
        :bordered="false"
      />
    </n-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, h, computed } from 'vue'
import { useRouter } from 'vue-router'
import { NTag } from 'naive-ui'
import {
  FolderOutline,
  TimeOutline,
  ListOutline,
  AlertCircleOutline,
  WalletOutline,
  CheckmarkCircleOutline,
  CalendarOutline
} from '@vicons/ionicons5'
import * as echarts from 'echarts'
import { getDashboardData, getTaskStatus, getProjectStatus } from '@/api/statistics'
import { getMyTasks } from '@/api/task'
import { getNotices, markAsRead } from '@/api/notice'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const dashboardData = ref<any>({})
const myTasks = ref<any[]>([])
const notices = ref<any[]>([])
const noticeLoading = ref(false)
const taskChartRef = ref<HTMLElement | null>(null)
const projectChartRef = ref<HTMLElement | null>(null)

// 判断是否为管理员
const isAdmin = computed(() => userStore.hasRole('admin'))

const taskColumns = [
  { title: '任务名称', key: 'title' },
  { title: '所属项目', key: 'projectName' },
  {
    title: '状态',
    key: 'status',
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
  { title: '截止时间', key: 'endTime' }
]

async function loadDashboardData() {
  try {
    const res = await getDashboardData()
    dashboardData.value = res.data
  } catch (error) {
    console.error('加载仪表盘数据失败', error)
  }
}

async function loadMyTasks() {
  try {
    const res = await getMyTasks()
    myTasks.value = res.data?.slice(0, 5) || []
  } catch (error) {
    console.error('加载任务失败', error)
  }
}

async function loadTaskChart() {
  try {
    const res = await getTaskStatus()
    const data = res.data || []
    
    if (taskChartRef.value) {
      const chart = echarts.init(taskChartRef.value)
      chart.setOption({
        tooltip: { trigger: 'item' },
        legend: { bottom: 0 },
        series: [{
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: { show: false },
          emphasis: {
            label: { show: true, fontSize: 16, fontWeight: 'bold' }
          },
          data: data.map((item: any) => ({
            name: item.name,
            value: item.count
          }))
        }],
        color: ['#94a3b8', '#f59e0b', '#10b981', '#ef4444']
      })
    }
  } catch (error) {
    console.error('加载任务图表失败', error)
  }
}

async function loadProjectChart() {
  try {
    const res = await getProjectStatus()
    const data = res.data || []
    
    if (projectChartRef.value) {
      const chart = echarts.init(projectChartRef.value)
      chart.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: {
          type: 'category',
          data: data.map((item: any) => item.name)
        },
        yAxis: { type: 'value' },
        series: [{
          type: 'bar',
          data: data.map((item: any) => item.count),
          itemStyle: {
            borderRadius: [8, 8, 0, 0],
            color: '#2563eb'
          }
        }]
      })
    }
  } catch (error) {
    console.error('加载项目图表失败', error)
  }
}

async function loadNotices() {
  try {
    noticeLoading.value = true
    const res = await getNotices({ isRead: 0 })
    notices.value = res.data || []
  } catch (error) {
    console.error('加载消息列表失败', error)
  } finally {
    noticeLoading.value = false
  }
}

async function handleMarkAsRead(id: number) {
  try {
    await markAsRead(id)
    await Promise.all([loadNotices()])
  } catch (error) {
    console.error('标记已读失败', error)
  }
}

function showAllNotices() {
  const event = new MouseEvent('click', {
    bubbles: true,
    cancelable: true
  })
  document.querySelector('.header-right .n-badge')?.dispatchEvent(event)
}

function getNoticeType(type: number) {
  const typeMap: Record<number, any> = {
    1: 'info',
    2: 'warning',
    3: 'error',
    4: 'success'
  }
  return typeMap[type] || 'default'
}

function getNoticeTypeName(type: number) {
  const nameMap: Record<number, string> = {
    1: '通知',
    2: '警告',
    3: '错误',
    4: '成功'
  }
  return nameMap[type] || '消息'
}

function formatTime(time: string) {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour

  if (diff < minute) {
    return '刚刚'
  } else if (diff < hour) {
    return `${Math.floor(diff / minute)}分钟前`
  } else if (diff < day) {
    return `${Math.floor(diff / hour)}小时前`
  } else if (diff < 7 * day) {
    return `${Math.floor(diff / day)}天前`
  } else {
    return date.toLocaleDateString('zh-CN')
  }
}

onMounted(() => {
  loadDashboardData()
  loadMyTasks()
  loadTaskChart()
  loadProjectChart()
  loadNotices()
})
</script>

<style scoped>
.dashboard {
  min-height: 100%;
}

.stat-card {
  background: white;
}

.stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.mt-16 {
  margin-top: 16px;
}

.mb-16 {
  margin-top: 16px;
}



.income-value {
  color: #333 !important;
  font-weight: 700 !important;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notice-item {
  padding: 12px;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.notice-item:hover {
  background: #f5f7fa;
  border-color: #2563eb;
}

.notice-item.is-unread {
  background: #e6f4ff;
  border-color: #2563eb;
}

.notice-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.notice-text {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.notice-content {
  font-size: 13px;
  color: #666;
  margin-bottom: 8px;
  line-height: 1.5;
}

.notice-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
}
</style>
