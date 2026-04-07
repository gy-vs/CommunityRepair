import request from './request'
import type { ApiResult, PageResult, Evaluation, EvaluationStatistics } from '@/types'

interface EvaluationQueryParams {
  current?: number
  size?: number
  technicianId?: number
  startDate?: string
  endDate?: string
}

// 获取评价列表
export function getEvaluations(params: EvaluationQueryParams): Promise<ApiResult<PageResult<Evaluation>>> {
  return request.get('/evaluations', { params })
}

// 获取评价统计（所有维修人员）
export function getEvaluationStatistics(params?: { startDate?: string; endDate?: string }): Promise<ApiResult<EvaluationStatistics[]>> {
  return request.get('/evaluations/statistics', { params })
}

// 获取单个维修人员的评价详情
export function getTechnicianEvaluations(technicianId: number, params?: { current?: number; size?: number }): Promise<ApiResult<PageResult<Evaluation>>> {
  return request.get(`/evaluations/technician/${technicianId}`, { params })
}

// 获取整体满意度统计
export function getOverallStatistics(params?: { startDate?: string; endDate?: string }): Promise<ApiResult<{
  totalCount: number
  averageRating: number
  ratingDistribution: Record<number, number>
}>> {
  return request.get('/evaluations/overall', { params })
}
