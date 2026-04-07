<template>
  <div class="home-page">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <h2>您好，{{ userStore.user?.realName }}</h2>
      <p>{{ userStore.user?.address }}</p>
    </div>
    
    <!-- 快捷入口 -->
    <div class="quick-actions">
      <div class="action-item" @click="$router.push('/repair/submit')">
        <div class="action-icon" style="background: var(--color-primary);">
          <el-icon><EditPen /></el-icon>
        </div>
        <span>我要报修</span>
      </div>
      <div class="action-item" @click="$router.push('/repair/progress')">
        <div class="action-icon" style="background: var(--color-success);">
          <el-icon><Document /></el-icon>
        </div>
        <span>进度查询</span>
      </div>
      <div class="action-item" @click="$router.push('/announcements')">
        <div class="action-icon" style="background: var(--color-warning);">
          <el-icon><Bell /></el-icon>
        </div>
        <span>社区公告</span>
      </div>
      <div class="action-item" @click="$router.push('/help')">
        <div class="action-icon" style="background: var(--color-text-secondary);">
          <el-icon><QuestionFilled /></el-icon>
        </div>
        <span>帮助中心</span>
      </div>
    </div>
    
    <!-- 最近工单 -->
    <div class="section">
      <div class="section-header">
        <h3>最近报修</h3>
        <el-button text type="primary" @click="$router.push('/repair/progress')">查看全部</el-button>
      </div>
      
      <div v-if="loading" class="loading">
        <el-skeleton :rows="3" animated />
      </div>
      
      <div v-else-if="recentOrders.length === 0" class="empty">
        <el-empty description="暂无报修记录" />
      </div>
      
      <div v-else class="order-list">
        <div 
          v-for="order in recentOrders" 
          :key="order.id" 
          class="order-item"
          @click="$router.push('/repair/progress')"
        >
          <div class="order-info">
            <div class="order-no">{{ order.orderNo }}</div>
            <div class="order-type">{{ order.faultType }}</div>
          </div>
          <el-tag :type="STATUS_MAP[order.status].type" size="small">
            {{ STATUS_MAP[order.status].label }}
          </el-tag>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { EditPen, Document, Bell, QuestionFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { orderApi } from '@/api/order'
import { STATUS_MAP } from '@/types'
import type { WorkOrder } from '@/types'

const userStore = useUserStore()
const loading = ref(false)
const recentOrders = ref<WorkOrder[]>([])

onMounted(async () => {
  loading.value = true
  try {
    const res = await orderApi.getMyOrders({ page: 1, size: 5 })
    recentOrders.value = res.records
  } catch (error) {
    // 错误已处理
  } finally {
    loading.value = false
  }
})
</script>

<style scoped lang="scss">
.home-page {
  padding: var(--spacing-md);
}

.welcome-section {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-light) 100%);
  color: white;
  padding: var(--spacing-lg);
  border-radius: var(--border-radius-md);
  margin-bottom: var(--spacing-md);
  
  h2 {
    margin: 0 0 var(--spacing-xs);
    font-size: 18px;
  }
  
  p {
    margin: 0;
    opacity: 0.9;
    font-size: 14px;
  }
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-lg);
  
  .action-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    cursor: pointer;
    
    .action-icon {
      width: 50px;
      height: 50px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      margin-bottom: var(--spacing-xs);
      
      .el-icon {
        font-size: 24px;
      }
    }
    
    span {
      font-size: 12px;
      color: var(--color-text-secondary);
    }
  }
}

.section {
  background: var(--color-bg-card);
  border-radius: var(--border-radius-md);
  padding: var(--spacing-md);
  
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: var(--spacing-md);
    
    h3 {
      margin: 0;
      font-size: 16px;
    }
  }
}

.order-list {
  .order-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: var(--spacing-sm) 0;
    border-bottom: 1px solid var(--color-border-light);
    cursor: pointer;
    
    &:last-child {
      border-bottom: none;
    }
    
    .order-info {
      .order-no {
        font-size: 14px;
        color: var(--color-text-primary);
        margin-bottom: 2px;
      }
      
      .order-type {
        font-size: 12px;
        color: var(--color-text-secondary);
      }
    }
  }
}

.loading, .empty {
  padding: var(--spacing-lg) 0;
}
</style>
