import request from './request'
import type { ApiResult, PageResult, Announcement } from '@/types'

interface AnnouncementQueryParams {
  current?: number
  size?: number
}

// 获取公告列表
export function getAnnouncements(params: AnnouncementQueryParams): Promise<ApiResult<PageResult<Announcement>>> {
  // 后端使用page参数，前端使用current参数，需要转换
  return request.get('/announcements', { 
    params: { 
      page: params.current, 
      size: params.size 
    } 
  })
}

// 获取公告详情
export function getAnnouncementDetail(id: number): Promise<ApiResult<Announcement>> {
  return request.get(`/announcements/${id}`)
}

// 发布公告
export function createAnnouncement(data: { title: string; content: string }): Promise<ApiResult<Announcement>> {
  return request.post('/announcements', data)
}

// 更新公告
export function updateAnnouncement(id: number, data: { title: string; content: string }): Promise<ApiResult<void>> {
  return request.put(`/announcements/${id}`, data)
}

// 删除公告
export function deleteAnnouncement(id: number): Promise<ApiResult<void>> {
  return request.delete(`/announcements/${id}`)
}
