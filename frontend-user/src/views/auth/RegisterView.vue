<template>
  <div class="register-container">
    <div class="register-card">
      <div class="register-header">
        <h1>社区报修系统</h1>
        <p>居民注册</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" class="register-form" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input 
            v-model="form.username" 
            placeholder="请输入用户名（4-20位，字母开头）"
            maxlength="20"
          />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input 
            v-model="form.phone" 
            placeholder="请输入手机号"
            maxlength="11"
          />
        </el-form-item>

        <el-form-item label="验证码" prop="code">
          <div class="code-input">
            <el-input 
              v-model="form.code" 
              placeholder="请输入验证码"
              maxlength="6"
            />
            <el-button 
              type="primary" 
              :disabled="countdown > 0 || !isPhoneValid"
              :loading="sendingCode"
              @click="sendCode"
            >
              {{ countdown > 0 ? `${countdown}秒后重发` : '获取验证码' }}
            </el-button>
          </div>
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input 
            v-model="form.password" 
            type="password" 
            placeholder="请输入密码（6-20位）"
            show-password
          />
        </el-form-item>
        
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input 
            v-model="form.confirmPassword" 
            type="password" 
            placeholder="请再次输入密码"
            show-password
          />
        </el-form-item>
        
        <el-form-item label="真实姓名" prop="realName">
          <el-input 
            v-model="form.realName" 
            placeholder="请输入真实姓名"
          />
        </el-form-item>
        
        <el-form-item label="住址" prop="address">
          <el-input 
            v-model="form.address" 
            placeholder="请输入住址（如：A栋1单元101室）"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            size="large" 
            :loading="loading"
            class="register-btn"
            @click="handleRegister"
          >
            注册
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="register-footer">
        <span>已有账号？</span>
        <router-link to="/login">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { authApi } from '@/api/auth'

const router = useRouter()

const formRef = ref<FormInstance>()
const loading = ref(false)
const sendingCode = ref(false)
const countdown = ref(0)
let countdownTimer: number | null = null

const form = reactive({
  username: '',
  phone: '',
  code: '',
  password: '',
  confirmPassword: '',
  realName: '',
  address: ''
})

const isPhoneValid = computed(() => /^1[3-9]\d{9}$/.test(form.phone))

const validateConfirmPassword = (rule: any, value: string, callback: any) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 20, message: '用户名长度必须在4-20位之间', trigger: 'blur' },
    { pattern: /^[a-zA-Z][a-zA-Z0-9_]*$/, message: '用户名必须以字母开头，只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度必须在6-20位之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入住址', trigger: 'blur' }
  ]
}

const sendCode = async () => {
  if (!isPhoneValid.value) {
    ElMessage.warning('请输入正确的手机号')
    return
  }
  
  sendingCode.value = true
  try {
    await authApi.sendCode({ phone: form.phone, type: 'REGISTER' })
    ElMessage.success('验证码已发送')
    
    // 开始倒计时
    countdown.value = 60
    countdownTimer = window.setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        if (countdownTimer) {
          clearInterval(countdownTimer)
          countdownTimer = null
        }
      }
    }, 1000)
  } catch (error) {
    // 错误已在拦截器中处理
  } finally {
    sendingCode.value = false
  }
}

const handleRegister = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      await authApi.register({
        username: form.username,
        phone: form.phone,
        code: form.code,
        password: form.password,
        realName: form.realName,
        address: form.address
      })
      
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } catch (error) {
      // 错误已在拦截器中处理
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped lang="scss">
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--color-bg-main) 0%, #E8E8E8 100%);
  padding: var(--spacing-md);
}

.register-card {
  width: 100%;
  max-width: 400px;
  background: var(--color-bg-card);
  border-radius: var(--border-radius-lg);
  box-shadow: var(--shadow-lg);
  padding: var(--spacing-xl);
}

.register-header {
  text-align: center;
  margin-bottom: var(--spacing-lg);
  
  h1 {
    font-size: 24px;
    color: var(--color-primary);
    margin: 0 0 var(--spacing-sm);
  }
  
  p {
    color: var(--color-text-secondary);
    margin: 0;
  }
}

.register-form {
  .el-form-item {
    margin-bottom: var(--spacing-md);
  }
  
  .code-input {
    display: flex;
    gap: 12px;
    
    .el-input {
      flex: 1;
    }
    
    .el-button {
      width: 120px;
      flex-shrink: 0;
    }
  }
}

.register-btn {
  width: 100%;
}

.register-footer {
  text-align: center;
  color: var(--color-text-secondary);
  margin-top: var(--spacing-md);
  
  a {
    color: var(--color-primary);
    text-decoration: none;
    margin-left: var(--spacing-xs);
    
    &:hover {
      text-decoration: underline;
    }
  }
}
</style>
