import request from './request'
import type { LoginRequest, ApiResult, User } from '@/types'

export function login(data: LoginRequest): Promise<ApiResult<{ token: string; user: User }>> {
  return request.post('/auth/login', { ...data, clientType: 'admin' })
}

export function getCurrentUser(): Promise<ApiResult<User>> {
  return request.get('/auth/current-user')
}

export function logout(): Promise<ApiResult<void>> {
  return request.post('/auth/logout')
}

// 发送密码重置验证码
export function sendResetCode(phone: string): Promise<ApiResult<void>> {
  return request.post('/auth/password/send-code', { phone })
}

// 验证验证码
export function verifyResetCode(phone: string, code: string): Promise<ApiResult<string>> {
  return request.post('/auth/password/verify-code', { phone, code })
}

// 重置密码
export function resetPassword(resetToken: string, newPassword: string): Promise<ApiResult<void>> {
  return request.post('/auth/password/reset', { resetToken, newPassword })
}
