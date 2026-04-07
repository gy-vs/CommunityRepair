<template>
  <div class="announcement-manage-page">
    <div class="page-header">
      <h2>公告管理</h2>
      <el-button type="primary" @click="showCreateDialog">发布公告</el-button>
    </div>

    <el-card class="table-card">
      <el-table v-loading="loading" :data="announcements" style="width: 100%">
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="publisherName" label="发布人" width="100" />
        <el-table-column prop="createdAt" label="发布时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="showEditDialog(row)">编辑</el-button>
            <el-button text type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" :total="total"
          :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next" @size-change="loadAnnouncements" @current-change="loadAnnouncements" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '发布公告'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title"><el-input v-model="form.title" placeholder="请输入公告标题" /></el-form-item>
        <el-form-item label="内容" prop="content"><el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入公告内容" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">{{ isEdit ? '保存' : '发布' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { getAnnouncements, createAnnouncement, updateAnnouncement, deleteAnnouncement } from '@/api/announcement'
import type { Announcement } from '@/types'

const loading = ref(false)
const submitting = ref(false)
const announcements = ref<Announcement[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const form = reactive({ title: '', content: '' })
const rules: FormRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const formatDate = (dateStr: string) => dateStr ? new Date(dateStr).toLocaleString('zh-CN') : ''

const loadAnnouncements = async () => {
  loading.value = true
  try {
    const res = await getAnnouncements({ current: currentPage.value, size: pageSize.value })
    announcements.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) { console.error('加载公告失败', error) }
  finally { loading.value = false }
}

const showCreateDialog = () => { isEdit.value = false; editId.value = null; Object.assign(form, { title: '', content: '' }); dialogVisible.value = true }
const showEditDialog = (item: Announcement) => { isEdit.value = true; editId.value = item.id; Object.assign(form, { title: item.title, content: item.content }); dialogVisible.value = true }

const handleSubmit = async () => {
  const valid = await formRef.value?.validate()
  if (!valid) return
  submitting.value = true
  try {
    if (isEdit.value && editId.value) { await updateAnnouncement(editId.value, form) }
    else { await createAnnouncement(form) }
    ElMessage.success(isEdit.value ? '保存成功' : '发布成功')
    dialogVisible.value = false
    loadAnnouncements()
  } catch (error: any) { ElMessage.error(error.response?.data?.message || '操作失败') }
  finally { submitting.value = false }
}

const handleDelete = async (item: Announcement) => {
  await ElMessageBox.confirm(`确定要删除公告"${item.title}"吗？`, '提示', { type: 'warning' })
  try { await deleteAnnouncement(item.id); ElMessage.success('删除成功'); loadAnnouncements() }
  catch (error: any) { ElMessage.error(error.response?.data?.message || '删除失败') }
}

onMounted(() => { loadAnnouncements() })
</script>

<style scoped lang="scss">
.announcement-manage-page {
  .page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; h2 { margin: 0; color: var(--color-text-primary); } }
  .pagination { display: flex; justify-content: flex-end; margin-top: 20px; }
}
</style>
