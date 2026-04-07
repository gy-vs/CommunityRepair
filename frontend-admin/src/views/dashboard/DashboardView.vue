<template>
  <div class="dashboard-page">
    <div class="page-header">
      <h2>工作台</h2>
      <span class="welcome">欢迎回来，{{ userStore.user?.realName }}</span>
    </div>

    <!-- 管理员视图 -->
    <template v-if="isAdmin">
      <el-row :gutter="20" class="stat-cards">
        <el-col :xs="12" :sm="6">
          <el-card class="stat-card pending">
            <div class="stat-icon"><el-icon><Clock /></el-icon></div>
            <div class="stat-info">
              <span class="value">{{ stats.pendingOrders }}</span>
              <span class="label">待派单</span>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card class="stat-card assigned">
            <div class="stat-icon"><el-icon><SetUp /></el-icon></div>
            <div class="stat-info">
              <span class="value">{{ stats.assignedOrders }}</span>
              <span class="label">已派单</span>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card class="stat-card progress">
            <div class="stat-icon"><el-icon><Tools /></el-icon></div>
            <div class="stat-info">
              <span class="value">{{ stats.inProgressOrders }}</span>
              <span class="label">维修中</span>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card class="stat-card completed">
            <div class="stat-icon"><el-icon><CircleCheck /></el-icon></div>
            <div class="stat-info">
              <span class="value">{{ stats.completedOrders }}</span>
              <span class="label">已完成</span>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :xs="24" :lg="16">
          <el-card class="recent-orders">
            <template #header>
              <div class="card-header">
                <span>待处理工单</span>
                <el-button text type="primary" @click="$router.push('/orders/assign')">查看全部</el-button>
              </div>
            </template>
            <el-table :data="pendingOrders" style="width: 100%">
              <el-table-column prop="orderNo" label="工单号" width="140" />
              <el-table-column prop="faultType" label="故障类型" width="100" />
              <el-table-column prop="residentName" label="报修人" width="100" />
              <el-table-column prop="createdAt" label="提交时间">
                <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
              </el-table-column>
              <el-table-column label="操作" width="80">
                <template #default="{ row }">
                  <el-button text type="primary" size="small" @click="$router.push('/orders/assign')">派单</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
        <el-col :xs="24" :lg="8">
          <el-card class="quick-actions">
            <template #header><span>快捷操作</span></template>
            <div class="action-list">
              <div class="action-item" @click="$router.push('/orders')">
                <el-icon><Document /></el-icon>
                <span>报修管理</span>
              </div>
              <div class="action-item" @click="$router.push('/orders/assign')">
                <el-icon><SetUp /></el-icon>
                <span>派单处理</span>
              </div>
              <div class="action-item" @click="$router.push('/system/users')">
                <el-icon><User /></el-icon>
                <span>用户管理</span>
              </div>
              <div class="action-item" @click="$router.push('/system/announcements')">
                <el-icon><Bell /></el-icon>
                <span>发布公告</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </template>

    <!-- 维修人员视图 -->
    <template v-else>
      <el-row :gutter="20" class="stat-cards">
        <el-col :xs="12" :sm="8">
          <el-card class="stat-card assigned">
            <div class="stat-icon"><el-icon><Bell /></el-icon></div>
            <div class="stat-info">
              <span class="value">{{ techStats.assignedCount }}</span>
              <span class="label">待接单</span>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="8">
          <el-card class="stat-card progress">
            <div class="stat-icon"><el-icon><Tools /></el-icon></div>
            <div class="stat-info">
              <span class="value">{{ techStats.inProgressCount }}</span>
              <span class="label">维修中</span>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="8">
          <el-card class="stat-card completed">
            <div class="stat-icon"><el-icon><CircleCheck /></el-icon></div>
            <div class="stat-info">
              <span class="value">{{ techStats.completedCount }}</span>
              <span class="label">已完成</span>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-card class="my-orders">
        <template #header>
          <div class="card-header">
            <span>我的工单</span>
            <el-button text type="primary" @click="$router.push('/technician/orders')">查看全部</el-button>
          </div>
        </template>
        <el-table :data="myOrders" style="width: 100%">
          <el-table-column prop="orderNo" label="工单号" width="140" />
          <el-table-column prop="faultType" label="故障类型" width="100" />
          <el-table-column prop="residentAddress" label="地址" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="{ row }">
              <el-button v-if="row.status === 'ASSIGNED'" text type="primary" size="small" @click="$router.push('/technician/orders')">接单</el-button>
              <el-button v-else-if="row.status === 'IN_PROGRESS'" text type="primary" size="small" @click="$router.push(`/technician/update/${row.id}`)">更新</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getOrderStatistics, getPendingOrders, getMyAssignedOrders } from '@/api/order'
import { Clock, SetUp, Tools, CircleCheck, Document, User, Bell } from '@element-plus/icons-vue'
import type { WorkOrder } from '@/types'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.user?.role === 'ADMIN')

const stats = ref({ pendingOrders: 0, assignedOrders: 0, inProgressOrders: 0, completedOrders: 0, totalOrders: 0 })
const techStats = ref({ assignedCount: 0, inProgressCount: 0, completedCount: 0 })
const pendingOrders = ref<WorkOrder[]>([])
const myOrders = ref<WorkOrder[]>([])

const statusMap: Record<string, { label: string; type: string }> = {
  PENDING: { label: '待派单', type: 'warning' },
  ASSIGNED: { label: '已派单', type: 'info' },
  IN_PROGRESS: { label: '维修中', type: '' },
  COMPLETED: { label: '已完成', type: 'success' }
}

const getStatusLabel = (status: string) => statusMap[status]?.label || status
const getStatusType = (status: string) => statusMap[status]?.type || ''
const formatDate = (dateStr: string) => dateStr ? new Date(dateStr).toLocaleString('zh-CN') : ''

const loadAdminData = async () => {
  try {
    const [statsRes, ordersRes] = await Promise.all([
      getOrderStatistics(),
      getPendingOrders({ current: 1, size: 5 })
    ])
    stats.value = statsRes.data
    pendingOrders.value = ordersRes.data.records || []
  } catch (error) {
    console.error('加载数据失败', error)
  }
}

const loadTechnicianData = async () => {
  try {
    const res = await getMyAssignedOrders({ current: 1, size: 10 })
    myOrders.value = res.data.records || []
    techStats.value = {
      assignedCount: myOrders.value.filter(o => o.status === 'ASSIGNED').length,
      inProgressCount: myOrders.value.filter(o => o.status === 'IN_PROGRESS').length,
      completedCount: myOrders.value.filter(o => o.status === 'COMPLETED').length
    }
  } catch (error) {
    console.error('加载数据失败', error)
  }
}

onMounted(() => {
  if (isAdmin.value) {
    loadAdminData()
  } else {
    loadTechnicianData()
  }
})
</script>

<style scoped lang="scss">
.dashboard-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    h2 { margin: 0; color: var(--color-text-primary); }
    .welcome { color: var(--color-text-secondary); }
  }

  .stat-cards {
    margin-bottom: 20px;
    .stat-card {
      :deep(.el-card__body) {
        display: flex;
        align-items: center;
        justify-content: center;
        padding: 20px;
      }
      .stat-icon {
        width: 48px;
        height: 48px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
        .el-icon { font-size: 24px; color: #fff; }
      }
      .stat-info {
        display: flex;
        flex-direction: column;
        align-items: flex-start;
        margin-left: 16px;
        .value { font-size: 28px; font-weight: 600; color: var(--color-text-primary); line-height: 1.2; }
        .label { font-size: 14px; color: var(--color-text-secondary); margin-top: 4px; }
      }
      &.pending .stat-icon { background: #e6a23c; }
      &.assigned .stat-icon { background: #909399; }
      &.progress .stat-icon { background: var(--color-primary); }
      &.completed .stat-icon { background: #67c23a; }
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .quick-actions {
    .action-list {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 16px;
      .action-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 20px;
        border-radius: 8px;
        background: var(--color-bg-main);
        cursor: pointer;
        transition: all 0.3s;
        .el-icon { font-size: 28px; color: var(--color-primary); margin-bottom: 8px; }
        span { font-size: 14px; color: var(--color-text-primary); }
        &:hover { background: rgba(145, 127, 179, 0.1); }
      }
    }
  }
}

@media (max-width: 768px) {
  .dashboard-page .stat-cards .el-col { margin-bottom: 12px; }
}
</style>
