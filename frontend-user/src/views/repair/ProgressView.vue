<template>
  <div class="progress-page">
    <div class="page-header">
      <h2>进度查询</h2>
    </div>
    
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input 
        v-model="searchKeyword" 
        placeholder="输入工单号搜索"
        clearable
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button @click="handleSearch">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
    </div>
    
    <!-- 状态筛选 -->
    <div class="status-tabs">
      <el-radio-group v-model="currentStatus" @change="loadOrders">
        <el-radio-button :label="null">全部</el-radio-button>
        <el-radio-button label="PENDING">待派单</el-radio-button>
        <el-radio-button label="ASSIGNED">已派单</el-radio-button>
        <el-radio-button label="IN_PROGRESS">维修中</el-radio-button>
        <el-radio-button label="COMPLETED">已完成</el-radio-button>
      </el-radio-group>
    </div>
    
    <!-- 工单列表 -->
    <div v-if="loading" class="loading">
      <el-skeleton :rows="5" animated />
    </div>
    
    <div v-else-if="orders.length === 0" class="empty">
      <el-empty description="暂无工单记录" />
    </div>
    
    <div v-else class="order-list">
      <div 
        v-for="order in orders" 
        :key="order.id" 
        class="order-card"
        @click="showOrderDetail(order)"
      >
        <div class="order-header">
          <span class="order-no">{{ order.orderNo }}</span>
          <div class="status-wrapper">
            <el-tag :type="STATUS_MAP[order.status].type" size="small">
              {{ STATUS_MAP[order.status].label }}
            </el-tag>
            <el-tooltip v-if="order.rejectReason" :content="'拒单理由: ' + order.rejectReason" placement="top">
              <el-icon style="color: #f56c6c; margin-left: 4px;"><WarningFilled /></el-icon>
            </el-tooltip>
          </div>
        </div>
        <div class="order-body">
          <div class="order-type">{{ order.faultType }}</div>
          <div class="order-desc">{{ order.description }}</div>
        </div>
        <div class="order-footer">
          <span class="order-time">{{ formatTime(order.createdAt) }}</span>
          <el-button 
            v-if="order.status === 'COMPLETED' && !order.evaluation" 
            type="primary" 
            size="small"
            @click.stop="goEvaluate(order.id)"
          >
            去评价
          </el-button>
        </div>
      </div>
    </div>
    
    <!-- 分页 -->
    <div v-if="total > pageSize" class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="loadOrders"
      />
    </div>
    
    <!-- 工单详情弹窗 -->
    <el-drawer v-model="detailVisible" title="工单详情" size="100%">
      <div v-if="currentOrder" class="order-detail">
        <div class="detail-section">
          <h4>基本信息</h4>
          <div class="detail-item">
            <span class="label">工单号</span>
            <span class="value">{{ currentOrder.orderNo }}</span>
          </div>
          <div class="detail-item">
            <span class="label">状态</span>
            <el-tag :type="STATUS_MAP[currentOrder.status].type" size="small">
              {{ STATUS_MAP[currentOrder.status].label }}
            </el-tag>
          </div>
          <div class="detail-item">
            <span class="label">故障类型</span>
            <span class="value">{{ currentOrder.faultType }}</span>
          </div>
          <div class="detail-item">
            <span class="label">故障描述</span>
            <span class="value">{{ currentOrder.description }}</span>
          </div>
          <div v-if="currentOrder.rejectReason" class="detail-item reject-reason">
            <span class="label">拒单理由</span>
            <span class="value" style="color: #f56c6c;">{{ currentOrder.rejectReason }}</span>
          </div>
        </div>
        
        <div v-if="currentOrder.technicianName" class="detail-section">
          <h4>维修人员</h4>
          <div class="detail-item">
            <span class="label">姓名</span>
            <span class="value">{{ currentOrder.technicianName }}</span>
          </div>
          <div class="detail-item">
            <span class="label">电话</span>
            <span class="value">{{ currentOrder.technicianPhone }}</span>
          </div>
        </div>
        
        <div class="detail-section">
          <h4>时间线</h4>
          <el-timeline>
            <el-timeline-item timestamp="创建时间">
              {{ formatTime(currentOrder.createdAt) }}
            </el-timeline-item>
            <el-timeline-item v-if="currentOrder.assignedAt" timestamp="派单时间">
              {{ formatTime(currentOrder.assignedAt) }}
            </el-timeline-item>
            <el-timeline-item v-if="currentOrder.acceptedAt" timestamp="接单时间">
              {{ formatTime(currentOrder.acceptedAt) }}
            </el-timeline-item>
            <el-timeline-item v-if="currentOrder.completedAt" timestamp="完成时间">
              {{ formatTime(currentOrder.completedAt) }}
            </el-timeline-item>
          </el-timeline>
        </div>
        
        <div v-if="currentOrder.images?.length" class="detail-section">
          <h4>图片</h4>
          <div class="image-list">
            <el-image 
              v-for="img in currentOrder.images" 
              :key="img.id"
              :src="img.imageUrl"
              :preview-src-list="currentOrder.images.map(i => i.imageUrl)"
              fit="cover"
              class="image-item"
            />
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, WarningFilled } from '@element-plus/icons-vue'
import { orderApi } from '@/api/order'
import { STATUS_MAP } from '@/types'
import type { WorkOrder, OrderStatus } from '@/types'

const router = useRouter()

const loading = ref(false)
const orders = ref<WorkOrder[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const currentStatus = ref<OrderStatus | null>(null)
const searchKeyword = ref('')
const detailVisible = ref(false)
const currentOrder = ref<WorkOrder | null>(null)

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await orderApi.getMyOrders({
      page: currentPage.value,
      size: pageSize.value,
      status: currentStatus.value || undefined
    })
    orders.value = res.records
    total.value = res.total
  } catch (error) {
    // 错误已处理
  } finally {
    loading.value = false
  }
}

const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    loadOrders()
    return
  }
  
  loading.value = true
  try {
    const order = await orderApi.getByOrderNo(searchKeyword.value.trim())
    orders.value = [order]
    total.value = 1
  } catch (error) {
    orders.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const showOrderDetail = (order: WorkOrder) => {
  currentOrder.value = order
  detailVisible.value = true
}

const goEvaluate = (orderId: number) => {
  router.push(`/repair/evaluate/${orderId}`)
}

const formatTime = (time: string | null) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped lang="scss">
.progress-page {
  padding: var(--spacing-md);
}

.page-header {
  margin-bottom: var(--spacing-md);
  
  h2 {
    margin: 0;
    font-size: 18px;
  }
}

.search-bar {
  margin-bottom: var(--spacing-md);
}

.status-tabs {
  margin-bottom: var(--spacing-md);
  overflow-x: auto;
  
  :deep(.el-radio-group) {
    flex-wrap: nowrap;
  }
}

.order-list {
  .order-card {
    background: var(--color-bg-card);
    border-radius: var(--border-radius-md);
    padding: var(--spacing-md);
    margin-bottom: var(--spacing-md);
    cursor: pointer;
    
    .order-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: var(--spacing-sm);
      
      .order-no {
        font-weight: 500;
        color: var(--color-text-primary);
      }
      
      .status-wrapper {
        display: flex;
        align-items: center;
      }
    }
    
    .order-body {
      .order-type {
        font-size: 14px;
        color: var(--color-text-primary);
        margin-bottom: var(--spacing-xs);
      }
      
      .order-desc {
        font-size: 13px;
        color: var(--color-text-secondary);
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
    }
    
    .order-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: var(--spacing-sm);
      padding-top: var(--spacing-sm);
      border-top: 1px solid var(--color-border-light);
      
      .order-time {
        font-size: 12px;
        color: var(--color-text-secondary);
      }
    }
  }
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: var(--spacing-md);
}

.order-detail {
  .detail-section {
    margin-bottom: var(--spacing-lg);
    
    h4 {
      margin: 0 0 var(--spacing-md);
      font-size: 16px;
      color: var(--color-text-primary);
    }
    
    .detail-item {
      display: flex;
      justify-content: space-between;
      padding: var(--spacing-xs) 0;
      
      .label {
        color: var(--color-text-secondary);
      }
      
      .value {
        color: var(--color-text-primary);
        text-align: right;
        max-width: 60%;
      }
    }
  }
  
  .image-list {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: var(--spacing-sm);
    
    .image-item {
      width: 100%;
      height: 100px;
      border-radius: var(--border-radius-sm);
    }
  }
}

.loading, .empty {
  padding: var(--spacing-xl) 0;
}
</style>
