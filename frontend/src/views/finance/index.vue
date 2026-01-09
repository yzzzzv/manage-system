<template>
  <div class="finance-page">
    <!-- 统计卡片 -->
    <n-grid :cols="4" :x-gap="16" :y-gap="16" class="stat-cards">
      <n-gi>
        <n-card class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);">
            <n-icon size="28"><WalletOutline /></n-icon>
          </div>
          <div class="stat-info">
            <span class="stat-label">总金额</span>
            <span class="stat-value">¥{{ formatMoney(overview.totalAmount) }}</span>
          </div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #10b981 0%, #34d399 100%);">
            <n-icon size="28"><CheckmarkCircleOutline /></n-icon>
          </div>
          <div class="stat-info">
            <span class="stat-label">已收定金</span>
            <span class="stat-value">¥{{ formatMoney(overview.totalDeposit) }}</span>
          </div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%);">
            <n-icon size="28"><TimeOutline /></n-icon>
          </div>
          <div class="stat-info">
            <span class="stat-label">待收款</span>
            <span class="stat-value">¥{{ formatMoney(overview.pendingAmount) }}</span>
          </div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #8b5cf6 0%, #a78bfa 100%);">
            <n-icon size="28"><FolderOutline /></n-icon>
          </div>
          <div class="stat-info">
            <span class="stat-label">项目总数</span>
            <span class="stat-value">{{ overview.projectCount }}</span>
          </div>
        </n-card>
      </n-gi>
    </n-grid>

    <!-- 图表区域 -->
    <n-card title="月度财务趋势" class="chart-card">
      <template #header-extra>
        <n-space>
          <n-date-picker
            v-model:value="filterMonth"
            type="month"
            placeholder="选择月份"
            clearable
            @update:value="handleMonthChange"
          />
        </n-space>
      </template>
      <div ref="chartRef" class="chart-container"></div>
    </n-card>

    <!-- 项目明细 -->
    <n-card title="项目金额明细" class="table-card">
      <n-data-table
        :columns="columns"
        :data="projectList"
        :pagination="{ pageSize: 10 }"
        :loading="loading"
      />
    </n-card>
  </div>
</template>

<script setup lang="ts">
import { ref, h, onMounted, onUnmounted, nextTick } from 'vue'
import { NTag, useMessage } from 'naive-ui'
import { WalletOutline, CheckmarkCircleOutline, TimeOutline, FolderOutline } from '@vicons/ionicons5'
import * as echarts from 'echarts'
import request from '@/utils/request'

const message = useMessage()

const overview = ref({
  totalAmount: 0,
  totalDeposit: 0,
  pendingAmount: 0,
  projectCount: 0
})

const monthlyData = ref<any[]>([])
const projectList = ref<any[]>([])
const loading = ref(false)
// 默认选中当前月份
const now = new Date()
const filterMonth = ref<number>(new Date(now.getFullYear(), now.getMonth(), 1).getTime())
const chartRef = ref<HTMLElement | null>(null)
let chartInstance: echarts.ECharts | null = null

const columns = [
  { title: '项目名称', key: 'name', width: 200 },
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
    title: '总金额',
    key: 'totalAmount',
    width: 120,
    render(row: any) {
      return `¥${formatMoney(row.totalAmount)}`
    }
  },
  {
    title: '定金',
    key: 'deposit',
    width: 120,
    render(row: any) {
      return `¥${formatMoney(row.deposit)}`
    }
  },
  {
    title: '待收款',
    key: 'pending',
    width: 120,
    render(row: any) {
      const pending = Number(row.pending) || 0
      return h('span', { style: { color: pending > 0 ? '#f59e0b' : '#10b981' } }, `¥${formatMoney(pending)}`)
    }
  },
  { title: '创建时间', key: 'createTime', width: 160 }
]

function formatMoney(value: number | string) {
  const num = Number(value) || 0
  return num.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

async function loadOverview() {
  try {
    const res = await request.get('/statistics/finance/overview')
    overview.value = res.data || {}
  } catch (error) {
    console.error('加载财务概览失败', error)
  }
}

async function loadMonthlyData(year?: number, month?: number) {
  try {
    const params: any = {}
    if (year && month) {
      params.year = year
      params.month = month
    }
    const res = await request.get('/statistics/finance/monthly', { params })
    monthlyData.value = res.data || []
    renderChart()
  } catch (error) {
    console.error('加载月度数据失败', error)
  }
}

async function loadProjectList(year?: number, month?: number) {
  try {
    loading.value = true
    const params: any = {}
    if (year && month) {
      params.year = year
      params.month = month
    }
    const res = await request.get('/statistics/finance/projects', { params })
    projectList.value = res.data || []
  } catch (error) {
    console.error('加载项目列表失败', error)
  } finally {
    loading.value = false
  }
}

function handleMonthChange(value: number | null) {
  if (value) {
    const date = new Date(value)
    const year = date.getFullYear()
    const month = date.getMonth() + 1
    loadMonthlyData(year, month)
    loadProjectList(year, month)
  } else {
    // 清空时默认查询当前月
    const now = new Date()
    filterMonth.value = new Date(now.getFullYear(), now.getMonth(), 1).getTime()
    loadMonthlyData(now.getFullYear(), now.getMonth() + 1)
    loadProjectList(now.getFullYear(), now.getMonth() + 1)
  }
}

function renderChart() {
  if (!chartRef.value) return
  
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }

  const months = monthlyData.value.map(item => item.month)
  const totalAmounts = monthlyData.value.map(item => Number(item.totalAmount) || 0)
  const deposits = monthlyData.value.map(item => Number(item.deposit) || 0)
  const pendings = monthlyData.value.map(item => Number(item.pending) || 0)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: function(params: any) {
        let result = `${params[0].axisValue}<br/>`
        params.forEach((item: any) => {
          result += `${item.marker}${item.seriesName}: ¥${Number(item.value).toLocaleString()}<br/>`
        })
        return result
      }
    },
    legend: {
      data: ['总金额', '定金', '待收款'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '12%',
      top: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: months,
      axisLabel: {
        rotate: 30
      }
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: (value: number) => {
          if (value >= 10000) {
            return (value / 10000) + '万'
          }
          return value
        }
      }
    },
    series: [
      {
        name: '总金额',
        type: 'bar',
        data: totalAmounts,
        itemStyle: { color: '#2563eb' }
      },
      {
        name: '定金',
        type: 'bar',
        data: deposits,
        itemStyle: { color: '#10b981' }
      },
      {
        name: '待收款',
        type: 'line',
        data: pendings,
        smooth: true,
        itemStyle: { color: '#f59e0b' },
        lineStyle: { width: 3 }
      }
    ]
  }

  chartInstance.setOption(option)
}

function handleResize() {
  chartInstance?.resize()
}

onMounted(async () => {
  const currentYear = now.getFullYear()
  const currentMonth = now.getMonth() + 1
  await Promise.all([
    loadOverview(),
    loadMonthlyData(currentYear, currentMonth),
    loadProjectList(currentYear, currentMonth)
  ])
  await nextTick()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})
</script>

<style scoped>
.finance-page {
  min-height: 100%;
}

.stat-cards {
  margin-bottom: 16px;
}

.stat-card {
  position: relative;
}

.stat-card :deep(.n-card__content) {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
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

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #333;
}

.chart-card {
  margin-bottom: 16px;
}

.chart-container {
  height: 400px;
}

.table-card {
  margin-bottom: 16px;
}
</style>
