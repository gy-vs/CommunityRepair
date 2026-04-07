import request from './request'
import type { ApiResult, PageResult, User, CreateTechnicianRequest } from '@/types'

interface UserQueryParams {
  current?: number
  size?: number
  role?: string
  keyword?: string
  status?: number
}

// 获取用户列表
export function getUsers(params: UserQueryParams): Promise<ApiResult<PageResult<User>>> {
  return request.get('/users', { params })
}

// 获取维修人员列表（支持技能筛选）
export function getTechnicians(skill?: string): Promise<ApiResult<User[]>> {
  return request.get('/users/technicians', { params: { skill } })
}

// 根据故障类型推荐维修人员
export function recommendTechnicians(faultType: string): Promise<ApiResult<User[]>> {
  return request.get('/users/technicians/recommend', { params: { faultType } })
}

// 创建维修人员账号
export function createTechnician(data: CreateTechnicianRequest): Promise<ApiResult<User>> {
  return request.post('/users/technician', data)
}

// 更新用户状态
export function updateUserStatus(id: number, status: number): Promise<ApiResult<void>> {
  return request.put(`/users/${id}/status`, { status })
}

// 更新个人信息
export function updateProfile(data: { phone?: string; address?: string }): Promise<ApiResult<void>> {
  return request.put('/users/profile', data)
}

// 获取用户详情
export function getUserDetail(id: number): Promise<ApiResult<User>> {
  return request.get(`/users/${id}`)
}

// 重置用户密码
export function resetPassword(id: number, newPassword: string): Promise<ApiResult<void>> {
  return request.put(`/users/${id}/password`, { newPassword })
}

// 更新维修人员技能
export function updateUserSkills(id: number, skills: string[]): Promise<ApiResult<void>> {
  return request.put(`/users/${id}/skills`, skills)
}
