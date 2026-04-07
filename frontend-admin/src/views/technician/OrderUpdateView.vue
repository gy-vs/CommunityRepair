<template>
  <div class="order-update-page">
    <div class="page-header">
      <el-button text @click="$router.back()"><el-icon><ArrowLeft /></el-icon> 返回</el-button>
      <h2>进度更新</h2>
    </div>

    <el-card v-loading="loading" class="order-card">
      <template v-if="order">
        <el-descriptions title="工单信息" :column="2" border>
          <el-descriptions-item label="工单号">{{ order.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(order.status)">{{ getStatusLabel(order.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="故障类型">{{ order.faultType }}</el-descriptions-item>
          <el-descriptions-item label="报修人">{{ order.residentName }} ({{ order.residentPhone }})</el-descriptions-item>
          <el-descriptions-item label="地址" :span="2">{{ order.residentAddress }}</el-descriptions-item>
          <el-descriptions-item label="故障描述" :span="2">{{ order.description }}</el-descriptions-item>
        </el-descriptions>

        <div v-if="order.images?.filter(i => i.imageType === 'FAULT').length" class="images-section">
          <h4>故障图片</h4>
          <el-image v-for="img in order.images.filter(i => i.imageType === 'FAULT')" :key="img.id"
            :src="getFileUrl(img.imageUrl)" :preview-src-list="order.images.filter(i => i.imageType === 'FAULT').map(i => getFileUrl(i.imageUrl))"
            fit="cover" style="width: 100px; height: 100px; margin-right: 8px" />
        </div>

        <el-divider />

        <div v-if="order.status === 'IN_PROGRESS'" class="complete-section">
          <h4>完成维修</h4>
          <p class="tip">请上传维修完成后的图片作为凭证（至少1张）</p>
          <el-upload v-model:file-list="fileList" :action="uploadUrl" :headers="uploadHeaders" list-type="picture-card"
            :on-success="handleUploadSuccess" :on-remove="handleRemove" :before-upload="beforeUpload" accept="image/*">
            <el-icon><Plus /></el-icon>
          </el-upload>
          <el-button type="primary" size="large" :loading="completing" :disabled="uploadedUrls.length === 0" @click="handleComplete" style="margin-top: 20px">
            确认完成
          </el-button>
        </div>

        <div v-else-if="order.status === 'COMPLETED'" class="completed-section">
          <el-result icon="success" title="维修已完成" :sub-title="`完成时间：${formatDate(order.completedAt)}`" />
          <div v-if="order.images?.filter(i => i.imageType === 'COMPLETION').length" class="images-section">
            <h4>完成图片</h4>
            <el-image v-for="img in order.images.filter(i => i.imageType === 'COMPLETION')" :key="img.id"
              :src="getFileUrl(img.imageUrl)" fit="cover" style="width: 100px; height: 100px; margin-right: 8px" />
          </div>
        </div>
      </template>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Plus } from '@element-plus/icons-vue'
import { getOrderDetail, completeOrder } from '@/api/order'
import { getFileUrl } from '@/api/file'
import { useUserStore } from '@/stores/user'
import type { WorkOrder } from '@/types'
import type { UploadFile, UploadRawFile } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const completing = ref(false)
const order = ref<WorkOrder | null>(null)
const fileList = ref<UploadFile[]>([])
const uploadedUrls = ref<string[]>([])

const uploadUrl = '/api/files/upload'
const uploadHeaders = computed(() => ({ Authorization: `Bearer ${userStore.token}` }))

const statusMap: Record<string, { label: string; type: string }> = {
  ASSIGNED: { label: '待接单', type: 'info' },
  IN_PROGRESS: { label: '维修中', type: '' },
  COMPLETED: { label: '已完成', type: 'success' }
}

const getStatusLabel = (status: string) => statusMap[status]?.label || status
const getStatusType = (status: string) => statusMap[status]?.type || ''
const formatDate = (dateStr: string) => dateStr ? new Date(dateStr).toLocaleString('zh-CN') : ''

const loadOrder = async () => {
  const id = Number(route.params.id)
  if (!id) { router.back(); return }
  loading.value = true
  try { const res = await getOrderDetail(id); order.value = res.data }
  catch (error) { ElMessage.error('加载工单失败'); router.back() }
  finally { loading.value = false }
}

const beforeUpload = (file: UploadRawFile) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) { ElMessage.error('只能上传图片文件'); return false }
  if (!isLt5M) { ElMessage.error('图片大小不能超过5MB'); return false }
  return true
}

const handleUploadSuccess = (response: any) => {
  if (response.code === 200) { uploadedUrls.value.push(response.data) }
  else { ElMessage.error('上传失败') }
}

const handleRemove = (file: UploadFile) => {
  const url = (file.response as any)?.data
  if (url) { uploadedUrls.value = uploadedUrls.value.filter(u => u !== url) }
}

const handleComplete = async () => {
  if (uploadedUrls.value.length === 0) { ElMessage.warning('请上传至少一张完成图片'); return }
  if (!order.value) return
  completing.value = true
  try { await completeOrder(order.value.id, uploadedUrls.value); ElMessage.success('维修完成'); loadOrder() }
  catch (error: any) { ElMessage.error(error.response?.data?.message || '操作失败') }
  finally { completing.value = false }
}

onMounted(() => { loadOrder() })
</script>

<style scoped lang="scss">
.order-update-page {
  .page-header { display: flex; align-items: center; gap: 12px; margin-bottom: 20px; h2 { margin: 0; color: var(--color-text-primary); } }
  .images-section { margin-top: 20px; h4 { margin: 0 0 12px; color: var(--color-text-primary); } }
  .complete-section { h4 { margin: 0 0 8px; color: var(--color-text-primary); } .tip { color: var(--color-text-secondary); font-size: 14px; margin: 0 0 16px; } }
  .completed-section { text-align: center; }
}
</style>
