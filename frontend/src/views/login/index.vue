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
        成都火星网络科技有限公司版权所有 © 2026-2030
      </div>
    </div>
    <div class="login-right">
      <div class="flip-card" :class="{ 'is-flipped': isRegisterMode }">
        <!-- 登录面 -->
        <div class="flip-card-front">
          <div class="login-form-wrapper">
            <div class="form-header">

              <h2>欢迎回来</h2>
              <p>请登录您的账号</p>
            </div>
            <n-form ref="loginFormRef" :model="loginData" :rules="loginRules">
              <n-form-item path="username">
                <n-input
                  v-model:value="loginData.username"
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
                  v-model:value="loginData.password"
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
            <div class="switch-mode">
              <span>还没有账号？</span>
              <n-button text type="primary" @click="switchMode">立即注册</n-button>
            </div>
          </div>
        </div>
        
        <!-- 注册面 -->
        <div class="flip-card-back">
          <div class="login-form-wrapper">
            <div class="form-header">

              <h2>欢迎注册</h2>
              <p>创建您的新账号</p>
            </div>
            <n-form ref="registerFormRef" :model="registerData" :rules="registerRules">
              <n-form-item path="username">
                <n-input
                  v-model:value="registerData.username"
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
                  v-model:value="registerData.password"
                  type="password"
                  placeholder="请输入密码"
                  size="large"
                  show-password-on="click"
                >
                  <template #prefix>
                    <n-icon :depth="3"><LockClosedOutline /></n-icon>
                  </template>
                </n-input>
              </n-form-item>
              <n-form-item path="confirmPassword">
                <n-input
                  v-model:value="registerData.confirmPassword"
                  type="password"
                  placeholder="请确认密码"
                  size="large"
                  show-password-on="click"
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
                  @click="handleRegister"
                >
                  注 册
                </n-button>
              </n-form-item>
            </n-form>
            <div class="switch-mode">
              <span>已有账号?</span>
              <n-button text type="primary" @click="switchMode">立即登录</n-button>
            </div>
          </div>
        </div>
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
import { register } from '@/api/auth'
import request from '@/utils/request'

const router = useRouter()
const message = useMessage()
const userStore = useUserStore()

const loginFormRef = ref<FormInst | null>(null)
const registerFormRef = ref<FormInst | null>(null)
const loading = ref(false)
const appConfig = ref({ name: '', shortName: '', version: '' })
const isRegisterMode = ref(false)

const loginData = ref({
  username: 'admin',
  password: '123456'
})

const registerData = ref({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: ''
})

const loginRules = {
  username: { required: true, message: '请输入用户名', trigger: 'blur' },
  password: { required: true, message: '请输入密码', trigger: 'blur' }
}

const validatePasswordSame = (rule: any, value: string) => {
  if (value !== registerData.value.password) {
    return new Error('两次输入的密码不一致')
  }
  return true
}

const registerRules = {
  username: { required: true, message: '请输入用户名', trigger: 'blur' },
  password: { required: true, message: '请输入密码', trigger: 'blur' },
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validatePasswordSame, trigger: ['blur', 'input'] }
  ]
}

async function loadAppConfig() {
  try {
    const res = await request.get('/config/app')
    appConfig.value = res.data || {}
  } catch (error) {
    console.error('加载配置失败', error)
  }
}

function switchMode() {
  isRegisterMode.value = !isRegisterMode.value
}

async function handleLogin() {
  try {
    await loginFormRef.value?.validate()
    loading.value = true

    await userStore.doLogin(loginData.value.username, loginData.value.password)
    message.success('登录成功')
    router.push('/dashboard')
  } catch (error: any) {
    message.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  try {
    await registerFormRef.value?.validate()
    loading.value = true

    await register({
      username: registerData.value.username,
      password: registerData.value.password,
      nickname: registerData.value.nickname
    })
    
    message.success('注册成功，请登录')
    // 清空注册表单
    registerData.value = {
      username: '',
      password: '',
      confirmPassword: '',
      nickname: ''
    }
    // 切换回登录模式
    isRegisterMode.value = false
  } catch (error: any) {
    message.error(error.message || '注册失败')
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
  box-shadow: inset 0 0 100px rgba(0,0,0,0.1);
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
  background: rgba(255,255,255,0.25);
  border: 2px solid rgba(255,255,255,0.3);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
  box-shadow: 0 8px 32px rgba(0,0,0,0.1);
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
  background: rgba(255,255,255,0.25);
  border: 1px solid rgba(255,255,255,0.3);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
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
  perspective: 1000px;
}

.flip-card {
  width: 400px;
  height: 520px;
  position: relative;
  transform-style: preserve-3d;
  transition: transform 0.6s;
}

.flip-card.is-flipped {
  transform: rotateY(180deg);
}

.flip-card-front,
.flip-card-back {
  position: absolute;
  width: 100%;
  height: 100%;
  backface-visibility: hidden;
  -webkit-backface-visibility: hidden;
}

.flip-card-back {
  transform: rotateY(180deg);
}

.login-form-wrapper {
  width: 100%;
  height: 100%;
  padding: 32px 40px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.1), 0 0 1px rgba(0,0,0,0.1);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid rgba(0,0,0,0.04);
}

.form-header {
  text-align: center;
  margin-bottom: 24px;
  flex-shrink: 0;
}

/* 注册表单头部间距调整 */
.flip-card-back .form-header {
  margin-bottom: 12px;
}

.form-logo {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  border: 2px solid #bfdbfe;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.1);
}

.form-header h2 {
  font-size: 22px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 6px;
}

.form-header p {
  font-size: 13px;
  color: #64748b;
}

.switch-mode {
  text-align: center;
  margin-top: 12px;
  font-size: 13px;
  color: #64748b;
}

/* 注册表单切换模式间距调整 */
.flip-card-back .switch-mode {
  margin-top: 6px;
}

/* 登录表单样式 */
:deep(.flip-card-front .n-form-item) {
  margin-bottom: 20px;
}

:deep(.flip-card-front .n-form-item:last-child) {
  margin-bottom: 0;
  margin-top: 8px;
}

/* 注册表单样式 - 紧凑布局 */
:deep(.flip-card-back .n-form-item) {
  margin-bottom: 8px;
}

:deep(.flip-card-back .n-form-item:last-child) {
  margin-bottom: 0;
  margin-top: 2px;
}

/* 输入框样式优化 */
:deep(.n-input) {
  transition: all 0.3s;
}

:deep(.n-input:hover) {
  border-color: #93c5fd;
}

:deep(.n-input.n-input--focus) {
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.08);
}

/* 按钮样式优化 */
:deep(.n-button--primary) {
  background: linear-gradient(135deg, #2563eb 0%, #1e40af 100%);
  border: none;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
  transition: all 0.3s;
}

:deep(.n-button--primary:hover) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(37, 99, 235, 0.4);
}

:deep(.n-button--primary:active) {
  transform: translateY(0);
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
