import axios from 'axios'
import type { AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import router from '@/router'
import type { ApiResult } from '@/types'

const request: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response: AxiosResponse<ApiResult>) => {
    // 处理blob响应（文件下载）
    if (response.config.responseType === 'blob') {
      return response.data
    }
    const { code, message, data } = response.data
    
    if (code === 200) {
      return data
    }
    
    ElMessage.error(message || '请求失败')
    return Promise.reject(new Error(message))
  },
  (error) => {
    const userStore = useUserStore()
    const { status, data } = error.response || {}
    
    switch (status) {
      case 401:
        // 只有在已初始化后才显示消息和跳转
        if (userStore.initialized) {
          userStore.logout()
          router.push('/login')
          ElMessage.error('登录已过期，请重新登录')
        }
        break
      case 403:
        ElMessage.error('无权限访问')
        break
      case 400:
        ElMessage.error(data?.message || '请求参数错误')
        break
      default:
        ElMessage.error(data?.message || '系统错误，请稍后重试')
    }
    
    return Promise.reject(error)
  }
)

export default request
