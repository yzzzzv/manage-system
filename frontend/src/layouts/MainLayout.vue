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
          <n-badge :value="unreadCount" :hidden="unreadCount === 0" style="margin-right: 16px; cursor: pointer;" @click="showNoticeModal = true">
            <n-icon size="20" color="#666"><NotificationsOutline /></n-icon>
          </n-badge>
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

    <!-- 消息通知弹窗 -->
    <n-modal v-model:show="showNoticeModal" preset="dialog" title="消息通知" style="width: 600px;" :close-on-esc="false">
      <div class="notice-modal">
        <div class="notice-header">
          <n-tabs v-model:value="noticeTab" type="line" animated>
            <n-tab-pane name="all" tab="全部消息" />
            <n-tab-pane name="unread" tab="未读消息" />
            <n-tab-pane name="read" tab="已读消息" />
          </n-tabs>
          <n-button text type="primary" @click="handleMarkAllAsRead" :disabled="unreadCount === 0">
            全部已读
          </n-button>
        </div>
        <n-spin :show="noticeLoading">
          <div class="notice-list">
            <n-empty v-if="notices.length === 0" description="暂无消息" />
            <div v-else class="notice-items">
              <div
                v-for="notice in notices"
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
          </div>
        </n-spin>
      </div>
      <template #action>
        <n-button @click="showNoticeModal = false">关闭</n-button>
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
  TimeOutline,
  NotificationsOutline
} from '@vicons/ionicons5'
import { useUserStore } from '@/stores/user'
import { getUnreadCount, getNotices, markAsRead, markAllAsRead } from '@/api/notice'

const router = useRouter()
const route = useRoute()
const message = useMessage()
const userStore = useUserStore()

const collapsed = ref(false)
const appConfig = ref({ name: '', shortName: '', version: '' })
const showPasswordModal = ref(false)
const passwordForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })
const passwordLoading = ref(false)
const showNoticeModal = ref(false)
const noticeTab = ref('all')
const unreadCount = ref(0)
const notices = ref<any[]>([])
const noticeLoading = ref(false)

function renderIcon(icon: any) {
  return () => h(NIcon, null, { default: () => h(icon) })
}

// 图标映射
const iconMap: Record<string, any> = {
  'HomeOutline': HomeOutline,
  'DashboardOutlined': HomeOutline,
  'FolderOutline': FolderOutline,
  'ProjectOutlined': FolderOutline,
  'ListOutline': ListOutline,
  'UnorderedListOutlined': ListOutline,
  'GridOutline': GridOutline,
  'TeamOutlined': GridOutline,
  'TimeOutline': TimeOutline,
  'StatsChartOutline': StatsChartOutline,
  'BarChartOutlined': StatsChartOutline,
  'WalletOutline': WalletOutline,
  'SettingsOutline': SettingsOutline,
  'PersonOutline': PersonOutline,
  'PeopleOutline': PeopleOutline,
  'MenuOutline': MenuOutline
}

// 动态构建菜单
const menuOptions = computed(() => {
  if (!userStore.userInfo?.menus) return []
  
  const buildMenu = (menus: any[]): any[] => {
    return menus
      .filter(menu => {
        // 过滤掉需要参数的菜单项（如 /task/board, /project/detail/:id）
        // 这些页面只能通过其他入口跳转
        const path = menu.path || ''
        // 过滤掉没有对应页面的菜单（如 /member，目前没有独立的成员管理页面）
        return !path.includes(':') && path !== '/task/board' && path !== '/member'
      })
      .map(menu => {
        // 生成菜单 key，保留完整路径但移除前导斜杠
        let menuKey = menu.path?.substring(1) || `menu-${menu.id}`
        
        const menuItem: any = {
          label: menu.name,
          key: menuKey,
          icon: renderIcon(iconMap[menu.icon] || HomeOutline)
        }
        
        if (menu.children && menu.children.length > 0) {
          const filteredChildren = buildMenu(menu.children)
          if (filteredChildren.length > 0) {
            menuItem.children = filteredChildren
          }
        }
        
        return menuItem
      })
  }
  
  return buildMenu(userStore.userInfo.menus)
})

const userOptions = [
  { label: '修改密码', key: 'password', icon: renderIcon(KeyOutline) },
  { label: '退出登录', key: 'logout', icon: renderIcon(LogOutOutline) }
]

const activeKey = computed(() => {
  const path = route.path
  
  // 处理系统管理子菜单
  if (path.startsWith('/system/user')) return 'system/user'
  if (path.startsWith('/system/role')) return 'system/role'
  if (path.startsWith('/system/menu')) return 'system/menu'
  
  // 其他菜单，移除前导斜杠
  return path.substring(1) || 'dashboard'
})

const breadcrumbs = computed(() => {
  const matched = route.matched.filter(item => item.meta?.title)
  return matched.map(item => ({
    path: item.path,
    title: item.meta?.title as string
  }))
})

function handleMenuSelect(key: string) {
  // 从用户菜单中查找对应的路径
  const findPath = (menus: any[], targetKey: string): string | null => {
    for (const menu of menus) {
      const menuKey = menu.path?.substring(1)
      if (menuKey === targetKey) {
        return menu.path
      }
      if (menu.children && menu.children.length > 0) {
        const childPath = findPath(menu.children, targetKey)
        if (childPath) return childPath
      }
    }
    return null
  }
  
  if (userStore.userInfo?.menus) {
    const path = findPath(userStore.userInfo.menus, key)
    if (path) {
      router.push(path)
    }
  }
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

async function loadUnreadCount() {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data?.count || 0
  } catch (error) {
    console.error('加载未读消息数量失败', error)
  }
}

async function loadNotices() {
  try {
    noticeLoading.value = true
    const params: any = {}
    if (noticeTab.value === 'unread') {
      params.isRead = 0
    } else if (noticeTab.value === 'read') {
      params.isRead = 1
    }
    const res = await getNotices(params)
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
    await Promise.all([loadUnreadCount(), loadNotices()])
  } catch (error) {
    console.error('标记已读失败', error)
  }
}

async function handleMarkAllAsRead() {
  try {
    await markAllAsRead()
    await Promise.all([loadUnreadCount(), loadNotices()])
  } catch (error) {
    console.error('全部标记已读失败', error)
  }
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

watch(noticeTab, () => {
  loadNotices()
})

watch(showNoticeModal, (val) => {
  if (val) {
    loadNotices()
  }
})

onMounted(async () => {
  loadAppConfig()
  loadUnreadCount()
  if (!userStore.userInfo) {
    await userStore.fetchUserInfo()
  }
  // 每 30 秒刷新一次未读消息数
  setInterval(loadUnreadCount, 30000)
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
  overflow: hidden;
  height: calc(100vh - 64px);
}

.notice-modal {
  max-height: 500px;
  display: flex;
  flex-direction: column;
}

.notice-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.notice-list {
  flex: 1;
  overflow-y: auto;
}

.notice-items {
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
