import request from './request'
import type { LoginRequest, RegisterRequest, User } from '@/types'

export interface LoginResponse {
  token: string
  user: User
}

export const authApi = {
  login(data: LoginRequest): Promise<LoginResponse> {
    return request.post('/auth/login', { ...data, clientType: 'user' })
  },

  register(data: RegisterRequest): Promise<User> {
    return request.post('/auth/register', data)
  },

  getCurrentUser(): Promise<User> {
    return request.get('/auth/current-user')
  },

  // 发送验证码（支持注册和密码重置）
  sendCode(data: { phone: string; type: 'REGISTER' | 'PASSWORD_RESET' }): Promise<void> {
    return request.post('/auth/send-code', data)
  },

  // 发送密码重置验证码
  sendResetCode(phone: string): Promise<void> {
    return request.post('/auth/password/send-code', { phone })
  },

  // 验证验证码
  verifyResetCode(phone: string, code: string): Promise<string> {
    return request.post('/auth/password/verify-code', { phone, code })
  },

  // 重置密码
  resetPassword(resetToken: string, newPassword: string): Promise<void> {
    return request.post('/auth/password/reset', { resetToken, newPassword })
  }
}
