<template>
  <div class="login-container">
    <div class="login-left">
      <div class="brand">
        <div class="logo-wrap">
          <div class="logo-icon">
            <n-icon size="48"><RocketOutline /></n-icon>
          </div>
          <h1>{{ appConfig.name || '火星项目管理平台' }}</h1>
        </div>
        <p class="slogan">高效协作 · 智能管理 · 全程可控</p>
      </div>
      <div class="features">
        <div class="feature-item">
          <div class="feature-icon">
            <n-icon size="20"><CheckmarkCircle /></n-icon>
          </div>
          <div class="feature-text">
            <span class="feature-title">项目全生命周期管理</span>
            <span class="feature-desc">从立项到交付，全流程可视化管控</span>
          </div>
        </div>
        <div class="feature-item">
          <div class="feature-icon">
            <n-icon size="20"><CheckmarkCircle /></n-icon>
          </div>
          <div class="feature-text">
            <span class="feature-title">任务拆解与协作</span>
            <span class="feature-desc">看板视图拖拽管理，团队高效协同</span>
          </div>
        </div>
        <div class="feature-item">
          <div class="feature-icon">
            <n-icon size="20"><CheckmarkCircle /></n-icon>
          </div>
          <div class="feature-text">
            <span class="feature-title">财务统计与分析</span>
            <span class="feature-desc">项目收款清晰，财务状况一目了然</span>
          </div>
        </div>
        <div class="feature-item">
          <div class="feature-icon">
            <n-icon size="20"><CheckmarkCircle /></n-icon>
          </div>
          <div class="feature-text">
            <span class="feature-title">数据统计与复盘</span>
            <span class="feature-desc">多维度报表，数据驱动决策</span>
          </div>
        </div>
      </div>
      <div class="copyright">
        © 2024 {{ appConfig.shortName || '火星项目' }} · 让项目管理更简单
      </div>
    </div>
    <div class="login-right">
      <div class="login-form-wrapper">
        <div class="form-header">
          <div class="form-logo">
            <n-icon size="32" color="#2563eb"><RocketOutline /></n-icon>
          </div>
          <h2>欢迎回来</h2>
          <p>请登录您的账号</p>
        </div>
        <n-form ref="formRef" :model="formData" :rules="rules">
          <n-form-item path="username">
            <n-input
              v-model:value="formData.username"
              placeholder="请输入用户名"
              size="large"
            >
              <template #prefix>
                <n-icon :depth="3"><PersonOutline /></n-icon>
              </template>
            </n-input>
          </n-form-item>
          <n-form-item path="password">
            <n-input
              v-model:value="formData.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              show-password-on="click"
              @keyup.enter="handleLogin"
            >
              <template #prefix>
                <n-icon :depth="3"><LockClosedOutline /></n-icon>
              </template>
            </n-input>
          </n-form-item>
          <n-form-item>
            <n-button
              type="primary"
              block
              size="large"
              :loading="loading"
              @click="handleLogin"
            >
              登 录
            </n-button>
          </n-form-item>
        </n-form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useMessage, FormInst } from 'naive-ui'
import { PersonOutline, LockClosedOutline, CheckmarkCircle, RocketOutline } from '@vicons/ionicons5'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const router = useRouter()
const message = useMessage()
const userStore = useUserStore()

const formRef = ref<FormInst | null>(null)
const loading = ref(false)
const appConfig = ref({ name: '', shortName: '', version: '' })

const formData = ref({
  username: 'admin',
  password: '123456'
})

const rules = {
  username: { required: true, message: '请输入用户名', trigger: 'blur' },
  password: { required: true, message: '请输入密码', trigger: 'blur' }
}

async function loadAppConfig() {
  try {
    const res = await request.get('/config/app')
    appConfig.value = res.data || {}
  } catch (error) {
    console.error('加载配置失败', error)
  }
}

async function handleLogin() {
  try {
    await formRef.value?.validate()
    loading.value = true

    await userStore.doLogin(formData.value.username, formData.value.password)
    message.success('登录成功')
    router.push('/dashboard')
  } catch (error: any) {
    message.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadAppConfig()
})
</script>

<style scoped>
.login-container {
  display: flex;
  width: 100vw;
  height: 100vh;
}

.login-left {
  flex: 1;
  background: linear-gradient(135deg, #1e3a8a 0%, #2563eb 50%, #3b82f6 100%);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 60px 80px;
  color: white;
  position: relative;
  overflow: hidden;
}

.login-left::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -50%;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 60%);
}

.login-left::after {
  content: '';
  position: absolute;
  bottom: -30%;
  left: -30%;
  width: 60%;
  height: 60%;
  background: radial-gradient(circle, rgba(255,255,255,0.08) 0%, transparent 60%);
}

.brand {
  position: relative;
  z-index: 1;
  margin-bottom: 60px;
  text-align: center;
}

.logo-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  margin-bottom: 16px;
}

.logo-icon {
  width: 72px;
  height: 72px;
  background: rgba(255,255,255,0.2);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
}

.brand h1 {
  font-size: 36px;
  font-weight: 700;
  letter-spacing: 2px;
}

.slogan {
  font-size: 16px;
  opacity: 0.85;
  letter-spacing: 4px;
}

.features {
  display: flex;
  flex-direction: column;
  gap: 24px;
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 400px;
}

.feature-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 16px 20px;
  border-radius: 12px;
  backdrop-filter: blur(10px);
  transition: all 0.3s;
}


.feature-icon {
  width: 36px;
  height: 36px;
  background: rgba(255,255,255,0.2);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.feature-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.feature-title {
  font-size: 15px;
  font-weight: 600;
}

.feature-desc {
  font-size: 13px;
  opacity: 0.75;
}

.copyright {
  position: absolute;
  bottom: 40px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 13px;
  opacity: 0.6;
}

.login-right {
  width: 520px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(180deg, #f8fafc 0%, #f1f5f9 100%);
}

.login-form-wrapper {
  width: 400px;
  padding: 48px 40px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.08);
}

.form-header {
  text-align: center;
  margin-bottom: 36px;
}

.form-logo {
  width: 64px;
  height: 64px;
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
}

.form-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 8px;
}

.form-header p {
  font-size: 14px;
  color: #64748b;
}

.login-tips {
  margin-top: 20px;
}

.demo-account {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #64748b;
}

.demo-account strong {
  color: #2563eb;
}

:deep(.n-divider) {
  margin: 16px 0;
}

:deep(.n-divider .n-divider__title) {
  font-size: 12px;
  color: #94a3b8;
}
</style>
