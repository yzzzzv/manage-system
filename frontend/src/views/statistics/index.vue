<template>
  <div class="statistics">
    <n-grid :cols="2" :x-gap="16" :y-gap="16">
      <n-gi>
        <n-card title="任务完成率">
          <div ref="taskRateChartRef" style="height: 300px;"></div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card title="项目状态分布">
          <div ref="projectStatusChartRef" style="height: 300px;"></div>
        </n-card>
      </n-gi>
      <n-gi :span="2">
        <n-card title="成员任务分布">
          <div ref="memberTaskChartRef" style="height: 300px;"></div>
        </n-card>
      </n-gi>
    </n-grid>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import { getTaskStatus, getProjectStatus, getMemberTasks } from '@/api/statistics'

const taskRateChartRef = ref<HTMLElement | null>(null)
const projectStatusChartRef = ref<HTMLElement | null>(null)
const memberTaskChartRef = ref<HTMLElement | null>(null)

async function loadTaskRateChart() {
  try {
    const res = await getTaskStatus()
    const data = res.data || []
    
    if (taskRateChartRef.value) {
      const chart = echarts.init(taskRateChartRef.value)
      chart.setOption({
        tooltip: { trigger: 'item' },
        legend: { bottom: 0 },
        series: [{
          type: 'pie',
          radius: ['40%', '70%'],
          itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
          label: { show: true, formatter: '{b}: {c}' },
          data: data.map((item: any) => ({
            name: item.name,
            value: item.count
          }))
        }],
        color: ['#94a3b8', '#f59e0b', '#10b981', '#ef4444']
      })
    }
  } catch (error) {
    console.error('加载图表失败', error)
  }
}

async function loadProjectStatusChart() {
  try {
    const res = await getProjectStatus()
    const data = res.data || []
    
    if (projectStatusChartRef.value) {
      const chart = echarts.init(projectStatusChartRef.value)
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
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#2563eb' },
              { offset: 1, color: '#60a5fa' }
            ])
          }
        }]
      })
    }
  } catch (error) {
    console.error('加载图表失败', error)
  }
}

async function loadMemberTaskChart() {
  try {
    const res = await getMemberTasks()
    const data = res.data || []
    
    if (memberTaskChartRef.value) {
      const chart = echarts.init(memberTaskChartRef.value)
      chart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { bottom: 0 },
        xAxis: {
          type: 'category',
          data: data.map((item: any) => item.name)
        },
        yAxis: { type: 'value' },
        series: [
          {
            name: '任务总数',
            type: 'bar',
            data: data.map((item: any) => item.taskCount),
            itemStyle: { color: '#2563eb' }
          },
          {
            name: '已完成',
            type: 'bar',
            data: data.map((item: any) => item.completedCount),
            itemStyle: { color: '#10b981' }
          }
        ]
      })
    }
  } catch (error) {
    console.error('加载图表失败', error)
  }
}

onMounted(() => {
  loadTaskRateChart()
  loadProjectStatusChart()
  loadMemberTaskChart()
})
</script>

<style scoped>
.statistics {
  min-height: 100%;
}
</style>
