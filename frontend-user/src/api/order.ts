import request from './request'
import type { CreateOrderRequest, WorkOrder, PageResult, OrderStatus } from '@/types'

export const orderApi = {
  create(data: CreateOrderRequest): Promise<WorkOrder> {
    return request.post('/orders', data)
  },

  getById(id: number): Promise<WorkOrder> {
    return request.get(`/orders/${id}`)
  },

  getByOrderNo(orderNo: string): Promise<WorkOrder> {
    return request.get(`/orders/no/${orderNo}`)
  },

  getMyOrders(params: { page: number; size: number; status?: OrderStatus }): Promise<PageResult<WorkOrder>> {
    return request.get('/orders/my', { params: { current: params.page, size: params.size, status: params.status } })
  }
}
