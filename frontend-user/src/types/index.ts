// 用户类型
export interface User {
  id: number
  username: string
  phone: string
  realName: string
  address: string
  role: 'RESIDENT' | 'ADMIN' | 'TECHNICIAN'
  status: number
  createdAt: string
  updatedAt: string
}

// 工单状态
export type OrderStatus = 'PENDING' | 'ASSIGNED' | 'IN_PROGRESS' | 'COMPLETED'

// 工单类型
export interface WorkOrder {
  id: number
  orderNo: string
  residentId: number
  technicianId: number | null
  adminId: number | null
  faultType: string
  description: string
  status: OrderStatus
  rejectReason: string | null
  assignedAt: string | null
  acceptedAt: string | null
  completedAt: string | null
  createdAt: string
  updatedAt: string
  // 关联信息
  residentName?: string
  residentPhone?: string
  residentAddress?: string
  technicianName?: string
  technicianPhone?: string
  images?: OrderImage[]
  evaluation?: Evaluation
}

// 工单图片
export interface OrderImage {
  id: number
  orderId: number
  imageUrl: string
  imageType: 'FAULT' | 'COMPLETION'
  createdAt: string
}

// 评价
export interface Evaluation {
  id: number
  orderId: number
  residentId: number
  technicianId: number
  rating: number
  content: string
  createdAt: string
}

// 公告
export interface Announcement {
  id: number
  title: string
  content: string
  publisherId: number
  publisherName?: string
  createdAt: string
}

// 分页响应
export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

// API响应
export interface ApiResult<T = any> {
  code: number
  message: string
  data: T
}

// 登录请求
export interface LoginRequest {
  username: string
  password: string
}

// 注册请求
export interface RegisterRequest {
  username: string
  phone: string
  code: string
  password: string
  realName: string
  address: string
}

// 创建工单请求
export interface CreateOrderRequest {
  faultType: string
  description: string
  imageUrls: string[]
}

// 评价请求
export interface EvaluationRequest {
  orderId: number
  rating: number
  content: string
}

// 故障类型选项
export const FAULT_TYPES = [
  { value: '水电维修', label: '水电维修' },
  { value: '门窗维修', label: '门窗维修' },
  { value: '管道疏通', label: '管道疏通' },
  { value: '家电维修', label: '家电维修' },
  { value: '墙面维修', label: '墙面维修' },
  { value: '公共设施', label: '公共设施' },
  { value: '其他', label: '其他' }
]

// 状态显示映射
export const STATUS_MAP: Record<OrderStatus, { label: string; type: string }> = {
  PENDING: { label: '待派单', type: 'warning' },
  ASSIGNED: { label: '已派单', type: 'info' },
  IN_PROGRESS: { label: '维修中', type: 'primary' },
  COMPLETED: { label: '已完成', type: 'success' }
}
