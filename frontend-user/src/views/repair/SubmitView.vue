<template>
  <div class="submit-page">
    <div class="page-header">
      <h2>报修提交</h2>
    </div>
    
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="submit-form">
      <!-- 用户信息（自动填充） -->
      <div class="user-info card">
        <div class="info-item">
          <span class="label">姓名</span>
          <span class="value">{{ userStore.user?.realName }}</span>
        </div>
        <div class="info-item">
          <span class="label">电话</span>
          <span class="value">{{ userStore.user?.phone }}</span>
        </div>
        <div class="info-item">
          <span class="label">地址</span>
          <span class="value">{{ userStore.user?.address }}</span>
        </div>
      </div>
      
      <!-- 故障信息 -->
      <div class="card">
        <el-form-item label="故障类型" prop="faultType">
          <el-select v-model="form.faultType" placeholder="请选择故障类型" style="width: 100%;">
            <el-option 
              v-for="item in FAULT_TYPES" 
              :key="item.value" 
              :label="item.label" 
              :value="item.value" 
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="故障描述" prop="description">
          <el-input 
            v-model="form.description" 
            type="textarea" 
            :rows="4"
            placeholder="请详细描述故障情况"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item>
          <template #label>
            <span>故障图片</span>
            <span class="label-tip">（最多5张，支持jpg、png格式）</span>
          </template>
          <el-upload
            v-model:file-list="fileList"
            action="#"
            list-type="picture-card"
            :auto-upload="false"
            :limit="5"
            multiple
            accept=".jpg,.jpeg,.png"
            :on-preview="handlePreview"
            :on-remove="handleRemove"
            :on-change="handleChange"
            :on-exceed="handleExceed"
            :before-upload="beforeUpload"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </div>
      
      <el-button 
        type="primary" 
        size="large" 
        :loading="loading"
        class="submit-btn btn-submit"
        @click="handleSubmit"
      >
        提交报修
      </el-button>
    </el-form>
    
    <!-- 图片预览 -->
    <el-dialog v-model="previewVisible" title="图片预览">
      <img :src="previewUrl" style="width: 100%;" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import type { FormInstance, FormRules, UploadFile, UploadUserFile } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { orderApi } from '@/api/order'
import { fileApi } from '@/api/file'
import { FAULT_TYPES } from '@/types'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)
const fileList = ref<UploadUserFile[]>([])
const previewVisible = ref(false)
const previewUrl = ref('')

const form = reactive({
  faultType: '',
  description: ''
})

const rules: FormRules = {
  faultType: [
    { required: true, message: '请选择故障类型', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请输入故障描述', trigger: 'blur' }
  ]
}

const handlePreview = (file: UploadFile) => {
  previewUrl.value = file.url || ''
  previewVisible.value = true
}

const handleRemove = () => {}

const handleChange = (file: UploadFile, files: UploadUserFile[]) => {
  fileList.value = files
}

const handleExceed = () => {
  ElMessage.warning('最多只能上传5张图片')
}

const beforeUpload = (file: File) => {
  const isValidType = ['image/jpeg', 'image/png'].includes(file.type)
  if (!isValidType) {
    ElMessage.error('只支持jpg、png格式的图片')
    return false
  }
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过5MB')
    return false
  }
  return true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      // 上传图片
      const imageUrls: string[] = []
      for (const file of fileList.value) {
        if (file.raw) {
          const url = await fileApi.upload(file.raw)
          imageUrls.push(url)
        }
      }
      
      // 创建工单
      const order = await orderApi.create({
        faultType: form.faultType,
        description: form.description,
        imageUrls
      })
      
      ElMessage.success(`报修提交成功，工单号：${order.orderNo}`)
      router.push('/repair/progress')
    } catch (error) {
      // 错误已处理
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped lang="scss">
.submit-page {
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

.user-info {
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

.submit-form {
  .el-form-item {
    margin-bottom: var(--spacing-md);
  }
  
  .label-tip {
    font-size: 12px;
    color: var(--color-text-secondary);
    font-weight: normal;
    margin-left: 4px;
  }
}

.submit-btn {
  width: 100%;
  margin-top: var(--spacing-md);
}
</style>
