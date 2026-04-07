<template>
  <div class="log-page">
    <div class="page-header"><h2>操作日志</h2></div>

    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="模块">
          <el-select v-model="queryParams.module" placeholder="全部模块" clearable style="width: 120px">
            <el-option v-for="m in modules" :key="m" :label="m" :value="m" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期"
            end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 240px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table v-loading="loading" :data="logs" style="width: 100%">
        <el-table-column prop="userName" label="操作人" width="100" />
        <el-table-column prop="module" label="模块" width="100" />
        <el-table-column prop="action" label="操作" width="120" />
        <el-table-column prop="params" label="参数" min-width="200" show-overflow-tooltip />
        <el-table-column prop="result" label="结果" width="80">
          <template #default="{ row }">
            <el-tag :type="row.result === 'SUCCESS' ? 'success' : 'danger'" size="small">{{ row.result === 'SUCCESS' ? '成功' : '失败' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ip" label="IP地址" width="130" />
        <el-table-column prop="createdAt" label="操作时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination v-model:current-page="queryParams.current" v-model:page-size="queryParams.size" :total="total"
          :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next" @size-change="loadLogs" @current-change="loadLogs" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { getOperationLogs, getLogModules } from '@/api/log'
import type { OperationLog } from '@/types'

const loading = ref(false)
const logs = ref<OperationLog[]>([])
const modules = ref<string[]>([])
const total = ref(0)
const dateRange = ref<string[]>([])

const queryParams = reactive({ current: 1, size: 10, module: '', startDate: '', endDate: '' })

watch(dateRange, (val) => { queryParams.startDate = val?.[0] || ''; queryParams.endDate = val?.[1] || '' })

const formatDate = (dateStr: string) => dateStr ? new Date(dateStr).toLocaleString('zh-CN') : ''

const loadLogs = async () => {
  loading.value = true
  try { const res = await getOperationLogs(queryParams); logs.value = res.data.records || []; total.value = res.data.total || 0 }
  catch (error) { console.error('加载日志失败', error) }
  finally { loading.value = false }
}

const loadModules = async () => {
  try { const res = await getLogModules(); modules.value = res.data || [] }
  catch (error) { console.error('加载模块失败', error) }
}

const handleSearch = () => { queryParams.current = 1; loadLogs() }
const handleReset = () => { Object.assign(queryParams, { current: 1, module: '', startDate: '', endDate: '' }); dateRange.value = []; loadLogs() }

onMounted(() => { loadLogs(); loadModules() })
</script>

<style scoped lang="scss">
.log-page {
  .page-header { margin-bottom: 20px; h2 { margin: 0; color: var(--color-text-primary); } }
  .filter-card { margin-bottom: 20px; }
  .pagination { display: flex; justify-content: flex-end; margin-top: 20px; }
}
</style>
