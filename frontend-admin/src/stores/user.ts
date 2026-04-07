import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User } from '@/types'
import { getCurrentUser } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref<string | null>(localStorage.getItem('token'))
  const user = ref<User | null>(null)
  const initialized = ref(false)

  const isLoggedIn = computed(() => !!token.value && !!user.value)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')
  const isTechnician = computed(() => user.value?.role === 'TECHNICIAN')

  function setToken(newToken: string) {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  function setUser(newUser: User) {
    user.value = newUser
  }

  function logout() {
    token.value = null
    user.value = null
    localStorage.removeItem('token')
  }

  // 初始化：如果有token，获取用户信息
  async function init() {
    if (initialized.value) return
    initialized.value = true
    
    if (token.value) {
      try {
        const res = await getCurrentUser()
        user.value = res.data
      } catch (error) {
        // token无效，静默清除（不显示错误消息，因为可能是正常的token过期）
        token.value = null
        user.value = null
        localStorage.removeItem('token')
      }
    }
  }

  return {
    token,
    user,
    isLoggedIn,
    isAdmin,
    isTechnician,
    initialized,
    setToken,
    setUser,
    logout,
    init
  }
})
