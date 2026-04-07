<template>
  <div class="tracking-page">
    <div class="page-header">
      <h2>进度跟踪</h2>
    </div>

    <el-row :gutter="20" class="stat-row">
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" @click="filterByStatus('')">
          <div class="stat-value">{{ stats.totalOrders }}</div>
          <div class="stat-label">全部工单</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card pending" @click="filterByStatus('PENDING')">
          <div class="stat-value">{{ stats.pendingOrders }}</div>
          <div class="stat-label">待派单</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card assigned" @click="filterByStatus('ASSIGNED')">
          <div class="stat-value">{{ stats.assignedOrders }}</div>
          <div class="stat-label">已派单</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card progress" @click="filterByStatus('IN_PROGRESS')">
          <div class="stat-value">{{ stats.inProgressOrders }}</div>
          <div class="stat-label">维修中</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <div class="filter-section">
            <el-select v-model="queryParams.status" placeholder="状态筛选" clearable style="width: 120px" @change="loadOrders">
              <el-option label="待派单" value="PENDING" />
              <el-option label="已派单" value="ASSIGNED" />
              <el-option label="维修中" value="IN_PROGRESS" />
              <el-option label="已完成" value="COMPLETED" />
            </el-select>
            <el-input v-model="queryParams.keyword" placeholder="搜索工单号" clearable style="width: 160px" @keyup.enter="loadOrders" />
          </div>
          <el-button type="primary" @click="handleExport">导出数据</el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="orders" style="width: 100%">
        <el-table-column prop="orderNo" label="工单号" width="150" />
        <el-table-column prop="faultType" label="故障类型" width="100" />
        <el-table-column prop="residentName" label="报修人" width="100" />
        <el-table-column prop="residentAddress" label="地址" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="technicianName" label="维修人员" width="100" />
        <el-table-column prop="createdAt" label="提交时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="进度时间" width="160">
          <template #default="{ row }">
            <span v-if="row.status === 'COMPLETED'">{{ formatDate(row.completedAt) }}</span>
            <span v-else-if="row.status === 'IN_PROGRESS'">{{ formatDate(row.acceptedAt) }}</span>
            <span v-else-if="row.status === 'ASSIGNED'">{{ formatDate(row.assignedAt) }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button text type="primary" size="small" @click="showTimeline(row)">详情</el-button>
              <el-button 
                v-if="row.status !== 'COMPLETED' && row.status !== 'PENDING'" 
                text type="warning" size="small" 
                @click="showUpdateStatus(row)"
              >更新状态</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="queryParams.current"
          v-model:page-size="queryParams.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadOrders"
          @current-change="loadOrders"
        />
      </div>
    </el-card>

    <!-- 进度时间线弹窗 -->
    <el-dialog v-model="timelineVisible" title="工单进度" width="500px">
      <div v-if="currentOrder" class="timeline-content">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="工单号">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="故障类型">{{ currentOrder.faultType }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="getStatusType(currentOrder.status)">{{ getStatusLabel(currentOrder.status) }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <el-timeline style="margin-top: 20px">
          <el-timeline-item timestamp="提交报修" placement="top" :type="currentOrder.createdAt ? 'success' : 'info'">
            {{ formatDate(currentOrder.createdAt) }}
          </el-timeline-item>
          <el-timeline-item timestamp="派单" placement="top" :type="currentOrder.assignedAt ? 'success' : 'info'">
            {{ currentOrder.assignedAt ? formatDate(currentOrder.assignedAt) : '等待中...' }}
            <span v-if="currentOrder.technicianName"> - {{ currentOrder.technicianName }}</span>
          </el-timeline-item>
          <el-timeline-item timestamp="接单" placement="top" :type="currentOrder.acceptedAt ? 'success' : 'info'">
            {{ currentOrder.acceptedAt ? formatDate(currentOrder.acceptedAt) : '等待中...' }}
          </el-timeline-item>
          <el-timeline-item timestamp="完成" placement="top" :type="currentOrder.completedAt ? 'success' : 'info'">
            {{ currentOrder.completedAt ? formatDate(currentOrder.completedAt) : '等待中...' }}
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-dialog>

    <!-- 更新状态弹窗 -->
    <el-dialog v-model="updateStatusVisible" title="手动更新工单状态" width="450px">
      <div v-if="currentOrder" class="update-status-content">
        <el-alert type="warning" :closable="false" show-icon style="margin-bottom: 16px">
          <template #title>
            此功能用于处理特殊情况，如维修人员无法操作系统时由管理员代为更新状态
          </template>
        </el-alert>
        
        <el-form :model="updateForm" label-width="80px">
          <el-form-item label="工单号">
            <span>{{ currentOrder.orderNo }}</span>
          </el-form-item>
          <el-form-item label="当前状态">
            <el-tag :type="getStatusType(currentOrder.status)">{{ getStatusLabel(currentOrder.status) }}</el-tag>
          </el-form-item>
          <el-form-item label="新状态" required>
            <el-select v-model="updateForm.newStatus" placeholder="请选择新状态" style="width: 100%">
              <el-option 
                v-for="opt in availableStatuses" 
                :key="opt.value" 
                :label="opt.label" 
                :value="opt.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="备注">
            <el-input 
              v-model="updateForm.remark" 
              type="textarea" 
              :rows="3" 
              placeholder="请输入更新原因（如：维修人员手机故障，代为更新）"
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="updateStatusVisible = false">取消</el-button>
        <el-button type="primary" :loading="updating" @click="handleUpdateStatus">确认更新</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrders, getOrderStatistics, exportOrders, updateOrderStatus } from '@/api/order'
import type { WorkOrder } from '@/types'

const loading = ref(false)
const updating = ref(false)
const orders = ref<WorkOrder[]>([])
const total = ref(0)
const timelineVisible = ref(false)
const updateStatusVisible = ref(false)
const currentOrder = ref<WorkOrder | null>(null)

const stats = ref({ totalOrders: 0, pendingOrders: 0, assignedOrders: 0, inProgressOrders: 0, completedOrders: 0 })

const queryParams = reactive({
  current: 1,
  size: 10,
  status: '',
  keyword: ''
})

const updateForm = reactive({
  newStatus: '',
  remark: ''
})

const statusMap: Record<string, { label: string; type: string }> = {
  PENDING: { label: '待派单', type: 'warning' },
  ASSIGNED: { label: '已派单', type: 'info' },
  IN_PROGRESS: { label: '维修中', type: '' },
  COMPLETED: { label: '已完成', type: 'success' }
}

// 根据当前状态计算可选的新状态
const availableStatuses = computed(() => {
  if (!currentOrder.value) return []
  const current = currentOrder.value.status
  const options = []
  
  if (current === 'ASSIGNED') {
    options.push({ value: 'IN_PROGRESS', label: '维修中' })
    options.push({ value: 'COMPLETED', label: '已完成' })
  } else if (current === 'IN_PROGRESS') {
    options.push({ value: 'COMPLETED', label: '已完成' })
  }
  
  return options
})

const getStatusLabel = (status: string) => statusMap[status]?.label || status
const getStatusType = (status: string) => statusMap[status]?.type || ''
const formatDate = (dateStr: string) => dateStr ? new Date(dateStr).toLocaleString('zh-CN') : ''

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await getOrders(queryParams)
    orders.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载工单失败', error)
  } finally {
    loading.value = false
  }
}

const loadStats = async () => {
  try {
    const res = await getOrderStatistics()
    stats.value = res.data
  } catch (error) {
    console.error('加载统计失败', error)
  }
}

const filterByStatus = (status: string) => {
  queryParams.status = status
  queryParams.current = 1
  loadOrders()
}

const showTimeline = (order: WorkOrder) => {
  currentOrder.value = order
  timelineVisible.value = true
}

const showUpdateStatus = (order: WorkOrder) => {
  currentOrder.value = order
  updateForm.newStatus = ''
  updateForm.remark = ''
  updateStatusVisible.value = true
}

const handleUpdateStatus = async () => {
  if (!currentOrder.value || !updateForm.newStatus) {
    ElMessage.warning('请选择新状态')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定将工单 ${currentOrder.value.orderNo} 的状态更新为"${getStatusLabel(updateForm.newStatus)}"吗？`,
      '确认更新',
      { type: 'warning' }
    )
    
    updating.value = true
    await updateOrderStatus(currentOrder.value.id, {
      status: updateForm.newStatus,
      remark: updateForm.remark
    })
    
    ElMessage.success('状态更新成功')
    updateStatusVisible.value = false
    loadOrders()
    loadStats()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('更新状态失败', error)
    }
  } finally {
    updating.value = false
  }
}

const handleExport = async () => {
  try {
    const blob = await exportOrders(queryParams)
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `工单导出_${new Date().toLocaleDateString()}.xlsx`
    a.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

onMounted(() => {
  loadOrders()
  loadStats()
})
</script>

<style scoped lang="scss">
.tracking-page {
  .page-header {
    margin-bottom: 20px;
    h2 { margin: 0; color: var(--color-text-primary); }
  }

  .stat-row {
    margin-bottom: 20px;
    .stat-card {
      text-align: center;
      cursor: pointer;
      transition: all 0.3s;
      &:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
      .stat-value { font-size: 28px; font-weight: 600; color: var(--color-text-primary); }
      .stat-label { font-size: 14px; color: var(--color-text-secondary); margin-top: 4px; }
      &.pending .stat-value { color: #e6a23c; }
      &.assigned .stat-value { color: #909399; }
      &.progress .stat-value { color: var(--color-primary); }
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    .filter-section { display: flex; gap: 12px; }
  }

  .pagination {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
  
  .update-status-content {
    .el-form-item {
      margin-bottom: 16px;
    }
  }
  
  .action-buttons { display: flex; flex-wrap: nowrap; gap: 4px; }
}
</style>
