<template>
  <div class="announcement-page">
    <div class="page-header">
      <h2>社区公告</h2>
    </div>

    <div v-loading="loading" class="announcement-list">
      <el-empty v-if="announcements.length === 0" description="暂无公告" />
      
      <el-card v-for="item in announcements" :key="item.id" class="announcement-card">
        <template #header>
          <div class="card-header">
            <h3>{{ item.title }}</h3>
            <span class="time">{{ formatDate(item.createdAt) }}</span>
          </div>
        </template>
        <div class="content" v-html="formatContent(item.content)"></div>
        <div class="footer">
          <span class="publisher">发布人：{{ item.publisherName || '管理员' }}</span>
        </div>
      </el-card>

      <div v-if="total > pageSize" class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="loadAnnouncements"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { announcementApi } from '@/api/announcement'
import type { Announcement } from '@/types'

const loading = ref(false)
const announcements = ref<Announcement[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN')
}

const formatContent = (content: string) => {
  return content?.replace(/\n/g, '<br>') || ''
}

const loadAnnouncements = async () => {
  loading.value = true
  try {
    const res = await announcementApi.getList({ page: currentPage.value, size: pageSize.value })
    announcements.value = res.records || []
    total.value = res.total || 0
  } catch (error) {
    console.error('加载公告失败', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadAnnouncements()
})
</script>

<style scoped lang="scss">
.announcement-page {
  padding: var(--spacing-md);

  .page-header {
    margin-bottom: 20px;
    h2 { margin: 0; color: var(--color-text-primary); }
  }

  .announcement-card {
    margin-bottom: 16px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      flex-wrap: wrap;
      gap: 8px;

      h3 {
        margin: 0;
        font-size: 16px;
        color: var(--color-text-primary);
      }

      .time {
        font-size: 13px;
        color: var(--color-text-secondary);
      }
    }

    .content {
      color: var(--color-text-primary);
      line-height: 1.8;
      font-size: 14px;
    }

    .footer {
      margin-top: 16px;
      padding-top: 12px;
      border-top: 1px solid var(--color-border);
      
      .publisher {
        font-size: 13px;
        color: var(--color-text-secondary);
      }
    }
  }

  .pagination {
    display: flex;
    justify-content: center;
    margin-top: 20px;
  }
}
</style>
