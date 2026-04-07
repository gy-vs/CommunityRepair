import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User } from '@/types'
import { authApi } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref<string | null>(localStorage.getItem('token'))
  const user = ref<User | null>(null)
  const initialized = ref(false)

  const isLoggedIn = computed(() => !!token.value && !!user.value)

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

  function updateUserInfo(info: Partial<User>) {
    if (user.value) {
      user.value = { ...user.value, ...info }
    }
  }

  // 初始化：如果有token，获取用户信息
  async function init() {
    if (initialized.value) return
    initialized.value = true
    
    if (token.value) {
      try {
        const userData = await authApi.getCurrentUser()
        user.value = userData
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
    initialized,
    setToken,
    setUser,
    logout,
    updateUserInfo,
    init
  }
})
