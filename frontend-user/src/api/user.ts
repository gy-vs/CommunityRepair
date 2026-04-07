import request from './request'
import type { User } from '@/types'

export interface UpdateProfileRequest {
  phone?: string
  realName?: string
  address?: string
}

export const userApi = {
  updateProfile(data: UpdateProfileRequest): Promise<User> {
    return request.put('/users/profile', data)
  }
}
