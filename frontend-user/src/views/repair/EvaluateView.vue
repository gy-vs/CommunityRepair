<template>
  <div class="evaluate-page">
    <div class="page-header">
      <h2>评价反馈</h2>
    </div>
    
    <div v-if="loading" class="loading">
      <el-skeleton :rows="5" animated />
    </div>
    
    <template v-else-if="order">
      <!-- 工单信息 -->
      <div class="card order-info">
        <div class="info-item">
          <span class="label">工单号</span>
          <span class="value">{{ order.orderNo }}</span>
        </div>
        <div class="info-item">
          <span class="label">故障类型</span>
          <span class="value">{{ order.faultType }}</span>
        </div>
        <div class="info-item">
          <span class="label">维修人员</span>
          <span class="value">{{ order.technicianName }}</span>
        </div>
      </div>
      
      <!-- 评价表单 -->
      <div class="card">
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <el-form-item label="服务评分" prop="rating">
            <el-rate 
              v-model="form.rating" 
              :texts="['很差', '较差', '一般', '满意', '非常满意']"
              show-text
              size="large"
            />
          </el-form-item>
          
          <el-form-item label="评价内容" prop="content">
            <el-input 
              v-model="form.content" 
              type="textarea" 
              :rows="4"
              placeholder="请输入您的评价（选填）"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
        </el-form>
      </div>
      
      <el-button 
        type="primary" 
        size="large" 
        :loading="submitting"
        class="submit-btn btn-confirm"
        @click="handleSubmit"
      >
        提交评价
      </el-button>
    </template>
    
    <div v-else class="empty">
      <el-empty description="工单不存在" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { orderApi } from '@/api/order'
import { evaluationApi } from '@/api/evaluation'
import type { WorkOrder } from '@/types'

const route = useRoute()
const router = useRouter()

const formRef = ref<FormInstance>()
const loading = ref(false)
const submitting = ref(false)
const order = ref<WorkOrder | null>(null)

const form = reactive({
  rating: 5,
  content: ''
})

const rules: FormRules = {
  rating: [
    { required: true, message: '请选择评分', trigger: 'change' }
  ]
}

const loadOrder = async () => {
  const orderId = Number(route.params.id)
  if (!orderId) return
  
  loading.value = true
  try {
    order.value = await orderApi.getById(orderId)
    
    // 检查是否已评价
    if (order.value.evaluation) {
      ElMessage.warning('该工单已评价')
      router.back()
    }
    
    // 检查工单状态
    if (order.value.status !== 'COMPLETED') {
      ElMessage.warning('工单未完成，无法评价')
      router.back()
    }
  } catch (error) {
    // 错误已处理
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!formRef.value || !order.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitting.value = true
    try {
      await evaluationApi.create({
        orderId: order.value!.id,
        rating: form.rating,
        content: form.content
      })
      
      ElMessage.success('评价提交成功')
      router.push('/repair/progress')
    } catch (error) {
      // 错误已处理
    } finally {
      submitting.value = false
    }
  })
}

onMounted(() => {
  loadOrder()
})
</script>

<style scoped lang="scss">
.evaluate-page {
  padding: var(--spacing-md);
}

.page-header {
  margin-bottom: var(--spacing-md);
  
  h2 {
    margin: 0;
    font-size: 18px;
  }
}

.card {
  background: var(--color-bg-card);
  border-radius: var(--border-radius-md);
  padding: var(--spacing-md);
  margin-bottom: var(--spacing-md);
}

.order-info {
  .info-item {
    display: flex;
    justify-content: space-between;
    padding: var(--spacing-xs) 0;
    
    .label {
      color: var(--color-text-secondary);
    }
    
    .value {
      color: var(--color-text-primary);
    }
  }
}

.submit-btn {
  width: 100%;
}

.loading, .empty {
  padding: var(--spacing-xl) 0;
}
</style>
