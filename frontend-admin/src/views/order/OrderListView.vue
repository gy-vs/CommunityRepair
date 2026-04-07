<template>
  <div class="order-list-page">
    <div class="page-header">
      <h2>报修管理</h2>
    </div>

    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams" class="filter-form">
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option v-for="(item, key) in STATUS_MAP" :key="key" :label="item.label" :value="key" />
          </el-select>
        </el-form-item>
        <el-form-item label="故障类型">
          <el-select v-model="queryParams.faultType" placeholder="全部类型" clearable style="width: 120px">
            <el-option v-for="item in FAULT_TYPES" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item label="搜索">
          <el-input v-model="queryParams.keyword" placeholder="工单号/姓名" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleExport">导出</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table v-loading="loading" :data="orders" style="width: 100%">
        <el-table-column prop="orderNo" label="工单号" width="150" />
        <el-table-column prop="faultType" label="故障类型" width="100" />
        <el-table-column prop="residentName" label="报修人" width="100" />
        <el-table-column prop="residentPhone" label="联系电话" width="120" />
        <el-table-column prop="residentAddress" label="地址" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusLabel(row.status) }}</el-tag>
            <el-tooltip v-if="row.rejectReason" :content="'拒单理由: ' + row.rejectReason" placement="top">
              <el-icon style="color: #f56c6c; margin-left: 4px; cursor: pointer; vertical-align: middle;"><Warning /></el-icon>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="technicianName" label="维修人员" width="100" />
        <el-table-column prop="createdAt" label="提交时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="showDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'PENDING'" text type="success" size="small" @click="goAssign(row)">派单</el-button>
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

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="工单详情" width="600px">
      <div v-if="currentOrder" class="order-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="工单号" :span="2">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="故障类型">{{ currentOrder.faultType }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(currentOrder.status)">{{ getStatusLabel(currentOrder.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="报修人">{{ currentOrder.residentName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentOrder.residentPhone }}</el-descriptions-item>
          <el-descriptions-item label="地址" :span="2">{{ currentOrder.residentAddress }}</el-descriptions-item>
          <el-descriptions-item label="故障描述" :span="2">{{ currentOrder.description }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ formatDate(currentOrder.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="维修人员">{{ currentOrder.technicianName || '-' }}</el-descriptions-item>
          <el-descriptions-item v-if="currentOrder.rejectReason" label="拒单理由" :span="2">
            <el-text type="danger">{{ currentOrder.rejectReason }}</el-text>
          </el-descriptions-item>
          <el-descriptions-item v-if="currentOrder.assignedAt" label="派单时间">{{ formatDate(currentOrder.assignedAt) }}</el-descriptions-item>
          <el-descriptions-item v-if="currentOrder.completedAt" label="完成时间">{{ formatDate(currentOrder.completedAt) }}</el-descriptions-item>
        </el-descriptions>
        <div v-if="currentOrder.images?.length" class="images-section">
          <h4>故障图片</h4>
          <el-image
            v-for="img in currentOrder.images.filter(i => i.imageType === 'FAULT')"
            :key="img.id"
            :src="getFileUrl(img.imageUrl)"
            :preview-src-list="currentOrder.images.filter(i => i.imageType === 'FAULT').map(i => getFileUrl(i.imageUrl))"
            fit="cover"
            style="width: 100px; height: 100px; margin-right: 8px"
          />
        </div>
      </div>
    </el-dialog>

    <!-- 派单弹窗 -->
    <el-dialog v-model="assignVisible" title="派单" width="550px" @open="onAssignDialogOpen">
      <div v-if="assignOrderData" class="assign-form">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="工单号">{{ assignOrderData.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="故障类型">{{ assignOrderData.faultType }}</el-descriptions-item>
          <el-descriptions-item label="报修地址">{{ assignOrderData.residentAddress }}</el-descriptions-item>
          <el-descriptions-item label="故障描述">{{ assignOrderData.description }}</el-descriptions-item>
        </el-descriptions>

        <el-form-item label="技能筛选" style="margin-top: 20px">
          <el-select
            v-model="selectedSkillFilter"
            placeholder="按技能筛选维修人员"
            clearable
            style="width: 100%"
            @change="onSkillFilterChange"
          >
            <el-option
              v-for="item in skillOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>

        <el-alert
          v-if="showRecommendAlert"
          :title="recommendAlertMessage"
          :type="recommendAlertType"
          :closable="false"
          show-icon
          style="margin-bottom: 16px"
        />

        <el-form-item label="选择维修人员">
          <el-select
            v-model="selectedTechnician"
            placeholder="请选择维修人员"
            style="width: 100%"
            :loading="loadingTechnicians"
          >
            <el-option
              v-for="tech in filteredTechnicians"
              :key="tech.id"
              :label="getTechnicianLabel(tech)"
              :value="tech.id"
            >
              <div class="technician-option">
                <span>{{ tech.realName }} ({{ tech.phone }})</span>
                <span class="skill-tags">
                  <el-tag
                    v-for="skill in parseSkills(tech.skills)"
                    :key="skill"
                    size="small"
                    type="info"
                    style="margin-left: 4px"
                  >{{ SkillTypeLabels[skill as SkillType] || skill }}</el-tag>
                </span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
      </div>
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" :loading="assigning" @click="handleAssign">确认派单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Warning } from '@element-plus/icons-vue'
import { getOrders, exportOrders, assignOrder } from '@/api/order'
import { getTechnicians, recommendTechnicians } from '@/api/user'
import { getFileUrl } from '@/api/file'
import { STATUS_MAP, FAULT_TYPES, SkillType, SkillTypeLabels, type WorkOrder, type User } from '@/types'

// 技能选项列表
const skillOptions = Object.entries(SkillTypeLabels).map(([key, label]) => ({
  value: key,
  label: label
}))
const loading = ref(false)
const orders = ref<WorkOrder[]>([])
const total = ref(0)
const detailVisible = ref(false)
const currentOrder = ref<WorkOrder | null>(null)
const dateRange = ref<string[]>([])

// 派单相关状态
const assignVisible = ref(false)
const assignOrderData = ref<WorkOrder | null>(null)
const selectedTechnician = ref<number | null>(null)
const technicians = ref<User[]>([])
const loadingTechnicians = ref(false)
const assigning = ref(false)
const selectedSkillFilter = ref<string>('')
const recommendedTechnicians = ref<User[]>([])
const showRecommendAlert = ref(false)
const recommendAlertMessage = ref('')
const recommendAlertType = ref<'success' | 'warning' | 'info'>('info')

const queryParams = reactive({
  current: 1,
  size: 10,
  status: '',
  faultType: '',
  keyword: '',
  startDate: '',
  endDate: ''
})

watch(dateRange, (val) => {
  queryParams.startDate = val?.[0] || ''
  queryParams.endDate = val?.[1] || ''
})

const getStatusLabel = (status: string) => STATUS_MAP[status as keyof typeof STATUS_MAP]?.label || status
const getStatusType = (status: string) => STATUS_MAP[status as keyof typeof STATUS_MAP]?.type || ''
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

const handleSearch = () => {
  queryParams.current = 1
  loadOrders()
}

const handleReset = () => {
  Object.assign(queryParams, { current: 1, status: '', faultType: '', keyword: '', startDate: '', endDate: '' })
  dateRange.value = []
  loadOrders()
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

const showDetail = (order: WorkOrder) => {
  currentOrder.value = order
  detailVisible.value = true
}

// 解析技能字符串为数组
const parseSkills = (skills?: string | string[]): string[] => {
  if (!skills) return []
  if (Array.isArray(skills)) return skills
  try {
    return JSON.parse(skills)
  } catch {
    return []
  }
}

// 获取维修人员显示标签
const getTechnicianLabel = (tech: User): string => {
  const skills = parseSkills(tech.skills)
  const skillLabels = skills.map(s => SkillTypeLabels[s as SkillType] || s).join('、')
  return skillLabels ? `${tech.realName} (${tech.phone}) - ${skillLabels}` : `${tech.realName} (${tech.phone})`
}

// 筛选后的维修人员列表
const filteredTechnicians = computed(() => {
  if (selectedSkillFilter.value) {
    return technicians.value.filter(tech => {
      const skills = parseSkills(tech.skills)
      return skills.includes(selectedSkillFilter.value)
    })
  }
  if (recommendedTechnicians.value.length > 0) {
    return recommendedTechnicians.value
  }
  return technicians.value
})

// 加载维修人员列表
const loadTechnicians = async () => {
  loadingTechnicians.value = true
  try {
    const res = await getTechnicians()
    technicians.value = res.data || []
  } catch (error) {
    console.error('加载维修人员失败', error)
  } finally {
    loadingTechnicians.value = false
  }
}

// 根据故障类型加载推荐的维修人员
const loadRecommendedTechnicians = async (faultType: string) => {
  loadingTechnicians.value = true
  try {
    const res = await recommendTechnicians(faultType)
    recommendedTechnicians.value = res.data || []
    
    if (recommendedTechnicians.value.length > 0) {
      showRecommendAlert.value = true
      recommendAlertMessage.value = `已根据故障类型"${faultType}"推荐 ${recommendedTechnicians.value.length} 名匹配技能的维修人员`
      recommendAlertType.value = 'success'
    } else {
      showRecommendAlert.value = true
      recommendAlertMessage.value = `没有匹配"${faultType}"技能的维修人员，已显示所有可用维修人员`
      recommendAlertType.value = 'warning'
    }
  } catch (error) {
    console.error('加载推荐维修人员失败', error)
    recommendedTechnicians.value = []
    showRecommendAlert.value = false
  } finally {
    loadingTechnicians.value = false
  }
}

// 显示派单弹窗
const showAssignDialog = (order: WorkOrder) => {
  if (order.status !== 'PENDING') {
    ElMessage.warning('该工单已派单或状态不允许派单')
    return
  }
  assignOrderData.value = order
  selectedTechnician.value = null
  assignVisible.value = true
}

// 派单弹窗打开时
const onAssignDialogOpen = async () => {
  selectedSkillFilter.value = ''
  recommendedTechnicians.value = []
  showRecommendAlert.value = false
  
  await loadTechnicians()
  
  if (assignOrderData.value?.faultType) {
    loadRecommendedTechnicians(assignOrderData.value.faultType)
  }
}

// 技能筛选变化时
const onSkillFilterChange = async (skill: string) => {
  selectedTechnician.value = null
  
  if (skill) {
    showRecommendAlert.value = false
    recommendedTechnicians.value = []
    
    loadingTechnicians.value = true
    try {
      const res = await getTechnicians(skill)
      technicians.value = res.data || []
      
      if (technicians.value.length === 0) {
        showRecommendAlert.value = true
        recommendAlertMessage.value = `没有具有"${SkillTypeLabels[skill as SkillType] || skill}"技能的维修人员`
        recommendAlertType.value = 'warning'
        await loadTechnicians()
      }
    } catch (error) {
      console.error('筛选维修人员失败', error)
    } finally {
      loadingTechnicians.value = false
    }
  } else {
    await loadTechnicians()
    if (assignOrderData.value?.faultType) {
      loadRecommendedTechnicians(assignOrderData.value.faultType)
    }
  }
}

// 确认派单
const handleAssign = async () => {
  if (!selectedTechnician.value || !assignOrderData.value) {
    ElMessage.warning('请选择维修人员')
    return
  }
  assigning.value = true
  try {
    await assignOrder({ orderId: assignOrderData.value.id, technicianId: selectedTechnician.value })
    ElMessage.success('派单成功')
    assignVisible.value = false
    loadOrders()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '派单失败')
  } finally {
    assigning.value = false
  }
}

const goAssign = (order: WorkOrder) => {
  showAssignDialog(order)
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped lang="scss">
.order-list-page {
  .page-header {
    margin-bottom: 20px;
    h2 { margin: 0; color: var(--color-text-primary); }
  }

  .filter-card {
    margin-bottom: 20px;
    .filter-form { display: flex; flex-wrap: wrap; gap: 8px; }
  }

  .table-card {
    .pagination {
      display: flex;
      justify-content: flex-end;
      margin-top: 20px;
    }
  }

  .images-section {
    margin-top: 20px;
    h4 { margin: 0 0 12px; color: var(--color-text-primary); }
  }

  .assign-form {
    .technician-option {
      display: flex;
      justify-content: space-between;
      align-items: center;
      width: 100%;

      .skill-tags {
        display: flex;
        flex-wrap: wrap;
        gap: 2px;
      }
    }
  }
}
</style>
