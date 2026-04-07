<template>
  <div class="technician-profile-page">
    <div class="page-header"><h2>个人中心</h2></div>

    <el-row :gutter="20">
      <el-col :xs="24" :sm="24" :md="8">
        <el-card class="profile-card">
          <div class="avatar-section">
            <el-avatar :size="80" class="avatar">{{ userStore.user?.realName?.charAt(0) || 'T' }}</el-avatar>
            <h3>{{ userStore.user?.realName }}</h3>
            <p class="phone">{{ userStore.user?.phone }}</p>
            <el-tag type="info">维修人员</el-tag>
          </div>
        </el-card>

        <el-card class="stats-card">
          <template #header><span>工作统计</span></template>
          <div class="stats-grid">
            <div class="stat-item"><span class="value">{{ stats.totalOrders }}</span><span class="label">总接单</span></div>
            <div class="stat-item"><span class="value">{{ stats.completedOrders }}</span><span class="label">已完成</span></div>
            <div class="stat-item"><span class="value">{{ stats.averageRating.toFixed(1) }}</span><span class="label">平均评分</span></div>
            <div class="stat-item"><span class="value">{{ stats.totalEvaluations }}</span><span class="label">评价数</span></div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="24" :md="16">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="历史工单" name="orders">
            <el-card class="orders-card">
              <div v-loading="loadingOrders">
                <el-empty v-if="orders.length === 0" description="暂无工单记录" />
                <div v-else class="order-list">
                  <div v-for="order in orders" :key="order.id" class="order-item">
                    <div class="order-header">
                      <span class="order-no">{{ order.orderNo }}</span>
                      <el-tag :type="getStatusType(order.status)" size="small">{{ getStatusLabel(order.status) }}</el-tag>
                    </div>
                    <div class="order-info">
                      <span>{{ order.faultType }}</span>
                      <span>{{ order.residentName }}</span>
                    </div>
                    <div class="order-footer">
                      <span class="time">{{ formatDate(order.createdAt) }}</span>
                      <span v-if="order.completedAt" class="completed">完成于 {{ formatDate(order.completedAt) }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </el-card>
          </el-tab-pane>
          
          <el-tab-pane label="服务评价" name="evaluations">
            <el-card class="evaluations-card">
              <div v-loading="loading">
                <el-empty v-if="evaluations.length === 0" description="暂无评价" />
                <div v-else class="evaluation-list">
                  <div v-for="item in evaluations" :key="item.id" class="evaluation-item">
                    <div class="eval-header">
                      <span class="resident">{{ item.residentName }}</span>
                      <el-rate v-model="item.rating" disabled />
                    </div>
                    <p class="content">{{ item.content || '用户未填写评价内容' }}</p>
                    <span class="time">{{ formatDate(item.createdAt) }}</span>
                  </div>
                </div>
              </div>
            </el-card>
          </el-tab-pane>
        </el-tabs>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getTechnicianEvaluations } from '@/api/evaluation'
import { getMyAssignedOrders } from '@/api/order'
import type { Evaluation, WorkOrder } from '@/types'

const userStore = useUserStore()
const loading = ref(false)
const loadingOrders = ref(false)
const activeTab = ref('orders')
const evaluations = ref<Evaluation[]>([])
const orders = ref<WorkOrder[]>([])
const stats = ref({ totalOrders: 0, completedOrders: 0, averageRating: 0, totalEvaluations: 0 })

const statusMap: Record<string, { label: string; type: string }> = {
  ASSIGNED: { label: '待接单', type: 'info' },
  IN_PROGRESS: { label: '维修中', type: '' },
  COMPLETED: { label: '已完成', type: 'success' }
}

const getStatusLabel = (status: string) => statusMap[status]?.label || status
const getStatusType = (status: string) => statusMap[status]?.type || ''
const formatDate = (dateStr: string) => dateStr ? new Date(dateStr).toLocaleString('zh-CN') : ''

const loadData = async () => {
  loading.value = true
  loadingOrders.value = true
  try {
    const userId = userStore.user?.id
    if (!userId) return
    const [evalRes, ordersRes] = await Promise.all([
      getTechnicianEvaluations(userId, { current: 1, size: 20 }),
      getMyAssignedOrders({ current: 1, size: 100 })
    ])
    evaluations.value = evalRes.data.records || []
    orders.value = ordersRes.data.records || []
    stats.value = {
      totalOrders: orders.value.length,
      completedOrders: orders.value.filter(o => o.status === 'COMPLETED').length,
      totalEvaluations: evaluations.value.length,
      averageRating: evaluations.value.length > 0 ? evaluations.value.reduce((sum, e) => sum + e.rating, 0) / evaluations.value.length : 0
    }
  } catch (error) { console.error('加载数据失败', error) }
  finally { loading.value = false; loadingOrders.value = false }
}

onMounted(() => { loadData() })
</script>

<style scoped lang="scss">
.technician-profile-page {
  .page-header { margin-bottom: 20px; h2 { margin: 0; color: var(--color-text-primary); } }
  .profile-card { margin-bottom: 20px;
    .avatar-section { text-align: center; padding: 20px 0;
      .avatar { background: var(--color-primary); color: #fff; font-size: 28px; }
      h3 { margin: 12px 0 4px; color: var(--color-text-primary); }
      .phone { color: var(--color-text-secondary); margin: 0 0 8px; }
    }
  }
  .stats-card {
    .stats-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px;
      .stat-item { text-align: center;
        .value { display: block; font-size: 24px; font-weight: 600; color: var(--color-primary); }
        .label { font-size: 13px; color: var(--color-text-secondary); }
      }
    }
  }
  .orders-card, .evaluations-card {
    .order-list {
      .order-item { 
        padding: 16px; 
        border: 1px solid var(--color-border); 
        border-radius: 8px; 
        margin-bottom: 12px;
        
        .order-header { 
          display: flex; 
          justify-content: space-between; 
          align-items: center; 
          margin-bottom: 8px;
          .order-no { font-weight: 500; color: var(--color-text-primary); }
        }
        
        .order-info {
          display: flex;
          justify-content: space-between;
          font-size: 14px;
          color: var(--color-text-secondary);
          margin-bottom: 8px;
        }
        
        .order-footer {
          display: flex;
          justify-content: space-between;
          font-size: 12px;
          color: var(--color-text-secondary);
          
          .completed { color: var(--color-primary); }
        }
      }
    }
    
    .evaluation-list {
      .evaluation-item { padding: 16px; border: 1px solid var(--color-border); border-radius: 8px; margin-bottom: 12px;
        .eval-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px;
          .resident { font-weight: 500; color: var(--color-text-primary); }
        }
        .content { margin: 0 0 8px; color: var(--color-text-secondary); font-size: 14px; }
        .time { font-size: 12px; color: var(--color-text-secondary); }
      }
    }
  }
}
@media (max-width: 768px) { .technician-profile-page .el-col { margin-bottom: 16px; } }
</style>
