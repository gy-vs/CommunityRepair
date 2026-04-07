<template>
  <div class="profile-page">
    <div class="page-header">
      <h2>个人中心</h2>
    </div>

    <el-row :gutter="20">
      <el-col :xs="24" :sm="24" :md="10" :lg="8">
        <el-card class="profile-card">
          <div class="avatar-section">
            <el-avatar :size="80" class="avatar">
              {{ userStore.user?.realName?.charAt(0) || 'U' }}
            </el-avatar>
            <h3>{{ userStore.user?.realName }}</h3>
            <p class="phone">{{ userStore.user?.phone }}</p>
          </div>
          
          <el-divider />
          
          <el-form :model="profileForm" :rules="rules" ref="formRef" label-position="top" v-if="userStore.user">
            <el-form-item label="用户名">
              <el-input :model-value="userStore.user?.username" disabled />
              <div class="form-tip">用户名注册后不可修改</div>
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="profileForm.realName" placeholder="请输入真实姓名" />
            </el-form-item>
            <el-form-item label="住址" prop="address">
              <el-input v-model="profileForm.address" type="textarea" :rows="2" placeholder="请输入住址" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdateProfile" :loading="updating" style="width: 100%">
                保存修改
              </el-button>
            </el-form-item>
          </el-form>
          <el-empty v-else description="请先登录" />
        </el-card>

        <!-- 最新公告 -->
        <el-card class="announcement-card">
          <template #header>
            <div class="card-header">
              <span>社区公告</span>
              <el-button text type="primary" @click="goAnnouncements">查看全部</el-button>
            </div>
          </template>
          <div v-loading="loadingAnnouncements">
            <el-empty v-if="announcements.length === 0" description="暂无公告" :image-size="60" />
            <div v-else class="announcement-list">
              <div v-for="item in announcements" :key="item.id" class="announcement-item" @click="goAnnouncements">
                <div class="title">{{ item.title }}</div>
                <div class="time">{{ formatDate(item.createdAt) }}</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="24" :md="14" :lg="16">
        <el-card class="history-card">
          <template #header>
            <div class="card-header">
              <span>报修历史</span>
              <el-button text type="primary" @click="loadOrders">刷新</el-button>
            </div>
          </template>
          
          <div v-loading="loading">
            <el-empty v-if="orders.length === 0" description="暂无报修记录" />
            <div v-else class="order-list">
              <div v-for="order in orders" :key="order.id" class="order-item" @click="showOrderDetail(order)">
                <div class="order-header">
                  <span class="order-no">{{ order.orderNo }}</span>
                  <el-tag :type="getStatusType(order.status)" size="small">
                    {{ getStatusLabel(order.status) }}
                  </el-tag>
                </div>
                <div class="order-info">
                  <span class="fault-type">{{ order.faultType }}</span>
                  <span class="time">{{ formatDate(order.createdAt) }}</span>
                </div>
                <p class="description">{{ order.description }}</p>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 工单详情抽屉 -->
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
            <el-tag :type="getStatusType(currentOrder.status)" size="small">
              {{ getStatusLabel(currentOrder.status) }}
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
            <el-timeline-item timestamp="提交时间">
              {{ formatDate(currentOrder.createdAt) }}
            </el-timeline-item>
            <el-timeline-item v-if="currentOrder.assignedAt" timestamp="派单时间">
              {{ formatDate(currentOrder.assignedAt) }}
            </el-timeline-item>
            <el-timeline-item v-if="currentOrder.acceptedAt" timestamp="接单时间">
              {{ formatDate(currentOrder.acceptedAt) }}
            </el-timeline-item>
            <el-timeline-item v-if="currentOrder.completedAt" timestamp="完成时间">
              {{ formatDate(currentOrder.completedAt) }}
            </el-timeline-item>
          </el-timeline>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { userApi } from '@/api/user'
import { orderApi } from '@/api/order'
import { announcementApi } from '@/api/announcement'
import type { WorkOrder, Announcement } from '@/types'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref<FormInstance>()
const loading = ref(false)
const updating = ref(false)
const loadingAnnouncements = ref(false)
const orders = ref<WorkOrder[]>([])
const announcements = ref<Announcement[]>([])
const detailVisible = ref(false)
const currentOrder = ref<WorkOrder | null>(null)

const profileForm = reactive({
  phone: userStore.user?.phone || '',
  realName: userStore.user?.realName || '',
  address: userStore.user?.address || ''
})

const rules: FormRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入住址', trigger: 'blur' }
  ]
}

const statusMap: Record<string, { label: string; type: string }> = {
  PENDING: { label: '待派单', type: 'warning' },
  ASSIGNED: { label: '已派单', type: 'info' },
  IN_PROGRESS: { label: '维修中', type: '' },
  COMPLETED: { label: '已完成', type: 'success' }
}

const getStatusLabel = (status: string) => statusMap[status]?.label || status
const getStatusType = (status: string) => statusMap[status]?.type || ''

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN')
}

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await orderApi.getMyOrders({ page: 1, size: 50 })
    orders.value = res.records || []
  } catch (error) {
    console.error('加载报修历史失败', error)
  } finally {
    loading.value = false
  }
}

const handleUpdateProfile = async () => {
  const valid = await formRef.value?.validate()
  if (!valid) return

  updating.value = true
  try {
    await userApi.updateProfile(profileForm)
    userStore.updateUserInfo(profileForm)
    ElMessage.success('个人信息更新成功')
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '更新失败')
  } finally {
    updating.value = false
  }
}

const showOrderDetail = (order: WorkOrder) => {
  currentOrder.value = order
  detailVisible.value = true
}

const loadAnnouncements = async () => {
  loadingAnnouncements.value = true
  try {
    const res = await announcementApi.getList({ page: 1, size: 3 })
    announcements.value = res.records || []
  } catch (error) {
    console.error('加载公告失败', error)
  } finally {
    loadingAnnouncements.value = false
  }
}

const goAnnouncements = () => {
  router.push('/announcements')
}

onMounted(() => {
  loadOrders()
  loadAnnouncements()
})
</script>

<style scoped lang="scss">
.profile-page {
  padding: var(--spacing-md);

  .page-header {
    margin-bottom: 20px;
    h2 { margin: 0; color: var(--color-text-primary); }
  }

  .profile-card {
    .avatar-section {
      text-align: center;
      padding: 20px 0;
      .avatar {
        background: var(--color-primary);
        color: #fff;
        font-size: 28px;
      }
      h3 { margin: 12px 0 4px; color: var(--color-text-primary); }
      .phone { color: var(--color-text-secondary); margin: 0; }
    }
    
    .form-tip {
      font-size: 12px;
      color: var(--color-text-secondary);
      margin-top: 4px;
    }
  }

  .history-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .order-list {
      .order-item {
        padding: 16px;
        border: 1px solid var(--color-border);
        border-radius: 8px;
        margin-bottom: 12px;
        cursor: pointer;
        transition: all 0.3s;

        &:hover {
          border-color: var(--color-primary);
          box-shadow: 0 2px 8px rgba(145, 127, 179, 0.15);
        }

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
          font-size: 13px;
          color: var(--color-text-secondary);
          margin-bottom: 8px;
        }

        .description {
          margin: 0;
          font-size: 14px;
          color: var(--color-text-secondary);
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .profile-page {
    .el-col { margin-bottom: 16px; }
  }
}

.announcement-card {
  margin-top: 16px;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .announcement-list {
    .announcement-item {
      padding: 12px 0;
      border-bottom: 1px solid var(--color-border-light);
      cursor: pointer;
      
      &:last-child {
        border-bottom: none;
      }
      
      &:hover {
        .title {
          color: var(--color-primary);
        }
      }
      
      .title {
        font-size: 14px;
        color: var(--color-text-primary);
        margin-bottom: 4px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
      
      .time {
        font-size: 12px;
        color: var(--color-text-secondary);
      }
    }
  }
}

.order-detail {
  padding: 0 16px;
  
  .detail-section {
    margin-bottom: 24px;
    
    h4 {
      margin: 0 0 16px;
      font-size: 16px;
      color: var(--color-text-primary);
    }
    
    .detail-item {
      display: flex;
      justify-content: space-between;
      padding: 8px 0;
      border-bottom: 1px solid var(--color-border-light);
      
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
}
</style>
