import request from './request'
import type { ApiResult, PageResult, OperationLog } from '@/types'

interface LogQueryParams {
  current?: number
  size?: number
  module?: string
  action?: string
  userId?: number
  startDate?: string
  endDate?: string
}

// 获取操作日志列表
export function getOperationLogs(params: LogQueryParams): Promise<ApiResult<PageResult<OperationLog>>> {
  return request.get('/logs', { params })
}

// 获取日志模块列表
export function getLogModules(): Promise<ApiResult<string[]>> {
  return request.get('/logs/modules')
}
