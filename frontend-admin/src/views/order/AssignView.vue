<template>
  <div class="assign-page">
    <div class="page-header">
      <h2>派单处理</h2>
    </div>

    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>待派单工单 ({{ total }})</span>
          <el-button type="primary" :disabled="selectedOrders.length === 0" @click="showBatchAssign">
            批量派单 ({{ selectedOrders.length }})
          </el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="orders" @selection-change="handleSelectionChange" style="width: 100%">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="orderNo" label="工单号" width="150" />
        <el-table-column prop="faultType" label="故障类型" width="100" />
        <el-table-column prop="residentName" label="报修人" width="100" />
        <el-table-column prop="residentPhone" label="联系电话" width="120" />
        <el-table-column prop="residentAddress" label="地址" min-width="150" show-overflow-tooltip />
        <el-table-column prop="description" label="故障描述" min-width="150" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="提交时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="showSingleAssign(row)">派单</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadOrders"
          @current-change="loadOrders"
        />
      </div>
    </el-card>

    <!-- 单个派单弹窗 -->
    <el-dialog v-model="singleAssignVisible" title="派单" width="550px" @open="onSingleAssignOpen">
      <div v-if="currentOrder" class="assign-form">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="工单号">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="故障类型">{{ currentOrder.faultType }}</el-descriptions-item>
          <el-descriptions-item label="报修地址">{{ currentOrder.residentAddress }}</el-descriptions-item>
        </el-descriptions>

        <!-- 技能筛选下拉框 -->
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

        <!-- 推荐提示 -->
        <el-alert
          v-if="showRecommendAlert"
          :title="recommendAlertMessage"
          :type="recommendAlertType"
          :closable="false"
          show-icon
          style="margin-bottom: 16px"
        />

        <!-- 选择维修人员 -->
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
        <el-button @click="singleAssignVisible = false">取消</el-button>
        <el-button type="primary" class="btn-assign" :loading="assigning" @click="handleSingleAssign">确认派单</el-button>
      </template>
    </el-dialog>

    <!-- 批量派单弹窗 -->
    <el-dialog v-model="batchAssignVisible" title="批量派单" width="550px" @open="onBatchAssignOpen">
      <div class="assign-form">
        <p>已选择 <strong>{{ selectedOrders.length }}</strong> 个工单</p>

        <!-- 技能筛选下拉框 -->
        <el-form-item label="技能筛选">
          <el-select
            v-model="batchSkillFilter"
            placeholder="按技能筛选维修人员"
            clearable
            style="width: 100%"
            @change="onBatchSkillFilterChange"
          >
            <el-option
              v-for="item in skillOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>

        <!-- 选择维修人员 -->
        <el-form-item label="选择维修人员">
          <el-select
            v-model="selectedTechnician"
            placeholder="请选择维修人员"
            style="width: 100%"
            :loading="loadingTechnicians"
          >
            <el-option
              v-for="tech in batchFilteredTechnicians"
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
        <el-button @click="batchAssignVisible = false">取消</el-button>
        <el-button type="primary" class="btn-assign" :loading="assigning" @click="handleBatchAssign">确认派单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getPendingOrders, assignOrder, batchAssignOrders } from '@/api/order'
import { getTechnicians, recommendTechnicians } from '@/api/user'
import type { WorkOrder, User } from '@/types'
import { SkillType, SkillTypeLabels } from '@/types'

// 技能选项列表
const skillOptions = Object.entries(SkillTypeLabels).map(([key, label]) => ({
  value: key,
  label: label
}))

const loading = ref(false)
const loadingTechnicians = ref(false)
const assigning = ref(false)
const orders = ref<WorkOrder[]>([])
const technicians = ref<User[]>([])
const recommendedTechnicians = ref<User[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const selectedOrders = ref<WorkOrder[]>([])
const currentOrder = ref<WorkOrder | null>(null)
const selectedTechnician = ref<number | null>(null)
const singleAssignVisible = ref(false)
const batchAssignVisible = ref(false)

// 技能筛选相关
const selectedSkillFilter = ref<string>('')
const batchSkillFilter = ref<string>('')
const showRecommendAlert = ref(false)
const recommendAlertMessage = ref('')
const recommendAlertType = ref<'success' | 'warning' | 'info'>('info')

const formatDate = (dateStr: string) => dateStr ? new Date(dateStr).toLocaleString('zh-CN') : ''

// 解析技能字符串为数组
const parseSkills = (skills?: string | string[]): string[] => {
  if (!skills) return []
  // 如果已经是数组，直接返回
  if (Array.isArray(skills)) return skills
  // 如果是字符串，尝试解析JSON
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

// 单个派单时的筛选后维修人员列表
const filteredTechnicians = computed(() => {
  // 如果有技能筛选，按技能筛选
  if (selectedSkillFilter.value) {
    return technicians.value.filter(tech => {
      const skills = parseSkills(tech.skills)
      return skills.includes(selectedSkillFilter.value)
    })
  }
  // 如果有推荐的维修人员，优先显示推荐的
  if (recommendedTechnicians.value.length > 0) {
    return recommendedTechnicians.value
  }
  // 否则显示所有维修人员
  return technicians.value
})

// 批量派单时的筛选后维修人员列表
const batchFilteredTechnicians = computed(() => {
  if (batchSkillFilter.value) {
    return technicians.value.filter(tech => {
      const skills = parseSkills(tech.skills)
      return skills.includes(batchSkillFilter.value)
    })
  }
  return technicians.value
})

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await getPendingOrders({ current: currentPage.value, size: pageSize.value })
    orders.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载工单失败', error)
  } finally {
    loading.value = false
  }
}

const loadTechnicians = async () => {
  loadingTechnicians.value = true
  try {
    const res = await getTechnicians()
    technicians.value = res.data || []
    console.log('加载维修人员:', technicians.value)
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
      // 没有匹配的维修人员，显示所有可用维修人员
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

// 单个派单对话框打开时
const onSingleAssignOpen = async () => {
  selectedSkillFilter.value = ''
  recommendedTechnicians.value = []
  showRecommendAlert.value = false
  
  // 确保加载维修人员列表
  await loadTechnicians()
  
  // 根据工单故障类型自动推荐维修人员
  if (currentOrder.value?.faultType) {
    loadRecommendedTechnicians(currentOrder.value.faultType)
  }
}

// 批量派单对话框打开时
const onBatchAssignOpen = async () => {
  batchSkillFilter.value = ''
  // 确保加载维修人员列表
  await loadTechnicians()
}

// 技能筛选变化时
const onSkillFilterChange = async (skill: string) => {
  selectedTechnician.value = null
  
  if (skill) {
    // 清除推荐提示，使用筛选
    showRecommendAlert.value = false
    recommendedTechnicians.value = []
    
    loadingTechnicians.value = true
    try {
      const res = await getTechnicians(skill)
      const filtered = res.data || []
      
      // 更新technicians列表为筛选结果
      technicians.value = filtered
      
      if (filtered.length === 0) {
        showRecommendAlert.value = true
        recommendAlertMessage.value = `没有具有"${SkillTypeLabels[skill as SkillType] || skill}"技能的维修人员`
        recommendAlertType.value = 'warning'
        // 重新加载所有维修人员
        await loadTechnicians()
      }
    } catch (error) {
      console.error('筛选维修人员失败', error)
    } finally {
      loadingTechnicians.value = false
    }
  } else {
    // 清除筛选，重新加载所有维修人员和推荐
    await loadTechnicians()
    if (currentOrder.value?.faultType) {
      loadRecommendedTechnicians(currentOrder.value.faultType)
    }
  }
}

// 批量派单技能筛选变化时
const onBatchSkillFilterChange = async (skill: string) => {
  selectedTechnician.value = null
  
  if (skill) {
    loadingTechnicians.value = true
    try {
      const res = await getTechnicians(skill)
      technicians.value = res.data || []
    } catch (error) {
      console.error('筛选维修人员失败', error)
    } finally {
      loadingTechnicians.value = false
    }
  } else {
    await loadTechnicians()
  }
}

const handleSelectionChange = (selection: WorkOrder[]) => {
  selectedOrders.value = selection
}

const showSingleAssign = (order: WorkOrder) => {
  currentOrder.value = order
  selectedTechnician.value = null
  singleAssignVisible.value = true
}

const showBatchAssign = () => {
  selectedTechnician.value = null
  batchAssignVisible.value = true
}

const handleSingleAssign = async () => {
  if (!selectedTechnician.value || !currentOrder.value) {
    ElMessage.warning('请选择维修人员')
    return
  }
  assigning.value = true
  try {
    await assignOrder({ orderId: currentOrder.value.id, technicianId: selectedTechnician.value })
    ElMessage.success('派单成功')
    singleAssignVisible.value = false
    loadOrders()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '派单失败')
  } finally {
    assigning.value = false
  }
}

const handleBatchAssign = async () => {
  if (!selectedTechnician.value) {
    ElMessage.warning('请选择维修人员')
    return
  }
  assigning.value = true
  try {
    await batchAssignOrders({
      orderIds: selectedOrders.value.map(o => o.id),
      technicianId: selectedTechnician.value
    })
    ElMessage.success('批量派单成功')
    batchAssignVisible.value = false
    selectedOrders.value = []
    loadOrders()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '批量派单失败')
  } finally {
    assigning.value = false
  }
}

onMounted(() => {
  loadOrders()
  loadTechnicians()
})
</script>

<style scoped lang="scss">
.assign-page {
  .page-header {
    margin-bottom: 20px;
    h2 { margin: 0; color: var(--color-text-primary); }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .pagination {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }

  .assign-form {
    p { margin: 0 0 16px; color: var(--text-secondary); }
  }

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
</style>
