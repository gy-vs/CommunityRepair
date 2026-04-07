<template>
  <div class="order-receive-page">
    <div class="page-header"><h2>工单接收</h2></div>

    <el-tabs v-model="activeTab" @tab-change="loadOrders">
      <el-tab-pane label="待接单" name="ASSIGNED" />
      <el-tab-pane label="维修中" name="IN_PROGRESS" />
      <el-tab-pane label="已完成" name="COMPLETED" />
    </el-tabs>

    <div v-loading="loading" class="order-list">
      <el-empty v-if="orders.length === 0" description="暂无工单" />
      <el-card v-for="order in orders" :key="order.id" class="order-card">
        <div class="order-header">
          <span class="order-no">{{ order.orderNo }}</span>
          <el-tag :type="getStatusType(order.status)" size="small">{{ getStatusLabel(order.status) }}</el-tag>
        </div>
        <el-descriptions :column="2" size="small">
          <el-descriptions-item label="故障类型">{{ order.faultType }}</el-descriptions-item>
          <el-descriptions-item label="报修人">{{ order.residentName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ order.residentPhone }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ formatDate(order.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="地址" :span="2">{{ order.residentAddress }}</el-descriptions-item>
          <el-descriptions-item label="故障描述" :span="2">{{ order.description }}</el-descriptions-item>
        </el-descriptions>
        <div class="order-actions">
          <template v-if="order.status === 'ASSIGNED'">
            <el-button type="primary" @click="handleAccept(order)">接单</el-button>
            <el-button type="danger" plain @click="showRejectDialog(order)">拒绝</el-button>
          </template>
          <template v-else-if="order.status === 'IN_PROGRESS'">
            <el-button type="primary" @click="$router.push(`/technician/update/${order.id}`)">更新进度</el-button>
          </template>
          <template v-else>
            <el-button text type="primary" @click="showDetail(order)">查看详情</el-button>
          </template>
        </div>
      </el-card>
    </div>

    <el-dialog v-model="rejectVisible" title="拒绝接单" width="400px">
      <el-form :model="rejectForm" :rules="rejectRules" ref="rejectFormRef">
        <el-form-item label="拒绝理由" prop="reason">
          <el-input v-model="rejectForm.reason" type="textarea" :rows="3" placeholder="请输入拒绝理由" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="primary" :loading="rejecting" @click="handleReject">确认拒绝</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="工单详情" width="500px">
      <div v-if="currentOrder">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="工单号">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="故障类型">{{ currentOrder.faultType }}</el-descriptions-item>
          <el-descriptions-item label="故障描述">{{ currentOrder.description }}</el-descriptions-item>
          <el-descriptions-item label="完成时间">{{ formatDate(currentOrder.completedAt) }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { getMyAssignedOrders, acceptOrder, rejectOrder } from '@/api/order'
import type { WorkOrder } from '@/types'

const loading = ref(false)
const rejecting = ref(false)
const activeTab = ref('ASSIGNED')
const orders = ref<WorkOrder[]>([])
const rejectVisible = ref(false)
const detailVisible = ref(false)
const currentOrder = ref<WorkOrder | null>(null)
const rejectFormRef = ref<FormInstance>()

const rejectForm = reactive({ reason: '' })
const rejectRules: FormRules = { reason: [{ required: true, message: '请输入拒绝理由', trigger: 'blur' }] }

const statusMap: Record<string, { label: string; type: string }> = {
  ASSIGNED: { label: '待接单', type: 'info' },
  IN_PROGRESS: { label: '维修中', type: '' },
  COMPLETED: { label: '已完成', type: 'success' }
}

const getStatusLabel = (status: string) => statusMap[status]?.label || status
const getStatusType = (status: string) => statusMap[status]?.type || ''
const formatDate = (dateStr: string) => dateStr ? new Date(dateStr).toLocaleString('zh-CN') : ''

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await getMyAssignedOrders({ current: 1, size: 50, status: activeTab.value })
    orders.value = res.data.records || []
  } catch (error) { console.error('加载工单失败', error) }
  finally { loading.value = false }
}

const handleAccept = async (order: WorkOrder) => {
  await ElMessageBox.confirm('确定要接受此工单吗？', '提示', { type: 'info' })
  try { await acceptOrder(order.id); ElMessage.success('接单成功'); loadOrders() }
  catch (error: any) { ElMessage.error(error.response?.data?.message || '接单失败') }
}

const showRejectDialog = (order: WorkOrder) => { currentOrder.value = order; rejectForm.reason = ''; rejectVisible.value = true }

const handleReject = async () => {
  const valid = await rejectFormRef.value?.validate()
  if (!valid || !currentOrder.value) return
  rejecting.value = true
  try { await rejectOrder(currentOrder.value.id, rejectForm.reason); ElMessage.success('已拒绝'); rejectVisible.value = false; loadOrders() }
  catch (error: any) { ElMessage.error(error.response?.data?.message || '操作失败') }
  finally { rejecting.value = false }
}

const showDetail = (order: WorkOrder) => { currentOrder.value = order; detailVisible.value = true }

onMounted(() => { loadOrders() })
</script>

<style scoped lang="scss">
.order-receive-page {
  .page-header { margin-bottom: 20px; h2 { margin: 0; color: var(--color-text-primary); } }
  .order-list { margin-top: 20px; }
  .order-card { margin-bottom: 16px;
    .order-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px;
      .order-no { font-weight: 600; color: var(--color-text-primary); }
    }
    .order-actions { margin-top: 16px; padding-top: 12px; border-top: 1px solid var(--color-border); display: flex; gap: 12px; }
  }
}
</style>
