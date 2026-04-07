import request from './request'
import type { ApiResult, PageResult, WorkOrder, AssignOrderRequest, BatchAssignRequest } from '@/types'

interface OrderQueryParams {
  current?: number
  size?: number
  status?: string
  faultType?: string
  keyword?: string
  startDate?: string
  endDate?: string
  technicianId?: number
}

// 获取工单列表（管理员）
export function getOrders(params: OrderQueryParams): Promise<ApiResult<PageResult<WorkOrder>>> {
  return request.get('/orders', { params })
}

// 获取工单详情
export function getOrderDetail(id: number): Promise<ApiResult<WorkOrder>> {
  return request.get(`/orders/${id}`)
}

// 派单
export function assignOrder(data: AssignOrderRequest): Promise<ApiResult<void>> {
  return request.put(`/orders/${data.orderId}/assign`, { technicianId: data.technicianId })
}

// 批量派单
export function batchAssignOrders(data: BatchAssignRequest): Promise<ApiResult<void>> {
  return request.put('/orders/batch-assign', data)
}

// 导出工单
export function exportOrders(params: OrderQueryParams): Promise<Blob> {
  return request.get('/orders/export', {
    params,
    responseType: 'blob'
  }) as any
}

// 获取待派单工单
export function getPendingOrders(params: { current?: number; size?: number }): Promise<ApiResult<PageResult<WorkOrder>>> {
  return request.get('/orders', { params: { ...params, status: 'PENDING' } })
}

// 维修人员 - 获取分配给自己的工单
export function getMyAssignedOrders(params: { current?: number; size?: number; status?: string }): Promise<ApiResult<PageResult<WorkOrder>>> {
  return request.get('/orders/technician', { params })
}

// 维修人员 - 接单
export function acceptOrder(id: number): Promise<ApiResult<void>> {
  return request.put(`/orders/${id}/accept`)
}

// 维修人员 - 拒绝接单
export function rejectOrder(id: number, reason: string): Promise<ApiResult<void>> {
  return request.put(`/orders/${id}/reject`, { reason })
}

// 维修人员 - 完成工单
export function completeOrder(id: number, imageUrls: string[]): Promise<ApiResult<void>> {
  return request.put(`/orders/${id}/complete`, { imageUrls })
}

// 获取工单统计
export function getOrderStatistics(): Promise<ApiResult<{
  totalOrders: number
  pendingOrders: number
  assignedOrders: number
  inProgressOrders: number
  completedOrders: number
}>> {
  return request.get('/orders/statistics')
}


// 管理员手动更新工单状态（用于特殊情况）
export function updateOrderStatus(id: number, data: { status: string; remark?: string }): Promise<ApiResult<void>> {
  return request.put(`/orders/${id}/status`, data)
}
