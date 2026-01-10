<template>
  <n-layout class="main-layout" has-sider>
    <n-layout-sider
      bordered
      collapse-mode="width"
      :collapsed-width="64"
      :width="220"
      :collapsed="collapsed"
      show-trigger
      @collapse="collapsed = true"
      @expand="collapsed = false"
    >
      <div class="logo">
        <n-icon v-if="collapsed" size="24" color="#2563eb"><RocketOutline /></n-icon>
        <template v-else>
          <n-icon size="20" color="#2563eb"><RocketOutline /></n-icon>
          <span>{{ appConfig.shortName || '火星项目' }}</span>
        </template>
      </div>
      <n-menu
        :collapsed="collapsed"
        :collapsed-width="64"
        :options="menuOptions"
        :value="activeKey"
        @update:value="handleMenuSelect"
      />
    </n-layout-sider>
    <n-layout>
      <n-layout-header bordered class="header">
        <div class="header-left">
          <n-breadcrumb>
            <n-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
              {{ item.title }}
            </n-breadcrumb-item>
          </n-breadcrumb>
        </div>
        <div class="header-right">
          <n-dropdown :options="userOptions" @select="handleUserSelect">
            <div class="user-info">
              <n-avatar round size="small">
                {{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}
              </n-avatar>
              <span class="username">{{ userStore.userInfo?.nickname || '用户' }}</span>
            </div>
          </n-dropdown>
        </div>
      </n-layout-header>
      <n-layout-content class="content">
        <router-view />
      </n-layout-content>
    </n-layout>

    <!-- 修改密码弹窗 -->
    <n-modal v-model:show="showPasswordModal" preset="dialog" title="修改密码" style="width: 400px;">
      <n-form label-placement="left" label-width="80">
        <n-form-item label="原密码">
          <n-input v-model:value="passwordForm.oldPassword" type="password" placeholder="请输入原密码" />
        </n-form-item>
        <n-form-item label="新密码">
          <n-input v-model:value="passwordForm.newPassword" type="password" placeholder="请输入新密码" />
        </n-form-item>
        <n-form-item label="确认密码">
          <n-input v-model:value="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" />
        </n-form-item>
      </n-form>
      <template #action>
        <n-button @click="showPasswordModal = false">取消</n-button>
        <n-button type="primary" :loading="passwordLoading" @click="handleChangePassword">确定</n-button>
      </template>
    </n-modal>
  </n-layout>
</template>

<script setup lang="ts">
import { ref, computed, h, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { NIcon, useMessage } from 'naive-ui'
import request from '@/utils/request'
import {
  HomeOutline,
  FolderOutline,
  ListOutline,
  StatsChartOutline,
  SettingsOutline,
  PersonOutline,
  PeopleOutline,
  MenuOutline,
  LogOutOutline,
  WalletOutline,
  RocketOutline,
  KeyOutline,
  GridOutline,
  TimeOutline
} from '@vicons/ionicons5'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const message = useMessage()
const userStore = useUserStore()

const collapsed = ref(false)
const appConfig = ref({ name: '', shortName: '', version: '' })
const showPasswordModal = ref(false)
const passwordForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })
const passwordLoading = ref(false)

function renderIcon(icon: any) {
  return () => h(NIcon, null, { default: () => h(icon) })
}

const menuOptions = [
  {
    label: '仪表盘',
    key: 'dashboard',
    icon: renderIcon(HomeOutline)
  },
  {
    label: '项目管理',
    key: 'project',
    icon: renderIcon(FolderOutline)
  },
  {
    label: '任务管理',
    key: 'task',
    icon: renderIcon(ListOutline)
  },
  {
    label: '我的看板',
    key: 'my-board',
    icon: renderIcon(GridOutline)
  },
  {
    label: '工时统计',
    key: 'work-hours',
    icon: renderIcon(TimeOutline)
  },
  {
    label: '数据统计',
    key: 'statistics',
    icon: renderIcon(StatsChartOutline)
  },
  {
    label: '财务统计',
    key: 'finance',
    icon: renderIcon(WalletOutline)
  },
  {
    label: '系统管理',
    key: 'system',
    icon: renderIcon(SettingsOutline),
    children: [
      {
        label: '用户管理',
        key: 'system-user',
        icon: renderIcon(PersonOutline)
      },
      {
        label: '角色管理',
        key: 'system-role',
        icon: renderIcon(PeopleOutline)
      },
      {
        label: '菜单管理',
        key: 'system-menu',
        icon: renderIcon(MenuOutline)
      }
    ]
  }
]

const userOptions = [
  { label: '修改密码', key: 'password', icon: renderIcon(KeyOutline) },
  { label: '退出登录', key: 'logout', icon: renderIcon(LogOutOutline) }
]

const activeKey = computed(() => {
  const path = route.path
  if (path.startsWith('/system/user')) return 'system-user'
  if (path.startsWith('/system/role')) return 'system-role'
  if (path.startsWith('/system/menu')) return 'system-menu'
  if (path.startsWith('/project')) return 'project'
  if (path.startsWith('/task')) return 'task'
  if (path.startsWith('/my-board')) return 'my-board'
  if (path.startsWith('/work-hours')) return 'work-hours'
  if (path.startsWith('/statistics')) return 'statistics'
  if (path.startsWith('/finance')) return 'finance'
  return 'dashboard'
})

const breadcrumbs = computed(() => {
  const matched = route.matched.filter(item => item.meta?.title)
  return matched.map(item => ({
    path: item.path,
    title: item.meta?.title as string
  }))
})

function handleMenuSelect(key: string) {
  const routes: Record<string, string> = {
    'dashboard': '/dashboard',
    'project': '/project',
    'task': '/task',
    'my-board': '/my-board',
    'work-hours': '/work-hours',
    'statistics': '/statistics',
    'finance': '/finance',
    'system-user': '/system/user',
    'system-role': '/system/role',
    'system-menu': '/system/menu'
  }
  router.push(routes[key] || '/')
}

async function handleUserSelect(key: string) {
  if (key === 'logout') {
    await userStore.doLogout()
    message.success('已退出登录')
    router.push('/login')
  } else if (key === 'password') {
    passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
    showPasswordModal.value = true
  }
}

async function handleChangePassword() {
  if (!passwordForm.value.oldPassword || !passwordForm.value.newPassword) {
    message.warning('请填写完整信息')
    return
  }
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    message.warning('两次密码输入不一致')
    return
  }
  try {
    passwordLoading.value = true
    await request.post('/auth/change-password', {
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })
    message.success('密码修改成功')
    showPasswordModal.value = false
  } catch (error: any) {
    message.error(error.message || '修改失败')
  } finally {
    passwordLoading.value = false
  }
}

async function loadAppConfig() {
  try {
    const res = await request.get('/config/app')
    appConfig.value = res.data || {}
  } catch (error) {
    console.error('加载配置失败', error)
  }
}

onMounted(async () => {
  loadAppConfig()
  if (!userStore.userInfo) {
    await userStore.fetchUserInfo()
  }
})
</script>

<style scoped>
.main-layout {
  height: 100vh;
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 18px;
  font-weight: bold;
  color: #2563eb;
  border-bottom: 1px solid #f0f0f0;
}

.header {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

.header-left {
  display: flex;
  align-items: center;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 8px;
  transition: background 0.2s;
}

.user-info:hover {
  background: #f5f5f5;
}

.username {
  font-size: 14px;
}

.content {
  padding: 24px;
  background: #f5f7fa;
  overflow: auto;
}
</style>
