<template>
  <div class="forgot-password-container">
    <el-card class="forgot-password-card">
      <template #header>
        <div class="card-header">
          <h2>找回密码</h2>
          <el-steps :active="step" simple class="password-steps">
            <el-step title="验证手机" />
            <el-step title="验证码" />
            <el-step title="新密码" />
          </el-steps>
        </div>
      </template>

      <!-- 步骤1: 输入手机号 -->
      <div v-if="step === 1" class="step-content">
        <el-form ref="phoneFormRef" :model="phoneForm" :rules="phoneRules" label-width="0">
          <el-form-item prop="phone">
            <el-input v-model="phoneForm.phone" placeholder="请输入注册手机号" size="large" prefix-icon="Phone" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" :loading="sending" style="width: 100%" @click="sendCode">
              获取验证码
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 步骤2: 输入验证码 -->
      <div v-if="step === 2" class="step-content">
        <el-form ref="codeFormRef" :model="codeForm" :rules="codeRules" label-width="0">
          <p class="hint-text">验证码已发送至 {{ phoneForm.phone }}</p>
          <el-form-item prop="code">
            <el-input v-model="codeForm.code" placeholder="请输入6位验证码" size="large" maxlength="6" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" :loading="verifying" style="width: 100%" @click="verifyCode">
              验证
            </el-button>
          </el-form-item>
          <div class="resend-row">
            <el-button v-if="countdown > 0" text disabled>{{ countdown }}秒后可重新发送</el-button>
            <el-button v-else text type="primary" :loading="sending" @click="resendCode">重新发送验证码</el-button>
          </div>
        </el-form>
      </div>

      <!-- 步骤3: 设置新密码 -->
      <div v-if="step === 3" class="step-content">
        <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="0">
          <el-form-item prop="newPassword">
            <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码（至少6位）" size="large" show-password />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="确认新密码" size="large" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" :loading="resetting" style="width: 100%" @click="resetPassword">
              重置密码
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="back-link">
        <router-link to="/login">返回登录</router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { sendResetCode, verifyResetCode, resetPassword as resetPasswordApi } from '@/api/auth'

const router = useRouter()
const step = ref(1)
const sending = ref(false)
const verifying = ref(false)
const resetting = ref(false)
const countdown = ref(0)
const resetToken = ref('')
let countdownTimer: number | null = null

const phoneFormRef = ref<FormInstance>()
const codeFormRef = ref<FormInstance>()
const passwordFormRef = ref<FormInstance>()

const phoneForm = reactive({ phone: '' })
const codeForm = reactive({ code: '' })
const passwordForm = reactive({ newPassword: '', confirmPassword: '' })

const phoneRules: FormRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ]
}

const codeRules: FormRules = {
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ]
}

const passwordRules: FormRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: (_rule, value, callback) => {
      if (value !== passwordForm.newPassword) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }, trigger: 'blur' }
  ]
}

const startCountdown = () => {
  countdown.value = 60
  countdownTimer = window.setInterval(() => {
    countdown.value--
    if (countdown.value <= 0 && countdownTimer) {
      clearInterval(countdownTimer)
      countdownTimer = null
    }
  }, 1000)
}

const sendCode = async () => {
  const valid = await phoneFormRef.value?.validate()
  if (!valid) return
  
  sending.value = true
  try {
    await sendResetCode(phoneForm.phone)
    ElMessage.success('验证码已发送')
    step.value = 2
    startCountdown()
  } catch (error: any) {
    // 错误已在拦截器中处理
  } finally {
    sending.value = false
  }
}

const resendCode = async () => {
  sending.value = true
  try {
    await sendResetCode(phoneForm.phone)
    ElMessage.success('验证码已发送')
    startCountdown()
  } catch (error: any) {
    // 错误已在拦截器中处理
  } finally {
    sending.value = false
  }
}

const verifyCode = async () => {
  const valid = await codeFormRef.value?.validate()
  if (!valid) return
  
  verifying.value = true
  try {
    const res = await verifyResetCode(phoneForm.phone, codeForm.code)
    resetToken.value = res.data
    step.value = 3
  } catch (error: any) {
    // 错误已在拦截器中处理
  } finally {
    verifying.value = false
  }
}

const resetPassword = async () => {
  const valid = await passwordFormRef.value?.validate()
  if (!valid) return
  
  resetting.value = true
  try {
    await resetPasswordApi(resetToken.value, passwordForm.newPassword)
    ElMessage.success('密码重置成功，请重新登录')
    router.push('/login')
  } catch (error: any) {
    // 错误已在拦截器中处理
  } finally {
    resetting.value = false
  }
}

onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})
</script>

<style scoped lang="scss">
.forgot-password-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-main);
  padding: 20px;
}

.forgot-password-card {
  width: 100%;
  max-width: 420px;

  .card-header {
    text-align: center;
    h2 { margin: 0 0 20px; color: var(--color-text-primary); }
    
    .password-steps {
      :deep(.el-step__title) {
        white-space: nowrap;
        font-size: 13px;
      }
    }
  }

  .step-content {
    padding: 20px 0;
  }

  .hint-text {
    text-align: center;
    color: var(--color-text-secondary);
    margin-bottom: 20px;
  }

  .resend-row {
    text-align: center;
  }

  .back-link {
    text-align: center;
    margin-top: 16px;
    a { color: var(--color-primary); text-decoration: none; }
  }
}
</style>
