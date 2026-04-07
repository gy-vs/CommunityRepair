import request from './request'
import type { Announcement } from '@/types'

interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}

export const announcementApi = {
  getList(params: { page: number; size: number }): Promise<PageResult<Announcement>> {
    return request.get('/announcements', { params: { page: params.page, size: params.size } })
  }
}
