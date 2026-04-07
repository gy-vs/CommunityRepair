import request from './request'
import type { ApiResult } from '@/types'

// 上传文件
export function uploadFile(file: File): Promise<ApiResult<string>> {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/files/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 获取文件URL
export function getFileUrl(path: string): string {
  if (!path) return ''
  // 如果已经是完整路径（以/api/files开头），直接返回
  if (path.startsWith('/api/files/')) {
    return path
  }
  return `/api/files/${path}`
}
