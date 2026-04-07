<template>
  <div class="statistics-page">
    <div class="page-header">
      <h2>评价统计</h2>
      <div class="date-picker-wrapper">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          @change="loadData"
        />
      </div>
    </div>

    <el-row :gutter="20" class="overview-row">
      <el-col :xs="12" :sm="6">
        <el-card class="overview-card">
          <div class="overview-value">{{ overallStats.totalCount }}</div>
          <div class="overview-label">总评价数</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="overview-card">
          <div class="overview-value">{{ overallStats.averageRating.toFixed(1) }}</div>
          <div class="overview-label">平均评分</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="overview-card">
          <div class="overview-value">{{ satisfactionRate }}%</div>
          <div class="overview-label">满意率(4星以上)</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="overview-card">
          <div class="overview-value">{{ overallSatisfaction }}%</div>
          <div class="overview-label">整体满意度</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 评分分布 -->
    <el-card class="distribution-card">
      <template #header><span>评分分布</span></template>
      <div class="rating-distribution">
        <div v-for="star in [5, 4, 3, 2, 1]" :key="star" class="rating-bar">
          <span class="star-label">{{ star }}星</span>
          <el-progress 
            :percentage="getRatingPercentage(star)" 
            :stroke-width="20"
            :color="getProgressColor(star)"
          />
          <span class="count-label">{{ getRatingCount(star) }}人</span>
        </div>
      </div>
    </el-card>

    <el-card class="ranking-card">
      <template #header><span>维修人员评分排名</span></template>
      <el-table v-loading="loading" :data="rankings" style="width: 100%">
        <el-table-column type="index" label="排名" width="80" />
        <el-table-column prop="technicianName" label="维修人员" width="120" />
        <el-table-column prop="totalCount" label="评价数" width="100" />
        <el-table-column prop="averageRating" label="平均评分" width="200">
          <template #default="{ row }">
            <el-rate v-model="row.averageRating" disabled show-score text-color="#ff9900" />
          </template>
        </el-table-column>
        <el-table-column label="评分分布" min-width="200">
          <template #default="{ row }">
            <div class="rating-dist">
              <span>5星:{{ row.rating5Count }}</span>
              <span>4星:{{ row.rating4Count }}</span>
              <span>3星:{{ row.rating3Count }}</span>
              <span>2星:{{ row.rating2Count }}</span>
              <span>1星:{{ row.rating1Count }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="showDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="detailVisible" title="评价详情" width="600px">
      <div v-if="currentTechnician">
        <h4>{{ currentTechnician.technicianName }} 的评价记录</h4>
        <el-table :data="evaluations" style="width: 100%">
          <el-table-column prop="residentName" label="评价人" width="100" />
          <el-table-column prop="rating" label="评分" width="150">
            <template #default="{ row }">
              <el-rate v-model="row.rating" disabled />
            </template>
          </el-table-column>
          <el-table-column prop="content" label="评价内容" />
          <el-table-column prop="createdAt" label="时间" width="160">
            <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { getEvaluationStatistics, getOverallStatistics, getTechnicianEvaluations } from '@/api/evaluation'
import type { EvaluationStatistics, Evaluation } from '@/types'

const loading = ref(false)
const dateRange = ref<string[]>([])
const rankings = ref<EvaluationStatistics[]>([])
const overallStats = ref({ totalCount: 0, averageRating: 0, ratingDistribution: {} as Record<number, number> })
const detailVisible = ref(false)
const currentTechnician = ref<EvaluationStatistics | null>(null)
const evaluations = ref<Evaluation[]>([])

// 满意率（4星及以上）
const satisfactionRate = computed(() => {
  const dist = overallStats.value.ratingDistribution
  const satisfied = (dist[4] || 0) + (dist[5] || 0)
  const total = overallStats.value.totalCount
  return total > 0 ? Math.round((satisfied / total) * 100) : 0
})

// 整体满意度（加权计算）
const overallSatisfaction = computed(() => {
  const dist = overallStats.value.ratingDistribution
  const total = overallStats.value.totalCount
  if (total === 0) return 0
  
  // 加权满意度：(5星*100 + 4星*80 + 3星*60 + 2星*40 + 1星*20) / 总数
  const weightedSum = 
    (dist[5] || 0) * 100 +
    (dist[4] || 0) * 80 +
    (dist[3] || 0) * 60 +
    (dist[2] || 0) * 40 +
    (dist[1] || 0) * 20
  
  return Math.round(weightedSum / total)
})

const getRatingCount = (star: number) => {
  return overallStats.value.ratingDistribution[star] || 0
}

const getRatingPercentage = (star: number) => {
  const total = overallStats.value.totalCount
  if (total === 0) return 0
  return Math.round((getRatingCount(star) / total) * 100)
}

const getProgressColor = (star: number) => {
  const colors: Record<number, string> = {
    5: '#67C23A',
    4: '#95D475',
    3: '#E6A23C',
    2: '#F56C6C',
    1: '#C45656'
  }
  return colors[star] || '#409EFF'
}

const formatDate = (dateStr: string) => dateStr ? new Date(dateStr).toLocaleString('zh-CN') : ''

const loadData = async () => {
  loading.value = true
  const params = dateRange.value?.length === 2 ? { startDate: dateRange.value[0], endDate: dateRange.value[1] } : {}
  try {
    const [statsRes, overallRes] = await Promise.all([
      getEvaluationStatistics(params),
      getOverallStatistics(params)
    ])
    rankings.value = statsRes.data || []
    overallStats.value = overallRes.data || { totalCount: 0, averageRating: 0, ratingDistribution: {} }
  } catch (error) {
    console.error('加载数据失败', error)
  } finally {
    loading.value = false
  }
}

const showDetail = async (tech: EvaluationStatistics) => {
  currentTechnician.value = tech
  detailVisible.value = true
  try {
    const res = await getTechnicianEvaluations(tech.technicianId)
    evaluations.value = res.data.records || []
  } catch (error) {
    console.error('加载评价详情失败', error)
  }
}

onMounted(() => { loadData() })
</script>

<style scoped lang="scss">
.statistics-page {
  .page-header { 
    display: flex; 
    justify-content: flex-start; 
    align-items: center; 
    margin-bottom: 20px; 
    flex-wrap: wrap; 
    gap: 12px;
    h2 { margin: 0; color: var(--color-text-primary); }
    .date-picker-wrapper {
      width: 300px;
      flex-shrink: 0;
    }
  }
  
  .overview-row { 
    margin-bottom: 20px;
    .overview-card { 
      text-align: center; 
      padding: 20px;
      .overview-value { font-size: 32px; font-weight: 600; color: var(--color-primary); }
      .overview-label { font-size: 14px; color: var(--color-text-secondary); margin-top: 8px; }
    }
  }
  
  .distribution-card {
    margin-bottom: 20px;
    
    .rating-distribution {
      .rating-bar {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 12px;
        
        .star-label {
          width: 40px;
          text-align: right;
          font-size: 14px;
          color: var(--color-text-primary);
        }
        
        .el-progress {
          flex: 1;
        }
        
        .count-label {
          width: 50px;
          font-size: 14px;
          color: var(--color-text-secondary);
        }
      }
    }
  }
  
  .rating-dist { 
    display: flex; 
    gap: 8px; 
    font-size: 12px; 
    color: var(--text-secondary); 
  }
}
</style>
