<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <h1>社区报修系统</h1>
        <p>居民端登录</p>
      </div>
      
      <el-form ref="formRef" :model="form" :rules="rules" class="login-form">
        <el-form-item prop="username">
          <el-input 
            v-model="form.username" 
            placeholder="请输入用户名"
            prefix-icon="User"
            size="large"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="form.password" 
            type="password" 
            placeholder="请输入密码"
            prefix-icon="Lock"
            size="large"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            size="large" 
            :loading="loading"
            class="login-btn"
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="login-footer">
        <span>还没有账号？</span>
        <router-link to="/register">立即注册</router-link>
        <span class="divider">|</span>
        <router-link to="/forgot-password">忘记密码</router-link>
      </div>

      <el-divider>其他登录入口</el-divider>
      
      <div class="role-links">
        <a :href="adminUrl" class="role-link admin-link">
          <el-icon><Setting /></el-icon>
          <span>管理员/维修人员登录</span>
        </a>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Setting } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import { authApi } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

// 管理后台地址（同域名不同端口或路径）
const adminUrl = computed(() => {
  const host = window.location.hostname
  // 开发环境使用5174端口，生产环境使用8082端口
  if (window.location.port === '5173') {
    return `http://${host}:5174/login`
  }
  return `http://${host}:8082/login`
})

const form = reactive({
  username: '',
  password: ''
})

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      const res = await authApi.login(form)
      userStore.setToken(res.token)
      userStore.setUser(res.user)
      
      ElMessage.success('登录成功')
      
      const redirect = route.query.redirect as string
      router.push(redirect || '/home')
    } catch (error) {
      // 错误已在拦截器中处理
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped lang="scss">
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--color-bg-main) 0%, #E8E8E8 100%);
  padding: var(--spacing-md);
}

.login-card {
  width: 100%;
  max-width: 400px;
  background: var(--color-bg-card);
  border-radius: var(--border-radius-lg);
  box-shadow: var(--shadow-lg);
  padding: var(--spacing-xl);
}

.login-header {
  text-align: center;
  margin-bottom: var(--spacing-xl);
  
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

.login-form {
  .el-form-item {
    margin-bottom: var(--spacing-lg);
  }
}

.login-btn {
  width: 100%;
}

.login-footer {
  text-align: center;
  color: var(--color-text-secondary);
  
  a {
    color: var(--color-primary);
    text-decoration: none;
    margin-left: var(--spacing-xs);
    
    &:hover {
      text-decoration: underline;
    }
  }
  
  .divider {
    margin: 0 var(--spacing-sm);
    color: var(--color-border);
  }
}

.role-links {
  display: flex;
  justify-content: center;
  
  .role-link {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 10px 20px;
    border-radius: var(--border-radius-md);
    text-decoration: none;
    font-size: 14px;
    transition: all 0.3s;
    
    &.admin-link {
      color: #10B981;
      background: rgba(16, 185, 129, 0.1);
      
      &:hover {
        background: rgba(16, 185, 129, 0.2);
      }
    }
  }
}
</style>
