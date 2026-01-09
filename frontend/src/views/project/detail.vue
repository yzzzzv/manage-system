<template>
  <div class="project-detail">
    <n-card v-if="project">
      <template #header>
        <div class="detail-header">
          <div class="header-info">
            <h2>{{ project.name }}</h2>
            <n-tag :type="getStatusType(project.status)">{{ project.statusName }}</n-tag>
          </div>
          <n-space>
            <n-button type="primary" @click="$router.push(`/task/board/${project.id}`)">任务看板</n-button>
          </n-space>
        </div>
      </template>

      <n-grid :cols="4" :x-gap="24">
        <n-gi>
          <div class="info-item">
            <span class="label">负责人</span>
            <span class="value">{{ project.ownerName }}</span>
          </div>
        </n-gi>
        <n-gi>
          <div class="info-item">
            <span class="label">优先级</span>
            <n-tag :type="getPriorityType(project.priority)" size="small">{{ project.priorityName }}</n-tag>
          </div>
        </n-gi>
        <n-gi>
          <div class="info-item">
            <span class="label">开始时间</span>
            <span class="value">{{ project.startTime || '-' }}</span>
          </div>
        </n-gi>
        <n-gi>
          <div class="info-item">
            <span class="label">截止时间</span>
            <span class="value">{{ project.endTime || '-' }}</span>
          </div>
        </n-gi>
      </n-grid>

      <n-divider />

      <div class="progress-section">
        <div class="progress-header">
          <span>项目进度</span>
          <span>{{ project.completedTaskCount }}/{{ project.taskCount }} 任务完成</span>
        </div>
        <n-progress type="line" :percentage="project.progress" :height="12" indicator-placement="inside" />
      </div>

      <n-divider />

      <div class="description-section">
        <h4>项目描述</h4>
        <p>{{ project.description || '暂无描述' }}</p>
      </div>
    </n-card>

    <n-card title="项目成员" class="mt-16">
      <n-space class="mb-16">
        <n-button type="primary" size="small" @click="showAddMemberModal = true">添加成员</n-button>
      </n-space>
      <n-data-table :columns="memberColumns" :data="members" :pagination="false" :bordered="false" />
    </n-card>

    <!-- 添加成员弹窗 -->
    <n-modal v-model:show="showAddMemberModal" preset="dialog" title="添加成员" style="width: 400px;">
      <n-form>
        <n-form-item label="用户ID">
          <n-input-number v-model:value="newMemberUserId" placeholder="请输入用户ID" style="width: 100%;" />
        </n-form-item>
        <n-form-item label="角色">
          <n-select v-model:value="newMemberRole" :options="roleOptions" />
        </n-form-item>
      </n-form>
      <template #action>
        <n-button @click="showAddMemberModal = false">取消</n-button>
        <n-button type="primary" @click="handleAddMember">确定</n-button>
      </template>
    </n-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, h, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { NButton, NTag, useMessage, useDialog } from 'naive-ui'
import { getProjectDetail, getProjectMembers, addProjectMember, removeProjectMember } from '@/api/project'

const route = useRoute()
const message = useMessage()
const dialog = useDialog()

const projectId = Number(route.params.id)
const project = ref<any>(null)
const members = ref<any[]>([])
const showAddMemberModal = ref(false)
const newMemberUserId = ref<number | null>(null)
const newMemberRole = ref('member')

const roleOptions = [
  { label: '管理员', value: 'admin' },
  { label: '成员', value: 'member' }
]

const memberColumns = [
  { title: '用户名', key: 'username' },
  { title: '昵称', key: 'nickname' },
  {
    title: '角色',
    key: 'role',
    render(row: any) {
      return h(NTag, { size: 'small', type: row.role === 'owner' ? 'success' : 'default' }, () => row.roleName)
    }
  },
  { title: '加入时间', key: 'joinTime' },
  {
    title: '操作',
    key: 'actions',
    render(row: any) {
      if (row.role === 'owner') return null
      return h(NButton, { size: 'small', type: 'error', onClick: () => handleRemoveMember(row) }, () => '移除')
    }
  }
]

function getStatusType(status: number) {
  const types: Record<number, any> = { 0: 'default', 1: 'warning', 2: 'success', 3: 'info' }
  return types[status] || 'default'
}

function getPriorityType(priority: number) {
  const types: Record<number, any> = { 1: 'default', 2: 'warning', 3: 'error' }
  return types[priority] || 'warning'
}

async function loadProject() {
  try {
    const res = await getProjectDetail(projectId)
    project.value = res.data
  } catch (error) {
    console.error('加载项目详情失败', error)
  }
}

async function loadMembers() {
  try {
    const res = await getProjectMembers(projectId)
    members.value = res.data || []
  } catch (error) {
    console.error('加载成员失败', error)
  }
}

async function handleAddMember() {
  if (!newMemberUserId.value) {
    message.warning('请输入用户ID')
    return
  }
  try {
    await addProjectMember(projectId, newMemberUserId.value, newMemberRole.value)
    message.success('添加成功')
    showAddMemberModal.value = false
    newMemberUserId.value = null
    loadMembers()
  } catch (error: any) {
    message.error(error.message || '添加失败')
  }
}

function handleRemoveMember(row: any) {
  dialog.warning({
    title: '确认移除',
    content: `确定要移除成员"${row.nickname || row.username}"吗？`,
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await removeProjectMember(projectId, row.userId)
        message.success('移除成功')
        loadMembers()
      } catch (error: any) {
        message.error(error.message || '移除失败')
      }
    }
  })
}

onMounted(() => {
  loadProject()
  loadMembers()
})
</script>

<style scoped>
.project-detail {
  min-height: 100%;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-info h2 {
  margin: 0;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-item .label {
  font-size: 13px;
  color: #999;
}

.info-item .value {
  font-size: 15px;
  color: #333;
}

.progress-section .progress-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 14px;
}

.description-section h4 {
  margin-bottom: 8px;
}

.description-section p {
  color: #666;
  line-height: 1.6;
}

.mt-16 { margin-top: 16px; }
.mb-16 { margin-bottom: 16px; }
</style>
