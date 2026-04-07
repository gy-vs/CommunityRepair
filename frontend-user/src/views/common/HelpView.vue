<template>
  <div class="help-page">
    <div class="page-header">
      <h2>帮助中心</h2>
    </div>

    <!-- 报修流程图示 -->
    <el-card class="flow-card">
      <template #header>
        <span>📋 报修流程说明</span>
      </template>
      <div class="flow-steps">
        <div class="flow-step">
          <div class="step-icon">1</div>
          <div class="step-content">
            <div class="step-title">提交报修</div>
            <div class="step-desc">选择故障类型，描述问题，上传照片</div>
          </div>
        </div>
        <div class="flow-arrow">→</div>
        <div class="flow-step">
          <div class="step-icon">2</div>
          <div class="step-content">
            <div class="step-title">等待派单</div>
            <div class="step-desc">物业审核后分配维修人员</div>
          </div>
        </div>
        <div class="flow-arrow">→</div>
        <div class="flow-step">
          <div class="step-icon">3</div>
          <div class="step-content">
            <div class="step-title">维修处理</div>
            <div class="step-desc">维修人员上门维修</div>
          </div>
        </div>
        <div class="flow-arrow">→</div>
        <div class="flow-step">
          <div class="step-icon">4</div>
          <div class="step-content">
            <div class="step-title">评价反馈</div>
            <div class="step-desc">完成后对服务进行评价</div>
          </div>
        </div>
      </div>
    </el-card>

    <el-input
      v-model="searchKeyword"
      placeholder="搜索问题..."
      prefix-icon="Search"
      class="search-input"
      clearable
    />

    <div class="faq-list">
      <el-collapse v-model="activeNames">
        <el-collapse-item
          v-for="(item, index) in filteredFaqs"
          :key="index"
          :name="index"
        >
          <template #title>
            <div class="faq-title">
              <el-icon><QuestionFilled /></el-icon>
              <span>{{ item.question }}</span>
            </div>
          </template>
          <div class="faq-answer" v-html="item.answer"></div>
        </el-collapse-item>
      </el-collapse>

      <el-empty v-if="filteredFaqs.length === 0" description="未找到相关问题" />
    </div>

    <el-card class="contact-card">
      <template #header>
        <span>联系我们</span>
      </template>
      <div class="contact-info">
        <p><el-icon><Phone /></el-icon> 物业服务热线：400-123-4567</p>
        <p><el-icon><Clock /></el-icon> 服务时间：周一至周日 8:00-20:00</p>
        <p><el-icon><Location /></el-icon> 物业服务中心：社区1号楼1层</p>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { QuestionFilled, Phone, Clock, Location } from '@element-plus/icons-vue'

const searchKeyword = ref('')
const activeNames = ref<number[]>([0])

const faqs = [
  {
    question: '如何提交报修申请？',
    answer: `
      <p><strong>详细报修流程：</strong></p>
      <ol>
        <li><strong>进入报修页面</strong>：登录系统后，点击首页的"报修提交"或底部导航的"报修"按钮</li>
        <li><strong>选择故障类型</strong>：根据实际情况选择（水电维修、门窗维修、管道疏通、家电维修、墙面维修、公共设施、其他）</li>
        <li><strong>描述故障情况</strong>：详细说明故障现象、位置、发生时间等信息</li>
        <li><strong>上传故障照片</strong>：可选，最多上传5张照片</li>
        <li><strong>确认提交</strong>：核对信息无误后点击"提交报修"</li>
        <li><strong>保存工单号</strong>：提交成功后会生成唯一工单号</li>
      </ol>
      <p><strong>温馨提示：</strong>紧急情况请同时拨打物业热线400-123-4567</p>
    `
  },
  {
    question: '如何查询报修进度？',
    answer: `
      <ol>
        <li>点击首页的"进度查询"或底部导航的"进度"按钮</li>
        <li>可以看到所有报修工单的列表</li>
        <li>点击具体工单可查看详细进度</li>
      </ol>
      <p><strong>工单状态说明：</strong></p>
      <ul>
        <li><strong>待派单</strong>：工单已提交，等待物业分配维修人员</li>
        <li><strong>已派单</strong>：已分配维修人员，等待接单确认</li>
        <li><strong>维修中</strong>：维修人员已接单，正在处理中</li>
        <li><strong>已完成</strong>：维修已完成，请及时进行评价</li>
      </ul>
    `
  },
  {
    question: '如何对维修服务进行评价？',
    answer: `
      <p><strong>评价流程：</strong></p>
      <ol>
        <li>工单状态变为"已完成"后，可以进行评价</li>
        <li>在进度查询页面找到已完成的工单</li>
        <li>点击"评价"按钮进入评价页面</li>
        <li>选择满意度星级（1-5星）</li>
        <li>填写评价内容（可选）</li>
        <li>点击"提交评价"完成评价</li>
      </ol>
      <p><strong>评价规则：</strong>每个工单只能评价一次，5星为非常满意，1星为非常不满意</p>
    `
  },
  {
    question: '报修后多久会有人处理？',
    answer: `
      <p><strong>处理时效：</strong></p>
      <ul>
        <li><strong>普通报修</strong>：1-2个工作日内派单</li>
        <li><strong>紧急报修</strong>（漏水、停电）：当天优先处理</li>
      </ul>
      <p>维修人员接单后会主动联系您确认上门时间。</p>
    `
  },
  {
    question: '维修需要收费吗？',
    answer: `
      <p><strong>收费标准：</strong></p>
      <ul>
        <li><strong>公共区域维修</strong>：免费</li>
        <li><strong>室内维修</strong>：保修期内免费，保修期外收取材料费和人工费</li>
      </ul>
      <p>具体费用维修人员会在上门时告知，您确认后再进行维修。</p>
    `
  }
]

const filteredFaqs = computed(() => {
  if (!searchKeyword.value) return faqs
  const keyword = searchKeyword.value.toLowerCase()
  return faqs.filter(
    item =>
      item.question.toLowerCase().includes(keyword) ||
      item.answer.toLowerCase().includes(keyword)
  )
})
</script>

<style scoped lang="scss">
.help-page {
  padding: var(--spacing-md);

  .page-header {
    margin-bottom: 20px;
    h2 { margin: 0; color: var(--color-text-primary); }
  }

  .flow-card {
    margin-bottom: 20px;
    
    .flow-steps {
      display: flex;
      align-items: center;
      justify-content: space-between;
      flex-wrap: wrap;
      gap: 8px;
      
      .flow-step {
        display: flex;
        align-items: center;
        gap: 12px;
        flex: 1;
        min-width: 140px;
        
        .step-icon {
          width: 36px;
          height: 36px;
          border-radius: 50%;
          background: var(--color-primary);
          color: white;
          display: flex;
          align-items: center;
          justify-content: center;
          font-weight: 600;
          flex-shrink: 0;
        }
        
        .step-content {
          .step-title {
            font-weight: 500;
            color: var(--color-text-primary);
            margin-bottom: 2px;
          }
          .step-desc {
            font-size: 12px;
            color: var(--color-text-secondary);
          }
        }
      }
      
      .flow-arrow {
        color: var(--color-primary);
        font-size: 20px;
        font-weight: bold;
      }
    }
  }

  .search-input {
    margin-bottom: 20px;
  }

  .faq-list {
    margin-bottom: 20px;

    .faq-title {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: 500;
      color: var(--color-text-primary);

      .el-icon {
        color: var(--color-primary);
      }
    }

    .faq-answer {
      padding: 0 24px;
      color: var(--color-text-secondary);
      line-height: 1.8;

      :deep(ol), :deep(ul) {
        padding-left: 20px;
        margin: 8px 0;
      }

      :deep(li) {
        margin: 4px 0;
      }

      :deep(p) {
        margin: 8px 0;
      }

      :deep(strong) {
        color: var(--color-text-primary);
      }
    }
  }

  .contact-card {
    .contact-info {
      p {
        display: flex;
        align-items: center;
        gap: 8px;
        margin: 12px 0;
        color: var(--color-text-primary);

        .el-icon {
          color: var(--color-primary);
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .help-page {
    .flow-card .flow-steps {
      flex-direction: column;
      align-items: flex-start;
      
      .flow-arrow {
        transform: rotate(90deg);
        align-self: center;
      }
      
      .flow-step {
        width: 100%;
      }
    }
  }
}
</style>
